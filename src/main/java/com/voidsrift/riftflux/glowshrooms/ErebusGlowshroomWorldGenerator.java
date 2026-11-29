package com.voidsrift.riftflux.glowshrooms;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfigResolver;
import cpw.mods.fml.common.IWorldGenerator;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;

/**
 * Places single Erebus glowshrooms on the surface, replacing Recurrent Complex
 * one-block structures. All filters are resolved once at construction into
 * primitive arrays; generation does no string work and allocates nothing.
 */
final class ErebusGlowshroomWorldGenerator implements IWorldGenerator {
    /** Bounded downward scan through canopy and plants from the heightmap top. */
    private static final int MAX_SURFACE_SCAN = 12;

    private final Block glowshroom;
    private final int chunkChance;
    private final int attempts;
    /** Biome masks by biome ID; null whitelist allows all, null blacklist denies none. */
    private final boolean[] biomeWhitelist;
    private final boolean[] biomeBlacklist;
    private final int[] dimensionWhitelist;
    private final int[] dimensionBlacklist;

    ErebusGlowshroomWorldGenerator(Block glowshroom) {
        this.glowshroom = glowshroom;
        this.chunkChance = Math.max(1, ModConfig.erebusGlowshroomChunkChance);
        this.attempts = Math.max(1, ModConfig.erebusGlowshroomAttemptsPerChunk);
        this.biomeWhitelist = ConfigResolver.resolveBiomeMask(ModConfig.erebusGlowshroomBiomeWhitelist);
        this.biomeBlacklist = ConfigResolver.resolveBiomeMask(ModConfig.erebusGlowshroomBiomeBlacklist);
        this.dimensionWhitelist = ModConfig.erebusGlowshroomDimensionWhitelist;
        this.dimensionBlacklist = ModConfig.erebusGlowshroomDimensionBlacklist;
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        // Cheapest decisive checks first: chunk roll, dimension, then one cached biome lookup.
        if (this.chunkChance > 1 && random.nextInt(this.chunkChance) != 0) {
            return;
        }
        if (!this.isDimensionAllowed(world.provider.dimensionId)) {
            return;
        }
        // Vanilla +8 offset keeps placement inside the already-populated area (no cascading generation).
        int originX = (chunkX << 4) + 8;
        int originZ = (chunkZ << 4) + 8;
        if (!this.isBiomeAllowed(world.getBiomeGenForCoords(originX + 8, originZ + 8))) {
            return;
        }
        for (int attempt = this.attempts; attempt > 0; --attempt) {
            this.placeOnSurface(world, originX + random.nextInt(16), originZ + random.nextInt(16));
        }
    }

    private boolean isDimensionAllowed(int dimensionId) {
        if (contains(this.dimensionBlacklist, dimensionId)) {
            return false;
        }
        return this.dimensionWhitelist == null || this.dimensionWhitelist.length == 0
                || contains(this.dimensionWhitelist, dimensionId);
    }

    private boolean isBiomeAllowed(BiomeGenBase biome) {
        if (biome == null) {
            return false;
        }
        int id = biome.biomeID;
        if (this.biomeBlacklist != null && id < this.biomeBlacklist.length && this.biomeBlacklist[id]) {
            return false;
        }
        return this.biomeWhitelist == null || id < this.biomeWhitelist.length && this.biomeWhitelist[id];
    }

    /** Finds the first ground block under canopy and plants; places only on grass-type ground, never under liquid. */
    private void placeOnSurface(World world, int x, int z) {
        int top = world.getHeightValue(x, z);
        int lowest = Math.max(1, top - MAX_SURFACE_SCAN);
        for (int y = top; y >= lowest; --y) {
            Block block = world.getBlock(x, y, z);
            Material material = block.getMaterial();
            if (material == Material.air || material == Material.leaves || material == Material.plants
                    || material == Material.vine || material == Material.snow) {
                continue;
            }
            // Grass-type ground only: vanilla/modded grass, mycelium and Diversity fungal all use Material.grass.
            if (material == Material.grass && canReplace(world, x, y + 1, z)) {
                world.setBlock(x, y + 1, z, this.glowshroom, 0, 2);
            }
            return;
        }
    }

    /** Air, grass, flowers or snow layers; never liquids. */
    private static boolean canReplace(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        Material material = block.getMaterial();
        return material == Material.air || !material.isLiquid() && block.isReplaceable(world, x, y, z);
    }

    private static boolean contains(int[] values, int value) {
        if (values == null) {
            return false;
        }
        for (int candidate : values) {
            if (candidate == value) {
                return true;
            }
        }
        return false;
    }
}
