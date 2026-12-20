package com.voidsrift.riftflux.legendgear.client;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashSet3D;
import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;

public final class ClientStarryBlockState {
    private static volatile State regularState = State.EMPTY;
    private static volatile State sparkleState = State.EMPTY;
    private static volatile State sparkleSeedState = State.EMPTY;
    public static final int NO_TINT = -1;

    private ClientStarryBlockState() {
    }

    public static boolean contains(int dimension, int x, int y, int z) {
        Long2ObjectOpenHashMap<HashSet3D> dimensionBlocks = regularState.blocks.get(dimension);
        if (dimensionBlocks == null) {
            return false;
        }
        HashSet3D chunkBlocks = dimensionBlocks.get(chunkKey(x >> 4, z >> 4));
        return chunkBlocks != null && chunkBlocks.contains(x, y, z);
    }

    public static int getTint(int dimension, int x, int y, int z) {
        Long2ObjectOpenHashMap<Long2IntOpenHashMap> dimensionTints = regularState.tints.get(dimension);
        if (dimensionTints == null) {
            return NO_TINT;
        }
        Long2IntOpenHashMap chunkTints = dimensionTints.get(chunkKey(x >> 4, z >> 4));
        return chunkTints == null
                ? NO_TINT
                : chunkTints.get(CoordinatePacker.pack(x, y, z));
    }

    public static boolean hasAnyBlocks() {
        return regularState.hasBlocks || sparkleState.hasBlocks;
    }

    public static boolean hasSparkleBlocks() {
        return sparkleState.hasBlocks;
    }

    public static boolean containsSparkle(int dimension, int x, int y, int z) {
        Long2ObjectOpenHashMap<HashSet3D> chunks = sparkleState.blocks.get(dimension);
        if (chunks == null) return false;
        HashSet3D blocks = chunks.get(chunkKey(x >> 4, z >> 4));
        return blocks != null && blocks.contains(x, y, z);
    }

    public static int getSparkleTint(int dimension, int x, int y, int z) {
        Long2ObjectOpenHashMap<Long2IntOpenHashMap> chunks = sparkleState.tints.get(dimension);
        if (chunks == null) return NO_TINT;
        Long2IntOpenHashMap tints = chunks.get(chunkKey(x >> 4, z >> 4));
        return tints == null ? NO_TINT : tints.get(CoordinatePacker.pack(x, y, z));
    }

    public static int getSparkleVisualSeed(int dimension, int x, int y, int z) {
        Long2ObjectOpenHashMap<Long2IntOpenHashMap> chunks = sparkleSeedState.tints.get(dimension);
        if (chunks == null) return NO_TINT;
        Long2IntOpenHashMap seeds = chunks.get(chunkKey(x >> 4, z >> 4));
        return seeds == null ? NO_TINT : seeds.get(CoordinatePacker.pack(x, y, z));
    }

    public static void applySparkleSync(final boolean fullChunk, final int dimension, final int chunkX,
            final int chunkZ, final boolean enabled, final int[] coordinates, final int[] tintCoordinates,
            final int[] seedCoordinates) {
        Minecraft.getMinecraft().func_152344_a(new Runnable() {
            @Override public void run() {
                applySparkleSyncOnClientThread(fullChunk, dimension, chunkX, chunkZ,
                        enabled, coordinates, tintCoordinates, seedCoordinates);
            }
        });
    }

    public static void applySync(
            final boolean fullChunk,
            final int dimension,
            final int chunkX,
            final int chunkZ,
            final boolean enabled,
            final int[] coordinates,
            final int[] tintCoordinates
    ) {
        Minecraft minecraft = Minecraft.getMinecraft();
        minecraft.func_152344_a(new Runnable() {
            @Override
            public void run() {
                applySyncOnClientThread(
                        fullChunk, dimension, chunkX, chunkZ, enabled, coordinates, tintCoordinates
                );
            }
        });
    }

    private static synchronized void applySyncOnClientThread(
            boolean fullChunk,
            int dimension,
            int chunkX,
            int chunkZ,
            boolean enabled,
            int[] coordinates,
            int[] tintCoordinates
    ) {
        regularState = applyState(regularState, fullChunk, dimension, chunkX, chunkZ,
                enabled, coordinates, tintCoordinates);
        markForRenderUpdate(dimension, fullChunk, chunkX, chunkZ, coordinates, tintCoordinates);
    }

    private static synchronized void applySparkleSyncOnClientThread(
            boolean fullChunk,
            int dimension,
            int chunkX,
            int chunkZ,
            boolean enabled,
            int[] coordinates,
            int[] tintCoordinates,
            int[] seedCoordinates
    ) {
        sparkleState = applyState(sparkleState, fullChunk, dimension, chunkX, chunkZ,
                enabled, coordinates, tintCoordinates);
        sparkleSeedState = applyState(sparkleSeedState, fullChunk, dimension, chunkX, chunkZ,
                enabled, null, seedCoordinates);
        markForRenderUpdate(dimension, fullChunk, chunkX, chunkZ, coordinates, tintCoordinates);
    }

    private static State applyState(
            State current,
            boolean fullChunk, int dimension, int chunkX, int chunkZ, boolean enabled,
            int[] coordinates, int[] tintCoordinates
    ) {
        Int2ObjectOpenHashMap<Long2ObjectOpenHashMap<HashSet3D>> allBlocks =
                new Int2ObjectOpenHashMap<Long2ObjectOpenHashMap<HashSet3D>>(current.blocks);
        Int2ObjectOpenHashMap<Long2ObjectOpenHashMap<Long2IntOpenHashMap>> allTints =
                new Int2ObjectOpenHashMap<Long2ObjectOpenHashMap<Long2IntOpenHashMap>>(current.tints);
        Long2ObjectOpenHashMap<HashSet3D> dimensionBlocks = allBlocks.get(dimension);
        if (dimensionBlocks == null) {
            dimensionBlocks = new Long2ObjectOpenHashMap<HashSet3D>();
        } else {
            dimensionBlocks = new Long2ObjectOpenHashMap<HashSet3D>(dimensionBlocks);
        }
        allBlocks.put(dimension, dimensionBlocks);

        long chunkKey = chunkKey(chunkX, chunkZ);
        if (fullChunk) {
            HashSet3D replacement = new HashSet3D();
            addCoordinates(replacement, coordinates, chunkX, chunkZ);
            if (replacement.isEmpty()) {
                dimensionBlocks.remove(chunkKey);
            } else {
                dimensionBlocks.put(chunkKey, replacement);
            }
        } else if (coordinates != null && coordinates.length >= 3) {
            int x = coordinates[0];
            int y = coordinates[1];
            int z = coordinates[2];
            HashSet3D chunkBlocks = dimensionBlocks.get(chunkKey);
            if (enabled) {
                if (chunkBlocks == null) {
                    chunkBlocks = new HashSet3D();
                } else {
                    chunkBlocks = copySet(chunkBlocks);
                }
                dimensionBlocks.put(chunkKey, chunkBlocks);
                chunkBlocks.add(x, y, z);
            } else if (chunkBlocks != null) {
                chunkBlocks = copySet(chunkBlocks);
                dimensionBlocks.put(chunkKey, chunkBlocks);
                chunkBlocks.remove(x, y, z);
                if (chunkBlocks.isEmpty()) {
                    dimensionBlocks.remove(chunkKey);
                }
            }
        }

        if (dimensionBlocks.isEmpty()) {
            allBlocks.remove(dimension);
        }
        applyTintSync(allTints, fullChunk, dimension, chunkKey, chunkX, chunkZ, tintCoordinates);
        return new State(allBlocks, allTints);
    }

    private static void applyTintSync(
            Int2ObjectOpenHashMap<Long2ObjectOpenHashMap<Long2IntOpenHashMap>> allTints,
            boolean fullChunk,
            int dimension,
            long chunkKey,
            int chunkX,
            int chunkZ,
            int[] tintCoordinates
    ) {
        Long2ObjectOpenHashMap<Long2IntOpenHashMap> dimensionTints = allTints.get(dimension);
        if (dimensionTints == null) {
            dimensionTints = new Long2ObjectOpenHashMap<Long2IntOpenHashMap>();
        } else {
            dimensionTints = new Long2ObjectOpenHashMap<Long2IntOpenHashMap>(dimensionTints);
        }
        allTints.put(dimension, dimensionTints);
        if (fullChunk) {
            Long2IntOpenHashMap replacement = newTintMap();
            addTintCoordinates(replacement, tintCoordinates, chunkX, chunkZ);
            if (replacement.isEmpty()) {
                dimensionTints.remove(chunkKey);
            } else {
                dimensionTints.put(chunkKey, replacement);
            }
        } else if (tintCoordinates != null && tintCoordinates.length >= 4) {
            int x = tintCoordinates[0];
            int y = tintCoordinates[1];
            int z = tintCoordinates[2];
            int color = tintCoordinates[3];
            Long2IntOpenHashMap chunkTints = dimensionTints.get(chunkKey);
            if (color >= 0) {
                if (chunkTints == null) {
                    chunkTints = newTintMap();
                } else {
                    chunkTints = copyTintMap(chunkTints);
                }
                dimensionTints.put(chunkKey, chunkTints);
                chunkTints.put(CoordinatePacker.pack(x, y, z), color & 0xFFFFFF);
            } else if (chunkTints != null) {
                chunkTints = copyTintMap(chunkTints);
                dimensionTints.put(chunkKey, chunkTints);
                chunkTints.remove(CoordinatePacker.pack(x, y, z));
                if (chunkTints.isEmpty()) {
                    dimensionTints.remove(chunkKey);
                }
            }
        }
        if (dimensionTints.isEmpty()) {
            allTints.remove(dimension);
        }
    }

    private static void addCoordinates(HashSet3D target, int[] coordinates, int chunkX, int chunkZ) {
        if (coordinates == null) {
            return;
        }
        for (int i = 0; i + 2 < coordinates.length; i += 3) {
            int x = coordinates[i];
            int y = coordinates[i + 1];
            int z = coordinates[i + 2];
            if (x >> 4 == chunkX && z >> 4 == chunkZ) {
                target.add(x, y, z);
            }
        }
    }

    private static void addTintCoordinates(
            Long2IntOpenHashMap target,
            int[] coordinates,
            int chunkX,
            int chunkZ
    ) {
        if (coordinates == null) {
            return;
        }
        for (int i = 0; i + 3 < coordinates.length; i += 4) {
            int x = coordinates[i];
            int y = coordinates[i + 1];
            int z = coordinates[i + 2];
            if (x >> 4 == chunkX && z >> 4 == chunkZ) {
                target.put(CoordinatePacker.pack(x, y, z), coordinates[i + 3] & 0xFFFFFF);
            }
        }
    }

    private static void markForRenderUpdate(
            int dimension,
            boolean fullChunk,
            int chunkX,
            int chunkZ,
            int[] coordinates,
            int[] tintCoordinates
    ) {
        World world = Minecraft.getMinecraft().theWorld;
        if (world == null || world.provider == null || world.provider.dimensionId != dimension) {
            return;
        }
        if (fullChunk) {
            world.markBlockRangeForRenderUpdate(
                    chunkX << 4, 0, chunkZ << 4,
                    (chunkX << 4) + 15, world.getHeight() - 1, (chunkZ << 4) + 15
            );
            return;
        }
        if (coordinates != null && coordinates.length >= 3) {
            world.markBlockForUpdate(coordinates[0], coordinates[1], coordinates[2]);
        } else if (tintCoordinates != null && tintCoordinates.length >= 4) {
            world.markBlockForUpdate(tintCoordinates[0], tintCoordinates[1], tintCoordinates[2]);
        }
    }

    private static long chunkKey(int chunkX, int chunkZ) {
        return ChunkCoordIntPair.chunkXZ2Int(chunkX, chunkZ);
    }

    private static Long2IntOpenHashMap newTintMap() {
        Long2IntOpenHashMap map = new Long2IntOpenHashMap();
        map.defaultReturnValue(NO_TINT);
        return map;
    }

    private static HashSet3D copySet(HashSet3D source) {
        HashSet3D copy = new HashSet3D();
        copy.addAll(source);
        return copy;
    }

    private static Long2IntOpenHashMap copyTintMap(Long2IntOpenHashMap source) {
        Long2IntOpenHashMap copy = new Long2IntOpenHashMap(source);
        copy.defaultReturnValue(NO_TINT);
        return copy;
    }

    private static final class State {
        static final State EMPTY = new State(
                new Int2ObjectOpenHashMap<Long2ObjectOpenHashMap<HashSet3D>>(),
                new Int2ObjectOpenHashMap<Long2ObjectOpenHashMap<Long2IntOpenHashMap>>()
        );

        final boolean hasBlocks;
        final Int2ObjectOpenHashMap<Long2ObjectOpenHashMap<HashSet3D>> blocks;
        final Int2ObjectOpenHashMap<Long2ObjectOpenHashMap<Long2IntOpenHashMap>> tints;

        State(
                Int2ObjectOpenHashMap<Long2ObjectOpenHashMap<HashSet3D>> blocks,
                Int2ObjectOpenHashMap<Long2ObjectOpenHashMap<Long2IntOpenHashMap>> tints
        ) {
            this.hasBlocks = !blocks.isEmpty();
            this.blocks = blocks;
            this.tints = tints;
        }
    }
}
