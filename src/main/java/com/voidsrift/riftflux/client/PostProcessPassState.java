package com.voidsrift.riftflux.client;

import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL11;

/** One caller-state snapshot for consecutive owned draws; no game renderer runs inside a chain. */
final class PostProcessPassState {
    private final int[] bindings = new int[8];
    private int depth, touched, program, activeTexture;
    private int drawDepth;

    /** Only consecutive owned draws may share this scope; never span a game/third-party draw. */
    void beginDraw() {
        if (drawDepth != 0) {
            ++drawDepth;
            return;
        }
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_VIEWPORT_BIT);
        boolean initialized = false;
        try {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_FOG);
            GL11.glDisable(GL11.GL_BLEND);
            drawDepth = 1;
            initialized = true;
        } finally {
            if (!initialized) GL11.glPopAttrib();
        }
    }

    void endDraw() {
        if (--drawDepth == 0) GL11.glPopAttrib();
    }

    void begin() {
        if (depth == 0) {
            program = GlTextureStateCompat.activeProgram();
            activeTexture = GlTextureStateCompat.activeTexture();
            touched = 0;
        }
        ++depth;
    }

    void capture(int units) {
        int missing = units & ~touched;
        while (missing != 0) {
            int index = Integer.numberOfTrailingZeros(missing);
            bindings[index] = GlTextureStateCompat.bindingForUnit(GL13.GL_TEXTURE0 + index);
            touched |= 1 << index;
            missing &= missing - 1;
        }
    }

    void end() {
        if (--depth != 0) return;
        try {
            GL20.glUseProgram(program);
            int remaining = touched;
            while (remaining != 0) {
                int index = Integer.numberOfTrailingZeros(remaining);
                GlTextureStateCompat.activate(GL13.GL_TEXTURE0 + index);
                GlTextureStateCompat.bind(bindings[index]);
                remaining &= remaining - 1;
            }
        } finally {
            touched = 0;
            GlTextureStateCompat.activate(activeTexture);
        }
    }
}
