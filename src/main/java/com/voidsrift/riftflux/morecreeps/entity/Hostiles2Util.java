package com.voidsrift.riftflux.morecreeps.entity;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * Shared helpers for the "hostiles-2" creatures: the 1.2.5 {@code getCanSpawnHere} pattern and server-driven vanilla
 * particle bursts (1.2.5 spawned its death smoke from the single-player world, which only works on the client here).
 */
public final class Hostiles2Util {
    /**
     * {@link com.voidsrift.riftflux.morecreeps.util.CreepsEffects.Effect#SMOKE} colours: the 1.2.5 particle sprite
     * order of {@code mod_MoreCreepsAndWeirdos} (partBubble 0, partWhite 1, partRed 2, partBlack 3, partYellow 4,
     * partBlue 5, partShrink 6, partBarf 7, partSkull 8).
     */
    public static final int SMOKE_WHITE = 1;
    public static final int SMOKE_RED = 2;
    public static final int SMOKE_BLACK = 3;
    public static final int SMOKE_YELLOW = 4;
    public static final int SMOKE_BLUE = 5;

    private Hostiles2Util() {
    }

    /**
     * The spawn test most 1.2.5 creeps used: the block below is not a player-made block (cobblestone, log, double or
     * single slab, planks, wool), the hitbox is clear of blocks and entities, the block sees the sky and its light
     * (sky or block light, whichever is brighter) is above {@code minLight}.
     */
    public static boolean canSpawnOnSurface(EntityLiving entity, int minLight) {
        return canSpawn(entity, minLight, true, true);
    }

    /**
     * 1.2.5 spawn test with switchable parts. {@code playerBlocksForbidden} rejects the player-made blocks listed in
     * {@link #canSpawnOnSurface}; {@code needsSky} requires an open sky above the spawn block.
     */
    public static boolean canSpawn(EntityLiving entity, int minLight, boolean needsSky, boolean playerBlocksForbidden) {
        World world = entity.worldObj;
        int x = MathHelper.floor_double(entity.posX);
        int y = MathHelper.floor_double(entity.boundingBox.minY);
        int z = MathHelper.floor_double(entity.posZ);

        if (playerBlocksForbidden && isPlayerBlock(world.getBlock(x, y - 1, z))) {
            return false;
        }
        if (needsSky && !world.canBlockSeeTheSky(x, y, z)) {
            return false;
        }
        return world.getFullBlockLightValue(x, y, z) > minLight && isSpaceClear(entity);
    }

    /** No blocks, liquids or entities inside the hitbox (1.2.5 {@code getCollidingBoundingBoxes} + {@code checkIfAABBIsClear}). */
    public static boolean isSpaceClear(Entity entity) {
        World world = entity.worldObj;
        return world.getCollidingBoundingBoxes(entity, entity.boundingBox).isEmpty()
                && world.checkNoEntityCollision(entity.boundingBox)
                && !world.isAnyLiquid(entity.boundingBox);
    }

    /** Blocks 1.2.5 treated as built by players (no natural spawns on top of them). */
    public static boolean isPlayerBlock(Block block) {
        return block == Blocks.cobblestone || block == Blocks.log || block == Blocks.log2
                || block == Blocks.double_stone_slab || block == Blocks.stone_slab
                || block == Blocks.double_wooden_slab || block == Blocks.wooden_slab
                || block == Blocks.planks || block == Blocks.wool;
    }

    /**
     * The 1.2.5 death/teleport "explode" puff cloud around {@code entity} ({@code smoke()} in most creeps: 5 rings of
     * particles spreading outwards). Sent from the server so every nearby client sees it.
     */
    public static void smokeBurst(Entity entity) {
        if (!(entity.worldObj instanceof WorldServer)) {
            return;
        }
        WorldServer world = (WorldServer) entity.worldObj;
        double spread = entity.width + 1.25D;
        world.func_147487_a("explode", entity.posX, entity.boundingBox.minY + entity.height * 0.5D, entity.posZ,
                80, spread * 0.5D, entity.height * 0.5D, spread * 0.5D, 0.02D);
    }

    /** A server-driven burst of a vanilla particle over the entity's hitbox. */
    public static void particleBurst(Entity entity, String particle, int count, double speed) {
        if (!(entity.worldObj instanceof WorldServer)) {
            return;
        }
        ((WorldServer) entity.worldObj).func_147487_a(particle, entity.posX, entity.boundingBox.minY + entity.height * 0.5D,
                entity.posZ, count, entity.width * 0.5D, entity.height * 0.5D, entity.width * 0.5D, speed);
    }
}
