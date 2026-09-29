package com.voidsrift.riftflux.aquaticabyss;

import com.voidsrift.riftflux.morecreeps.util.CreepsLootList;
import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg settings for the native Aquatic Abyss port. Natural spawning is configured through the shared
 * "mob spawning" Whitelist/Blacklist like every other RiftFlux mob.
 */
public final class AquaticAbyssConfig {
    public static final String CATEGORY = "aquaticabyss";
    public static final String MOBS_CATEGORY = "aquaticabyss.mobs";
    public static final String SERPENT_CATEGORY = "aquaticabyss.serpent";
    public static final String SEAHORSE_CATEGORY = "aquaticabyss.seahorse";
    public static final String BILLFISH_CATEGORY = "aquaticabyss.billfish";

    private static final String ITEM_LIST_FORMAT =
            "Format: modid:item[@meta]|chance, chance in percent (e.g. 20 = 20%) or as a fraction 0-1.";

    public static boolean enableModule;
    public static boolean enableSerpent;
    public static boolean enableSeahorse;
    public static boolean enableSailfish;
    public static boolean enableSwordfish;

    public static double serpentHealth;
    public static float serpentSize;
    public static double serpentRideSpeed;
    public static CreepsLootList serpentTameItems;
    public static CreepsLootList serpentDrops;

    public static double seahorseHealth;
    public static float seahorseSize;
    public static double seahorseSwimSpeed;
    public static double seahorseRideSpeed;

    public static double sailfishHealth;
    public static double swordfishHealth;

    private AquaticAbyssConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(MOBS_CATEGORY, "Per-creature switches. A disabled creature never enters the world: no natural spawns and no spawn egg. Requires restart.");
        enableModule = config.getBoolean(
                "EnableModule", CATEGORY, true,
                "Enables RiftFlux's native Aquatic Abyss module (Serpent, Seahorse, Sailfish and Swordfish). "
                        + "Natural spawns are set in the \"mob spawning\" Whitelist and Blacklist using ids such as riftflux.aquaticabyss.seahorse. Requires restart."
        );
        enableSerpent = mob(config, "Serpent");
        enableSeahorse = mob(config, "Seahorse");
        enableSailfish = mob(config, "Sailfish");
        enableSwordfish = mob(config, "Swordfish");

        serpentHealth = config.getFloat("Health", SERPENT_CATEGORY, 120.0F, 1.0F, 10000.0F, "Serpent max health in half-hearts.");
        serpentSize = config.getFloat("Size", SERPENT_CATEGORY, 1.0F, 0.1F, 10.0F,
                "Serpent size multiplier (model, body hitboxes and reach). 1 = Aquatic Abyss size.");
        serpentRideSpeed = config.getFloat("RideSpeed", SERPENT_CATEGORY, 1.0F, 0.0F, 10.0F,
                "Speed of a ridden serpent, as a multiple of its normal swimming speed.");
        serpentTameItems = new CreepsLootList(SERPENT_CATEGORY + ".TameItems", config.getStringList("TameItems", SERPENT_CATEGORY,
                new String[]{
                        "riftflux:creeptile_eye|20",
                        "riftflux:rockCandy@3|30",
                        "riftflux:rockCandy@4|33",
                        "riftflux:rockCandy@2|5",
                        "riftflux:rockCandy@1|5"
                },
                "Items a serpent eats (right-click it while holding one); each one fed has the given chance to tame it. "
                        + "A tamed serpent never attacks or despawns and its owner can ride it with an empty hand. " + ITEM_LIST_FORMAT));
        serpentDrops = new CreepsLootList(SERPENT_CATEGORY + ".Drops", config.getStringList("Drops", SERPENT_CATEGORY,
                new String[]{
                        "riftflux:glintrune@5|33",
                        "riftflux:glintrune@13|30",
                        "riftflux:glintrune@16|33",
                        "riftflux:void_essence|15",
                        "riftflux:pouch_upgrade|5",
                        "riftflux:glider_green|33",
                        "riftflux:glider_light_green|33",
                        "riftflux:axolotl_bucket@6|20",
                        "riftflux:axolotl_bucket@9|10",
                        "riftflux:item.raregem|33",
                        "riftflux:waterWalkers|10",
                        "riftflux:flippers|10",
                        "riftflux:divingGear|10",
                        "riftflux:jellyfishsNeclase|10"
                },
                "What a killed serpent can drop. Every entry rolls its chance, then one of the successful entries is dropped, "
                        + "so a serpent drops at most one item. " + ITEM_LIST_FORMAT));

        seahorseHealth = config.getFloat("Health", SEAHORSE_CATEGORY, 20.0F, 1.0F, 10000.0F, "Seahorse max health in half-hearts.");
        seahorseSize = config.getFloat("Size", SEAHORSE_CATEGORY, 0.49F, 0.1F, 10.0F,
                "Seahorse size multiplier (model, hitbox, rider seat). 1 = Aquatic Abyss size.");
        seahorseSwimSpeed = config.getFloat("SwimSpeed", SEAHORSE_CATEGORY, 0.2F, 0.0F, 10.0F,
                "Speed of a seahorse swimming on its own (wandering, schooling, fleeing). 1 = Aquatic Abyss speed.");
        seahorseRideSpeed = config.getFloat("RideSpeed", SEAHORSE_CATEGORY, 0.2F, 0.0F, 10.0F,
                "Speed of a ridden seahorse. 1 = Aquatic Abyss speed.");

        sailfishHealth = config.getFloat("SailfishHealth", BILLFISH_CATEGORY, 30.0F, 1.0F, 10000.0F, "Sailfish max health in half-hearts.");
        swordfishHealth = config.getFloat("SwordfishHealth", BILLFISH_CATEGORY, 36.0F, 1.0F, 10000.0F, "Swordfish max health in half-hearts.");
    }

    private static boolean mob(Configuration config, String displayName) {
        return config.getBoolean(displayName, MOBS_CATEGORY, true,
                "Enables the " + displayName + ". Off: it never enters the world and its spawn egg is hidden. Requires restart.");
    }

    /** A list entry's chance as a fraction: values above 1 are percentages. */
    public static double chance(CreepsLootList.Entry entry) {
        return entry.value > 1.0D ? entry.value / 100.0D : entry.value;
    }
}
