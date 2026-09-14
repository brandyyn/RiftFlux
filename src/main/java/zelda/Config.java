package zelda;

import com.voidsrift.riftflux.ModConfig;

public class Config {
    public static boolean HEARTS_ENABLED = true;
    public static boolean HEART_COLOR_TIERS_ENABLED = true;
    public static boolean REGENERATION_HEART_SHAKE_ENABLED = false;
    public static boolean LOW_HEALTH_HEART_SHAKE_ENABLED = true;
    public static int HEART_COLOR_OVERLAY_ROWS = 2;
    public static int[] HEART_COLOR_TIER_THRESHOLDS = new int[]{0};
    public static int[] HEART_COLOR_TIER_COLORS = new int[]{0xFFFFFF};
    public static boolean DISABLE_REGEN = true;
    public static int HEARTPIECE_RARITY = 10;
    public static int STARTING_HEARTS = 3;
    public static int MAXIMUM_HEARTS = 20;
    public static String[] HEART_CONTAINER_DROP_MOB_IDS = new String[]{"enderdragon", "wither", "eyeofcthulhu"};
    public static boolean HEART_CONTAINER_FIRST_KILL_ONLY = true;
    public static int MOB_DROP = 3;
    public static int BLOCK_DROP = 20;

    private Config() {
    }

    public static void syncFromModConfig() {
        HEARTS_ENABLED = ModConfig.zeldaHeartsEnabled;
        HEART_COLOR_TIERS_ENABLED = ModConfig.zeldaHeartColorTiersEnabled;
        REGENERATION_HEART_SHAKE_ENABLED = ModConfig.zeldaHeartRegenerationShakeEnabled;
        LOW_HEALTH_HEART_SHAKE_ENABLED = ModConfig.zeldaHeartLowHealthShakeEnabled;
        HEART_COLOR_OVERLAY_ROWS = Math.max(1, ModConfig.zeldaHeartColorOverlayRows);
        HEART_COLOR_TIER_THRESHOLDS = ModConfig.zeldaHeartColorTierThresholds != null
                ? ModConfig.zeldaHeartColorTierThresholds.clone()
                : new int[]{0};
        HEART_COLOR_TIER_COLORS = ModConfig.zeldaHeartColorTierColors != null
                ? ModConfig.zeldaHeartColorTierColors.clone()
                : new int[]{0xFFFFFF};
        DISABLE_REGEN = ModConfig.zeldaDisableRegen;
        HEARTPIECE_RARITY = ModConfig.zeldaHeartPieceRarity;
        STARTING_HEARTS = ModConfig.zeldaStartingHearts;
        MAXIMUM_HEARTS = ModConfig.zeldaMaximumHearts;
        HEART_CONTAINER_DROP_MOB_IDS = ModConfig.zeldaHeartContainerDropMobIds != null
                ? ModConfig.zeldaHeartContainerDropMobIds.clone()
                : new String[0];
        HEART_CONTAINER_FIRST_KILL_ONLY = ModConfig.zeldaHeartContainerFirstKillOnly;
        MOB_DROP = ModConfig.zeldaMobDrop;
        BLOCK_DROP = ModConfig.zeldaBlockDrop;
    }

    public static int getHeartColorForIndex(int heartIndex) {
        if (!HEART_COLOR_TIERS_ENABLED || heartIndex < 0
                || HEART_COLOR_TIER_THRESHOLDS == null || HEART_COLOR_TIER_COLORS == null) {
            return 0xFFFFFF;
        }

        int color = 0xFFFFFF;
        int tierCount = Math.min(HEART_COLOR_TIER_THRESHOLDS.length, HEART_COLOR_TIER_COLORS.length);
        for (int i = 0; i < tierCount; i++) {
            if (HEART_COLOR_TIER_THRESHOLDS[i] > heartIndex) {
                break;
            }
            color = HEART_COLOR_TIER_COLORS[i];
        }
        return color & 0xFFFFFF;
    }
}
