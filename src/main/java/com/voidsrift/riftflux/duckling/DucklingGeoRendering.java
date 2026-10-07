package com.voidsrift.riftflux.duckling;

import com.geckolib.animation.state.ModelPose;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.renderer.base.GeoModelRenderer;
import com.geckolib.renderer.base.GeoRenderTransform;
import com.geckolib.renderer.base.RenderPassInfo;
import java.nio.FloatBuffer;
import java.util.function.Predicate;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/** Shared Salamander render helpers for the duckling entity renderers. */
final class DucklingGeoRendering {
    private static final boolean HAS_BEDDIUM =
            hasClass("com.ventooth.beddium.modules.TerrainRendering.CeleritasWorldRenderer");
    // Client render thread only.
    private static final FloatBuffer MATRIX_BUFFER = BufferUtils.createFloatBuffer(16);

    private DucklingGeoRendering() {
    }

    static boolean needsVertexBrightness() {
        return HAS_BEDDIUM;
    }

    /** Emits a posed model with an explicit lightmap value on every vertex, as Beddium's tessellator requires. */
    static void renderGeometryWithBrightness(ModelPose pose, Predicate<GeoBone> boneFilter, float red, float green,
            float blue, float alpha, int brightness) {
        Tessellator tessellator = Tessellator.instance;
        boolean drawing = false;
        try {
            tessellator.startDrawingQuads();
            drawing = true;
            GeoModelRenderer.render(pose.model(), pose, boneFilter,
                    (x, y, z, u, v, normalX, normalY, normalZ, r, g, b, a) -> {
                        tessellator.setColorRGBA_F(r, g, b, a);
                        tessellator.setNormal(normalX, normalY, normalZ);
                        tessellator.setBrightness(brightness);
                        tessellator.addVertexWithUV(x, y, z, u, v);
                    }, red, green, blue, alpha);
            drawing = false;
            tessellator.draw();
        } finally {
            if (drawing) {
                tessellator.draw();
            }
        }
    }

    /**
     * Runs an operation in the named bone's geometry space (pivot, rotation and scale applied, then
     * moved back from the pivot), where the cubes of that bone are authored.
     */
    static boolean runAtBoneGeometry(RenderPassInfo<?> info, String boneName, Runnable operation) {
        GeoRenderTransform transform = info.transforms().getBone(boneName).orElse(null);
        if (transform == null) {
            return false;
        }
        MATRIX_BUFFER.clear();
        transform.geometryMatrix().get(MATRIX_BUFFER);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            GL11.glMultMatrix(MATRIX_BUFFER);
            operation.run();
        } finally {
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
        }
        return true;
    }

    private static boolean hasClass(String className) {
        try {
            ClassLoader loader = DucklingGeoRendering.class.getClassLoader();
            return loader.getResource(className.replace('.', '/') + ".class") != null;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
