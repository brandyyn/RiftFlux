package com.voidsrift.riftflux.optimization;

import java.util.Arrays;

import com.voidsrift.riftflux.mixinhooks.IVillageDoorChunk;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/**
 * Village door searches ({@code CachedVillageDoorScan}, {@code AllocationFreeVillageDoorChecks}).
 *
 * <p>Every server tick with a queued villager position, {@code VillageCollection} reads 32 x 8 x 32 = 8192 blocks
 * around it looking for wooden doors. Hodgepodge wraps each of those reads with a loaded-chunk check that boxes three
 * Integers and allocates an argument array. Here, each chunk section remembers its door positions until any block in
 * the chunk changes (the chunk block revision), and a scan only walks those positions.
 *
 * <p>Unloaded chunks count as containing no door, matching Hodgepodge's fix (vanilla would load them).
 */
public final class VillageDoorScan {
    public static final short[] NO_DOORS = new short[0];

    /** Bits needed for the 32 x 8 x 32 scan box, indexed {@code dx << 8 | dy << 5 | dz} (vanilla loop order). */
    public static final int BOX_WORDS = 32 * 8 * 32 / 64;

    private static final int WORLD_HEIGHT = 256;

    private VillageDoorScan() {
    }

    /** Wooden-door blocks in a section, in index order. Two passes so no scratch buffer is shared. */
    public static short[] findWoodenDoors(ExtendedBlockStorage storage) {
        if (storage == null) {
            return NO_DOORS;
        }
        Block door = Blocks.wooden_door;
        int count = 0;
        for (int index = 0; index < 4096; index++) {
            if (storage.getBlockByExtId(index & 15, index >> 8, (index >> 4) & 15) == door) {
                count++;
            }
        }
        if (count == 0) {
            return NO_DOORS;
        }
        short[] doors = new short[count];
        int next = 0;
        for (int index = 0; index < 4096; index++) {
            if (storage.getBlockByExtId(index & 15, index >> 8, (index >> 4) & 15) == door) {
                doors[next++] = (short) index;
            }
        }
        return doors;
    }

    /**
     * Marks every wooden door in vanilla's scan box around ({@code x}, {@code y}, {@code z}): x from x - 16 to x + 15,
     * y from y - 4 to y + 3, z from z - 16 to z + 15. Returns false when there is none.
     */
    public static boolean collectDoors(World world, int x, int y, int z, long[] bits) {
        Arrays.fill(bits, 0L);
        int minX = x - 16;
        int minY = y - 4;
        int minZ = z - 16;
        int maxX = x + 15;
        int maxZ = z + 15;
        int lowY = Math.max(minY, 0);
        int highY = Math.min(y + 3, WORLD_HEIGHT - 1);
        if (lowY > highY) {
            return false;
        }
        IChunkProvider provider = world.getChunkProvider();
        boolean found = false;
        for (int chunkX = minX >> 4; chunkX <= maxX >> 4; chunkX++) {
            for (int chunkZ = minZ >> 4; chunkZ <= maxZ >> 4; chunkZ++) {
                if (!provider.chunkExists(chunkX, chunkZ)) {
                    continue;
                }
                IVillageDoorChunk chunk = (IVillageDoorChunk) world.getChunkFromChunkCoords(chunkX, chunkZ);
                int baseX = chunkX << 4;
                int baseZ = chunkZ << 4;
                for (int sectionY = lowY >> 4; sectionY <= highY >> 4; sectionY++) {
                    short[] doors = chunk.riftflux$getWoodenDoors(sectionY);
                    int baseY = sectionY << 4;
                    for (short door : doors) {
                        int doorX = baseX | (door & 15);
                        int doorY = baseY | ((door >> 8) & 15);
                        int doorZ = baseZ | ((door >> 4) & 15);
                        if (doorX < minX || doorX > maxX || doorZ < minZ || doorZ > maxZ
                                || doorY < lowY || doorY > highY) {
                            continue;
                        }
                        int bit = ((doorX - minX) << 8) | ((doorY - minY) << 5) | (doorZ - minZ);
                        bits[bit >> 6] |= 1L << (bit & 63);
                        found = true;
                    }
                }
            }
        }
        return found;
    }

    /** {@code Village.isBlockDoor} with Hodgepodge's loaded-chunk rule, without boxing. */
    public static boolean isLoadedWoodenDoor(World world, int x, int y, int z) {
        if (y < 0 || y >= WORLD_HEIGHT || !world.getChunkProvider().chunkExists(x >> 4, z >> 4)) {
            return false;
        }
        Chunk chunk = world.getChunkFromChunkCoords(x >> 4, z >> 4);
        return chunk.getBlock(x & 15, y, z & 15) == Blocks.wooden_door;
    }
}
