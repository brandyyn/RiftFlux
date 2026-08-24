package com.voidsrift.riftflux.ferrets;

import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.world.World;

/** Ferret entity behavior ported from Ferret Mod 1.0's EntityCustom. */
public class EntityFerret extends EntityWolf {
    public EntityFerret(World world) {
        super(world);
        setSize(0.6F, 0.6F);
        experienceValue = 5;
        isImmuneToFire = false;
        setTamed(false);
        aiSit.setSitting(false);
        func_110163_bv();

        // 1.12's initEntityAI adds these tasks after EntityWolf's own task list.
        tasks.addTask(1, new EntityAIWander(this, 1.0D));
        tasks.addTask(2, new EntityAILookIdle(this));
        tasks.addTask(3, new EntityAISwimming(this));
        tasks.addTask(4, new EntityAILeapAtTarget(this, 0.5F));
        tasks.addTask(5, new EntityAIPanic(this, 1.0D));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.4D);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10.0D);
        getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(1.0D);
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEFINED;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    protected Item getDropItem() {
        return null;
    }

    @Override
    protected String getLivingSound() {
        return "ferretmod:entity.ferret.ambi";
    }

    @Override
    protected String getHurtSound() {
        return "ferretmod:entity.ferret.hurt";
    }

    @Override
    protected String getDeathSound() {
        // Source mod returns an empty SoundEvent for death.
        return null;
    }

    @Override
    protected float getSoundVolume() {
        return 1.0F;
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (ItemFerret.isPickupInteraction(this, player)) {
            return ItemFerret.tryPickup(this, player);
        }
        super.interact(player);
        return true;
    }
}
