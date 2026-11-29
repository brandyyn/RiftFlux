package com.voidsrift.riftflux.wolfarmor;

import net.minecraft.util.DamageSource;

/** The 1.7 equivalents of Minecraft 1.21's bypasses_wolf_armor damage tag. */
public final class WolfArmorDamageRules {
    private WolfArmorDamageRules() {
    }

    public static boolean canAbsorb(DamageSource source) {
        if (source.canHarmInCreative() || source.isMagicDamage()) {
            return false;
        }
        // Unlike ordinary armour, modern wolf armour also protects against falls and fire.
        // Include modern names so backported environmental damage retains the same semantics.
        switch (source.damageType) {
            case "outOfWorld":
            case "out_of_world":
            case "outside_border":
            case "drown":
            case "inWall":
            case "in_wall":
            case "starve":
            case "magic":
            case "indirectMagic":
            case "indirect_magic":
            case "wither":
            case "thorns":
            case "cramming":
            case "dry_out":
            case "freeze":
                return false;
            default:
                return true;
        }
    }
}
