package com.voidsrift.riftflux.cardinal;

import java.util.Arrays;
import java.util.List;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager.BiomeEntry;

/** Restricts ordinary land picks before the backend runs its hills, shores, rivers and sub-biomes. */
final class CardinalBiomeLayer extends GenLayer {
    private final CardinalBiomeLayout layout;
    private final int blockShift;
    private final boolean[] replaceable;
    private final int[][] groupIds;
    private final int[][] groupWeights;

    static CardinalBiomeLayer create(long seed, GenLayer source, List<BiomeEntry>[] pools, int blockShift) {
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        boolean[] generated = new boolean[biomes.length];
        int[] weights = new int[biomes.length];
        for (List<BiomeEntry> pool : pools) {
            for (BiomeEntry entry : pool) {
                if (entry.itemWeight > 0) {
                    int id = entry.biome.biomeID;
                    weights[id] += entry.itemWeight;
                    generated[id] = true;
                }
            }
        }
        CardinalBiomeLayout layout = CardinalBiomeLayout.build(seed, generated);
        return layout == null ? null : new CardinalBiomeLayer(source, layout, blockShift, weights, biomes);
    }

    private CardinalBiomeLayer(GenLayer source, CardinalBiomeLayout layout, int blockShift, int[] weights,
            BiomeGenBase[] biomes) {
        super(9473L);
        parent = source;
        this.layout = layout;
        this.blockShift = blockShift;
        replaceable = new boolean[weights.length];
        for (int id = 0; id < weights.length; id++) {
            replaceable[id] = weights[id] > 0 && !isBiomeOceanic(id)
                    && !BiomeDictionary.isBiomeOfType(biomes[id], BiomeDictionary.Type.OCEAN);
        }
        groupIds = new int[layout.groupCount()][];
        groupWeights = new int[groupIds.length][];
        int[] ids = new int[weights.length];
        int[] cumulative = new int[weights.length];
        for (int group = 0; group < groupIds.length; group++) {
            int size = 0;
            int total = 0;
            for (int id = 0; id < weights.length; id++) {
                if (replaceable[id] && layout.admits(biomes[id], group)) {
                    ids[size] = id;
                    total += weights[id];
                    cumulative[size++] = total;
                }
            }
            groupIds[group] = Arrays.copyOf(ids, size);
            groupWeights[group] = Arrays.copyOf(cumulative, size);
        }
    }

    CardinalBiomeLayout layout() {
        return layout;
    }

    @Override
    public int[] getInts(int x, int z, int width, int depth) {
        int[] result = parent.getInts(x, z, width, depth);
        for (int dz = 0; dz < depth; dz++) {
            for (int dx = 0; dx < width; dx++) {
                int index = dx + dz * width;
                int id = result[index];
                if (id < 0 || id >= replaceable.length || !replaceable[id]) {
                    continue;
                }
                int cellX = x + dx;
                int cellZ = z + dz;
                int sector = layout.blendedSectorAt(cellX << blockShift, cellZ << blockShift);
                int group = sector < 0 ? -1 : layout.sectorGroup(sector);
                if (group < 0 || layout.admits(id, group)) {
                    continue;
                }
                int[] weights = groupWeights[group];
                if (weights.length != 0) {
                    initChunkSeed(cellX, cellZ);
                    int roll = 1 + nextInt(weights[weights.length - 1]);
                    int pick = Arrays.binarySearch(weights, roll);
                    result[index] = groupIds[group][pick < 0 ? -pick - 1 : pick];
                }
            }
        }
        return result;
    }
}
