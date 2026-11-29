package com.voidsrift.riftflux.minecart;

import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.entity.item.EntityMinecartFurnace;
import net.minecraft.entity.item.EntityMinecartHopper;
import net.minecraft.entity.item.EntityMinecartTNT;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;

/** Modern single-item drops for the vanilla block carts. */
public final class MinecartDrops {
    private MinecartDrops() {
    }

    /**
     * The combined item a broken cart drops instead of a minecart plus its block, or null to keep vanilla drops.
     * Only exact vanilla classes are combined: modded subclasses have their own drop logic. Explosions keep vanilla
     * drops for furnace and TNT carts, which do not drop their block when blown up.
     */
    public static Item combinedItem(Class<?> cartClass, DamageSource source) {
        if (cartClass == EntityMinecartChest.class) {
            return Items.chest_minecart;
        }
        if (cartClass == EntityMinecartHopper.class) {
            return Items.hopper_minecart;
        }
        if (source.isExplosion()) {
            return null;
        }
        if (cartClass == EntityMinecartFurnace.class) {
            return Items.furnace_minecart;
        }
        if (cartClass == EntityMinecartTNT.class) {
            return Items.tnt_minecart;
        }
        return null;
    }
}
