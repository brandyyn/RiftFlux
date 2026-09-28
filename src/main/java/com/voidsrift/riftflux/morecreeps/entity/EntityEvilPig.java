package com.voidsrift.riftflux.morecreeps.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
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

public class EntityEvilPig extends EntityCreepBase implements IMob, IEntityCanChangeSize {
    public EntityEvilPig(World worldIn) {
        super(worldIn);

        creatureType = EnumCreatureType.monster;

        setSize(width * 2.2F, height * 1.6F);

        isImmuneToFire = true;

        baseHealth = 15.0F;

        baseSpeed = 0.25D;

        updateAttributes();
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/evilpig.png");
    }

    @Override
    protected String getLivingSound() {
        return "mob.pig.say";
    }

    @Override
    protected String getHurtSound() {
        return "mob.pig.say";
    }

    @Override
    protected String getDeathSound() {
        return "mob.pig.death";
    }

    /** 1.2.5 raised the oink pitch as the pig shrinks. */
    @Override
    public void playLivingSound() {
        String sound = getLivingSound();
        if (sound != null) {
            playSound(sound, getSoundVolume(), (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F + (1.0F - getModelSize()) * 2.0F);
        }
    }

    /** 1.2.5 pushed the pig along the attacker's facing whenever it was hurt. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (!worldObj.isRemote && attacker != null && !isEntityInvulnerable() && !isRiding()) {
            CreepsSpawnRules.fling(this, attacker, 2.0D, true);
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setCanSwim(true);
        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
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
