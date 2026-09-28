package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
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
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.world.World;

public class EntityCastleCritter extends EntityCreepBase implements IMob, IEntityCanChangeSize {
    public EntityCastleCritter(World world) {
        super(world);

        creatureType = EnumCreatureType.monster;
        setSize(0.6F, 0.6F);
        setModelSize(1.6F);
        baseHealth = 6.0F;
        baseSpeed = 0.25D;
        experienceValue = 5;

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
    protected void updateTexture() {
        setTexture("textures/entity/castlecritter.png");
    }

    @Override
    protected boolean shouldJumpWhileAttacking(Entity entity) {
        return true;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(10) == 0) {
            dropItem(Items.porkchop, rand.nextInt(3) + 1);
        }

        if (rand.nextInt(10) == 0) {
            dropItem(Items.bone, rand.nextInt(3) + 1);
        }
    }

    @Override
    protected String getLivingSound() {
        if (rand.nextInt(5) == 0) {
            return CreepsSounds.castleCritterSound;
        }
        return null;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.castleCritterHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.castleCritterDeathSound;
    }

    /** 1.2.5: critters like the castle floor slabs and otherwise prefer low ground. */
    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        Block below = worldObj.getBlock(x, y - 1, z);
        if (below == Blocks.double_stone_slab || below == Blocks.stone_slab) {
            return 10.0F;
        }
        return -((float) y);
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 2;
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
