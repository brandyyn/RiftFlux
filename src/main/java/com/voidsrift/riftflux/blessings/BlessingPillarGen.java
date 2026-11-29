package com.voidsrift.riftflux.blessings;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfigResolver;
import cpw.mods.fml.common.IWorldGenerator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

public class BlessingPillarGen implements IWorldGenerator {
    private static final int CHUNK_BORDER = 1;
    private static final int CHUNK_SAFE_SPAN = 16 - CHUNK_BORDER * 2;
    private static final int ATTEMPTS_PER_PILLAR = 24;
    private static final int UNDERGROUND_SEARCH_TRIES = 10;

    private final IntSet biomeWhitelist = new IntOpenHashSet();
    private final IntSet biomeBlacklist = new IntOpenHashSet();
    private final boolean hasBiomeWhitelist;

    public BlessingPillarGen() {
        boolean hasNameWhitelist = hasEntries(ModConfig.alienArtifactBiomeNameWhitelist);
        boolean hasTypeWhitelist = hasEntries(ModConfig.alienArtifactBiomeTypeWhitelist);
        this.hasBiomeWhitelist = hasNameWhitelist || hasTypeWhitelist;
        resolveBiomeIds(
                this.biomeWhitelist,
                ModConfig.alienArtifactBiomeNameWhitelist,
                ModConfig.alienArtifactBiomeTypeWhitelist
        );
        resolveBiomeIds(
                this.biomeBlacklist,
                ModConfig.alienArtifactBiomeNameBlacklist,
                ModConfig.alienArtifactBiomeTypeBlacklist
        );
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        if (world == null || world.provider == null) {
            return;
        }
        if (!ModConfig.blessingsEnabled || !ModConfig.blessingsPillarGenEnabled) {
            return;
        }
        if (world.provider.dimensionId != 0) {
            return;
        }
        if (ModConfig.blessingsPillarGenChance <= 0) {
            return;
        }
        if (random.nextInt(ModConfig.blessingsPillarGenChance) != 0) {
            return;
        }

        Block pillar = BlessingContent.blessingPillar;
        if (pillar == null) {
            return;
        }

        int originX = chunkX * 16;
        int originZ = chunkZ * 16;
        int configuredMinY = Math.min(ModConfig.alienArtifactMinYLevel, ModConfig.alienArtifactMaxYLevel);
        int configuredMaxY = Math.max(ModConfig.alienArtifactMinYLevel, ModConfig.alienArtifactMaxYLevel);
        int minY = Math.max(1, configuredMinY);
        int maxY = Math.min(world.getActualHeight() - 2, configuredMaxY);
        if (maxY < minY) {
            return;
        }

        for (int attempt = 0; attempt < ATTEMPTS_PER_PILLAR; attempt++) {
            int x = originX + CHUNK_BORDER + random.nextInt(CHUNK_SAFE_SPAN);
            int z = originZ + CHUNK_BORDER + random.nextInt(CHUNK_SAFE_SPAN);
            if (!isBiomeAllowed(world.getBiomeGenForCoords(x, z))) {
                continue;
            }
            int y = random.nextBoolean()
                    ? findSurfacePlacementY(world, x, z, minY, maxY)
                    : findUndergroundPlacementY(world, random, x, z, minY, maxY);
            if (y < minY) {
                y = findSurfacePlacementY(world, x, z, minY, maxY);
            }
            if (y < minY) {
                y = findUndergroundPlacementY(world, random, x, z, minY, maxY);
            }
            if (y < minY || !canPlacePillarAt(world, pillar, x, y, z)) {
                continue;
            }

            world.setBlock(x, y, z, pillar, 0, 2);
            world.setBlock(x, y + 1, z, pillar, 1, 2);
            if (ModConfig.alienArtifactRandomGlintColors) {
                // 0-15 are rune colours; 16 keeps the original purple.
                net.minecraft.tileentity.TileEntity te = world.getTileEntity(x, y, z);
                if (te instanceof TileEntityBlessingPillar) {
                    ((TileEntityBlessingPillar) te).initGlint(random.nextInt(17));
                }
            }
            return;
        }
    }

    private static int findSurfacePlacementY(World world, int x, int z, int minY, int maxY) {
        int y = world.getHeightValue(x, z) - 1;
        int artifactY = y + 1;
        return artifactY >= minY && artifactY <= maxY ? artifactY : -1;
    }

    private static int findUndergroundPlacementY(World world, Random random, int x, int z, int minY, int maxY) {
        int surfaceArtifactY = world.getHeightValue(x, z);
        int undergroundMaxY = Math.min(maxY, surfaceArtifactY - 2);
        if (undergroundMaxY < minY) {
            return -1;
        }
        for (int i = 0; i < UNDERGROUND_SEARCH_TRIES; i++) {
            int y = minY + random.nextInt(undergroundMaxY - minY + 1);
            if (world.canBlockSeeTheSky(x, y, z)) {
                continue;
            }
            if (canPlacePillarAt(world, BlessingContent.blessingPillar, x, y, z)) {
                return y;
            }
        }
        return -1;
    }

    private static boolean canPlacePillarAt(World world, Block pillar, int x, int y, int z) {
        if (world == null || pillar == null || y <= 0 || isBlockedHeight(y) || world.isAirBlock(x, y - 1, z)) {
            return false;
        }
        Block ground = world.getBlock(x, y - 1, z);
        if (ground == null
                || ground.isReplaceable(world, x, y - 1, z)
                || ground == Blocks.leaves
                || ground == Blocks.leaves2
                || !world.isSideSolid(x, y - 1, z, ForgeDirection.UP)) {
            return false;
        }
        if (!world.isAirBlock(x, y, z) || !world.isAirBlock(x, y + 1, z)) {
            return false;
        }
        return pillar.canPlaceBlockAt(world, x, y, z);
    }

    private static boolean isBlockedHeight(int y) {
        int[] range = ModConfig.blessingsPillarGenBlockedYRange;
        if (range == null || range.length < 2) {
            return false;
        }
        int min = Math.min(range[0], range[1]);
        int max = Math.max(range[0], range[1]);
        return y >= min && y <= max;
    }

    private boolean isBiomeAllowed(BiomeGenBase biome) {
        if (biome == null || this.biomeBlacklist.contains(biome.biomeID)) {
            return false;
        }
        return !this.hasBiomeWhitelist || this.biomeWhitelist.contains(biome.biomeID);
    }

    private static void resolveBiomeIds(IntSet resolved, String[] biomeNames, String[] biomeTypes) {
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        if (biomes == null) {
            return;
        }
        for (BiomeGenBase biome : biomes) {
            if (biome != null && (matchesBiomeName(biome, biomeNames) || matchesBiomeType(biome, biomeTypes))) {
                resolved.add(biome.biomeID);
            }
        }
    }

    private static boolean matchesBiomeName(BiomeGenBase biome, String[] entries) {
        if (!hasEntries(entries)) {
            return false;
        }
        String normalizedBiomeName = ConfigResolver.normalizeToken(biome.biomeName);
        for (String entry : entries) {
            if (entry != null && normalizedBiomeName.equals(ConfigResolver.normalizeToken(entry))) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesBiomeType(BiomeGenBase biome, String[] entries) {
        if (!hasEntries(entries)) {
            return false;
        }
        for (String entry : entries) {
            if (entry == null) {
                continue;
            }
            String typeName = entry.trim();
            if (typeName.regionMatches(true, 0, "type:", 0, 5)) {
                typeName = typeName.substring(5).trim();
            }
            for (BiomeDictionary.Type type : BiomeDictionary.getTypesForBiome(biome)) {
                if (type.name().equalsIgnoreCase(typeName)) {
                    return true;
                }
            }
        }
        return false;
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
}
