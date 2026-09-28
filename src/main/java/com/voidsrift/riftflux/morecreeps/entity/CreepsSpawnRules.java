package com.voidsrift.riftflux.morecreeps.entity;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Shared pieces of the 1.2.5 {@code getCanSpawnHere} checks of the hostile creeps. 1.2.5 kept a world-wide count per
 * creature; here the caps count creatures of the same class within {@link #CAP_RADIUS} blocks, and the count is always
 * evaluated last so the bounded query only runs for otherwise valid positions.
 */
final class CreepsSpawnRules {
    /** Horizontal and vertical radius of the per-area creature caps. */
    static final double CAP_RADIUS = 64.0D;

    private CreepsSpawnRules() {
    }

    /** Built floors most 1.2.5 creeps refused to spawn on: cobblestone, logs, slabs, planks and wool. */
    static boolean isBuiltGround(Block block) {
        return block == Blocks.cobblestone || block == Blocks.log || block == Blocks.log2
                || block == Blocks.double_stone_slab || block == Blocks.stone_slab
                || block == Blocks.double_wooden_slab || block == Blocks.wooden_slab
                || block == Blocks.planks || block == Blocks.wool;
    }

    /** Floors of dungeons and pyramids used by the Mummy and Black Soul: stone, sand, gravel, bedrock and stone slabs. */
    static boolean isTombGround(Block block) {
        return block == Blocks.stone || block == Blocks.sand || block == Blocks.gravel || block == Blocks.bedrock
                || block == Blocks.double_stone_slab || block == Blocks.stone_slab;
    }

    /** The 1.2.5 {@code EntityLiving.getCanSpawnHere} space test: no entity overlap and no block collision. */
    static boolean hasRoom(EntityLiving entity) {
        World world = entity.worldObj;
        return world.checkNoEntityCollision(entity.boundingBox)
                && world.getCollidingBoundingBoxes(entity, entity.boundingBox).isEmpty();
    }

    static int blockX(Entity entity) {
        return MathHelper.floor_double(entity.posX);
    }

    static int blockY(Entity entity) {
        return MathHelper.floor_double(entity.boundingBox.minY);
    }

    static int blockZ(Entity entity) {
        return MathHelper.floor_double(entity.posZ);
    }

    static Block groundBlock(Entity entity) {
        return entity.worldObj.getBlock(blockX(entity), blockY(entity) - 1, blockZ(entity));
    }

    /** 1.2.5 {@code World.getFullBlockLightValue} at the feet. */
    static int fullLight(Entity entity) {
        return entity.worldObj.getFullBlockLightValue(blockX(entity), blockY(entity), blockZ(entity));
    }

    /** 1.2.5 {@code World.getBlockLightValue} (sky light reduced by the time of day) at the feet. */
    static int light(Entity entity) {
        return entity.worldObj.getBlockLightValue(blockX(entity), blockY(entity), blockZ(entity));
    }

    static boolean seesSky(Entity entity) {
        return entity.worldObj.canBlockSeeTheSky(blockX(entity), blockY(entity), blockZ(entity));
    }

    /** True when fewer than {@code max} creatures of {@code type} are within {@link #CAP_RADIUS} blocks. */
    static boolean belowCap(Entity entity, Class<? extends Entity> type, int max) {
        return entity.worldObj.getEntitiesWithinAABB(type,
                entity.boundingBox.expand(CAP_RADIUS, CAP_RADIUS, CAP_RADIUS)).size() < max;
    }

    /** Knock-away direction of an attacker's facing, as 1.2.5 flung creeps with {@code -sin(yaw), cos(yaw)}. */
    static void fling(Entity target, Entity attacker, double strength, boolean add) {
        double x = -MathHelper.sin(attacker.rotationYaw * (float) Math.PI / 180.0F) * strength;
        double z = MathHelper.cos(attacker.rotationYaw * (float) Math.PI / 180.0F) * strength;
        if (add) {
            target.motionX += x;
            target.motionZ += z;
        } else {
            target.motionX = x;
            target.motionZ = z;
        }
    }
}
