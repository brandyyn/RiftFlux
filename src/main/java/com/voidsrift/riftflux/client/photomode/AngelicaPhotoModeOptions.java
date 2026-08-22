package com.voidsrift.riftflux.client.photomode;

import com.gtnewhorizons.angelica.proxy.ClientProxy;
import me.jellysquid.mods.sodium.client.gui.SodiumGameOptions;

/** Loaded only after FML confirms Angelica is installed. */
final class AngelicaPhotoModeOptions {

    private static boolean overridesCaptured;
    private static boolean previousParticleCulling;
    private static boolean previousEntityCulling;
    private static boolean previousCompactVertexFormat;

    private AngelicaPhotoModeOptions() {
    }

    static boolean enable() {
        SodiumGameOptions options = ClientProxy.options();
        if (options == null || options.advanced == null || options.performance == null) {
            return false;
        }

        if (!overridesCaptured) {
            previousParticleCulling = options.advanced.useParticleCulling;
            previousEntityCulling = options.performance.useEntityCulling;
            previousCompactVertexFormat = options.performance.useCompactVertexFormat;
            overridesCaptured = true;
        }

        boolean compactVertexFormatChanged = options.performance.useCompactVertexFormat;
        options.advanced.useParticleCulling = false;
        options.performance.useEntityCulling = false;
        options.performance.useCompactVertexFormat = false;
        return compactVertexFormatChanged;
    }

    static boolean disable() {
        if (!overridesCaptured) {
            return false;
        }

        SodiumGameOptions options = ClientProxy.options();
        if (options == null || options.advanced == null || options.performance == null) {
            overridesCaptured = false;
            return false;
        }

        boolean compactVertexFormatChanged =
                options.performance.useCompactVertexFormat != previousCompactVertexFormat;
        options.advanced.useParticleCulling = previousParticleCulling;
        options.performance.useEntityCulling = previousEntityCulling;
        options.performance.useCompactVertexFormat = previousCompactVertexFormat;
        overridesCaptured = false;
        return compactVertexFormatChanged;
    }
}
