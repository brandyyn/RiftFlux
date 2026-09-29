package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;

/**
 * Options for the 1.2.5 creatures the 1.12.2 revival never ported (Army Guy, Atom, Bomb, Disco Mole, Non-Swimmer,
 * Towel) and the Goo Goat. Read once on first use, after riftflux.cfg has loaded, so hot paths never touch the
 * Configuration.
 */
public final class NewMobsConfig {

    public static final boolean ARMY_GUY_LIMB_LOSS = MoreCreepsConfig.bool(HostilesConfig.CATEGORY, "ArmyGuyLimbLoss", true,
            "Army Guys lose their helmet, limbs and body every 10 health and throw severed limbs (1.2.5 default: true).");
    public static final boolean ARMY_GUY_ATTACKS_PLAYERS = MoreCreepsConfig.bool(HostilesConfig.CATEGORY, "ArmyGuyAttacksPlayers", false,
            "Wild Army Guys hunt nearby players on sight instead of only fighting back when attacked (1.2.5 default: false).");

    public static final float ATOM_EXPLOSION_POWER = MoreCreepsConfig.floating(MoreCreepsConfig.ITEMS_CATEGORY, "AtomExplosionPower", 1.0F, 0.0F, 20.0F,
            "Explosion power of an Atom when its lifespan runs out; 0 disables the explosion (1.2.5 default: 1).");

    public static final float BOMB_EXPLOSION_POWER = MoreCreepsConfig.floating(MoreCreepsConfig.ITEMS_CATEGORY, "BombExplosionPower", 6.0F, 0.0F, 20.0F,
            "Explosion power of a thrown Bomb; TNT is 4 (1.2.5 default: 6).");
    public static final boolean BOMB_GRIEFING = MoreCreepsConfig.bool(MoreCreepsConfig.ITEMS_CATEGORY, "BombGriefing", true,
            "Lets thrown Bombs destroy blocks; the mobGriefing gamerule must also allow it (1.2.5 default: true).");

    public static final boolean GOO_GOAT_EATS_GRASS = MoreCreepsConfig.bool(HostilesConfig.CATEGORY, "GooGoatEatsGrass", true,
            "Hungry Goo Goats turn grass into dirt as they graze and grow; the mobGriefing gamerule must also allow it (1.2.5 default: true).");

    public static final boolean DISCO_MOLE_STEALS_ORES = MoreCreepsConfig.bool(HostilesConfig.CATEGORY, "DiscoMoleStealsOres", true,
            "Disco Moles suck ore blocks out of the inventory of the player they attack (1.2.5 default: true).");
    public static final boolean DISCO_MOLE_DANCE_FLOOR = MoreCreepsConfig.bool(HostilesConfig.CATEGORY, "DiscoMoleDanceFloor", true,
            "Disco Moles briefly turn the stone, dirt, sand, gravel, grass or cobblestone under them into coloured wool; "
                    + "the block is always restored and the mobGriefing gamerule must also allow it (1.2.5 default: true).");

    private NewMobsConfig() {
    }

    /** Loads this class, which reads (and registers) all of its options; called before the module saves the config. */
    public static void load() {
    }
}
