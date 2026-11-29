package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public final class OccultShark extends EntityWaterMob implements IMob {
    private boolean wasInWater;

    public OccultShark(World world) {
        super(world);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityLivingBase.class, 1.0, false));
        tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, 1.0));
        tasks.addTask(7, new EntityAIWander(this, 1.0));
        tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(8, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true, false,
                new IEntitySelector() {
                    @Override public boolean isEntityApplicable(Entity target) {
                        return !hasPoseidonProtection(target);
                    }
                }));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityVillager.class, 0, false));
        setSize(1.0F, 1.0F);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(40.0);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.0);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(25.0);
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    @Override
    public int getTotalArmorValue() {
        return 7;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote) {
            return;
        }
        boolean wet = isInWater();
        if (wet != wasInWater) {
            wasInWater = wet;
            getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(wet ? 0.93 : 0.0);
        }
        EntityLivingBase target = getAttackTarget();
        if (wet && target != null && target.posY < posY - 1.0) {
            motionY -= 0.06;
        }
    }

    @Override
    public void setAttackTarget(EntityLivingBase target) {
        super.setAttackTarget(hasPoseidonProtection(target) ? null : target);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (hasPoseidonProtection(target)) {
            setAttackTarget(null);
            return false;
        }
        return target.attackEntityFrom(DamageSource.causeMobDamage(this), 5.0F);
    }

    @Override
    protected void dropRareDrop(int looting) {
        if (rand.nextInt(3) == 1) {
            dropItem(Items.fish, 2);
        }
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    private static boolean hasPoseidonProtection(Entity target) {
        if (!(target instanceof EntityPlayer)) {
            return false;
        }
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get((EntityPlayer) target);
        return data.faith > 0 && "poseidon".equals(data.cult);
    }
}
