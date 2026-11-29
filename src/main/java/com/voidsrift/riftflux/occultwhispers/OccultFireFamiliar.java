package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public final class OccultFireFamiliar extends OccultTameable {
    private long expiresAt;

    public OccultFireFamiliar(World world) {
        super(world);
        setSize(0.6F, 1.15F);
        isImmuneToFire = true;
        tasks.addTask(1, aiSit);
        tasks.addTask(2, new EntityAIAttackOnCollide(this, 1, false));
        tasks.addTask(3, new EntityAIFollowOwner(this, 1, 8, 2));
        tasks.addTask(4, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
        targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
    }

    OccultFireFamiliar(World world, EntityPlayer owner) {
        this(world);
        setTamed(true);
        func_152115_b(owner.getUniqueID().toString());
        expiresAt = world.getTotalWorldTime() + 2400;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.32);
    }

    @Override protected boolean isAIEnabled() { return true; }
    @Override public EntityAgeable createChild(EntityAgeable other) { return null; }
    @Override protected String getLivingSound() { return "mob.blaze.breathe"; }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote && (ticksExisted + getEntityId()) % 3 == 0) {
            worldObj.spawnParticle("flame", posX + (rand.nextFloat() - 0.5F) * 0.65, posY + 0.25,
                    posZ + (rand.nextFloat() - 0.5F) * 0.65, 0, 0.05, 0);
        }
    }

    @Override
    protected void updateAITick() {
        if (expiresAt != 0 && worldObj.getTotalWorldTime() >= expiresAt) setDead();
        else super.updateAITick();
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (target == getOwner() || !target.attackEntityFrom(DamageSource.causeMobDamage(this), 4)) return false;
        target.setFire(5);
        return true;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound data) {
        super.writeEntityToNBT(data);
        data.setLong("ExpiresAt", expiresAt);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound data) {
        super.readEntityFromNBT(data);
        expiresAt = data.getLong("ExpiresAt");
    }
}
