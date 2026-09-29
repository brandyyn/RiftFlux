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
    /** How far a popped head pushes forward, in model pixels (1.2.5: 3). */
    private static final float HEAD_PUSH = 3.0F;
    /** Fraction of the remaining distance a head moves per tick, so a pop slides out and back over a few ticks. */
    private static final float HEAD_EASE = 0.35F;

    /**
     * Client-only head animation state. 1.2.5 advanced the pushed head (in order, starting with 1) with a 1 in 50
     * chance per rendered frame and snapped it 3 pixels forward, moving the other heads off the body at the same time.
     * Here the pop advances per pig with the same chance for each of the three frames a tick stood for at 60 fps, the
     * heads stay on the body, and the pushed head slides out and back ({@link #getHeadPush}).
     */
    private int headPop;
    private boolean headsPopped;
    private final float[] headPush = new float[6];
    private final float[] prevHeadPush = new float[6];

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
    public void onUpdate() {
        super.onUpdate();
        // The six heads share one pivot, so turning them apart from the body swung the outer heads off it (1.2.5
        // did so); the whole pig turns with its head instead.
        renderYawOffset = rotationYawHead;
        if (worldObj.isRemote) {
            for (int frame = 0; frame < 3; frame++) {
                if (rand.nextInt(50) == 0) {
                    headPop = (headPop + 1) % 6;
                    headsPopped = true;
                }
            }
            for (int i = 0; i < headPush.length; i++) {
                prevHeadPush[i] = headPush[i];
                float target = headsPopped && i == headPop ? HEAD_PUSH : 0.0F;
                headPush[i] += (target - headPush[i]) * HEAD_EASE;
            }
        }
    }

    /** Forward push of head {@code index} (0-5) in model pixels, interpolated within the tick (client side). */
    public float getHeadPush(int index, float partialTicks) {
        return prevHeadPush[index] + (headPush[index] - prevHeadPush[index]) * partialTicks;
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
