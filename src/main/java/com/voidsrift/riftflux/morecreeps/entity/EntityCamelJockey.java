package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.world.World;

import java.util.List;

public class EntityCamelJockey extends EntityCreepBase implements IEntityCanChangeSize {
    public EntityCamelJockey(World world) {
        super(world);

        // 1.12.2 left the jockey a CREATURE although it spawns in the monster list and hunts players.
        creatureType = EnumCreatureType.monster;

        setSize(width * 0.6F, height * 0.6F);

        setModelSize(0.6F);

        baseHealth = 25.0F;

        // 1.2.5 moveSpeed 0.55.
        baseSpeed = CreepsPetHelper.legacyMoveSpeed(0.55D);

        updateAttributes();
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/jockey.png");
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(2, new AIRideCamel(this));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));

        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (handleWaterMovement()) {
            motionY = 0.15999999642372131D;
        }

        if (ridingEntity != null) {
            rotationYaw = ridingEntity.rotationYaw;
        }
    }

    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        Block block = worldObj.getBlock(x, y - 1, z);

        if (block == Blocks.sand || block == Blocks.gravel) {
            return 10.0F;
        }
        return super.getBlockPathWeight(x, y, z);
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 2;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(10) == 0) {
            dropItem(Items.porkchop, rand.nextInt(3) + 1);
        }
        if (rand.nextInt(10) == 0) {
            dropItem(Items.reeds, rand.nextInt(3) + 1);
        }
        // 1.2.5 spaghetti and meatballs.
        if (rand.nextInt(6) == 0) {
            dropItem(CreepsItems.pasta, rand.nextInt(3) + 1);
        }
    }

    /** 1.2.5: open-sky spawns on sand, dirt or gravel with light above 6. */
    @Override
    public boolean getCanSpawnHere() {
        return CreepsPetHelper.canSpawnOnSurface(this, 6, Blocks.sand, Blocks.dirt, Blocks.gravel);
    }

    /** 1.2.5 pitched the voice by size. */
    @Override
    public void playLivingSound() {
        String sound = getLivingSound();
        if (sound != null) {
            playSound(sound, getSoundVolume(), getSoundPitch() + (0.6F - getModelSize()) * 2.0F);
        }
    }

    @Override
    protected String getLivingSound() {
        if (isRiding()) {
            return CreepsSounds.camelJockeyGetSound;
        }
        return CreepsSounds.camelJockeySound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.camelJockeyHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.camelJockeyDeathSound;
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

    /**
     * Walks to the nearest visible untamed, unridden camel within 16 blocks and mounts it once within
     * 2 blocks, as the 1.2.5 jockey did by targeting the camel. 1.12.2 scanned every loaded entity each tick
     * and called {@code attackEntityAsMob} on camels, hurting them instead of walking over to ride them.
     * Takes precedence over (and shares the movement mutex with) attacking players.
     */
    private static final class AIRideCamel extends EntityAIBase {
        private static final double SEARCH_RANGE = 16.0D;
        private static final double MOUNT_DISTANCE_SQ = 4.0D;

        private final EntityCamelJockey jockey;
        private EntityCamel camel;
        private int repathTimer;

        AIRideCamel(EntityCamelJockey jockey) {
            this.jockey = jockey;
            setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            if (jockey.isRiding()) {
                return false;
            }
            camel = findCamel();
            return camel != null;
        }

        @Override
        public boolean continueExecuting() {
            return !jockey.isRiding() && isRideable(camel)
                    && jockey.getDistanceSqToEntity(camel) < SEARCH_RANGE * SEARCH_RANGE;
        }

        @Override
        public void startExecuting() {
            repathTimer = 0;
        }

        @Override
        public void resetTask() {
            camel = null;
            jockey.getNavigator().clearPathEntity();
        }

        @Override
        public void updateTask() {
            jockey.getLookHelper().setLookPositionWithEntity(camel, 30.0F, 30.0F);

            if (jockey.getDistanceSqToEntity(camel) < MOUNT_DISTANCE_SQ) {
                camel.untame();
                jockey.startRiding(camel);
                return;
            }

            if (--repathTimer <= 0) {
                repathTimer = 10;
                jockey.getNavigator().tryMoveToEntityLiving(camel, 1.0D);
            }
        }

        private EntityCamel findCamel() {
            @SuppressWarnings("unchecked")
            List<EntityCamel> camels = jockey.worldObj.getEntitiesWithinAABB(EntityCamel.class,
                    jockey.boundingBox.expand(SEARCH_RANGE, 4.0D, SEARCH_RANGE));

            EntityCamel closest = null;
            double closestDistance = SEARCH_RANGE * SEARCH_RANGE;
            for (EntityCamel candidate : camels) {
                if (!isRideable(candidate)) {
                    continue;
                }
                double distance = jockey.getDistanceSqToEntity(candidate);
                if (distance < closestDistance && jockey.getEntitySenses().canSee(candidate)) {
                    closest = candidate;
                    closestDistance = distance;
                }
            }
            return closest;
        }

        private static boolean isRideable(EntityCamel candidate) {
            return candidate != null && candidate.isEntityAlive() && !candidate.isTamed() && candidate.riddenByEntity == null;
        }
    }
}
