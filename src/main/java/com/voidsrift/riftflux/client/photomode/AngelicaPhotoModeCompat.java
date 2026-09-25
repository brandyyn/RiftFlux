package com.voidsrift.riftflux.client.photomode;

import com.voidsrift.riftflux.client.sky.FogStateCompat;
import cpw.mods.fml.common.Loader;

public final class AngelicaPhotoModeCompat {

    private static final boolean ANGELICA_LOADED = com.voidsrift.riftflux.util.ModPresence.isLoaded("angelica");
    private AngelicaPhotoModeCompat() {
    }

    public static boolean enablePhotoModeOverrides() {
        return ANGELICA_LOADED && AngelicaPhotoModeOptions.enable();
    }

    public static boolean disablePhotoModeOverrides() {
        return ANGELICA_LOADED && AngelicaPhotoModeOptions.disable();
    }

    public static void enforceNoFog() {
        if (!IsometricPhotoModeController.instance().isCameraInsideFluid()) {
            FogStateCompat.disableFog();
        }
    }
}
