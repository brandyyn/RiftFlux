package com.voidsrift.riftflux.pigs;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.item.ItemStack;

/** Which items a pig may wear as a helmet. */
public final class PigHelmets {
    /** Head slot in {@code EntityLiving}'s equipment (0 is the held item). */
    public static final int HEAD_SLOT = 4;

    private PigHelmets() {
    }

    public static boolean canWear(EntityPig pig, ItemStack stack) {
        if (stack == null || !stack.getItem().isValidArmor(stack, 0, pig)) {
            return false;
        }
        if (PigsConfig.allowModdedHelmets) {
            return true;
        }
        GameRegistry.UniqueIdentifier id = GameRegistry.findUniqueIdentifierFor(stack.getItem());
        return id == null || "minecraft".equals(id.modId);
    }

    public static ItemStack getHelmet(EntityPig pig) {
        return pig.getEquipmentInSlot(HEAD_SLOT);
    }

    /** Tamed pigs fight when they wear a helmet, or always when FightWithoutHelmet is on. */
    public static boolean canFight(EntityPig pig) {
        return PigsConfig.fightWithoutHelmet || getHelmet(pig) != null;
    }
}
