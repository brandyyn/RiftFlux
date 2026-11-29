package com.voidsrift.riftflux.starsofdeath;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for Stars of Death, a port of the "Where the Sky Remembers" death stars. Read while the coremod
 * loads the config (the module switch decides whether the sky mixin loads), so this class must not touch Minecraft
 * classes.
 */
public final class StarsOfDeathConfig {
    public static final String CATEGORY = "starsofdeath";

    public static boolean enableModule = true;
    public static boolean placeAboveGravestone = true;
    public static int maxOldStars = 9;

    public static int[] dimensionWhitelist = {};
    public static int[] dimensionBlacklist = {-1};
    /** Bumped on every config load so cached per-dimension decisions are recomputed. */
    public static int revision;

    public static float starScale = 12.0F;
    public static float coreScale = 2.0F;
    public static float starOpacity = 1.0F;
    public static float haloScale = 3.0F;
    public static float haloOpacity = 0.6F;
    public static double virtualSkyHeight = 1000.0D;
    public static double farElevationDegrees = 60.0D;
    public static double starRollDegrees = 30.0D;
    public static double pulseStrength = 0.0D;
    public static double pulseSpeed = 0.8D;
    public static float fadeSeconds = 3.0F;
    public static float newestOldStarScale = 1.6F;
    public static float oldestOldStarScale = 0.6F;

    private StarsOfDeathConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Stars of Death: a star hangs in the sky above your latest death "
                + "in each dimension, and fainter stars above your older deaths there. Deaths are saved by the server "
                + "per player and per dimension, and each dimension keeps its own MaxOldStars. Breaking the gravestone "
                + "a star belongs to removes that star. Options marked Client are read by each client.");
        enableModule = config.getBoolean("EnableModule", CATEGORY, true,
                "Master switch for Stars of Death. Off: no death tracking, network channel or sky rendering. "
                        + "Requires restart.");
        placeAboveGravestone = config.getBoolean("PlaceAboveGravestone", CATEGORY, true,
                "Place the star above the gravestone created for the death instead of the exact death position. "
                        + "Deaths that create no gravestone always use the death position.");
        maxOldStars = config.getInt("MaxOldStars", CATEGORY, 9, 0, 32,
                "How many older deaths per dimension keep a fading star besides that dimension's latest one. Older "
                        + "ones fade away and are forgotten. Lowering it trims saved histories the next time they load.");

        dimensionWhitelist = config.get(CATEGORY, "DimensionWhitelist", new int[0],
                "Dimension ids where Stars of Death runs. Empty: every dimension not in DimensionBlacklist.")
                .getIntList();
        dimensionBlacklist = config.get(CATEGORY, "DimensionBlacklist", new int[]{-1},
                "Dimension ids where Stars of Death never runs: deaths there are not recorded, their graves are not "
                        + "tracked and no stars are drawn. Takes precedence over DimensionWhitelist. The server's list "
                        + "decides recording; each client's list decides drawing.")
                .getIntList();
        revision++;

        starScale = config.getFloat("StarScale", CATEGORY, 12.0F, 0.25F, 16.0F,
                "Client: apparent size of the star on the celestial sphere.");
        coreScale = config.getFloat("CoreScale", CATEGORY, 2.0F, 0.25F, 4.0F,
                "Client: size of the crisp inner star relative to StarScale.");
        starOpacity = config.getFloat("StarOpacity", CATEGORY, 1.0F, 0.0F, 1.0F,
                "Client: opacity of the crisp main star layer.");
        haloScale = config.getFloat("HaloScale", CATEGORY, 3.0F, 1.0F, 4.0F,
                "Client: halo size relative to StarScale.");
        haloOpacity = config.getFloat("HaloOpacity", CATEGORY, 0.6F, 0.0F, 1.0F,
                "Client: opacity of the larger halo layer.");
        virtualSkyHeight = config.getFloat("VirtualSkyHeight", CATEGORY, 1000.0F, 16.0F, 4096.0F,
                "Client: horizontal distance in blocks at which a star is halfway from straight overhead to its "
                        + "far-sky elevation.");
        farElevationDegrees = config.getFloat("FarElevationDegrees", CATEGORY, 60.0F, 5.0F, 75.0F,
                "Client: lowest elevation above the horizon a star keeps when its death point is very far away.");
        starRollDegrees = config.getFloat("StarRollDegrees", CATEGORY, 30.0F, -180.0F, 180.0F,
                "Client: fixed roll of the latest star's texture on the celestial sphere.");
        pulseStrength = config.getFloat("PulseStrength", CATEGORY, 0.0F, 0.0F, 0.25F,
                "Client: brightness breathing of the halo. 0 is completely steady.");
        pulseSpeed = config.getFloat("PulseSpeed", CATEGORY, 0.8F, 0.01F, 4.0F,
                "Client: primary breathing speed in radians per second.");
        newestOldStarScale = config.getFloat("NewestOldStarScale", CATEGORY, 1.6F, 0.1F, 8.0F,
                "Client: size of the newest older star (the death before your latest), relative to the small old-star "
                        + "size (StarScale x 0.140625). Each older death steps down by the same amount until "
                        + "OldestOldStarScale at the MaxOldStars-th older death.");
        oldestOldStarScale = config.getFloat("OldestOldStarScale", CATEGORY, 0.6F, 0.1F, 8.0F,
                "Client: size of the oldest remembered star, relative to the small old-star size.");
        fadeSeconds = config.getFloat("FadeSeconds", CATEGORY, 3.0F, 0.0F, 30.0F,
                "Client: seconds a star takes to fade away when its gravestone is broken or it is pushed out, and "
                        + "for a new latest star to fade in. 0 switches instantly.");
    }

    /**
     * Whether the module runs in a dimension: not blacklisted, and listed when a whitelist is set. The server asks
     * only on deaths and grave events; the renderer caches the answer per dimension and config revision.
     */
    public static boolean showsInDimension(int dimension) {
        if (contains(dimensionBlacklist, dimension)) {
            return false;
        }
        return dimensionWhitelist.length == 0 || contains(dimensionWhitelist, dimension);
    }

    private static boolean contains(int[] dimensions, int dimension) {
        for (int listed : dimensions) {
            if (listed == dimension) {
                return true;
            }
        }
        return false;
    }

    /** Number of deaths remembered per player: the latest plus the older fading ones. */
    public static int maxRememberedDeaths() {
        return maxOldStars + 1;
    }
}
