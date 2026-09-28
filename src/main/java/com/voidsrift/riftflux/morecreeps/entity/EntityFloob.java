package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityFloob extends EntityCreepBase implements IRangedAttackMob, IMob, IEntityCanChangeSize {
    public EntityFloob(World world) {
        super(world);

        creatureType = EnumCreatureType.monster;

        baseHealth = (float) rand.nextInt(15) + 10.0F;

        baseSpeed = 0.3D;

        setCurrentItemOrArmor(0, new ItemStack(CreepsItems.floobRaygun));

        experienceValue = 8;

        // 1.2.5 Floobs noticed players within 20 blocks.
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(20.0D);

        updateAttributes();
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/floob.png");
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIArrowAttack(this, 1.0D, 25, 75, 30.0F));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));

        if (MoreCreepsConfig.floobTargetVillagers) {
            targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityVillager.class, 0, true));
        }
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    /** 1.2.5: surface spawns in light above 10 under open sky, never on player-made blocks. */
    @Override
    public boolean getCanSpawnHere() {
        return Hostiles2Util.canSpawnOnSurface(this, 10);
    }

    /** 1.2.5 Floobs never fight each other. */
    @Override
    public void setAttackTarget(EntityLivingBase target) {
        super.setAttackTarget(target instanceof EntityFloob ? null : target);
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.floobSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.floobHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.floobDeathSound;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(6) == 0) {
            dropItem(CreepsItems.raygun, 1);
        }
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
        EntityRay ray = new EntityRay(worldObj, this);

        // 1.2.5 fired from chest height, raised with the model size, at the middle of the target.
        ray.setPosition(posX, posY + (double) (height / 2.0F) + 0.5D + (double) (getModelSize() - 1.0F), posZ);

        double d0 = target.posX - posX;
        double d1 = target.boundingBox.minY + (double) (target.height / 2.0F) - ray.posY;
        double d2 = target.posZ - posZ;

        ray.setThrowableHeading(d0, d1, d2, 1.6F, (float) (14 - worldObj.difficultySetting.getDifficultyId() * 4));

        worldObj.spawnEntityInWorld(ray);

        playSound(CreepsSounds.raygunSound, getSoundVolume(), getSoundPitch());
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
