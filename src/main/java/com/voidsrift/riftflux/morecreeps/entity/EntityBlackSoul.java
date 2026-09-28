package com.voidsrift.riftflux.morecreeps.entity;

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
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityBlackSoul extends EntityCreepBase implements IMob, IEntityCanChangeSize {
    private static final ItemStack HELD_ITEM = new ItemStack(Items.coal);

    private static final String[] textures = {
            "textures/entity/blacksoul"
    };

    public EntityBlackSoul(World world) {
        super(world);

        creatureType = EnumCreatureType.monster;
        baseHealth = 50.0F;
        baseSpeed = 0.25D;
        baseAttackDamage = 7.0D;

        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        // 1.7.10 EntityAIBreakDoor requires the navigator to allow breaking doors (1.12.2 checked enterDoors).
        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(true);
        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 0.9D, true));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(50) == 0) {
            dropItem(Items.diamond, rand.nextInt(2) + 1);
        } else {
            dropItem(Items.coal, rand.nextInt(5) + 1);
        }
    }

    @Override
    protected boolean shouldBurnInDay() {
        return true;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.blackSoulHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.blackSoulDeathSound;
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.blackSoulSound;
    }

    @Override
    protected String[] getAvailableTextures() {
        return textures;
    }

    /** 1.2.5 pitch for the ambient moan only. */
    @Override
    public void playLivingSound() {
        String sound = getLivingSound();
        if (sound != null) {
            playSound(sound, getSoundVolume(), (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F + (0.6F - getModelSize()) * 2.0F);
        }
    }

    /** 1.2.5 EntityMob path weight: prefers dark places. */
    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        return 0.5F - worldObj.getLightBrightness(x, y, z);
    }

    /** 1.2.5 spawn rules: dark tomb floors with room, at most 20 black souls around. */
    @Override
    public boolean getCanSpawnHere() {
        Block ground = CreepsSpawnRules.groundBlock(this);
        return CreepsSpawnRules.isTombGround(ground)
                && CreepsSpawnRules.hasRoom(this)
                && CreepsSpawnRules.light(this) < 8
                && CreepsSpawnRules.belowCap(this, EntityBlackSoul.class, 20);
    }

    /** 1.2.5: black souls shrug off 70% of every knockback and are lifted slightly. */
    @Override
    public void knockBack(Entity entity, float strength, double xRatio, double zRatio) {
        super.knockBack(entity, strength, xRatio, zRatio);
        motionX *= 0.3D;
        motionZ *= 0.3D;
        motionY += 0.02000000238418579D;
    }

    /**
     * 1.2.5 {@code getHeldItem} returned a lump of coal (item 263; the soul drops coal and, rarely, a diamond). It is
     * only shown, never dropped.
     */
    @Override
    public ItemStack getHeldItem() {
        return HELD_ITEM;
    }

    @Override
    public float maxShrink() {
        return 0.3F;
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
