package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public final class OccultDjinn extends OccultTameable {
    public OccultDjinn(World world) {
        super(world);
        setSize(0.72F, 1.75F);
        isImmuneToFire = true;
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, aiSit);
        tasks.addTask(2, new EntityAIAttackOnCollide(this, 1, false));
        tasks.addTask(3, new EntityAIFollowOwner(this, 1, 8, 3));
        tasks.addTask(4, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
        targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
    }

    @Override protected boolean isAIEnabled() { return true; }
    @Override protected boolean canDespawn() { return !isTamed(); }
    @Override public EntityAgeable createChild(EntityAgeable parent) { return null; }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(40);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        EntityLivingBase owner = getOwner();
        if (!(target instanceof EntityLivingBase) || !(owner instanceof EntityPlayer)
                || !OccultElementalField.eligible((EntityPlayer) owner, (EntityLivingBase) target) || isSitting()) return false;
        if (!target.attackEntityFrom(DamageSource.causeMobDamage(this), 7)) return false;
        target.setFire(5);
        return true;
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (!func_152114_e(player) || player.getHeldItem() != null) return false;
        if (!worldObj.isRemote) {
            boolean stay = !isSitting();
            setSitting(stay);
            aiSit.setSitting(stay);
            getNavigator().clearPathEntity();
            setAttackTarget(null);
        }
        return true;
    }
}
