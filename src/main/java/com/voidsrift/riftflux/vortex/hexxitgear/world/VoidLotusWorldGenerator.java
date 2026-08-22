package com.voidsrift.riftflux.vortex.hexxitgear.world;

import com.voidsrift.riftflux.util.ConfigResolver;
import com.voidsrift.riftflux.vortex.hexxitgear.HexxitGearContent;
import cpw.mods.fml.common.IWorldGenerator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;

import java.util.Random;

/** Generates Void Lotus on valid natural surfaces, with config-resolved filters. */
public final class VoidLotusWorldGenerator implements IWorldGenerator {
    private static final int ATTEMPTS_PER_CHUNK = 8;

    private final IntSet biomeWhitelist;
    private final IntSet biomeBlacklist;
    private final boolean hasBiomeWhitelist;
    private final IntSet dimensionWhitelist;
    private final IntSet dimensionBlacklist;
    private final boolean hasDimensionWhitelist;
    private final int rarity;

    public VoidLotusWorldGenerator(String[] biomeWhitelist, String[] biomeBlacklist,
                                   int[] dimensionWhitelist, int[] dimensionBlacklist, int rarity) {
        this.biomeWhitelist = resolveBiomeIds(biomeWhitelist);
        this.biomeBlacklist = resolveBiomeIds(biomeBlacklist);
        this.hasBiomeWhitelist = hasEntries(biomeWhitelist);
        this.dimensionWhitelist = new IntOpenHashSet(dimensionWhitelist == null ? new int[0] : dimensionWhitelist);
        this.dimensionBlacklist = new IntOpenHashSet(dimensionBlacklist == null ? new int[0] : dimensionBlacklist);
        this.hasDimensionWhitelist = dimensionWhitelist != null && dimensionWhitelist.length > 0;
        this.rarity = Math.max(1, rarity);
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        int dimension = world.provider.dimensionId;
        if (dimensionBlacklist.contains(dimension)
                || (hasDimensionWhitelist && !dimensionWhitelist.contains(dimension))
                || random.nextInt(rarity) != 0) {
            return;
        }
        for (int attempt = 0; attempt < ATTEMPTS_PER_CHUNK; ++attempt) {
            int x = chunkX * 16 + random.nextInt(16);
            int z = chunkZ * 16 + random.nextInt(16);
            BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
            if (!isBiomeAllowed(biome)) continue;
            int y = world.getPrecipitationHeight(x, z);
            if (y <= 0 || !world.isAirBlock(x, y, z)
                    || !HexxitGearContent.voidLotus.canPlaceBlockAt(world, x, y, z)) continue;
            world.setBlock(x, y, z, HexxitGearContent.voidLotus, 0, 2);
            return;
        }
    }

    private boolean isBiomeAllowed(BiomeGenBase biome) {
        return biome != null
                && !biomeBlacklist.contains(biome.biomeID)
                && (!hasBiomeWhitelist || biomeWhitelist.contains(biome.biomeID));
    }

    private static IntSet resolveBiomeIds(String[] entries) {
        IntSet ids = new IntOpenHashSet();
        if (!hasEntries(entries)) return ids;
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        if (biomes == null) return ids;
        for (BiomeGenBase biome : biomes) {
            if (biome == null) continue;
            for (String entry : entries) {
                if (ConfigResolver.matchesBiomeEntry(biome, entry)) {
                    ids.add(biome.biomeID);
                    break;
                }
            }
        }
        return ids;
    }

    private static boolean hasEntries(String[] entries) {
        if (entries == null) return false;
        for (String entry : entries) {
            if (entry != null && !entry.trim().isEmpty()) return true;
        }
        return false;
    }
}
