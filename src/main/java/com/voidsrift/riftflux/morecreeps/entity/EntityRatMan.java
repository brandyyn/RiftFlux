package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveThroughVillage;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityRatMan extends EntityCreepBase implements IMob, IEntityCanChangeSize {
    public EntityRatMan(World world) {
        super(world);

        creatureType = EnumCreatureType.monster;

        setModelSize(0.75F);

        stepHeight = 1.0F;

        baseHealth = 7.0F;

        baseSpeed = 0.3D;

        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIMoveThroughVillage(this, 1.0D, false));
        tasks.addTask(6, new EntityAIWander(this, 1.0D));
        tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(7, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 2;
    }

    /** 1.2.5: only on sand, dirt or gravel under open sky, in light above 6. */
    @Override
    public boolean getCanSpawnHere() {
        Block below = worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY) - 1, MathHelper.floor_double(posZ));
        return (below == Blocks.sand || below == Blocks.dirt || below == Blocks.gravel) && Hostiles2Util.canSpawnOnSurface(this, 6);
    }

    /** 1.2.5: Rat Men like sand and gravel and otherwise prefer low ground. */
    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        Block below = worldObj.getBlock(x, y - 1, z);
        if (below == Blocks.sand || below == Blocks.gravel) {
            return 10.0F;
        }
        return -((float) y);
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/ratman.png");
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(10) == 0) {
            dropItem(Items.porkchop, rand.nextInt(3) + 1);
        }

        if (rand.nextInt(10) == 0) {
            // 1.2.5 dropped sugar cane (1.12.2 changed it to seeds).
            dropItem(Items.reeds, rand.nextInt(3) + 1);
        }
    }

    @Override
    protected String getLivingSound() {
        if (rand.nextInt(2) == 0) {
            return CreepsSounds.ratManSound;
        }

        return CreepsSounds.ratManScratchSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.ratManHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.ratManHurtSound;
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
        return 3.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
        increaseMoveSpeed(0.15F);
    }

    @Override
    public void onShrink(EntityShrink source) {
    }
}
