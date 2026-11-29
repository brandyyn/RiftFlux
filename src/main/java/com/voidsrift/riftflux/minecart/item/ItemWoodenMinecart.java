package com.voidsrift.riftflux.minecart.item;

import com.voidsrift.riftflux.minecart.entity.EntitySummonedCart;
import com.voidsrift.riftflux.minecart.entity.EntityWoodenMinecart;
import net.minecraft.world.World;

/** The slow wooden cart: placed on a rail like any minecart, or summoned from the Cart Bauble slot. */
public class ItemWoodenMinecart extends ItemSummonableCart {
    public ItemWoodenMinecart() {
        super("wooden_minecart");
    }

    @Override
    public EntitySummonedCart createCart(World world, double x, double y, double z) {
        return new EntityWoodenMinecart(world, x, y, z);
    }

    @Override
    public Class<? extends EntitySummonedCart> cartClass() {
        return EntityWoodenMinecart.class;
    }
}
