package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;

/**
 * Options for the Old Lady, Slot Machine, Raging Bull and their items (in the hostiles, items and misc categories). Read once on first use so
 * entity and item code never touches the Configuration afterwards.
 */
public final class NewMobsBConfig {

    /** Ticks an Old Lady lives before she turns into the "dead" granny (slower slot play, no lucky dress). */
    public static final int OLD_LADY_DEAD_AGE = MoreCreepsConfig.integer(MoreCreepsConfig.MISC_CATEGORY, "OldLadyDeadAge", 55000, 0, Integer.MAX_VALUE,
            "Ticks until an Old Lady ages into her dead look; dead ladies spin slot machines far less often and cannot wear a Lucky Dress. 1.2.5 default: 55000.");

    /** Whether dressing an Old Lady uses up the Lucky Dress. */
    public static final boolean LUCKY_DRESS_CONSUMED = MoreCreepsConfig.bool(MoreCreepsConfig.ITEMS_CATEGORY, "LuckyDressConsumed", true,
            "Uses up one Lucky Dress when it is put on an Old Lady. 1.2.5 never removed the dress from the stack.");

    /** Slot machines break (and drop their item) when they touch water, as in 1.2.5. */
    public static final boolean SLOT_MACHINE_BREAKS_IN_WATER = MoreCreepsConfig.bool(MoreCreepsConfig.MISC_CATEGORY, "SlotMachineBreaksInWater", true,
            "Breaks a Slot Machine into its item when it touches water. 1.2.5 default: true.");

    /** Maximum raging bulls near a spawn position; 1.2.5 intended 5 per world but counted Camels by mistake. */
    public static final int RAGING_BULL_SPAWN_CAP = MoreCreepsConfig.integer(HostilesConfig.CATEGORY, "RagingBullSpawnCap", 5, 0, 1000,
            "A Raging Bull only spawns naturally while fewer than this many Raging Bulls are within RagingBullSpawnCapRadius blocks. 1.2.5 default: 5.");

    public static final int RAGING_BULL_SPAWN_CAP_RADIUS = MoreCreepsConfig.integer(HostilesConfig.CATEGORY, "RagingBullSpawnCapRadius", 128, 16, 512,
            "Horizontal radius in blocks searched for RagingBullSpawnCap.");

    /** Rage gained every half second while a red flower is within five blocks of a calm bull. */
    public static final int RAGING_BULL_FLOWER_RAGE = MoreCreepsConfig.integer(HostilesConfig.CATEGORY, "RagingBullFlowerRage", 15, 0, 100,
            "Rage a calm Raging Bull gains every half second while a red flower is within five blocks; it rages at 100. 1.2.5 default: 15.");

    /** Radius searched by the Pet Radio 5000. */
    public static final int PET_RADIO_RANGE = MoreCreepsConfig.integer(MoreCreepsConfig.ITEMS_CATEGORY, "PetRadioRange", 150, 1, 512,
            "Radius in blocks within which the Pet Radio 5000 gathers the player's staying Guinea Pigs and Hotdogs. 1.2.5 default: 150.");

    public static final String RECIPES_CATEGORY = "mocreeps.recipes";

    /** Medicine made by one craft. */
    public static final int MEDICINE_RECIPE_OUTPUT = MoreCreepsConfig.integer(RECIPES_CATEGORY, "MedicineRecipeOutput", 4, 1, 64,
            "Medicine made by one craft. 1.2.5 default: 4 (the 1.12.2 revival made 8).");

    private NewMobsBConfig() {
    }

    /**
     * Forces the options above to be read. Called while items register in pre-init so the keys exist before
     * {@code MoreCreepsConfig} saves riftflux.cfg at the end of module start-up.
     */
    public static void load() {
    }
}
