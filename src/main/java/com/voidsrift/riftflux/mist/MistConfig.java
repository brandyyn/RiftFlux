package com.voidsrift.riftflux.mist;

import net.minecraftforge.common.config.Configuration;

/** Configuration for the visual Overworld Mist module. */
public final class MistConfig {
    public static boolean enabled;
    public static boolean allowFogOverlap;
    public static boolean renderWalls = true;
    public static float dayChance;
    public static float nightChance;
    public static float transitionInSeconds;
    public static int roofLayerCount = 64;
    public static boolean batchRoof;
    public static boolean singlePassRoof;
    public static boolean fastVolumetricRoof = true;
    public static boolean halfResolutionRoof = true;
    public static boolean trimTransparentRoofGeometry = true;
    public static boolean cullInvisibleRoof = true;
    public static boolean cacheRoofVertexLayout = true;
    public static int[] heights = new int[] {125};

    private MistConfig() {}

    public static void load(Configuration config) {
        String category = "Mist";
        enabled = config.getBoolean("Enabled", category, true, "Enable visual Overworld mist events.");
        allowFogOverlap = config.getBoolean("AllowFogOverlap", category, false,
                "Allow mist and day/night/weather fog together. Otherwise an active fog event takes priority.");
        renderWalls = config.getBoolean("RenderWalls", category, true,
                "Render the mist's surrounding sky walls. Disable to omit the wall draw; "
                + "distant sky and clouds may become visible through the mist. Roof and terrain/water fog remain enabled.");
        dayChance = config.getFloat("DayMistChancePercent", category, 15, 0, 100, "Chance per day for visual mist.");
        nightChance = config.getFloat("NightMistChancePercent", category, 15, 0, 100, "Chance per night for visual mist.");
        transitionInSeconds = config.getFloat("TransitionInSeconds", category, 1.0F, 0.0F, 1.0F,
                "Seconds for the mist roof, walls and fog to roll in together, at most one second. "
                + "0 is immediate. Ending the event remains immediate.");
        roofLayerCount = config.getInt("RoofLayerCount", category, 64, 8, 64,
                "Mist roof quality. 64 preserves the original appearance; 32 or 16 reduces overlapping shader draws. "
                + "Lower values can show more distinct layers. Terrain/water fog and bloom are unchanged.");
        batchRoof = config.getBoolean("ExperimentalBatchRoof", category, false,
                "Experimental full-quality roof batching on Angelica with GL 3.3. Keeps all layers; "
                + "other renderers use the ordinary path. Native fixture passed; in-game/SDL GPU validation is pending.");
        singlePassRoof = config.getBoolean("ExperimentalSinglePassRoof", category, false,
                "Experimental full-resolution volumetric roof: integrate the configured layers in one screen draw. "
                + "Retains layer lighting, fog, fade and depth; small rounding/edge differences are possible. "
                + "Overrides HalfResolutionRoof and ExperimentalBatchRoof while enabled. Requires GL 3, "
                + "a non-MSAA target and no shader pack; otherwise uses the configured layered renderer. "
                + "Speed and appearance must be compared in game; disabled by default.");
        fastVolumetricRoof = config.getBoolean("FastVolumetricRoof", category, true,
                "Render the mist roof in a single 3D-slab front-to-back volumetric pass with early opacity "
                + "termination, chunk empty-light skipping, and zero-copy depth reuse when available. "
                + "Honors HalfResolutionRoof and RoofLayerCount. Requires GL 3, a non-MSAA target and no shader pack; "
                + "disable to revert to the multi-layer geometry renderer.");
        halfResolutionRoof = config.getBoolean("HalfResolutionRoof", category, true,
                "Render all roof layers at half width/height with depth-aware upscaling. Experimental visual tradeoff: "
                + "fine roof detail and edges can change. Requires GL 3, multiple colour targets and a non-MSAA target; "
                + "older contexts and shader packs retain full resolution. Terrain/water fog and bloom keep their configured resolution.");
        trimTransparentRoofGeometry = config.getBoolean("TrimTransparentRoofGeometry", category, true,
                "Trim roof geometry beyond its zero-alpha footprint, retaining a conservative border and all layers. "
                + "Coverage is retained, but changed triangle interpolation can slightly change colour. Disable for reference geometry.");
        cullInvisibleRoof = config.getBoolean("CullInvisibleRoof", category, true,
                "Skip the roof when its complete bounds are outside the current view. Uses tracked matrices on Angelica "
                + "and ordinary OpenGL matrices on vanilla/Beddium. Intersecting bounds remain visible.");
        cacheRoofVertexLayout = config.getBoolean("CacheRoofVertexLayout", category, true,
                "For ExperimentalBatchRoof, configure the owned vertex layout once and reuse the GPU vertex data only "
                + "when every vertex bit still matches. Matrices remain current every draw; moving views still upload changed data.");
        heights = config.get(category, "RandomMaximumMistHeights", new int[] {125},
                "Mist ceilings rolled once per event. Add multiple values, e.g. 125, 200. Each entry must be between 0 and 256.", 0, 256).getIntList();
        it.unimi.dsi.fastutil.ints.IntArrayList validHeights = new it.unimi.dsi.fastutil.ints.IntArrayList();
        for (int height : heights) {
            if (height >= 0 && height <= 256) validHeights.add(height);
            else cpw.mods.fml.common.FMLLog.warning("[RiftFlux] Ignoring out-of-range Mist ceiling: %d", height);
        }
        heights = validHeights.isEmpty() ? new int[] {125} : validHeights.toIntArray();
    }
}
