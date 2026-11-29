package com.voidsrift.riftflux.campfire.util;

import com.voidsrift.riftflux.Constants;

public class Reference
{

    /** Asset and language domain; the campfire textures, sounds and lang files keep Campfire Backport's domain. */
    public static final String MODID = "campfirebackport";
    /** Blocks, items and tile entities are registered by RiftFlux. */
    public static final String REGISTRY_DOMAIN = Constants.MODID;
    public static final String NAME = "RiftFlux Campfires";
    public static final String VERSION = "riftflux";
    /** Network channel; kept apart from the standalone mod's channel name. */
    public static final String CHANNEL = "RFCampfires";

    public static final String MOD_PACKAGE = "com.voidsrift.riftflux.campfire";

    public static final String WIKI = "https://github.com/connor135246/Campfire-Backport/wiki";

    // NEI
    public static final String NEI_RECIPE_ID = MODID + ".campfireRecipe";
    public static final String NEI_STATECHANGER_ID = MODID + ".campfireStateChanger";
    public static final String NEI_SIGNALBLOCKS_ID = MODID + ".signalFireBlocks";

}
