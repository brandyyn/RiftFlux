package com.voidsrift.riftflux.battlegear.client;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

import java.nio.FloatBuffer;

import com.gtnewhorizon.gtnhlib.client.model.BakedModelBuilder;
import com.gtnewhorizon.gtnhlib.client.renderer.vao.IVertexArrayObject;

import mods.battlegear2.client.utils.BattlegearRenderHelper;

/** Caches the static quiver mesh while preserving Battlegear's dynamic arrow placement. */
public final class QuiverVboRenderer {

    private static final float MODEL_SCALE = BattlegearRenderHelper.RENDER_UNIT;
    private static final int MAX_ARROWS = 10;
    private static final float COLOR_EPSILON = 0.0001F;
    /** Reused render-thread buffer; avoids allocating in the quiver render path. */
    private static final FloatBuffer CURRENT_COLOR = BufferUtils.createFloatBuffer(4);

    private static IVertexArrayObject quiverVbo;

    private QuiverVboRenderer() {
    }

    /**
     * Renders the cached geometry and returns whether the VBO path was usable.
     * A native model fallback is important on clients whose OpenGL context does
     * not support GTNHLib's VAO implementation yet.
     */
    public static boolean render(int arrowCount, float scale, float[][] arrowPositions) {
        // Battlegear renders the quiver twice: a white details pass followed
        // by a live IDyable dye pass.  The cached VAO can retain client color
        // state on some drivers, so only use it for the white pass.  Returning
        // false here lets the original ModelRenderer path consume the live
        // dye color without losing the VBO optimization for details.
        if (!isWhiteCurrentColor()) {
            return false;
        }

        IVertexArrayObject vbo = getQuiverVbo();
        if (vbo == null) {
            return false;
        }

        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        boolean colorArrayWasEnabled = GL11.glIsEnabled(GL11.GL_COLOR_ARRAY);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_TEXTURE_BIT);
        GL11.glPushMatrix();
        try {
            // Battlegear applies dye through the fixed-function current colour.
            // Always do this on the default item texture unit: a previous
            // lightmap/VBO renderer can leave GL_TEXTURE1 active, where the
            // colour would otherwise never modulate the quiver texture.
            // Texture env is left at the default MODULATE; nothing in RiftFlux changes it, and
            // setting it is an uncaptured state change under Angelica model batching.
            float scaleRatio = scale / MODEL_SCALE;
            if (Math.abs(scaleRatio - 1.0F) > 0.0001F) {
                GL11.glScalef(scaleRatio, scaleRatio, scaleRatio);
            }

            vbo.bind();
            try {
                // A cached VBO may carry a colour array captured from the first
                // Tessellator use. Disable it so ItemQuiver's live dye colour is
                // multiplied by the texture instead of being replaced by white.
                if (GL11.glIsEnabled(GL11.GL_COLOR_ARRAY)) {
                    GL11.glDisableClientState(GL11.GL_COLOR_ARRAY);
                }
                vbo.draw();
            } finally {
                vbo.unbind();
                if (colorArrayWasEnabled) {
                    GL11.glEnableClientState(GL11.GL_COLOR_ARRAY);
                } else {
                    GL11.glDisableClientState(GL11.GL_COLOR_ARRAY);
                }
            }

            if (arrowPositions != null) {
                int count = Math.min(Math.min(arrowCount, arrowPositions.length), MAX_ARROWS);
                for (int i = 0; i < count; i++) {
                    float[] arrow = arrowPositions[i];
                    if (arrow == null || arrow.length < 3) {
                        continue;
                    }

                    GL11.glPushMatrix();
                    try {
                        // ModelRenderer.postRender() for the original quiverBase applies this rotation.
                        GL11.glRotatef(-45.0F, 0.0F, 0.0F, 1.0F);
                        GL11.glTranslatef(-0.875F + arrow[2], -0.1875F, 0.15625F + arrow[0]);
                        BattlegearRenderHelper.renderArrow(true, 0.0F, -arrow[1], 1.0F, 0.0F, 0.0F);
                    } finally {
                        GL11.glPopMatrix();
                    }
                }
            }
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
        }
        return true;
    }

    private static boolean isWhiteCurrentColor() {
        CURRENT_COLOR.clear();
        GL11.glGetFloat(GL11.GL_CURRENT_COLOR, CURRENT_COLOR);
        return Math.abs(CURRENT_COLOR.get(0) - 1.0F) <= COLOR_EPSILON
                && Math.abs(CURRENT_COLOR.get(1) - 1.0F) <= COLOR_EPSILON
                && Math.abs(CURRENT_COLOR.get(2) - 1.0F) <= COLOR_EPSILON;
    }

    public static void delete() {
        if (quiverVbo != null) {
            quiverVbo.delete();
            quiverVbo = null;
        }
    }

    private static IVertexArrayObject getQuiverVbo() {
        if (quiverVbo == null) {
            quiverVbo = createQuiverVbo();
        }
        return quiverVbo;
    }

    private static IVertexArrayObject createQuiverVbo() {
        BakedModelBuilder model = new BakedModelBuilder(64, 32);

        model.setTextureOffset(16, 16)
                .setRotationPoint(0.0F, 0.0F, 0.0F)
                .addBoxVertices(-4.0F, 0.0F, -2.0F, 8, 12, 4, MODEL_SCALE);

        model.setTextureOffset(0, 0)
                .setRotationPoint(0.0F, 0.0F, 0.0F)
                .setRotationAngleZ(-0.7853982F)
                .addBoxVertices(-6.0F, 1.0F, 2.0F, 8, 4, 3, MODEL_SCALE);

        model.setTextureOffset(0, 16)
                .setRotationPoint(-3.0F, 5.0F, 2.0F)
                .setRotationAngleZ(0.2617994F)
                .addBoxVertices(-0.6F, 0.1F, 0.0F, 1, 2, 3, MODEL_SCALE);

        model.setTextureOffset(0, 11)
                .setRotationPoint(-2.7F, 5.5F, 2.0F)
                .setRotationAngleZ(0.7853982F)
                .addBoxVertices(0.0F, 0.0F, 0.0F, 2, 2, 3, MODEL_SCALE);

        model.setTextureOffset(0, 21)
                .setRotationPoint(-2.7F, 8.3F, 2.0F)
                .setRotationAngleZ(-1.832596F)
                .addBoxVertices(0.0F, 0.0F, 0.0F, 1, 2, 3, MODEL_SCALE);

        model.setTextureOffset(0, 7)
                .setRotationPoint(0.0F, 0.0F, 2.0F)
                .setRotationAngleZ(0.7853982F)
                .addBoxVertices(1.0F, -3.0F, 0.0F, 4, 1, 3, MODEL_SCALE);

        return model.finish();
    }
}
