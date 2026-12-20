package com.voidsrift.riftflux.mist;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.client.PostProcessRenderer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

/**
 * Single-pass, world-pinned 3D closed-form analytic volumetric Mist renderer.
 * Integrates a C1-smooth density profile across world [y_bot, y_top] (and interior Mist
 * below y_bot when fixed-function Mist fog is inactive) in one full-resolution pass with
 * zero loops, zero half-res edge halos, and zero depth copies when PostProcessRenderer owns
 * the active world FBO.
 */
final class MistFastVolumetricRoof {
    static final float INTERIOR_DENSITY = 0.08F;
    static final float SLAB_BUMP_A = 18.0F;
    static final float SLAB_THICKNESS = 8.0F;

    private final MistShader fullTextured = new MistShader("roof_vol_fast", false, false);
    private final MistShader fullEmpty = new MistShader("roof_vol_fast", true, false);
    private final MistShader coreFullTextured = new MistShader("roof_vol_fast_core", false, false);
    private final MistShader coreFullEmpty = new MistShader("roof_vol_fast_core", true, false);

    private final FloatBuffer matrix = BufferUtils.createFloatBuffer(16);
    private final FloatBuffer inverse = BufferUtils.createFloatBuffer(16);
    private final double[] scratch = new double[32];
    private final float[] camPos = new float[3];
    private final float[] projParams = new float[3];
    private final IntBuffer viewport = BufferUtils.createIntBuffer(16);
    private final int[] bindings = new int[3];

    private int sceneDepthCopy, ndcQuadList;
    private int width, height;
    private int originX, originY, drawFbo, readFbo, activeTexture;
    private int sharedDepthTexture, colorOnlyFbo;
    private boolean prevDepthTest, prevDepthMask, prevAlphaTest, prevBlend, prevCullFace;
    private int prevBlendSrcRgb, prevBlendDstRgb, prevBlendSrcAlpha, prevBlendDstAlpha;
    private byte openGl30State;
    private byte openGl33State;
    private boolean active, corePath;

    private boolean isOpenGl30Supported() {
        byte state = openGl30State;
        if (state != 0) return state > 0;
        boolean supported = GLContext.getCapabilities().OpenGL30;
        openGl30State = supported ? (byte) 1 : (byte) -1;
        return supported;
    }

    private boolean isOpenGl33Supported() {
        byte state = openGl33State;
        if (state != 0) return state > 0;
        boolean supported = GLContext.getCapabilities().OpenGL33;
        openGl33State = supported ? (byte) 1 : (byte) -1;
        return supported;
    }

    boolean isSupported() {
        return MistConfig.fastVolumetricRoof && !MistConfig.singlePassRoof
                && isOpenGl30Supported() && !MistRoofGeometry.shaderPackInUse();
    }

    boolean begin() {
        if (!isSupported()) {
            return false;
        }
        viewport.clear();
        GL11.glGetInteger(GL11.GL_VIEWPORT, viewport);
        int w = viewport.get(2), h = viewport.get(3);
        if (w < 2 || h < 2) return false;
        originX = viewport.get(0);
        originY = viewport.get(1);
        drawFbo = GlTextureStateCompat.drawFramebuffer();
        int worldDepth = PostProcessRenderer.activeWorldDepthTexture(drawFbo, originX, originY, w, h);
        // PostProcessRenderer's persistent world FBO is always non-MSAA; only query
        // GL_SAMPLES when drawing into an external or default framebuffer.
        if (worldDepth <= 0 && GL11.glGetInteger(GL13.GL_SAMPLES) != 0) {
            return false;
        }
        MistRoofGeometry.invalidateMatrices();
        if (!MistRoofGeometry.matrices(matrix, inverse, scratch)
                || !MistRoofGeometry.cameraOrigin(camPos)
                || !MistRoofGeometry.projectionDepthParams(projParams)) {
            return false;
        }
        sharedDepthTexture = worldDepth;
        colorOnlyFbo = worldDepth > 0
                ? PostProcessRenderer.activeWorldColorOnlyFramebuffer(drawFbo, originX, originY, w, h)
                : 0;
        corePath = isOpenGl33Supported();
        readFbo = GlTextureStateCompat.readFramebuffer();
        activeTexture = GlTextureStateCompat.activeTexture();
        for (int i = 0; i < 3; i++) bindings[i] = GlTextureStateCompat.bindingForUnit(GL13.GL_TEXTURE0 + i);
        prevDepthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        prevDepthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        prevAlphaTest = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        prevBlend = GL11.glIsEnabled(GL11.GL_BLEND);
        prevBlendSrcRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
        prevBlendDstRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
        prevBlendSrcAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
        prevBlendDstAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        prevCullFace = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        active = true;
        return true;
    }

    void renderAnalytic(WorldClient world, MistAppearance appearance, MistLightTexture lightTexture,
            int cx, int cz, int offset, int sampleY, int lightDir,
            float volumeStrength, double py, int radius, double x, double z,
            boolean includeBelow, float farDist,
            float upperFogR, float upperFogG, float upperFogB) {
        if (!active || volumeStrength <= 0.0F) return;

        float yTop = (float) (appearance.height - py);
        float yBot = yTop - SLAB_THICKNESS;

        // CPU frustum early-out before light-texture refresh, FBO switch, or depth copy.
        if (includeBelow) {
            if (camPos[1] >= yTop && MistRoofGeometry.outsideBounds(
                    camPos[0] - farDist, camPos[0] + farDist,
                    yBot - 1024.0D, yTop + 0.05D,
                    camPos[2] - farDist, camPos[2] + farDist)) {
                return;
            }
        } else {
            double dy = yBot - camPos[1];
            double maxDist = 6.5D / Math.max(0.001D, INTERIOR_DENSITY * volumeStrength);
            if (dy >= maxDist) {
                return;
            }
            double rHoriz = Math.sqrt(Math.max(0.0D, maxDist * maxDist - dy * dy)) + 2.0D;
            if (MistRoofGeometry.outsideBounds(
                    camPos[0] - rHoriz, camPos[0] + rHoriz,
                    yBot - 0.05D, yTop + 0.05D,
                    camPos[2] - rHoriz, camPos[2] + rHoriz)) {
                return;
            }
        }

        lightTexture.bind(world, cx, cz, offset, sampleY, lightDir);
        boolean emptyLight = lightTexture.isEmptyLight();
        int w = viewport.get(2), h = viewport.get(3);

        boolean zeroCopyDepth = colorOnlyFbo > 0 && sharedDepthTexture > 0;
        int depthTex;
        if (zeroCopyDepth) {
            GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, colorOnlyFbo);
            depthTex = sharedDepthTexture;
        } else {
            ensureDepthCopy(w, h);
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, drawFbo);
            bind(1, sceneDepthCopy);
            GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, originX, originY, w, h);
            GlTextureStateCompat.restoreFramebuffers(drawFbo, readFbo);
            depthTex = sceneDepthCopy;
        }

        MistShader pass = corePath
                ? (emptyLight ? coreFullEmpty : coreFullTextured)
                : (emptyLight ? fullEmpty : fullTextured);

        try {
            GL11.glEnable(GL11.GL_BLEND);
            // Premultiplied RGB over destination; preserve destination alpha so partial
            // mist opacity never writes into PostProcessShaderSource's [0.015, 0.125) marker band.
            GL14.glBlendFuncSeparate(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ZERO, GL11.GL_ONE);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_CULL_FACE);

            pass.bind();
            pass.inverseMatrix(inverse);
            pass.integer(MistShader.U_SCENE_DEPTH_SAMPLER, 1);
            pass.pair(MistShader.U_VIEWPORT_ORIGIN, originX, originY);
            if (!corePath) {
                pass.pair(MistShader.U_TARGET_SIZE, w, h);
            }
            pass.triple(MistShader.U_CAM_POS, camPos[0], camPos[1], camPos[2]);
            pass.triple(MistShader.U_PROJ_PARAMS, projParams[0], projParams[1], projParams[2]);
            pass.pair(MistShader.U_SLAB_Y, yBot, yTop);
            pass.triple(MistShader.U_DENSITIES, INTERIOR_DENSITY, SLAB_BUMP_A, appearance.upperDensity);
            pass.value(MistShader.U_VOLUME_STRENGTH, volumeStrength);
            pass.color(MistShader.U_TOP_COLOR, appearance.analyticTop);
            pass.color(MistShader.U_MID_COLOR, appearance.analyticMid);
            pass.color(MistShader.U_BOT_COLOR, appearance.analyticBot);
            pass.triple(MistShader.U_UPPER_FOG_COLOR, upperFogR, upperFogG, upperFogB);
            pass.integer(MistShader.U_INCLUDE_BELOW, includeBelow ? 1 : 0);
            pass.value(MistShader.U_FAR_DIST, farDist);

            if (!emptyLight) {
                pass.integer(MistShader.U_DIFFUSE_SAMPLER, 0);
                pass.integer(MistShader.U_TILE_MASK_SAMPLER, 2);
                pass.pair(MistShader.U_ROOF_ORIGIN, (float) (-radius - x), (float) (-radius - z));
                pass.pair(MistShader.U_INV_ROOF_SPAN, 1.0F / (radius * 2.0F), 1.0F / (radius * 2.0F));
                bind(2, lightTexture.tileMaskTexture());
            }
            bind(1, depthTex);
            GlTextureStateCompat.activate(GL13.GL_TEXTURE0);

            if (corePath) {
                MistCoreBoxDrawer.beginBatch();
                try {
                    MistCoreBoxDrawer.drawFullscreenTriangle();
                } finally {
                    MistCoreBoxDrawer.endBatch();
                }
            } else {
                drawNdcQuad();
            }
        } finally {
            if (zeroCopyDepth) {
                // Unbind sharedDepthTexture BEFORE restoring drawFbo so it is never
                // simultaneously sampled and bound as a depth attachment.
                bind(1, 0);
                GlTextureStateCompat.restoreFramebuffers(drawFbo, readFbo);
            }
        }
    }

    private void drawNdcQuad() {
        if (ndcQuadList == 0) {
            ndcQuadList = GLAllocation.generateDisplayLists(1);
            GL11.glNewList(ndcQuadList, GL11.GL_COMPILE);
            Tessellator t = Tessellator.instance;
            t.startDrawingQuads();
            t.addVertex(-1.0D, -1.0D, 0.0D);
            t.addVertex( 1.0D, -1.0D, 0.0D);
            t.addVertex( 1.0D,  1.0D, 0.0D);
            t.addVertex(-1.0D,  1.0D, 0.0D);
            t.draw();
            GL11.glEndList();
        }
        GL11.glCallList(ndcQuadList);
    }

    void end() {
        if (!active) return;
        for (int i = 0; i < 3; i++) bind(i, bindings[i]);
        GlTextureStateCompat.restoreFramebuffers(drawFbo, readFbo);
        GlTextureStateCompat.activate(activeTexture);
        GL11.glDepthMask(prevDepthMask);
        if (prevDepthTest) GL11.glEnable(GL11.GL_DEPTH_TEST);
        else GL11.glDisable(GL11.GL_DEPTH_TEST);
        if (prevAlphaTest) GL11.glEnable(GL11.GL_ALPHA_TEST);
        else GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL14.glBlendFuncSeparate(prevBlendSrcRgb, prevBlendDstRgb, prevBlendSrcAlpha, prevBlendDstAlpha);
        if (prevBlend) GL11.glEnable(GL11.GL_BLEND);
        else GL11.glDisable(GL11.GL_BLEND);
        if (prevCullFace) GL11.glEnable(GL11.GL_CULL_FACE);
        else GL11.glDisable(GL11.GL_CULL_FACE);
        active = false;
    }

    private void ensureDepthCopy(int w, int h) {
        if (sceneDepthCopy != 0 && width == w && height == h) return;
        if (sceneDepthCopy != 0) GL11.glDeleteTextures(sceneDepthCopy);
        width = w;
        height = h;
        sceneDepthCopy = texture(GL14.GL_DEPTH_COMPONENT24, GL11.GL_DEPTH_COMPONENT, GL11.GL_FLOAT, w, h, GL11.GL_NEAREST);
    }

    private static void bind(int unit, int tex) {
        GlTextureStateCompat.activate(GL13.GL_TEXTURE0 + unit);
        GlTextureStateCompat.bind(tex);
    }

    private static int texture(int internal, int format, int type, int w, int h, int filter) {
        int id = GL11.glGenTextures();
        GlTextureStateCompat.bind(id);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, internal, w, h, 0, format, type, (ByteBuffer) null);
        return id;
    }

    void release() {
        end();
        if (sceneDepthCopy != 0) GL11.glDeleteTextures(sceneDepthCopy);
        sceneDepthCopy = 0;
        if (ndcQuadList != 0) GLAllocation.deleteDisplayLists(ndcQuadList);
        ndcQuadList = 0;
        MistCoreBoxDrawer.release();
        width = height = 0;
        fullTextured.release();
        fullEmpty.release();
        coreFullTextured.release();
        coreFullEmpty.release();
    }
}
