package com.voidsrift.riftflux.amplified;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashMap2D;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;

/**
 * Decides amplification per biome patch: every separate patch of a biome (a 4-connected area of one biome on the
 * terrain generator's 4-block biome grid) rolls its own chance, keyed by the world seed and the patch's first cell, so
 * the result does not depend on generation order. Amplification fades in from the patch edge over {@code EdgeFade}
 * blocks. Patches wider than {@link #MAX_PATCH_SPAN} cells are too large to trace, so they fall back to the area
 * lattice of {@link AmplifiedBiomes#strength}, which still averages the biome's chance.
 *
 * <p>Biome data is read from the world's {@link WorldChunkManager}, the same source the terrain generator uses, in
 * cached tiles. One instance belongs to one chunk generator and is used only from the world generation thread.
 */
public final class AmplifiedPatches {
    private static final int TILE_SHIFT = 6;
    private static final int TILE = 1 << TILE_SHIFT;
    private static final int TILE_MASK = TILE - 1;
    /** Patches spanning more cells than this on either axis (1024 blocks) use the area lattice instead. */
    private static final int MAX_PATCH_SPAN = 256;
    /** A trace touches at most (256 / 64 + 2)^2 = 36 tiles, so this cache keeps whole traces resident. */
    private static final int MAX_TILES = 128;

    private static final byte UNKNOWN = 0;
    private static final byte NOT_AMPLIFIED = 1;
    private static final byte AMPLIFIED = 2;
    private static final byte TOO_LARGE = 3;

    private final WorldChunkManager biomeSource;
    private final long seed;
    private final float[] chances;
    /** Edge fade in cells; 0 disables it. */
    private final int fadeCells;
    /** Cells read beyond each tile edge so edge distances are exact up to fadeCells + 1. */
    private final int margin;
    private final HashMap2D<Tile> tiles = new HashMap2D<Tile>();
    private Tile lastTile;

    private BiomeGenBase[] biomeScratch;
    private int[] distanceScratch;
    private final LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
    private final LongOpenHashSet visited = new LongOpenHashSet();

    AmplifiedPatches(WorldChunkManager biomeSource, long seed, float[] chances, int edgeFadeBlocks) {
        this.biomeSource = biomeSource;
        this.seed = seed;
        this.chances = chances;
        this.fadeCells = (edgeFadeBlocks + 2) / 4;
        this.margin = fadeCells > 0 ? fadeCells + 1 : 0;
    }

    /** Amplification strength (0 to 1) of the biome cell at 4-block grid position (cellX, cellZ). */
    public float strength(int cellX, int cellZ, int biomeId) {
        float chance = biomeId >= 0 && biomeId < chances.length ? chances[biomeId] : 0.0F;
        if (chance <= 0.0F) {
            return 0.0F;
        }
        Tile tile = tile(cellX >> TILE_SHIFT, cellZ >> TILE_SHIFT);
        int index = (cellZ & TILE_MASK) << TILE_SHIFT | cellX & TILE_MASK;
        float fade = 1.0F;
        if (fadeCells > 0) {
            float t = Math.min(1.0F, (tile.edgeDistance[index] - 1) / (float) fadeCells);
            fade = t * t * (3.0F - 2.0F * t);
            if (fade <= 0.0F) {
                // Edge cells are never amplified, so they need no patch decision.
                return 0.0F;
            }
        }
        if (chance >= 1.0F) {
            return fade;
        }
        byte state = tile.state[index];
        if (state == UNKNOWN) {
            state = trace(cellX, cellZ, biomeId, chance);
        }
        switch (state) {
            case AMPLIFIED:
                return fade;
            case TOO_LARGE:
                return fade * AmplifiedBiomes.strength(seed, cellX * 4 + 2, cellZ * 4 + 2, biomeId, chance);
            default:
                return 0.0F;
        }
    }

    /**
     * Flood fills the patch containing the cell and stores its decision on every visited cell. Stops early at a cell
     * that already has a decision (it belongs to the same patch) or when the patch is wider than MAX_PATCH_SPAN; both
     * are properties of the whole patch, so every trace of a patch reaches the same decision.
     */
    private byte trace(int startX, int startZ, int biomeId, float chance) {
        queue.clear();
        visited.clear();
        long start = pack(startX, startZ);
        queue.enqueue(start);
        visited.add(start);
        int minX = startX;
        int maxX = startX;
        int minZ = startZ;
        int maxZ = startZ;
        // First cell in z-then-x order identifies the patch.
        int firstX = startX;
        int firstZ = startZ;
        byte decision = UNKNOWN;
        while (!queue.isEmpty()) {
            long cell = queue.dequeueLong();
            int x = unpackX(cell);
            int z = unpackZ(cell);
            if (z < firstZ || z == firstZ && x < firstX) {
                firstX = x;
                firstZ = z;
            }
            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minZ = Math.min(minZ, z);
            maxZ = Math.max(maxZ, z);
            if (maxX - minX >= MAX_PATCH_SPAN || maxZ - minZ >= MAX_PATCH_SPAN) {
                decision = TOO_LARGE;
                break;
            }
            decision = visit(x + 1, z, biomeId);
            if (decision == UNKNOWN) {
                decision = visit(x - 1, z, biomeId);
            }
            if (decision == UNKNOWN) {
                decision = visit(x, z + 1, biomeId);
            }
            if (decision == UNKNOWN) {
                decision = visit(x, z - 1, biomeId);
            }
            if (decision != UNKNOWN) {
                break;
            }
        }
        if (decision == UNKNOWN) {
            decision = AmplifiedBiomes.rollsAmplified(seed, firstX, firstZ, biomeId, chance) ? AMPLIFIED : NOT_AMPLIFIED;
        }
        LongIterator cells = visited.iterator();
        while (cells.hasNext()) {
            long cell = cells.nextLong();
            int x = unpackX(cell);
            int z = unpackZ(cell);
            tile(x >> TILE_SHIFT, z >> TILE_SHIFT).state[(z & TILE_MASK) << TILE_SHIFT | x & TILE_MASK] = decision;
        }
        queue.clear();
        visited.clear();
        return decision;
    }

    /** Queues a same-biome neighbour; returns its stored decision when it already has one, else UNKNOWN. */
    private byte visit(int x, int z, int biomeId) {
        Tile tile = tile(x >> TILE_SHIFT, z >> TILE_SHIFT);
        int index = (z & TILE_MASK) << TILE_SHIFT | x & TILE_MASK;
        if (tile.biomeIds[index] != biomeId) {
            return UNKNOWN;
        }
        byte state = tile.state[index];
        if (state != UNKNOWN) {
            return state;
        }
        long cell = pack(x, z);
        if (visited.add(cell)) {
            queue.enqueue(cell);
        }
        return UNKNOWN;
    }

    private Tile tile(int tileX, int tileZ) {
        Tile last = lastTile;
        if (last != null && last.x == tileX && last.z == tileZ) {
            return last;
        }
        Tile tile = tiles.get(tileX, tileZ);
        if (tile == null) {
            if (tiles.size() >= MAX_TILES) {
                // Tiles are recomputed identically when needed again, so dropping them only costs time.
                tiles.clear();
            }
            tile = buildTile(tileX, tileZ);
            tiles.put(tileX, tileZ, tile);
        }
        lastTile = tile;
        return tile;
    }

    private Tile buildTile(int tileX, int tileZ) {
        int size = TILE + 2 * margin;
        int area = size * size;
        biomeScratch = biomeSource.getBiomesForGeneration(biomeScratch, (tileX << TILE_SHIFT) - margin,
                (tileZ << TILE_SHIFT) - margin, size, size);
        Tile tile = new Tile(tileX, tileZ);
        for (int z = 0; z < TILE; z++) {
            for (int x = 0; x < TILE; x++) {
                tile.biomeIds[z << TILE_SHIFT | x] = idOf(biomeScratch[(z + margin) * size + x + margin]);
            }
        }
        if (fadeCells > 0) {
            computeEdgeDistances(tile, size, area);
        }
        return tile;
    }

    /**
     * Chessboard distance from each core cell to the nearest cell of another biome (1 next to a border), clamped to
     * fadeCells + 1. Two-pass chamfer transform over the tile and its margin, which is wide enough for exact results.
     */
    private void computeEdgeDistances(Tile tile, int size, int area) {
        int limit = fadeCells + 1;
        if (distanceScratch == null || distanceScratch.length < area) {
            distanceScratch = new int[area];
        }
        int[] distance = distanceScratch;
        BiomeGenBase[] biomes = biomeScratch;
        for (int z = 0; z < size; z++) {
            for (int x = 0; x < size; x++) {
                int index = z * size + x;
                BiomeGenBase own = biomes[index];
                boolean border = false;
                for (int dz = -1; dz <= 1 && !border; dz++) {
                    int nz = z + dz;
                    if (nz < 0 || nz >= size) {
                        continue;
                    }
                    for (int dx = -1; dx <= 1; dx++) {
                        int nx = x + dx;
                        if (nx >= 0 && nx < size && biomes[nz * size + nx] != own) {
                            border = true;
                            break;
                        }
                    }
                }
                distance[index] = border ? 1 : limit;
            }
        }
        for (int z = 0; z < size; z++) {
            for (int x = 0; x < size; x++) {
                int index = z * size + x;
                int best = distance[index];
                if (x > 0) {
                    best = Math.min(best, distance[index - 1] + 1);
                }
                if (z > 0) {
                    best = Math.min(best, distance[index - size] + 1);
                    if (x > 0) {
                        best = Math.min(best, distance[index - size - 1] + 1);
                    }
                    if (x < size - 1) {
                        best = Math.min(best, distance[index - size + 1] + 1);
                    }
                }
                distance[index] = best;
            }
        }
        for (int z = size - 1; z >= 0; z--) {
            for (int x = size - 1; x >= 0; x--) {
                int index = z * size + x;
                int best = distance[index];
                if (x < size - 1) {
                    best = Math.min(best, distance[index + 1] + 1);
                }
                if (z < size - 1) {
                    best = Math.min(best, distance[index + size] + 1);
                    if (x < size - 1) {
                        best = Math.min(best, distance[index + size + 1] + 1);
                    }
                    if (x > 0) {
                        best = Math.min(best, distance[index + size - 1] + 1);
                    }
                }
                distance[index] = best;
            }
        }
        for (int z = 0; z < TILE; z++) {
            for (int x = 0; x < TILE; x++) {
                tile.edgeDistance[z << TILE_SHIFT | x] = (byte) Math.min(limit, distance[(z + margin) * size + x + margin]);
            }
        }
    }

    private static int idOf(BiomeGenBase biome) {
        return biome == null ? -1 : biome.biomeID;
    }

    private static long pack(int x, int z) {
        return (long) x << 32 | z & 0xFFFFFFFFL;
    }

    private static int unpackX(long cell) {
        return (int) (cell >> 32);
    }

    private static int unpackZ(long cell) {
        return (int) cell;
    }

    private static final class Tile {
        final int x;
        final int z;
        final int[] biomeIds = new int[TILE * TILE];
        final byte[] edgeDistance = new byte[TILE * TILE];
        final byte[] state = new byte[TILE * TILE];

        Tile(int x, int z) {
            this.x = x;
            this.z = z;
        }
    }
}
