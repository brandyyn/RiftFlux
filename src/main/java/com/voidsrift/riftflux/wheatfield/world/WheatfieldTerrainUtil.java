package com.voidsrift.riftflux.wheatfield.world;

import com.voidsrift.riftflux.wheatfield.WheatfieldContent;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.Chunk;

public final class WheatfieldTerrainUtil {
    private static final float PREDOMINANT_WHEATFIELD_THRESHOLD = 0.6F;

    private WheatfieldTerrainUtil() {
    }

    public static boolean isActive() {
        return WheatfieldContent.wheatfieldBiome != null;
    }

    public static int getWheatfieldBiomeId() {
        return isActive() ? WheatfieldContent.wheatfieldBiome.biomeID : -1;
    }

    public static boolean isWheatfieldBiome(int biomeId) {
        return isActive() && biomeId == WheatfieldContent.wheatfieldBiome.biomeID;
    }

    public static boolean isRiverBiome(int biomeId) {
        return biomeId == BiomeGenBase.river.biomeID || biomeId == BiomeGenBase.frozenRiver.biomeID;
    }

    public static boolean isWheatfieldBiome(BiomeGenBase biome) {
        return isActive() && biome == WheatfieldContent.wheatfieldBiome;
    }

    public static boolean chunkHasWheatfield(BiomeGenBase[] biomeArray) {
        if (!isActive() || biomeArray == null) {
            return false;
        }

        for (BiomeGenBase biome : biomeArray) {
            if (isWheatfieldBiome(biome)) {
                return true;
            }
        }
        return false;
    }

    public static boolean chunkHasWheatfield(byte[] biomeIdArray) {
        if (!isActive() || biomeIdArray == null) {
            return false;
        }

        int wheatfieldBiomeId = getWheatfieldBiomeId();
        for (byte biomeId : biomeIdArray) {
            if ((biomeId & 255) == wheatfieldBiomeId) {
                return true;
            }
        }
        return false;
    }

    public static boolean chunkHasWheatfield(World world, int chunkX, int chunkZ) {
        if (!isActive() || world == null) {
            return false;
        }

        // Populate/decorate events run after the chunk has been created. Reuse
        // its stored 16x16 biome IDs instead of rebuilding the biome GenLayer
        // for every decoration event (which can fire many times per chunk).
        // Structure-generation hooks can ask about a not-yet-loaded candidate
        // chunk, so never force-load one here; retain the generator fallback
        // for that boundary instead.
        if (!world.getChunkProvider().chunkExists(chunkX, chunkZ)) {
            return chunkHasWheatfield(loadChunkBiomes(world, chunkX, chunkZ));
        }
        Chunk chunk = world.getChunkFromChunkCoords(chunkX, chunkZ);
        return chunk != null && chunkHasWheatfield(chunk, world.getWorldChunkManager());
    }

    private static boolean chunkHasWheatfield(Chunk chunk, WorldChunkManager chunkManager) {
        // EndlessIDs replaces Chunk's vanilla byte biome array with a short
        // array and deliberately crashes getBiomeArray() callers. The
        // per-cell accessor is the supported vanilla boundary and is
        // overridden by EndlessIDs to read its expanded biome storage.
        for (int localZ = 0; localZ < 16; localZ++) {
            for (int localX = 0; localX < 16; localX++) {
                if (isWheatfieldBiome(chunk.getBiomeGenForWorldCoords(localX, localZ, chunkManager))) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean chunkIsPredominantlyWheatfield(BiomeGenBase[] biomeArray) {
        if (!isActive() || biomeArray == null || biomeArray.length == 0) {
            return false;
        }

        int wheatfieldColumns = 0;
        for (BiomeGenBase biome : biomeArray) {
            if (isWheatfieldBiome(biome)) {
                wheatfieldColumns++;
            }
        }

        return wheatfieldColumns >= Math.max(1, Math.round(biomeArray.length * PREDOMINANT_WHEATFIELD_THRESHOLD));
    }

    public static boolean chunkIsPredominantlyWheatfield(World world, int chunkX, int chunkZ) {
        return chunkIsPredominantlyWheatfield(loadChunkBiomes(world, chunkX, chunkZ));
    }

    public static BiomeGenBase[] loadChunkBiomes(World world, int chunkX, int chunkZ) {
        if (!isOverworld(world)) {
            return null;
        }

        int startX = chunkX << 4;
        int startZ = chunkZ << 4;
        return world.getWorldChunkManager().loadBlockGeneratorData(null, startX, startZ, 16, 16);
    }

    public static boolean isOverworld(World world) {
        if (!isActive() || world == null || world.provider == null || world.provider.dimensionId != 0) {
            return false;
        }
        return true;
    }
}
