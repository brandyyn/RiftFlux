package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public final class OccultOwl extends OccultTameable {
    private boolean following;
    private float flap;
    private float previousFlap;
    private float intensity;
    private float previousIntensity;

    public OccultOwl(World world) {
        super(world);
        setSize(0.6F, 0.8F);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, aiSit);
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0, false));
        tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(8, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
        targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(8.0);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.32);
    }

    @Override
    public void setTamed(boolean tamed) {
        super.setTamed(tamed);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(tamed ? 20.0 : 8.0);
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    @Override
    public OccultOwl createChild(EntityAgeable other) {
        return new OccultOwl(worldObj);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        return target.attackEntityFrom(DamageSource.causeMobDamage(this), isTamed() ? 4.0F : 2.0F);
    }

    @Override
    protected void fall(float distance) {
        // Owls glide back to the ground.
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (!isTamed() || !player.getUniqueID().toString().equals(func_152113_b())) {
            return super.interact(player);
        }
        if (!worldObj.isRemote) {
            boolean sit = player.isSneaking();
            aiSit.setSitting(sit);
            setSitting(sit);
            if (sit) {
                setAttackTarget(null);
                getNavigator().clearPathEntity();
                following = false;
            }
            CultStatue.tell(player, sit ? "cernunnos.owl_stay" : "cernunnos.owl_follow");
        }
        return true;
    }

    @Override
    public void onLivingUpdate() {
        if (worldObj.isRemote) {
            previousFlap = flap;
            previousIntensity = intensity;
            intensity = MathHelper.clamp_float(intensity + (onGround ? -0.3F : 0.8F), 0, 1);
            flap += 0.54F;
        } else if (!isSitting()) {
            EntityLivingBase target = getAttackTarget();
            if (target != null && target.isEntityAlive()) {
                steerTo(target, target.height * 0.4);
            } else {
                EntityLivingBase owner = getOwner();
                if (owner != null) {
                    double distance = getDistanceSqToEntity(owner);
                    following = following ? distance > 4 : distance > 100;
                    if (following) {
                        steerTo(owner, owner.getEyeHeight());
                    }
                }
            }
        }
        if (!onGround && motionY < 0.0) {
            motionY *= 0.6;
        }
        super.onLivingUpdate();
    }

    private void steerTo(EntityLivingBase target, double elevation) {
        motionX += Math.signum(target.posX - posX) * 0.05;
        motionY += Math.signum(target.posY + elevation - posY) * 0.1;
        motionZ += Math.signum(target.posZ - posZ) * 0.05;
    }

    public float wingRotation(float partialTick) {
        float angle = previousFlap + (flap - previousFlap) * partialTick;
        return (MathHelper.sin(angle) + 1.0F) * (previousIntensity + (intensity - previousIntensity) * partialTick);
    }
}
