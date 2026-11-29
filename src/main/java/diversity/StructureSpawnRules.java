package diversity;

import com.voidsrift.riftflux.diversity.DiversityConfig;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraftforge.common.BiomeDictionary;

/** Shared terrain rules for Diversity's above-ground structures. */
public final class StructureSpawnRules {
    private StructureSpawnRules() {
    }

    public static boolean isDrySurfaceLocation(World world, int chunkX, int chunkZ) {
        if (world == null) {
            return false;
        }
        WorldChunkManager manager = world.getWorldChunkManager();
        if (manager == null) {
            return false;
        }
        int centerX = (chunkX << 4) + 8;
        int centerZ = (chunkZ << 4) + 8;
        if (!isDrySurfacePoint(world, manager, centerX, centerZ)) {
            return false;
        }
        for (int dx = -6; dx <= 6; dx += 12) {
            for (int dz = -6; dz <= 6; dz += 12) {
                if (!isDrySurfacePoint(world, manager, centerX + dx, centerZ + dz)) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean isDrySurfaceArea(World world, StructureBoundingBox boundingBox) {
        if (world == null || boundingBox == null) {
            return false;
        }
        WorldChunkManager manager = world.getWorldChunkManager();
        if (manager == null) {
            return false;
        }
        int width = Math.max(1, boundingBox.maxX - boundingBox.minX);
        int depth = Math.max(1, boundingBox.maxZ - boundingBox.minZ);
        for (int xIndex = 0; xIndex < 5; xIndex++) {
            int x = boundingBox.minX + width * xIndex / 4;
            for (int zIndex = 0; zIndex < 5; zIndex++) {
                int z = boundingBox.minZ + depth * zIndex / 4;
                if (!isDrySurfacePoint(world, manager, x, z)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Biome-only check for shallow underground caves, whose roofs reach the
     * sea floor. Terrain is not generated yet when a cave start is chosen, so
     * this samples cached biomes on a 24-block grid (finer than a cave radius) around the cave origin.
     */
    public static boolean isAwayFromWaterBiomes(World world, int centerX, int centerZ, int radius) {
        if (world == null) {
            return false;
        }
        WorldChunkManager manager = world.getWorldChunkManager();
        if (manager == null) {
            return false;
        }
        for (int dx = -radius; dx <= radius; dx += 24) {
            for (int dz = -radius; dz <= radius; dz += 24) {
                if (isWaterBiome(manager.getBiomeGenAt(centerX + dx, centerZ + dz))) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isDrySurfacePoint(World world, WorldChunkManager manager, int x, int z) {
        if (isWaterBiome(manager.getBiomeGenAt(x, z))) {
            return false;
        }
        return !DiversityConfig.structuresAvoidWater || !isWaterAtSurface(world, x, z);
    }

    /**
     * Reads only already-generated terrain. World#getHeightValue returns zero
     * for an unloaded chunk, so this check never forces neighboring chunk generation.
     */
    private static boolean isWaterAtSurface(World world, int x, int z) {
        int surfaceY = world.getHeightValue(x, z);
        if (surfaceY <= 0) {
            return false;
        }
        Block surfaceBlock = world.getBlock(x, surfaceY - 1, z);
        return surfaceBlock != null && surfaceBlock.getMaterial() == Material.water;
    }

    private static boolean isWaterBiome(BiomeGenBase biome) {
        return biome == null
                || biome == BiomeGenBase.ocean
                || biome == BiomeGenBase.deepOcean
                || biome == BiomeGenBase.river
                || biome == BiomeGenBase.frozenOcean
                || biome == BiomeGenBase.frozenRiver
                || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.WATER)
                || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.RIVER)
                || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.OCEAN);
    }
}
