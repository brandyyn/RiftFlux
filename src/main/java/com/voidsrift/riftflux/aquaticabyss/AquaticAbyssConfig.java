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
    public static boolean serpentTamedCanSuffocate;
    public static boolean serpentGhostCanSuffocate;
    /** Chance (0-1) that a naturally spawning serpent is a ghost. */
    public static double serpentGhostChance;
    /** Ghost colours (RGB) and their running weight totals, for a weighted pick. */
    public static int[] serpentGhostColors = {0xB4E6FF};
    public static int[] serpentGhostColorCumulativeWeights = {1};
    public static int serpentGhostColorTotalWeight = 1;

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
        serpentTamedCanSuffocate = config.getBoolean("TamedCanSuffocate", SERPENT_CATEGORY, true,
                "If true, a tamed serpent out of water runs out of air and drowns like a wild one.");
        serpentGhostCanSuffocate = config.getBoolean("GhostCanSuffocate", SERPENT_CATEGORY, false,
                "If true, ghost serpents (tamed or wild) run out of air out of water and drown. False: ghosts never drown.");
        serpentGhostChance = config.getFloat("GhostChance", SERPENT_CATEGORY, 11.0F, 0.0F, 100.0F,
                "Percent chance that a naturally spawning serpent is a ghost: translucent, in a colour from GhostColors.") / 100.0D;
        parseGhostColors(config.getStringList("GhostColors", SERPENT_CATEGORY,
                new String[]{"B4E6FF=33", "FF6B6B=11", "7CFF8A=11", "C58CFF=11", "FFD966=11", "FF8AD8=11", "5C9DFF=11"},
                "Weighted ghost serpent colours. Format: colour=weight. Colours may be names, RRGGBB, or 0xRRGGBB; weights are "
                        + "positive integers and need not total 100. The first entry (pale blue) is the classic ghost colour."));

        seahorseHealth = config.getFloat("Health", SEAHORSE_CATEGORY, 20.0F, 1.0F, 10000.0F, "Seahorse max health in half-hearts.");
        seahorseSize = config.getFloat("Size", SEAHORSE_CATEGORY, 0.49F, 0.1F, 10.0F,
                "Seahorse size multiplier (model, hitbox, rider seat). 1 = Aquatic Abyss size.");
        seahorseSwimSpeed = config.getFloat("SwimSpeed", SEAHORSE_CATEGORY, 0.2F, 0.0F, 10.0F,
                "Speed of a seahorse swimming on its own (wandering). 1 = Aquatic Abyss speed.");
        seahorseRideSpeed = config.getFloat("RideSpeed", SEAHORSE_CATEGORY, 0.2F, 0.0F, 10.0F,
                "Speed of a ridden seahorse. 1 = Aquatic Abyss speed.");

        sailfishHealth = config.getFloat("SailfishHealth", BILLFISH_CATEGORY, 30.0F, 1.0F, 10000.0F, "Sailfish max health in half-hearts.");
        swordfishHealth = config.getFloat("SwordfishHealth", BILLFISH_CATEGORY, 36.0F, 1.0F, 10000.0F, "Swordfish max health in half-hearts.");
    }

    private static boolean mob(Configuration config, String displayName) {
        return config.getBoolean(displayName, MOBS_CATEGORY, true,
                "Enables the " + displayName + ". Off: it never enters the world and its spawn egg is hidden. Requires restart.");
    }

    /** Same colour=weight rules as CelestialStarColorWeights; invalid entries are skipped. */
    private static void parseGhostColors(String[] entries) {
        it.unimi.dsi.fastutil.ints.IntArrayList colors = new it.unimi.dsi.fastutil.ints.IntArrayList();
        it.unimi.dsi.fastutil.ints.IntArrayList cumulative = new it.unimi.dsi.fastutil.ints.IntArrayList();
        int total = 0;
        for (String raw : entries) {
            int separator = raw == null ? -1 : raw.lastIndexOf('=');
            if (separator <= 0 || separator >= raw.length() - 1) {
                continue;
            }
            Integer color = com.voidsrift.riftflux.ModConfig.parseRgbColorOrNull(raw.substring(0, separator));
            int weight;
            try {
                weight = Integer.parseInt(raw.substring(separator + 1).trim());
            } catch (NumberFormatException e) {
                continue;
            }
            if (color == null || weight <= 0 || total > Integer.MAX_VALUE - weight) {
                continue;
            }
            total += weight;
            colors.add(color);
            cumulative.add(total);
        }
        if (total <= 0) {
            serpentGhostColors = new int[]{0xB4E6FF};
            serpentGhostColorCumulativeWeights = new int[]{1};
            serpentGhostColorTotalWeight = 1;
            return;
        }
        serpentGhostColors = colors.toIntArray();
        serpentGhostColorCumulativeWeights = cumulative.toIntArray();
        serpentGhostColorTotalWeight = total;
    }

    /** A weighted random ghost colour (RGB). */
    public static int pickGhostColor(java.util.Random random) {
        int roll = random.nextInt(serpentGhostColorTotalWeight);
        for (int i = 0; i < serpentGhostColors.length; i++) {
            if (roll < serpentGhostColorCumulativeWeights[i]) {
                return serpentGhostColors[i];
            }
        }
        return serpentGhostColors[serpentGhostColors.length - 1];
    }

    /** A list entry's chance as a fraction: values above 1 are percentages. */
    public static double chance(CreepsLootList.Entry entry) {
        return entry.value > 1.0D ? entry.value / 100.0D : entry.value;
    }
}
