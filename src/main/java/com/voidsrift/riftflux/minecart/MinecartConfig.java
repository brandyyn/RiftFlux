package com.voidsrift.riftflux.minecart;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for the Minecart module. Read while the coremod loads the config (they decide which minecart
 * mixins load), so this class must not touch Minecraft classes.
 */
public final class MinecartConfig {
    public static final String CATEGORY = "minecart";
    private static final String TWEAKS_CATEGORY = "tweaks";

    public static boolean enableModule = true;

    // Speed and physics
    public static boolean enableSpeedTweaks = true;
    public static boolean improvedMovement = true;
    public static int maxSpeed = 8;
    public static float globalSpeedMultiplier = 2.0F;
    public static boolean scalePoweredRailBoost = true;
    public static float cartJumpHeight = 1.5F;
    public static float boosterSpeedMultiplier = 2.0F;
    public static float overspeedDeceleration = 6.0F;
    public static float riderAcceleration = 4.0F;
    /** OverspeedDeceleration and RiderAcceleration as speed per tick, in blocks per tick. */
    public static double overspeedDecelerationPerTick;
    public static double riderAccelerationPerTick;
    public static int cartJumpCooldown = 10;
    public static float riderBrakeStrength = 8.0F;
    /** RiderBrakeStrength as speed lost per tick, in blocks per tick. */
    public static double riderBrakePerTick;
    public static boolean plowThroughMobs = true;
    public static float roadKillSpeed = 5.0F;
    public static float roadKillMaxDamage = 25.0F;
    public static boolean roadKillHitsPlayers = true;
    /** RoadKillSpeed squared, in blocks per tick. */
    public static double roadKillSpeedSq;
    public static boolean roadKill;
    /** Cart speed, in blocks per tick, at which road kill deals RoadKillMaxDamage: a 1x cart's top speed. */
    public static double roadKillFullSpeed;
    public static boolean noRiderFallDamage = true;
    public static boolean debugCartPushes;
    public static float furnaceCartPushMultiplier = 1.0F;

    // Summoned and equipped carts
    public static boolean enableSummonedCarts = true;
    public static boolean enableWoodenMinecart = true;
    public static boolean starterWoodenMinecart = true;
    public static boolean enableCartBaubleSlot = true;
    public static boolean enableMechanicalMinecart = true;
    public static String[] equippableCartItems = {"minecraft:minecart", "Railcraft:railcraft.cart.basic"};

    // Rail Roller
    public static boolean enableRailRoller = true;
    public static boolean enablePoweredRailRoller = true;
    public static boolean railRollerRecipe = true;
    public static boolean poweredRailRollerRecipe = true;
    public static float railRollerSpeed = 8.0F;
    public static float poweredRailRollerSpeed = 16.0F;
    public static boolean railRollerCameraTilt = true;
    public static float railRollerSkimSpeed = 5.0F;
    public static boolean railRollerSinksInLava;
    /** RailRollerSkimSpeed squared, in blocks per tick. */
    public static double railRollerSkimSpeedSq;

    // Modern behaviour
    public static boolean combinedCartDrops = true;
    public static boolean furnaceFuelCap = true;
    public static boolean riderCameraFollowsCart;
    public static boolean frequentCartPositionUpdates = true;
    public static boolean quietCartSoundStart = true;

    // Chunk loading
    public static boolean enableCartChunkLoading;
    public static int chunkLoadingIdleTicks = 100;
    public static int chunkLoadingLookaheadTicks = 20;
    public static boolean chunkLoadingSkipPlayerRidden = true;

    // Liveries
    public static boolean enablePatterns = true;
    public static boolean optimizePatternRendering = true;
    public static boolean patternSounds = true;
    public static boolean shearsRemovePatterns = true;

    // 3D blocks
    public static boolean render3DRails = true;
    public static boolean floatingRails;
    public static float railThickness = 1.0F;
    public static float seatChangeCooldown = 2.0F;
    /** SeatChangeCooldown in ticks. */
    public static int seatChangeCooldownTicks = 40;

    private MinecartConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Minecarts: faster configurable cart speeds, carts you can summon on any rail, "
                + "a Cart Bauble slot, cart liveries, motion-based chunk loading, and modern Minecraft cart behaviour.");
        enableModule = config.getBoolean("EnableModule", CATEGORY, true,
                "Master switch for the Minecart module. Off: none of the features below load. Requires restart.");

        enableSpeedTweaks = config.getBoolean("EnableSpeedTweaks", CATEGORY, true,
                "Applies MaxSpeed and the per-cart multipliers in minecart_speeds to every minecart on rails, including modded carts. Requires restart.");
        improvedMovement = config.getBoolean("ImprovedMovement", CATEGORY, true,
                "Cart movement from modern Minecraft's Minecart Improvements experiment: carts follow curves and slopes at any speed, "
                        + "keep their momentum (vertical too) when the track ends, and slow down a little less when empty. "
                        + "Off: vanilla 1.7.10 movement, which leaves curves above roughly 12 blocks per second. Requires restart.");
        maxSpeed = config.getInt("MaxSpeed", CATEGORY, 8, 1, 1000,
                "Base top speed of a cart on a normal rail in blocks per second, like the experiment's minecartMaxSpeed game rule (its default and vanilla's limit are 8). "
                        + "It is a limit: carts still need powered rails or slopes to get up to it. Halved in water. "
                        + "A cart's top speed is MaxSpeed x GlobalSpeedMultiplier x its entry in minecart_speeds; rails faster than normal (Railcraft high-speed track) raise it further.");
        globalSpeedMultiplier = config.getFloat("GlobalSpeedMultiplier", CATEGORY, 2.0F, 0.01F, 16.0F,
                "Multiplies the top speed of every cart. 2.0 with MaxSpeed 8 = 16 blocks per second.");
        scalePoweredRailBoost = config.getBoolean("ScalePoweredRailBoost", CATEGORY, true,
                "Scales the push from powered rails by GlobalSpeedMultiplier and the cart's minecart_speeds entry, so faster carts still reach their top speed in about the same distance. "
                        + "Off: every cart gets the same push as in vanilla and the experiment.");
        cartJumpHeight = config.getFloat("CartJumpHeight", CATEGORY, 1.5F, 0.0F, 16.0F,
                "Press jump while riding a cart on rails to hop this many blocks up. The cart lands back on the track if there is one below. "
                        + "Each hop needs its own press, from the track. 0 turns jumping off.");
        cartJumpCooldown = config.getInt("CartJumpCooldown", CATEGORY, 10, 0, 1200,
                "Ticks after a cart hop before the next one (20 ticks = 1 second).");
        riderBrakeStrength = config.getFloat("RiderBrakeStrength", CATEGORY, 8.0F, 0.0F, 1000.0F,
                "Holding back while riding a cart on rails slows it steadily by this many blocks per second, every second, down to a stop. "
                        + "Powered rails do not push a braking cart. 0 turns braking off.");
        riderBrakePerTick = riderBrakeStrength / 400.0D;
        plowThroughMobs = config.getBoolean("PlowThroughMobs", CATEGORY, true,
                "Moving carts and Rail Rollers are never stopped or slowed by mobs or players: they knock them out of the way, harder the faster they go. "
                        + "Empty carts that can carry mobs still pick them up as in vanilla until they reach RoadKillSpeed. Requires restart.");
        boosterSpeedMultiplier = config.getFloat("BoosterSpeedMultiplier", CATEGORY, 2.0F, 1.0F, 16.0F,
                "On a powered (booster) rail a cart can speed up to its normal top speed times this. Back on normal track it "
                        + "slows down to its normal top speed by OverspeedDeceleration.");
        overspeedDeceleration = config.getFloat("OverspeedDeceleration", CATEGORY, 6.0F, 0.0F, 1000.0F,
                "How fast a cart going faster than the track allows slows down, in blocks per second, every second. 0: at once.");
        riderAcceleration = config.getFloat("RiderAcceleration", CATEGORY, 4.0F, 0.0F, 1000.0F,
                "Holding forward while riding a cart on rails speeds it up by this many blocks per second, every second, up to its "
                        + "normal top speed. 0 keeps vanilla's single nudge from standstill.");
        overspeedDecelerationPerTick = overspeedDeceleration / 400.0D;
        riderAccelerationPerTick = riderAcceleration / 400.0D;
        roadKillSpeed = config.getFloat("RoadKillSpeed", CATEGORY, 5.0F, 0.0F, 1000.0F,
                "Carts and Rail Rollers moving faster than this (blocks per second) also damage what they hit and send it flying, like Railcraft's locomotives. "
                        + "0 turns damage off. Requires restart.");
        roadKillMaxDamage = config.getFloat("RoadKillMaxDamage", CATEGORY, 25.0F, 0.0F, 1000.0F,
                "Damage dealt by a cart running something over grows with its speed, up to this at a normal cart's top speed "
                        + "(MaxSpeed x GlobalSpeedMultiplier) and above. Rail Rollers reach it at their own top speed. Railcraft's locomotives deal 25.");
        roadKillHitsPlayers = config.getBoolean("RoadKillHitsPlayers", CATEGORY, true,
                "Fast carts also run over players. Off: players are only knocked aside.");
        roadKill = roadKillSpeed > 0.0F;
        double roadKillSpeedPerTick = roadKillSpeed / 20.0D;
        roadKillSpeedSq = roadKillSpeedPerTick * roadKillSpeedPerTick;
        roadKillFullSpeed = Math.max(roadKillSpeedPerTick, maxSpeed * globalSpeedMultiplier / 20.0D);
        debugCartPushes = config.getBoolean("DebugCartPushes", CATEGORY, false,
                "Diagnostic: logs what pushes empty carts, with call stacks, for the first 30 pushes. Leave off in normal play. Requires restart.");
        noRiderFallDamage = config.getBoolean("NoRiderFallDamage", CATEGORY, true,
                "Riders take no fall damage while in a cart, however far it drops. Requires restart.");
        furnaceCartPushMultiplier = config.getFloat("FurnaceCartPushMultiplier", CATEGORY, 1.0F, 0.0F, 8.0F,
                "Push strength of a fueled Furnace Minecart. Its cruising speed scales with this, MaxSpeed and GlobalSpeedMultiplier (5 blocks per second at 8 x 1.0).");

        enableSummonedCarts = config.getBoolean("EnableSummonedCarts", CATEGORY, true,
                "Right-click a rail with an empty hand to summon a cart and ride it. It vanishes when you get off. "
                        + "The cart in your Cart Bauble slot decides which cart appears. Requires restart.");
        enableWoodenMinecart = config.getBoolean("EnableWoodenMinecart", CATEGORY, true,
                "Adds the Wooden Minecart, a slow cart placed on rails like any minecart or worn in the Cart Bauble slot, "
                        + "and summons one with nothing in the Cart Bauble slot. Off: summoning needs an equipped cart. Requires restart.");
        starterWoodenMinecart = config.getBoolean("StarterWoodenMinecart", CATEGORY, true,
                "Players joining for the first time get a Wooden Minecart in their Cart Bauble slot. Requires the Cart Bauble slot and the Wooden Minecart.");
        enableCartBaubleSlot = config.getBoolean("EnableCartBaubleSlot", CATEGORY, true,
                "Adds a Cart Bauble slot. The cart in it is the one summoned onto rails. Requires restart.");
        enableMechanicalMinecart = config.getBoolean("EnableMechanicalMinecart", CATEGORY, true,
                "Adds the Mechanical Minecart, a craftable cart placed on rails like any minecart or worn in the Cart Bauble slot. Requires restart.");
        equippableCartItems = config.getStringList("EquippableCartItems", CATEGORY,
                new String[]{"minecraft:minecart", "Railcraft:railcraft.cart.basic"},
                "Rideable cart items, other than the Wooden and Mechanical Minecarts, that fit in the Cart Bauble slot. Format: modid:item. "
                        + "Summoning places that cart at its normal speed; it vanishes when you get off and the item stays equipped. Requires restart.");

        enableRailRoller = config.getBoolean("EnableRailRoller", CATEGORY, true,
                "Adds the Rail Roller: a minecart riding inside an eight-sided wheel of rails that drives anywhere, no track needed. "
                        + "Forward and back drive it, left and right turn it; it leans into turns, coasts, and flies off ledges. "
                        + "It climbs one-block steps, skims across water and lava at speed (it sinks when slow), ignores fire, and knocks mobs aside. Requires restart.");
        enablePoweredRailRoller = config.getBoolean("EnablePoweredRailRoller", CATEGORY, true,
                "Adds the Powered Rail Roller, a faster Rail Roller made with powered rails. Requires restart.");
        railRollerRecipe = config.getBoolean("RailRollerRecipe", CATEGORY, true,
                "The Rail Roller can be crafted (eight rails around a minecart). Requires restart.");
        poweredRailRollerRecipe = config.getBoolean("PoweredRailRollerRecipe", CATEGORY, true,
                "The Powered Rail Roller can be crafted (eight powered rails around a minecart). Requires restart.");
        railRollerSpeed = config.getFloat("RailRollerSpeed", CATEGORY, 8.0F, 1.0F, 100.0F,
                "Top speed of the Rail Roller in blocks per second.");
        poweredRailRollerSpeed = config.getFloat("PoweredRailRollerSpeed", CATEGORY, 16.0F, 1.0F, 100.0F,
                "Top speed of the Powered Rail Roller (made with powered rails) in blocks per second.");
        railRollerCameraTilt = config.getBoolean("RailRollerCameraTilt", CATEGORY, true,
                "Your view leans and pitches with the Rail Roller in first person. Requires restart.");
        railRollerSkimSpeed = config.getFloat("RailRollerSkimSpeed", CATEGORY, 5.0F, 0.0F, 100.0F,
                "A Rail Roller moving faster than this (blocks per second) skims across water and lava. Slower, it sinks.");
        railRollerSinksInLava = config.getBoolean("RailRollerSinksInLava", CATEGORY, false,
                "Rail Rollers always sink in lava, however fast they go.");
        double skimSpeedPerTick = railRollerSkimSpeed / 20.0D;
        railRollerSkimSpeedSq = skimSpeedPerTick * skimSpeedPerTick;

        combinedCartDrops = config.getBoolean("CombinedCartDrops", CATEGORY, true,
                "Breaking a chest, furnace, TNT or hopper minecart drops it as one item, like modern Minecraft, instead of a minecart plus the block. Requires restart.");
        furnaceFuelCap = config.getBoolean("FurnaceFuelCap", CATEGORY, true,
                "Furnace Minecarts stop taking fuel once full (32000 ticks), like modern Minecraft. Vanilla 1.7.10 keeps adding fuel until the saved value overflows and empties the cart. Requires restart.");
        riderCameraFollowsCart = config.getBoolean("RiderCameraFollowsCart", CATEGORY, false,
                "Your view turns with the cart on curves, like the experiment's \"Rotate with Minecarts\" option (also off by default there). Requires restart.");
        frequentCartPositionUpdates = config.getBoolean("FrequentCartPositionUpdates", CATEGORY, true,
                "Sends vanilla cart positions every tick instead of every third tick, so fast carts move smoothly for other players. Uses a little more bandwidth. Requires restart.");
        quietCartSoundStart = config.getBoolean("QuietCartSoundStart", CATEGORY, true,
                "Fixes the burst of rolling sounds when you join a world near minecarts. The rolling sound now starts when a cart starts moving and stops once it has been still for two seconds, "
                        + "so parked carts also stop using sound channels. Requires restart.");

        enableCartChunkLoading = config.getBoolean("EnableCartChunkLoading", CATEGORY, false,
                "Moving minecarts keep their own chunk and the chunk they are heading into loaded, so unattended trains keep running. "
                        + "Carts release their chunks after standing still for ChunkLoadingIdleTicks. Requires restart.");
        chunkLoadingIdleTicks = config.getInt("ChunkLoadingIdleTicks", CATEGORY, 100, 1, 72000,
                "How long a cart must stand still before it stops loading chunks. 20 ticks = 1 second.");
        chunkLoadingLookaheadTicks = config.getInt("ChunkLoadingLookaheadTicks", CATEGORY, 20, 0, 200,
                "How far ahead, in ticks of travel at the cart's current speed, the next chunk is loaded.");
        chunkLoadingSkipPlayerRidden = config.getBoolean("ChunkLoadingSkipPlayerRidden", CATEGORY, true,
                "Carts ridden by a player do not load chunks themselves, since the player already does.");

        enablePatterns = config.getBoolean("EnablePatterns", CATEGORY, true,
                "Cart patterns. The Pattern Press cuts Pattern Stickers from paper, coloured by an optional dye (grey without one). "
                        + "Sneak-right-click a cart with a sticker to add its pattern, with a dye to recolour the pattern (or paint the cart when it has none), "
                        + "or with Pattern Scissors to take the pattern, then the paint, back off. "
                        + "Works on vanilla, modded and Railcraft carts. Requires restart.");
        patternSounds = config.getBoolean("PatternSounds", CATEGORY, true,
                "Play sounds when cutting, applying and removing patterns.");
        optimizePatternRendering = config.getBoolean("OptimizePatternRendering", CATEGORY, true,
                "Cache the unchanged pattern-box geometry as a model part instead of rebuilding separate Tessellator geometry per cart. "
                        + "Allows Angelica to batch the pattern with cart model parts; keeps the original geometry path when false. Requires restart.");
        shearsRemovePatterns = config.getBoolean("ShearsRemovePatterns", CATEGORY, true,
                "Shears also take patterns and paint off carts, like Pattern Scissors.");

        floatingRails = config.getBoolean("FloatingRails", CATEGORY, false,
                "Rails and tracks can be placed, and stay, with nothing under them (slopes too). Covers vanilla rails, mod rails built on "
                        + "them, and ordinary Railcraft tracks; tracks with their own placement rules keep them. Requires restart.");
        render3DRails = config.getBoolean("Render3DRails", CATEGORY, true,
                "Draws rails as solid 3D shapes built from their texture, so rails have depth. Works with resource packs. Requires restart.");
        railThickness = config.getFloat("RailThickness", CATEGORY, 1.0F, 0.25F, 4.0F,
                "Height of 3D rails, in texture pixels.");

        seatChangeCooldown = config.getFloat("SeatChangeCooldown", TWEAKS_CATEGORY, 2.0F, 0.0F, 60.0F,
                "Seconds after sitting on something (a seat, mount, cart, boat or anything else you can ride) before you can switch "
                        + "straight to something else while still sitting. Not sitting, you can always sit. 0 turns it off. Requires restart.");
        seatChangeCooldownTicks = Math.round(seatChangeCooldown * 20.0F);
    }

    public static boolean speedTweaks() {
        return enableModule && enableSpeedTweaks;
    }

    public static boolean summonedCarts() {
        return enableModule && enableSummonedCarts;
    }

    public static boolean cartBaubleSlot() {
        return summonedCarts() && enableCartBaubleSlot;
    }

    public static boolean mechanicalMinecart() {
        return summonedCarts() && enableMechanicalMinecart;
    }

    public static boolean woodenMinecart() {
        return summonedCarts() && enableWoodenMinecart;
    }

    public static boolean patterns() {
        return enableModule && enablePatterns;
    }

    public static boolean chunkLoading() {
        return enableModule && enableCartChunkLoading;
    }

    public static boolean railRoller() {
        return enableModule && (enableRailRoller || enablePoweredRailRoller);
    }

    public static boolean rails3D() {
        return enableModule && render3DRails;
    }
}
