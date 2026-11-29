package com.voidsrift.riftflux.projectiledetonation;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTNT;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.entities.EntityBomb;

/**
 * Instantly detonates explosive blocks struck by projectiles (arrows, Flan's Mod bullets, HBM NTM bullets):
 * TNT and subclasses, LegendGear bomb flowers, and HBM NTM detonatable blocks.
 */
public final class ProjectileDetonation {

    /** Upper bound on cells walked per projectile tick; fast bullets cover far fewer cells than this. */
    private static final int MAX_PATH_CELLS = 128;

    private ProjectileDetonation() {
    }

    /** @param block the block already read at x,y,z by the caller. */
    public static void onBlockHit(World world, int x, int y, int z, Block block, EntityLivingBase shooter) {
        if (world.isRemote) {
            return;
        }

        if (block instanceof BlockTNT) {
            world.setBlockToAir(x, y, z);
            // Same blast as EntityTNTPrimed's own explosion, without waiting for the fuse.
            EntityTNTPrimed tnt = new EntityTNTPrimed(world, x + 0.5D, y + 0.5D, z + 0.5D, shooter);
            world.createExplosion(tnt, x + 0.5D, y + 0.5D, z + 0.5D, 4.0F, true);
            return;
        }

        if (block != null && block == LegendGear.bombFlower) {
            detonateBombFlower(world, x, y, z);
            return;
        }

        if (HbmExplosives.isDetonatable(block)) {
            world.setBlockToAir(x, y, z);
            HbmExplosives.explode(block, world, x + 0.5D, y + 0.5D, z + 0.5D);
        }
    }

    /**
     * Bomb flowers have no collision box, so projectile raytraces pass through them.
     * Walks the cells the projectile crossed this tick (prevPos to pos) and detonates any armed flower.
     */
    public static void sweepBombFlowers(Entity projectile) {
        World world = projectile.worldObj;
        Block flower = LegendGear.bombFlower;
        if (world.isRemote || flower == null) {
            return;
        }

        double x0 = projectile.prevPosX;
        double y0 = projectile.prevPosY;
        double z0 = projectile.prevPosZ;
        double dx = projectile.posX - x0;
        double dy = projectile.posY - y0;
        double dz = projectile.posZ - z0;
        if (dx == 0.0D && dy == 0.0D && dz == 0.0D) {
            return;
        }

        int x = MathHelper.floor_double(x0);
        int y = MathHelper.floor_double(y0);
        int z = MathHelper.floor_double(z0);
        int endX = MathHelper.floor_double(projectile.posX);
        int endY = MathHelper.floor_double(projectile.posY);
        int endZ = MathHelper.floor_double(projectile.posZ);

        int stepX = dx > 0 ? 1 : dx < 0 ? -1 : 0;
        int stepY = dy > 0 ? 1 : dy < 0 ? -1 : 0;
        int stepZ = dz > 0 ? 1 : dz < 0 ? -1 : 0;
        double deltaX = stepX == 0 ? Double.MAX_VALUE : Math.abs(1.0D / dx);
        double deltaY = stepY == 0 ? Double.MAX_VALUE : Math.abs(1.0D / dy);
        double deltaZ = stepZ == 0 ? Double.MAX_VALUE : Math.abs(1.0D / dz);
        double maxX = stepX == 0 ? Double.MAX_VALUE : (stepX > 0 ? (x + 1 - x0) : (x0 - x)) * deltaX;
        double maxY = stepY == 0 ? Double.MAX_VALUE : (stepY > 0 ? (y + 1 - y0) : (y0 - y)) * deltaY;
        double maxZ = stepZ == 0 ? Double.MAX_VALUE : (stepZ > 0 ? (z + 1 - z0) : (z0 - z)) * deltaZ;

        // One chunk lookup per chunk crossed (usually one); unloaded chunks are skipped, never loaded.
        net.minecraft.world.chunk.IChunkProvider provider = world.getChunkProvider();
        net.minecraft.world.chunk.Chunk chunk = null;
        int chunkX = Integer.MIN_VALUE;
        int chunkZ = Integer.MIN_VALUE;

        for (int i = 0; i < MAX_PATH_CELLS; i++) {
            if (y >= 0 && y < 256) {
                int cx = x >> 4;
                int cz = z >> 4;
                if (cx != chunkX || cz != chunkZ) {
                    chunkX = cx;
                    chunkZ = cz;
                    chunk = provider.chunkExists(cx, cz) ? provider.provideChunk(cx, cz) : null;
                }
                if (chunk != null
                        && chunk.getBlock(x & 15, y, z & 15) == flower
                        && chunk.getBlockMetadata(x & 15, y, z & 15) == 0) {
                    detonateBombFlower(world, x, y, z);
                }
            }
            if (x == endX && y == endY && z == endZ) {
                return;
            }
            if (maxX < maxY && maxX < maxZ) {
                x += stepX;
                maxX += deltaX;
            } else if (maxY < maxZ) {
                y += stepY;
                maxY += deltaY;
            } else {
                z += stepZ;
                maxZ += deltaZ;
            }
        }
    }

    private static void detonateBombFlower(World world, int x, int y, int z) {
        if (world.getBlockMetadata(x, y, z) != 0) {
            return;
        }
        // Spent in place like every other bomb-flower trigger; it regrows on random ticks.
        world.setBlockMetadataWithNotify(x, y, z, 1, 2);
        new EntityBomb(world, x + 0.5D, y + 0.5D, z + 0.5D, 0).detonate();
    }

    /** HBM NTM is an optional dependency; its types are resolved once here. */
    private static final class HbmExplosives {
        private static final Class<?> EXPLODABLE;
        /** IFuckingExplode.explodeEntity(World, double, double, double, EntityTNTPrimedBase), adapted to Object receiver/entity. */
        private static final MethodHandle EXPLODE_ENTITY;

        static {
            Class<?> explodable = null;
            MethodHandle explode = null;
            try {
                explodable = Class.forName("api.hbm.block.IFuckingExplode");
                Class<?> primed = Class.forName("com.hbm.entity.item.EntityTNTPrimedBase");
                explode = MethodHandles.publicLookup()
                        .findVirtual(explodable, "explodeEntity",
                                MethodType.methodType(void.class, World.class, double.class, double.class, double.class, primed))
                        .asType(MethodType.methodType(void.class, Object.class, World.class, double.class, double.class, double.class, Object.class));
            } catch (ReflectiveOperationException absent) {
                explodable = null;
                explode = null;
            }
            EXPLODABLE = explodable;
            EXPLODE_ENTITY = explode;
        }

        static boolean isDetonatable(Block block) {
            return EXPLODE_ENTITY != null && EXPLODABLE.isInstance(block);
        }

        static void explode(Block block, World world, double x, double y, double z) {
            try {
                // HBM's own instant-detonation path for shot explosives passes a null primed entity.
                EXPLODE_ENTITY.invokeExact((Object) block, world, x, y, z, (Object) null);
            } catch (Throwable t) {
                throw new RuntimeException("HBM explodeEntity failed for " + block, t);
            }
        }
    }
}
