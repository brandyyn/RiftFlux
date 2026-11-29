package com.voidsrift.riftflux.minecart.entity;

import com.voidsrift.riftflux.minecart.MinecartContent;
import net.minecraft.item.Item;
import net.minecraft.world.World;

/** The cart unfolded from a Mechanical Minecart: summoned from the Cart Bauble slot, or placed from its item. */
public class EntityMechanicalMinecart extends EntitySummonedCart {
    public EntityMechanicalMinecart(World world) {
        super(world);
    }

    public EntityMechanicalMinecart(World world, double x, double y, double z) {
        super(world, x, y, z);
    }

    @Override
    protected Item cartItem() {
        return MinecartContent.mechanicalMinecart;
    }
}
