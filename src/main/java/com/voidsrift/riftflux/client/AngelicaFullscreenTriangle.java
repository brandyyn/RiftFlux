package com.voidsrift.riftflux.client;

import com.gtnewhorizons.angelica.glsm.GLStateManager;
import org.lwjgl.opengl.GL11;

/** Loaded only with Angelica and GL 3.3. The vertex shader supplies positions and UVs. */
final class AngelicaFullscreenTriangle {
    private static int vao;
    private static int batchDepth, previousVao;

    private AngelicaFullscreenTriangle() {}

    static void beginBatch() {
        if (batchDepth != 0) {
            ++batchDepth;
            return;
        }
        if (vao == 0) {
            vao = GLStateManager.glGenVertexArrays();
            if (vao == 0) throw new IllegalStateException("Unable to allocate fullscreen vertex array");
        }
        int callerVao = GLStateManager.getBoundVAO();
        GLStateManager.glBindVertexArray(vao);
        previousVao = callerVao;
        batchDepth = 1;
    }

    static void endBatch() {
        if (--batchDepth == 0) GLStateManager.glBindVertexArray(previousVao);
    }

    static void draw() {
        // The extraction/filter chain already owns the VAO until its finally block.
        if (batchDepth != 0) {
            GLStateManager.glDrawArrays(GL11.GL_TRIANGLES, 0, 3);
            return;
        }
        beginBatch();
        try {
            GLStateManager.glDrawArrays(GL11.GL_TRIANGLES, 0, 3);
        } finally {
            endBatch();
        }
    }

    static void release() {
        if (vao != 0) {
            GLStateManager.glDeleteVertexArrays(vao);
            vao = 0;
        }
    }
}
