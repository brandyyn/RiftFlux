package com.voidsrift.riftflux.minecart.entity;

import com.voidsrift.riftflux.minecart.MinecartContent;
import net.minecraft.item.Item;
import net.minecraft.world.World;

/**
 * The slow wooden cart: summoned on a rail with an empty hand (or from a Wooden Minecart in the Cart Bauble slot), or
 * placed from its item like any cart.
 */
public class EntityWoodenMinecart extends EntitySummonedCart {
    public EntityWoodenMinecart(World world) {
        super(world);
    }

    public EntityWoodenMinecart(World world, double x, double y, double z) {
        super(world, x, y, z);
    }

    @Override
    protected Item cartItem() {
        return MinecartContent.woodenMinecart;
    }
}
