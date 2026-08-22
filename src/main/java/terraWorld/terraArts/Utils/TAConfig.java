package terraWorld.terraArts.Utils;

import com.voidsrift.riftflux.ModConfig;

/** Legacy field facade backed exclusively by RiftFlux's ModConfig. */
public final class TAConfig {
    public static final int[] mobID = new int[1];
    public static int attemptsToGenerate;
    public static int[] slotsToExtract;
    public static double[] chestRarities;
    public static boolean showGenerationInformation;
    public static double keyChance;
    public static boolean chestsRequireKeys;
    public static boolean saveChestInformation;
    public static boolean chestsConsumeKeys;
    public static boolean chestsGeneratePlatform;
    public static int chestRendererID;

    private TAConfig() {
    }

    public static void syncFromModConfig() {
        mobID[0] = ModConfig.terraArtsFallingStarEntityId;
        attemptsToGenerate = ModConfig.terraArtsChestGenerationAttempts;
        slotsToExtract = ModConfig.terraArtsChestExtractionSlots;
        chestRarities = ModConfig.terraArtsChestRarityThresholds;
        showGenerationInformation = ModConfig.terraArtsLogChestGeneration;
        keyChance = ModConfig.terraArtsKeyGenerationChance;
        chestsRequireKeys = ModConfig.terraArtsChestsRequireKeys;
        saveChestInformation = ModConfig.terraArtsChestsRememberUnlock;
        chestsConsumeKeys = ModConfig.terraArtsChestsConsumeKeys;
        chestsGeneratePlatform = ModConfig.terraArtsChestsGeneratePlatforms;
        chestRendererID = ModConfig.terraArtsChestRendererId;
    }
}
