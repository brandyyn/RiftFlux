package com.voidsrift.riftflux.aquaticabyss.entity;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.world.World;

import java.util.Random;

/** Swordfish (1.1.1 {@code Billfish.Sword}): larger, long bill, reaches further and hits harder. */
public class EntitySwordfish extends EntityBillfish {
    private static final float[] PART_LENGTH = {12.0F, 16.0F, 16.0F, 13.0F};

    public EntitySwordfish(World world) {
        super(world, PART_LENGTH);
        maxDamageTime = 8;
        scale = 1.3F;
        billLength = 2.1F;
        sword = true;
        setSize(0.8F, 0.7F);
    }

    @Override
    public void setDetails(Random seed) {
        super.setDetails(seed);
        blue = seed.nextInt(3) == 0;
        banner = seed.nextInt(3) == 0;
        stripes = seed.nextInt(15) == 0;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(com.voidsrift.riftflux.aquaticabyss.AquaticAbyssConfig.swordfishHealth);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.26D);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(8.0D);
    }

    @Override
    public double getStrikeRange() {
        return 5.0D;
    }
}
