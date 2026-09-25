package terraWorld.terraArts.Utils;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.terraarts.TerraArtsChestDimensionSettings;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;

/** Legacy field facade backed exclusively by RiftFlux's ModConfig. */
public final class TAConfig {
    public static final int[] mobID = new int[1];
    public static int attemptsToGenerate;
    public static int woodChestMinY;
    public static int woodChestMaxY;
    public static int goldChestMinY;
    public static int goldChestMaxY;
    public static Int2ObjectMap<TerraArtsChestDimensionSettings> chestDimensionSettings;
    public static double[] chestRarities;
    public static double[] chestNaturalSpawnWeights;
    public static boolean[][] chestLockCompatibility;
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
        woodChestMinY = ModConfig.terraArtsWoodChestMinY;
        woodChestMaxY = ModConfig.terraArtsWoodChestMaxY;
        goldChestMinY = ModConfig.terraArtsGoldChestMinY;
        goldChestMaxY = ModConfig.terraArtsGoldChestMaxY;
        chestDimensionSettings = ModConfig.terraArtsChestDimensionSettings;
        chestRarities = ModConfig.terraArtsChestRarityThresholds;
        chestNaturalSpawnWeights = ModConfig.terraArtsChestNaturalSpawnWeights;
        chestLockCompatibility = ModConfig.terraArtsChestLockCompatibility;
        showGenerationInformation = ModConfig.terraArtsLogChestGeneration;
        keyChance = ModConfig.terraArtsKeyGenerationChance;
        chestsRequireKeys = ModConfig.terraArtsChestsRequireKeys;
        saveChestInformation = ModConfig.terraArtsChestsRememberUnlock;
        chestsConsumeKeys = ModConfig.terraArtsChestsConsumeKeys;
        chestsGeneratePlatform = ModConfig.terraArtsChestsGeneratePlatforms;
        chestRendererID = ModConfig.terraArtsChestRendererId;
    }

    public static boolean isChestDimensionAllowed(int dimensionId) {
        return chestDimensionSettings == null
                || chestDimensionSettings.isEmpty()
                || chestDimensionSettings.containsKey(dimensionId);
    }

    public static TerraArtsChestDimensionSettings getChestDimensionSettings(int dimensionId) {
        return chestDimensionSettings == null ? null : chestDimensionSettings.get(dimensionId);
    }
}
