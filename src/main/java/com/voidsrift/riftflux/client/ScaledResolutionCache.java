package com.voidsrift.riftflux.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

/** Reuses the immutable scaled-resolution calculation until display settings change. */
public final class ScaledResolutionCache {
    private static int displayWidth = -1;
    private static int displayHeight = -1;
    private static int guiScale = -1;
    private static boolean unicode;
    private static ScaledResolution resolution;

    private ScaledResolutionCache() {}

    public static ScaledResolution get(Minecraft minecraft) {
        int currentGuiScale = minecraft.gameSettings == null ? 0 : minecraft.gameSettings.guiScale;
        boolean currentUnicode = minecraft.fontRenderer != null && minecraft.fontRenderer.getUnicodeFlag();
        if (resolution == null
                || displayWidth != minecraft.displayWidth
                || displayHeight != minecraft.displayHeight
                || guiScale != currentGuiScale
                || unicode != currentUnicode) {
            displayWidth = minecraft.displayWidth;
            displayHeight = minecraft.displayHeight;
            guiScale = currentGuiScale;
            unicode = currentUnicode;
            resolution = new ScaledResolution(minecraft, displayWidth, displayHeight);
        }
        return resolution;
    }

    public static ScaledResolution get(Minecraft minecraft, int width, int height) {
        if (minecraft != null && width == minecraft.displayWidth && height == minecraft.displayHeight) {
            return get(minecraft);
        }
        return new ScaledResolution(minecraft, width, height);
    }
}
