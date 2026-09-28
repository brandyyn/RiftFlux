package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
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
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityEvilChicken extends EntityCreepBase implements IMob, IEntityCanChangeSize {
    public float wingRotation;
    public float destPos;
    public float oFlapSpeed;
    public float oFlap;
    public float wingRotDelta = 1.0F;
    public int timeUntilNextEgg;

    public EntityEvilChicken(World worldIn) {
        super(worldIn);

        creatureType = EnumCreatureType.monster;

        baseHealth = 25.0F;

        baseSpeed = 0.25D;

        setModelSize(1.5F);

        isImmuneToFire = true;

        timeUntilNextEgg = rand.nextInt(300) + 50;

        updateAttributes();
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/evilchicken.png");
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
    protected String getLivingSound() {
        return "mob.chicken.say";
    }

    @Override
    protected String getHurtSound() {
        return "mob.chicken.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.chicken.hurt";
    }

    @Override
    protected Item getDropItem() {
        return Items.feather;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        oFlap = wingRotation;
        oFlapSpeed = destPos;
        destPos = (float) ((double) destPos + (double) (onGround ? -1 : 4) * 0.3D);
        destPos = MathHelper.clamp_float(destPos, 0.0F, 1.0F);

        if (!onGround && wingRotDelta < 1.0F) {
            wingRotDelta = 1.0F;
        }

        wingRotDelta = (float) ((double) wingRotDelta * 0.9D);

        if (!onGround && motionY < 0.0D) {
            motionY *= 0.6D;
        }

        wingRotation += wingRotDelta * 2.0F;

        if (!worldObj.isRemote && !isChild() && --timeUntilNextEgg <= 0) {
            playSound(CreepsSounds.evilEggBirthSound, 1.0F, 1.0F);

            playSound("mob.chicken.plop", getSoundVolume(), getSoundPitch());

            dropItem(CreepsItems.evilEgg, 1);

            timeUntilNextEgg = rand.nextInt(600) + 200;
        }
    }

    /** 1.2.5: every hit knocks the victim 1.3 times as far. */
    @Override
    public boolean attackEntityAsMob(Entity entity) {
        boolean hit = super.attackEntityAsMob(entity);
        if (hit) {
            entity.motionX *= 1.3D;
            entity.motionZ *= 1.3D;
        }
        return hit;
    }

    /** 1.2.5 flung the chicken along the attacker's facing whenever it was hurt. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (!worldObj.isRemote && attacker != null && !isEntityInvulnerable() && !isRiding()) {
            CreepsSpawnRules.fling(this, attacker, 4.0D, false);
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    protected void fall(float distance) {
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        playSound("mob.chicken.step", 0.15F, 1.0F);
    }

    @Override
    public float maxShrink() {
        return 0.5F;
    }

    @Override
    public float getRayAmount() {
        return 0.2F;
    }

    @Override
    public float maxGrowth() {
        return 5.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
    }

    @Override
    public void onShrink(EntityShrink source) {
    }
}
