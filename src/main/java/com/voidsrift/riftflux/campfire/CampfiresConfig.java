package com.voidsrift.riftflux.campfire;

import net.minecraftforge.common.config.Configuration;

/**
 * Campfires module switch and mixin toggles in riftflux.cfg. Read while the coremod loads the config (these decide which
 * mixins load), so this class must not touch Minecraft classes. The campfire gameplay settings live in the same
 * category and are read later by {@code CampfireBackportConfig}.
 */
public final class CampfiresConfig {
    public static final String CATEGORY = "campfires";
    public static final String MIXIN_CATEGORY = CATEGORY + ".mixins";

    public static boolean enableModule = true;

    /** Index 0: vanilla mixins as a group; 1 EntityPotion, 2 EntitySmallFireball, 3 PathFinder, 4 smoke batching. */
    public static final boolean[] vanillaMixins = new boolean[5];
    /** Index 0: Witchery group; 1 Cauldron, 2 Kettle, 3 EntitySplatter, 4 Extinguish, 5 Aguamenti, 6 Incendio. */
    public static final boolean[] witcheryMixins = new boolean[7];
    /** Index 0: Thaumcraft group; 1 TileCrucible, 2 TileThaumatorium. */
    public static final boolean[] thaumcraftMixins = new boolean[3];

    private CampfiresConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Campfires: port of Campfire Backport (regular, soul, foxfire and shadow "
                + "campfires with cooking, signal fires, burn out, regeneration and mod integration). The gameplay "
                + "settings below are synced from the server to clients.");
        enableModule = config.getBoolean("EnableModule", CATEGORY, true,
                "Master switch for Campfires. Off: no blocks, items, recipes, network channel, handlers or mixins. "
                        + "Requires restart.");

        config.addCustomCategoryComment(MIXIN_CATEGORY, "Campfire interactions with other code. Requires restart.");
        vanillaMixins[0] = config.getBoolean("Vanilla", MIXIN_CATEGORY, false,
                "Gameplay vanilla campfire mixins below (EntityPotion, EntitySmallFireball, PathFinder).");
        vanillaMixins[1] = mixin(config, "EntityPotion", "Splash water potions put out campfires.");
        vanillaMixins[2] = mixin(config, "EntitySmallFireball", "Fire charges and blaze fireballs light campfires.");
        vanillaMixins[3] = mixin(config, "PathFinder", "Mobs avoid walking into lit campfires.");
        vanillaMixins[4] = mixin(config, "SmokeBatching",
                "Client: draws runs of campfire smoke particles in one draw call. Independent of Vanilla.");
        witcheryMixins[0] = mixin(config, "Witchery", "All Witchery campfire mixins below (only when Witchery is installed).");
        witcheryMixins[1] = mixin(config, "WitcheryCauldron", "Witchery cauldrons heat from campfires.");
        witcheryMixins[2] = mixin(config, "WitcheryKettle", "Witchery kettles heat from campfires.");
        witcheryMixins[3] = mixin(config, "WitcheryEntitySplatter", "Witchery brew splashes affect campfires.");
        witcheryMixins[4] = mixin(config, "WitcheryExtinguish", "Witchery extinguish brews put out campfires.");
        witcheryMixins[5] = mixin(config, "WitcheryAguamenti", "Witchery Aguamenti puts out campfires.");
        witcheryMixins[6] = mixin(config, "WitcheryIncendio", "Witchery Incendio lights campfires.");
        thaumcraftMixins[0] = mixin(config, "Thaumcraft", "All Thaumcraft campfire mixins below (only when Thaumcraft is installed).");
        thaumcraftMixins[1] = mixin(config, "ThaumcraftCrucible", "Thaumcraft crucibles heat from campfires.");
        thaumcraftMixins[2] = mixin(config, "ThaumcraftThaumatorium", "Thaumcraft thaumatoriums heat from campfires.");
    }

    private static boolean mixin(Configuration config, String name, String comment) {
        return config.getBoolean(name, MIXIN_CATEGORY, true, comment);
    }

    public static boolean vanillaMixin(int index) {
        return enableModule && (index == 4 || vanillaMixins[0]) && vanillaMixins[index];
    }

    public static boolean witcheryMixin(int index) {
        return enableModule && witcheryMixins[0] && witcheryMixins[index];
    }

    public static boolean thaumcraftMixin(int index) {
        return enableModule && thaumcraftMixins[0] && thaumcraftMixins[index];
    }
}
