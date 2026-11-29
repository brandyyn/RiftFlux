package com.voidsrift.riftflux.minecart.item;

import com.voidsrift.riftflux.minecart.entity.EntityMechanicalMinecart;
import com.voidsrift.riftflux.minecart.entity.EntitySummonedCart;
import net.minecraft.world.World;

/** A folding cart: placed on a rail like any minecart, or summoned from the Cart Bauble slot. */
public class ItemMechanicalMinecart extends ItemSummonableCart {
    public ItemMechanicalMinecart() {
        super("mechanical_minecart");
    }

    @Override
    public EntitySummonedCart createCart(World world, double x, double y, double z) {
        return new EntityMechanicalMinecart(world, x, y, z);
    }

    @Override
    public Class<? extends EntitySummonedCart> cartClass() {
        return EntityMechanicalMinecart.class;
    }
}
