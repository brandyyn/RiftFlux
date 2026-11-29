package com.voidsrift.riftflux.leaves;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for walking through leaves. Read while the coremod loads the config, so this class must not touch
 * Minecraft classes.
 */
public final class LeafPassageConfig {
    public static final String CATEGORY = "leaf_passage";

    public static boolean enableModule = true;
    public static boolean affectPlayers = true;
    public static boolean affectMobs = true;
    public static boolean affectRiddenVehicles = true;
    public static boolean placedLeavesSolid = true;
    public static boolean mobsPathThroughLeaves = true;
    public static boolean seeThroughLeaves = true;
    public static boolean trunkClimbing = false;
    public static boolean thinTrunks = true;
    public static double leafSlowdown = 0.33D;
    public static boolean rustleSound = true;
    public static double rustleVolume = 0.33D;
    public static int rustleIntervalTicks = 6;
    public static double fallDamageReduction = 0.66D;

    private LeafPassageConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Entities walk through the sides of leaves but still stand on top of them, "
                + "like Tree Climbing's leaf feature, extended to mobs and mounts. There is no sneaking to drop through leaves. "
                + "Works alongside the Tree Climbing mod. Requires restart.");
        enableModule = config.getBoolean("Enable", CATEGORY, true, "Enable walking through leaves.");
        affectPlayers = config.getBoolean("AffectPlayers", CATEGORY, true, "Players walk through leaves.");
        affectMobs = config.getBoolean("AffectMobs", CATEGORY, true,
                "Mobs and animals (every living entity that is not a player) walk through leaves. Mounts are living "
                        + "entities, so riding a horse through leaves needs this.");
        affectRiddenVehicles = config.getBoolean("AffectRiddenVehicles", CATEGORY, true,
                "Non-living vehicles such as boats and minecarts pass through leaves while someone rides them.");
        placedLeavesSolid = config.getBoolean("PlacedLeavesSolid", CATEGORY, true,
                "Vanilla-style leaves placed by players (the no-decay flag) stay fully solid, so leaf walls and hedges work. "
                        + "Modded leaves that do not extend vanilla's leaf block are always treated as natural.");
        mobsPathThroughLeaves = config.getBoolean("MobsPathThroughLeaves", CATEGORY, true,
                "Mob pathfinding treats passable leaves as open space, so mobs follow you into trees instead of walking "
                        + "around them. Needs AffectMobs.");
        seeThroughLeaves = config.getBoolean("SeeThroughLeaves", CATEGORY, true,
                "Leaves always keep the faces between neighbouring leaf blocks, as with Fancy graphics, so you can see "
                        + "inside a tree while walking through it. The graphics setting still chooses the leaf texture.");
        leafSlowdown = config.get(CATEGORY, "LeafSlowdown", 0.33D,
                "Horizontal motion is multiplied by this every tick an entity is inside leaves. 0.33 is about half "
                        + "walking speed; 1 = no slowdown. Falling is not slowed.", 0.05D, 1.0D).getDouble();
        rustleSound = config.getBoolean("RustleSound", CATEGORY, true,
                "Moving through leaves plays the leaves' rustle (their step sound).");
        rustleVolume = config.get(CATEGORY, "RustleVolume", 0.33D, "Volume of the leaf rustle.", 0.0D, 2.0D).getDouble();
        rustleIntervalTicks = config.getInt("RustleIntervalTicks", CATEGORY, 6, 1, 100,
                "Minimum ticks between rustles for one entity while it keeps moving through leaves.");
        fallDamageReduction = config.get(CATEGORY, "FallDamageReduction", 0.66D,
                "Fraction of fall damage removed when an entity lands on leaves or fell through leaves on the way down. "
                        + "0.66 removes two-thirds; 0 = off; 1 = no fall damage.", 0.0D, 1.0D).getDouble();
        trunkClimbing = config.getBoolean("TrunkClimbing", CATEGORY, false,
                "Players climb any log like a ladder by walking into it (sneak to hold position). Uses Forge's isWood, "
                        + "so modded logs work too. Independent of Enable; nothing is registered when off.");
        thinTrunks = config.getBoolean("ThinTrunks", CATEGORY, true,
                "With TrunkClimbing on, players collide with logs 1/32 block in from each side, as in Tree Climbing, so "
                        + "they sit snugly against the trunk. False keeps logs full blocks. Only logs that extend vanilla's "
                        + "log block are thinned; other entities always see full blocks.");
    }

    public static boolean pathfindingActive() {
        return enableModule && affectMobs && mobsPathThroughLeaves;
    }
}
