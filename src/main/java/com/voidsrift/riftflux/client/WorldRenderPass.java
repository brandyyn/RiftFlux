package com.voidsrift.riftflux.client;

/**
 * True while {@code EntityRenderer.renderWorld} runs. HUD/GUI previews (WAILA, WDMLA, NEI,
 * Damage Indicators) draw outside that call, so renderers that need to detect a preview can
 * skip their stack-trace scan whenever this is set.
 */
public final class WorldRenderPass {
    private static boolean active;

    private WorldRenderPass() {
    }

    public static boolean isActive() {
        return active;
    }

    public static void begin() {
        active = true;
    }

    public static void end() {
        active = false;
    }
}
