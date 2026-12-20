package com.voidsrift.riftflux.fairylights.config;

import com.voidsrift.riftflux.fairylights.FairyLightsConfig;

public final class Configurator {
    public static boolean jingleEnabled = true;

    public static String[] jingles = FairyLightsConfig.jingles;

    public static int jingleAmplitude = 20;

    private Configurator() {
    }

    public static void syncFromModuleConfig() {
        jingleEnabled = FairyLightsConfig.jingleEnabled;
        jingleAmplitude = FairyLightsConfig.jingleAmplitude;
        jingles = FairyLightsConfig.jingles;
    }
}
