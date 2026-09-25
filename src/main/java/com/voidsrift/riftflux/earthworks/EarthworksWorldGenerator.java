package com.voidsrift.riftflux.earthworks;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfigResolver;
import cpw.mods.fml.common.IWorldGenerator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;

public final class EarthworksWorldGenerator implements IWorldGenerator {
    private final IntSet dimensionWhitelist;
    private final IntSet dimensionBlacklist;
    private final IntSet biomeWhitelist;
    private final IntSet biomeBlacklist;
    private final boolean hasDimensionWhitelist;
    private final boolean hasBiomeWhitelist;

    public EarthworksWorldGenerator() {
        this.dimensionWhitelist = new IntOpenHashSet(
                ModConfig.earthworksDimensionWhitelist == null
                        ? new int[0]
                        : ModConfig.earthworksDimensionWhitelist);
        this.dimensionBlacklist = new IntOpenHashSet(
                ModConfig.earthworksDimensionBlacklist == null
                        ? new int[0]
                        : ModConfig.earthworksDimensionBlacklist);
        this.hasDimensionWhitelist = !this.dimensionWhitelist.isEmpty();
        this.biomeWhitelist = resolveBiomeIds(ModConfig.earthworksBiomeWhitelist);
        this.biomeBlacklist = resolveBiomeIds(ModConfig.earthworksBiomeBlacklist);
        this.hasBiomeWhitelist = hasEntries(ModConfig.earthworksBiomeWhitelist);
    }

    @Override
    public void generate(
            Random random,
            int chunkX,
            int chunkZ,
            World world,
            IChunkProvider chunkGenerator,
            IChunkProvider chunkProvider
    ) {
        if (world == null
                || world.provider == null
                || !isDimensionAllowed(world.provider.dimensionId)) {
            return;
        }

        generateVeins(
                random,
                chunkX,
                chunkZ,
                world,
                EarthworksContent.getBlock("block_chalk"),
                ModConfig.earthworksChalkSpawnRate,
                ModConfig.earthworksChalkMinSpawn,
                ModConfig.earthworksChalkMaxSpawn,
                ModConfig.earthworksChalkVeinSize
        );
        generateVeins(
                random,
                chunkX,
                chunkZ,
                world,
                EarthworksContent.getBlock("block_slate"),
                ModConfig.earthworksSlateSpawnRate,
                ModConfig.earthworksSlateMinSpawn,
                ModConfig.earthworksSlateMaxSpawn,
                ModConfig.earthworksSlateVeinSize
        );
        generateVeins(
                random,
                chunkX,
                chunkZ,
                world,
                EarthworksContent.getBlock("block_slate_green"),
                ModConfig.earthworksSlateSpawnRate,
                ModConfig.earthworksSlateMinSpawn,
                ModConfig.earthworksSlateMaxSpawn,
                ModConfig.earthworksSlateVeinSize
        );
        generateVeins(
                random,
                chunkX,
                chunkZ,
                world,
                EarthworksContent.getBlock("block_slate_purple"),
                ModConfig.earthworksSlateSpawnRate,
                ModConfig.earthworksSlateMinSpawn,
                ModConfig.earthworksSlateMaxSpawn,
                ModConfig.earthworksSlateVeinSize
        );
    }

    private boolean isDimensionAllowed(int dimensionId) {
        return !this.dimensionBlacklist.contains(dimensionId)
                && (!this.hasDimensionWhitelist || this.dimensionWhitelist.contains(dimensionId));
    }

    private boolean isBiomeAllowed(BiomeGenBase biome) {
        return biome != null
                && !this.biomeBlacklist.contains(biome.biomeID)
                && (!this.hasBiomeWhitelist || this.biomeWhitelist.contains(biome.biomeID));
    }

    private static IntSet resolveBiomeIds(String[] entries) {
        IntSet ids = new IntOpenHashSet();
        if (!hasEntries(entries)) {
            return ids;
        }
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        if (biomes == null) {
            return ids;
        }
        for (BiomeGenBase biome : biomes) {
            if (biome == null) {
                continue;
            }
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
        if (entries == null) {
            return false;
        }
        for (String entry : entries) {
            if (entry != null && !entry.trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private void generateVeins(
            Random random,
            int chunkX,
            int chunkZ,
            World world,
            Block block,
            int attempts,
            int minimumY,
            int maximumY,
            int veinSize
    ) {
        if (world == null || block == null || attempts <= 0 || veinSize <= 0) {
            return;
        }

        int actualHeight = world.getActualHeight();
        if (actualHeight <= 0) {
            return;
        }
        int minY = Math.max(0, Math.min(actualHeight - 1, Math.min(minimumY, maximumY)));
        int maxY = Math.max(0, Math.min(actualHeight - 1, Math.max(minimumY, maximumY)));
        if (maxY < minY) {
            return;
        }

        int yRange = maxY - minY + 1;
        for (int i = 0; i < attempts; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int y = minY + random.nextInt(yRange);
            int z = chunkZ * 16 + random.nextInt(16);
            if (!isBiomeAllowed(world.getBiomeGenForCoords(x, z))) {
                continue;
            }
            generateChunkLocalVein(random, world, chunkX, chunkZ, block, veinSize, x, y, z, actualHeight);
        }
    }

    /**
     * Vanilla's WorldGenMinable reads and writes every block in an ellipsoid,
     * including coordinates outside the chunk that invoked it.  This is the
     * same vein shape with its X/Z iteration clipped before any World access,
     * so an ore vein can never provide a neighboring chunk during generation.
     */
    private static void generateChunkLocalVein(
            Random random,
            World world,
            int chunkX,
            int chunkZ,
            Block ore,
            int numberOfBlocks,
            int originX,
            int originY,
            int originZ,
            int actualHeight) {
        float angle = random.nextFloat() * (float) Math.PI;
        double startX = (double) ((float) (originX + 8) + MathHelper.sin(angle) * (float) numberOfBlocks / 8.0F);
        double endX = (double) ((float) (originX + 8) - MathHelper.sin(angle) * (float) numberOfBlocks / 8.0F);
        double startZ = (double) ((float) (originZ + 8) + MathHelper.cos(angle) * (float) numberOfBlocks / 8.0F);
        double endZ = (double) ((float) (originZ + 8) - MathHelper.cos(angle) * (float) numberOfBlocks / 8.0F);
        double startY = (double) (originY + random.nextInt(3) - 2);
        double endY = (double) (originY + random.nextInt(3) - 2);

        int chunkMinX = chunkX << 4;
        int chunkMaxX = chunkMinX + 15;
        int chunkMinZ = chunkZ << 4;
        int chunkMaxZ = chunkMinZ + 15;
        for (int segment = 0; segment <= numberOfBlocks; ++segment) {
            double centerX = startX + (endX - startX) * (double) segment / (double) numberOfBlocks;
            double centerY = startY + (endY - startY) * (double) segment / (double) numberOfBlocks;
            double centerZ = startZ + (endZ - startZ) * (double) segment / (double) numberOfBlocks;
            double radiusRandom = random.nextDouble() * (double) numberOfBlocks / 16.0D;
            double radiusX = (double) (MathHelper.sin((float) segment * (float) Math.PI / (float) numberOfBlocks) + 1.0F) * radiusRandom + 1.0D;
            double radiusY = (double) (MathHelper.sin((float) segment * (float) Math.PI / (float) numberOfBlocks) + 1.0F) * radiusRandom + 1.0D;

            int minX = Math.max(chunkMinX, MathHelper.floor_double(centerX - radiusX / 2.0D));
            int maxX = Math.min(chunkMaxX, MathHelper.floor_double(centerX + radiusX / 2.0D));
            int minY = Math.max(0, MathHelper.floor_double(centerY - radiusY / 2.0D));
            int maxY = Math.min(actualHeight - 1, MathHelper.floor_double(centerY + radiusY / 2.0D));
            int minZ = Math.max(chunkMinZ, MathHelper.floor_double(centerZ - radiusX / 2.0D));
            int maxZ = Math.min(chunkMaxZ, MathHelper.floor_double(centerZ + radiusX / 2.0D));
            if (minX > maxX || minY > maxY || minZ > maxZ) {
                continue;
            }

            for (int x = minX; x <= maxX; ++x) {
                double normalizedX = ((double) x + 0.5D - centerX) / (radiusX / 2.0D);
                if (normalizedX * normalizedX >= 1.0D) {
                    continue;
                }
                for (int y = minY; y <= maxY; ++y) {
                    double normalizedY = ((double) y + 0.5D - centerY) / (radiusY / 2.0D);
                    if (normalizedX * normalizedX + normalizedY * normalizedY >= 1.0D) {
                        continue;
                    }
                    for (int z = minZ; z <= maxZ; ++z) {
                        double normalizedZ = ((double) z + 0.5D - centerZ) / (radiusX / 2.0D);
                        if (normalizedX * normalizedX + normalizedY * normalizedY + normalizedZ * normalizedZ < 1.0D
                                && world.getBlock(x, y, z).isReplaceableOreGen(world, x, y, z, Blocks.stone)) {
                            world.setBlock(x, y, z, ore, 0, 2);
                        }
                    }
                }
            }
        }
    }
}
