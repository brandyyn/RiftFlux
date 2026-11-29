package com.voidsrift.riftflux.plants;

import com.voidsrift.riftflux.ModConfig;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

/**
 * One spread routine for every small mushroom (vanilla and Diversity), server thread only. It follows
 * vanilla's BlockMushroom.updateTick step for step (same random-number order), with three additions:
 * <ul>
 * <li>each mushroom passes its own configured 1-in-N spread chance (0 disables spreading);</li>
 * <li>{@code MushroomSpreadDensityLimit} caps nearby mushrooms; 0 skips the 9x3x9 scan entirely;</li>
 * <li>block reads reuse the current chunk (array access) instead of a chunk-provider lookup per block.
 * The chunk slot is shared by all mushrooms and emptied when the tick ends, so nothing is retained.</li>
 * </ul>
 * While spreading, {@link #ignoreLight()} applies {@code MushroomsSpreadUseNaturalRules}.
 */
public final class MushroomSpread {
    private static final int SCAN_RADIUS = 4;

    private static boolean spreading;
    private static World cachedWorld;
    private static Chunk cachedChunk;
    private static int cachedChunkX;
    private static int cachedChunkZ;

    private MushroomSpread() {
    }

    /**
     * A mushroom's random tick.
     *
     * @param chance          1-in-N spread roll from that mushroom's config; 0 disables spreading
     * @param requireDimHere  Diversity rule: the spreading mushroom itself must be in dim light
     */
    public static void tick(Block mushroom, World world, int x, int y, int z, Random random,
            int chance, boolean requireDimHere) {
        // Natural growth into a huge mushroom, as if bone-mealed (each mushroom's own IGrowable growth).
        // Off by default; with it off, the random-number order below is exactly vanilla's.
        int growthChance = ModConfig.mushroomNaturalGrowthChance;
        if (growthChance > 0 && mushroom instanceof IGrowable && random.nextInt(growthChance) == 0
                && (!ModConfig.mushroomNaturalGrowthRequiresSky || world.canBlockSeeTheSky(x, y, z))) {
            ((IGrowable) mushroom).func_149853_b(world, random, x, y, z);
            if (world.getBlock(x, y, z) != mushroom) {
                return; // Grew: nothing left to spread from.
            }
        }
        if (chance <= 0 || random.nextInt(chance) != 0) {
            return;
        }
        spreading = true;
        try {
            if (requireDimHere && !ignoreLight() && world.getFullBlockLightValue(x, y, z) >= 13) {
                return;
            }
            int limit = ModConfig.mushroomSpreadDensityLimit;
            if (limit > 0 && reachedDensityLimit(mushroom, world, x, y, z, limit)) {
                return;
            }
            int tx = x + random.nextInt(3) - 1;
            int ty = y + random.nextInt(2) - random.nextInt(2);
            int tz = z + random.nextInt(3) - 1;
            for (int attempt = 0; attempt < 4; ++attempt) {
                if (isAirBlock(world, tx, ty, tz) && mushroom.canBlockStay(world, tx, ty, tz)) {
                    x = tx;
                    y = ty;
                    z = tz;
                }
                tx = x + random.nextInt(3) - 1;
                ty = y + random.nextInt(2) - random.nextInt(2);
                tz = z + random.nextInt(3) - 1;
            }
            if (isAirBlock(world, tx, ty, tz) && mushroom.canBlockStay(world, tx, ty, tz)) {
                world.setBlock(tx, ty, tz, mushroom);
            }
        } finally {
            spreading = false;
            cachedWorld = null;
            cachedChunk = null;
        }
    }

    /** Vanilla's count of the same mushroom in the 9x3x9 area, stopping as soon as the limit is reached. */
    private static boolean reachedDensityLimit(Block mushroom, World world, int x, int y, int z, int limit) {
        int remaining = limit;
        for (int sx = x - SCAN_RADIUS; sx <= x + SCAN_RADIUS; ++sx) {
            for (int sz = z - SCAN_RADIUS; sz <= z + SCAN_RADIUS; ++sz) {
                for (int sy = y - 1; sy <= y + 1; ++sy) {
                    if (getBlock(world, sx, sy, sz) == mushroom && --remaining <= 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** Whether light (and so open sky) is ignored for the current check. */
    public static boolean ignoreLight() {
        return ModConfig.mushroomsIgnoreLight && !(spreading && ModConfig.mushroomsSpreadUseNaturalRules);
    }

    /** {@code world.getBlock} with the same result, reusing the current chunk. */
    private static Block getBlock(World world, int x, int y, int z) {
        if (y < 0 || y >= 256) {
            return Blocks.air;
        }
        int chunkX = x >> 4;
        int chunkZ = z >> 4;
        Chunk chunk = cachedChunk;
        if (chunk == null || cachedWorld != world || chunkX != cachedChunkX || chunkZ != cachedChunkZ) {
            // Same rule as World.getBlock: unloaded chunks read as air and are never loaded here.
            if (!world.getChunkProvider().chunkExists(chunkX, chunkZ)) {
                return Blocks.air;
            }
            chunk = world.getChunkFromChunkCoords(chunkX, chunkZ);
            cachedWorld = world;
            cachedChunk = chunk;
            cachedChunkX = chunkX;
            cachedChunkZ = chunkZ;
        }
        return chunk.getBlock(x & 15, y, z & 15);
    }

    private static boolean isAirBlock(World world, int x, int y, int z) {
        return getBlock(world, x, y, z).isAir(world, x, y, z);
    }
}
