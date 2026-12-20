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
    public static boolean placedLeavesSolid;
    public static boolean magicPowderSolidLeaves = true;
    public static boolean sneakDropsThroughLeaves;
    public static boolean sneakOnlyPassage;
    /** Either sneak rule is on: lets the collision path skip both checks with one read. */
    public static boolean sneakRules;
    public static boolean mobsPathThroughLeaves = true;
    public static boolean seeThroughLeaves = true;
    public static boolean trunkClimbing = false;
    public static boolean thinTrunks = true;
    public static boolean trunkForwardClimb = true;
    public static boolean trunkJumpClimb = false;
    public static boolean trunkSneakHold = true;
    public static boolean trunkFasterClimb = true;
    public static boolean trunkClampDescent = true;
    public static double leafSlowdown = 0.33D;
    /** Per-tick motion multipliers derived from leafSlowdown at config load, for the ground and in the air. */
    public static double groundSpeedFactor = 1.0D, airSpeedFactor = 1.0D;
    /** Vanilla horizontal friction per tick: default block slipperiness 0.6 * 0.91 on the ground, 0.91 in the air. */
    private static final double GROUND_FRICTION = 0.546D, AIR_FRICTION = 0.91D;

    /**
     * Multiplier m applied to motion each tick so the steady speed is (1 - slowdown) of normal. With friction f and
     * input acceleration a, normal speed is a / (1 - f) and slowed speed is a / (1 - f * m); solving gives m.
     */
    private static double speedFactor(double friction, double slowdown) {
        return Math.max(0.0D, (1.0D - (1.0D - friction) / (1.0D - slowdown)) / friction);
    }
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
        magicPowderSolidLeaves = config.getBoolean("MagicPowderSolidLeaves", CATEGORY, true,
                "Right-clicking leaves with Magic Powder makes them solid, so nothing walks through them. "
                        + "Powdering them again makes them passable. Uses one powder each time.");
        sneakDropsThroughLeaves = config.getBoolean("SneakDropsThroughLeaves", CATEGORY, false,
                "Players drop through leaves they are standing on while sneaking, as in Tree Climbing.");
        sneakOnlyPassage = config.getBoolean("SneakOnlyPassage", CATEGORY, false,
                "Players only walk through leaves while sneaking; otherwise leaves are solid to them. "
                        + "Mobs and mounts are unaffected.");
        sneakRules = sneakDropsThroughLeaves || sneakOnlyPassage;
        placedLeavesSolid = config.getBoolean("PlacedLeavesSolid", CATEGORY, false,
                "Vanilla-style leaves placed by players (the no-decay flag) stay fully solid, so leaf walls and hedges work. "
                        + "Modded leaves that do not extend vanilla's leaf block are always treated as natural.");
        mobsPathThroughLeaves = config.getBoolean("MobsPathThroughLeaves", CATEGORY, true,
                "Mob pathfinding treats passable leaves as open space, so mobs follow you into trees instead of walking "
                        + "around them. Needs AffectMobs.");
        seeThroughLeaves = config.getBoolean("SeeThroughLeaves", CATEGORY, true,
                "Leaves always keep the faces between neighbouring leaf blocks, as with Fancy graphics, so you can see "
                        + "inside a tree while walking through it. The graphics setting still chooses the leaf texture.");
        leafSlowdown = config.get(CATEGORY, "LeafSlowdown", 0.33D,
                "How much slower entities move horizontally inside leaves: 0.33 = 33% slower, 0 = no slowdown, "
                        + "0.9 = 90% slower. Falling is not slowed.", 0.0D, 0.95D).getDouble();
        groundSpeedFactor = speedFactor(GROUND_FRICTION, leafSlowdown);
        airSpeedFactor = speedFactor(AIR_FRICTION, leafSlowdown);
        rustleSound = config.getBoolean("RustleSound", CATEGORY, true,
                "Moving through leaves plays the leaves' rustle (their step sound).");
        rustleVolume = config.get(CATEGORY, "RustleVolume", 0.33D, "Volume of the leaf rustle.", 0.0D, 2.0D).getDouble();
        rustleIntervalTicks = config.getInt("RustleIntervalTicks", CATEGORY, 6, 1, 100,
                "Minimum ticks between rustles for one entity while it keeps moving through leaves.");
        fallDamageReduction = config.get(CATEGORY, "FallDamageReduction", 0.66D,
                "Fraction of fall damage removed when an entity lands on leaves or fell through leaves on the way down. "
                        + "0.66 removes two-thirds; 0 = off; 1 = no fall damage.", 0.0D, 1.0D).getDouble();
        trunkClimbing = config.getBoolean("TrunkClimbing", CATEGORY, false,
                "Players climb logs using the same contact climbing as ladders and vines, with the Trunk* settings below. "
                        + "Uses Forge's isWood, so modded logs work too. Brushing past or jumping beside a trunk is "
                        + "unaffected; only input into the trunk, jump (if TrunkJumpClimb) or sneak counts. Independent "
                        + "of Enable; nothing is registered when off.");
        trunkForwardClimb = config.getBoolean("TrunkForwardClimb", CATEGORY, true,
                "Movement input into a trunk climbs it. Off: pushing into a trunk only slides down it (see TrunkClampDescent).");
        trunkJumpClimb = config.getBoolean("TrunkJumpClimb", CATEGORY, false,
                "Holding jump while touching a trunk climbs it. Off by default so jumping next to trees works normally.");
        trunkSneakHold = config.getBoolean("TrunkSneakHold", CATEGORY, true,
                "Holding sneak while touching a trunk stops vertical movement.");
        trunkFasterClimb = config.getBoolean("TrunkFasterClimb", CATEGORY, true,
                "Looking upward while climbing a trunk increases climb speed, scaled by pitch.");
        trunkClampDescent = config.getBoolean("TrunkClampDescent", CATEGORY, true,
                "While pushing into a trunk without climbing, cap descent at the vanilla ladder speed.");
        thinTrunks = config.getBoolean("ThinTrunks", CATEGORY, true,
                "With TrunkClimbing on, players collide with logs 1/32 block in from each side, as in Tree Climbing, so "
                        + "they sit snugly against the trunk. False keeps logs full blocks. Only logs that extend vanilla's "
                        + "log block are thinned; other entities always see full blocks.");
    }

    public static boolean pathfindingActive() {
        return enableModule && affectMobs && mobsPathThroughLeaves;
    }
}
