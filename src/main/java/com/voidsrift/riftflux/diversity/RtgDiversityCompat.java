package com.voidsrift.riftflux.diversity;

/** Captures RTG's structure switches before its chunk provider is constructed. */
public final class RtgDiversityCompat {
    public static boolean generateVillages = true;
    public static boolean generateScatteredFeatures = true;

    private RtgDiversityCompat() {
    }

    public static void captureStructureSettings(boolean villages, boolean scatteredFeatures) {
        generateVillages = villages;
        generateScatteredFeatures = scatteredFeatures;
    }
}
