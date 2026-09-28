package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityCastleGuard extends EntityCreepBase implements IMob, IEntityCanChangeSize {
    private static final String[] textures = {
            "textures/entity/castleguard1",
            "textures/entity/castleguard2",
            "textures/entity/castleguard3",
            "textures/entity/castleguard4",
            "textures/entity/castleguard5"
    };

    /** Server-only: set once a player hurts this guard; only the ambient sound reads it. */
    private boolean attacked;

    public EntityCastleGuard(World world) {
        super(world);

        creatureType = EnumCreatureType.monster;
        baseHealth = 20.0F;
        baseSpeed = 0.25D;
        experienceValue = 8;

        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setCanSwim(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIAttackOnCollide(this, 1.0D, true));
        tasks.addTask(3, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(4, new EntityAIWander(this, 1.0D));
        tasks.addTask(5, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(5, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    @Override
    protected float getSoundPitch() {
        return (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F + (1.0F - getModelSize()) * 2.0F;
    }

    @Override
    protected String getLivingSound() {
        if (getAttacked() && rand.nextInt(5) == 0) {
            return CreepsSounds.castleGuardMadSound;
        } else if (rand.nextInt(12) == 0) {
            return CreepsSounds.castleGuardSound;
        }
        return null;
    }

    public boolean getAttacked() {
        return attacked;
    }

    private void setAttacked(boolean value) {
        attacked = value;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.castleGuardHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.castleGuardDeathSound;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(3) == 0) {
            dropItem(CreepsItems.donut, rand.nextInt(2) + 1);
        }
    }

    @Override
    protected String[] getAvailableTextures() {
        return textures;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 2;
    }

    /** 1.2.5 guards never fight each other, even when one hits another by accident. */
    @Override
    public void setAttackTarget(EntityLivingBase target) {
        super.setAttackTarget(target instanceof EntityCastleGuard ? null : target);
    }

    @Override
    public void setRevengeTarget(EntityLivingBase target) {
        super.setRevengeTarget(target instanceof EntityCastleGuard ? null : target);
    }

    /** 1.2.5 swung the hammer on every hit. */
    @Override
    public boolean attackEntityAsMob(Entity entity) {
        if (entity instanceof EntityCastleGuard) {
            return false;
        }
        if (getHammerSwing() == 0.0F) {
            setHammerSwing(-2.6F);
        }
        return super.attackEntityAsMob(entity);
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float amount) {
        if (damageSource.getEntity() instanceof EntityPlayer) {
            setAttacked(true);
        }
        return super.attackEntityFrom(damageSource, amount);
    }

    @Override
    public float maxShrink() {
        return 0.4F;
    }

    @Override
    public float getRayAmount() {
        return 0.2F;
    }

    @Override
    public float maxGrowth() {
        return 4.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
    }

    @Override
    public void onShrink(EntityShrink source) {
    }
}
