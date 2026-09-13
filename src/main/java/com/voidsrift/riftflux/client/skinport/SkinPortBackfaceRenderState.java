package com.voidsrift.riftflux.client.skinport;

/**
 * Marks the synchronous SkinPort model-render window. Angelica's entity
 * batcher otherwise defers the model display lists until after SkinPort has
 * restored the cull state, so the back-facing arm-layer quads are still
 * discarded.
 */
public final class SkinPortBackfaceRenderState {
    private static int renderDepth;

    private SkinPortBackfaceRenderState() {
    }

    public static void begin() {
        renderDepth++;
    }

    public static void end() {
        renderDepth--;
    }

    public static boolean isActive() {
        return renderDepth > 0;
    }
}
