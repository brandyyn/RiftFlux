package com.voidsrift.riftflux.client;

import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL11;

/** One caller-state snapshot for consecutive owned draws; no game renderer runs inside a chain. */
final class PostProcessPassState {
    private final int[] bindings = new int[8];
    private int depth, touched, program, activeTexture;
    private int drawDepth;
    private int viewportWidth, viewportHeight;
    private int compactFlags = -1;
    private int savedX, savedY, savedWidth, savedHeight;
    private static final int DEPTH = 1, WRITE = 2, ALPHA = 4, LIGHT = 8, FOG = 16, BLEND = 32;

    // Only owned fullscreen draws run inside this scope. A new scope always
    // establishes its first viewport, even when the last chain had the same size.
    void viewport(int width, int height) {
        if (viewportWidth == width && viewportHeight == height) return;
        GL11.glViewport(0, 0, width, height);
        viewportWidth = width;
        viewportHeight = height;
    }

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
            viewportWidth = viewportHeight = -1;
            drawDepth = 1;
            initialized = true;
        } finally {
            if (!initialized) GL11.glPopAttrib();
        }
    }

    // Only the two Angelica triangle paths change exactly these six switches
    // and the viewport. Neither changes blend factors, masks or draw buffers.
    void beginCompactDraw() {
        if (drawDepth != 0 || !AngelicaDrawState.capture(this)) {
            beginDraw();
            return;
        }
        int flags = compactFlags;
        boolean initialized = false;
        try {
            if ((flags & DEPTH) != 0) GL11.glDisable(GL11.GL_DEPTH_TEST);
            if ((flags & WRITE) != 0) GL11.glDepthMask(false);
            if ((flags & ALPHA) != 0) GL11.glDisable(GL11.GL_ALPHA_TEST);
            if ((flags & LIGHT) != 0) GL11.glDisable(GL11.GL_LIGHTING);
            if ((flags & FOG) != 0) GL11.glDisable(GL11.GL_FOG);
            if ((flags & BLEND) != 0) GL11.glDisable(GL11.GL_BLEND);
            viewportWidth = viewportHeight = -1;
            drawDepth = 1;
            initialized = true;
        } finally {
            if (!initialized) restoreCompactDraw();
        }
    }

    private void restoreCompactDraw() {
        int flags = compactFlags;
        compactFlags = -1;
        if (savedX != 0 || savedY != 0 || viewportWidth != savedWidth || viewportHeight != savedHeight) {
            GL11.glViewport(savedX, savedY, savedWidth, savedHeight);
        }
        if ((flags & BLEND) != 0) GL11.glEnable(GL11.GL_BLEND);
        if ((flags & FOG) != 0) GL11.glEnable(GL11.GL_FOG);
        if ((flags & LIGHT) != 0) GL11.glEnable(GL11.GL_LIGHTING);
        if ((flags & ALPHA) != 0) GL11.glEnable(GL11.GL_ALPHA_TEST);
        if ((flags & WRITE) != 0) GL11.glDepthMask(true);
        if ((flags & DEPTH) != 0) GL11.glEnable(GL11.GL_DEPTH_TEST);
    }

    private static final class AngelicaDrawState {
        static boolean capture(PostProcessPassState target) {
            if (!com.gtnewhorizons.angelica.glsm.GLStateManager.isCachingEnabled()) return false;
            com.gtnewhorizons.angelica.glsm.states.ViewportState viewport =
                    com.gtnewhorizons.angelica.glsm.GLStateManager.getViewportState();
            target.savedX = viewport.x;
            target.savedY = viewport.y;
            target.savedWidth = viewport.width;
            target.savedHeight = viewport.height;
            target.compactFlags =
                    (com.gtnewhorizons.angelica.glsm.GLStateManager.getDepthTest().isEnabled() ? DEPTH : 0)
                    | (com.gtnewhorizons.angelica.glsm.GLStateManager.getDepthState().isEnabled() ? WRITE : 0)
                    | (com.gtnewhorizons.angelica.glsm.GLStateManager.getAlphaTest().isEnabled() ? ALPHA : 0)
                    | (com.gtnewhorizons.angelica.glsm.GLStateManager.getLightingState().isEnabled() ? LIGHT : 0)
                    | (com.gtnewhorizons.angelica.glsm.GLStateManager.getFogMode().isEnabled() ? FOG : 0)
                    | (com.gtnewhorizons.angelica.glsm.GLStateManager.getBlendMode().isEnabled() ? BLEND : 0);
            return true;
        }
    }

    void endDraw() {
        if (--drawDepth != 0) return;
        if (compactFlags >= 0) restoreCompactDraw();
        else GL11.glPopAttrib();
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
        boolean restoredActive = false;
        try {
            GL20.glUseProgram(program);
            // Samplers are normally bound low to high. Walk back to unit zero
            // so the usual caller needs no extra switch after restoring bindings.
            int remaining = touched;
            while (remaining != 0) {
                int index = 31 - Integer.numberOfLeadingZeros(remaining);
                GlTextureStateCompat.activate(GL13.GL_TEXTURE0 + index);
                GlTextureStateCompat.bind(bindings[index]);
                remaining ^= 1 << index;
                restoredActive = remaining == 0 && GL13.GL_TEXTURE0 + index == activeTexture;
            }
        } finally {
            touched = 0;
            if (!restoredActive) GlTextureStateCompat.activate(activeTexture);
        }
    }
}
