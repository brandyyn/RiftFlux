package com.voidsrift.riftflux.aquaticabyss.entity;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.world.World;

/** Sailfish (1.1.1 {@code Billfish.Sail}): short bill, tall sail fin. */
public class EntitySailfish extends EntityBillfish {
    private static final float[] PART_LENGTH = {10.0F, 12.0F, 12.0F, 10.0F};

    public EntitySailfish(World world) {
        super(world, PART_LENGTH);
        sail = true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(com.voidsrift.riftflux.aquaticabyss.AquaticAbyssConfig.sailfishHealth);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.28D);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5.0D);
    }
}
