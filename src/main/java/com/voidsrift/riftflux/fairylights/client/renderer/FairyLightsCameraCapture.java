package com.voidsrift.riftflux.fairylights.client.renderer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.culling.ICamera;

/**
 * Holds the active frame's frustum {@link ICamera} captured from {@code RenderGlobal.renderEntities},
 * replacing Fairy Lights' legacy ASM coremod and reflection lookup.
 */
@SideOnly(Side.CLIENT)
public final class FairyLightsCameraCapture {
    private static ICamera currentCamera;

    private FairyLightsCameraCapture() {
    }

    public static void setCurrentCamera(ICamera camera) {
        currentCamera = camera;
    }

    public static ICamera getCurrentCamera() {
        return currentCamera;
    }
}
