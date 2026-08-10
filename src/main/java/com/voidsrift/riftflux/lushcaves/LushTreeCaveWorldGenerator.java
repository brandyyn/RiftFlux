package com.voidsrift.riftflux.lushcaves;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfigResolver;
import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.registry.GameRegistry;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenBigTree;
import net.minecraft.world.gen.feature.WorldGenTrees;
import net.minecraft.world.gen.feature.WorldGenerator;

import java.util.Random;

/**
 * Minecraft 1.7.10 port of Actually Additions' overlapping-sphere lush cave idea.
 * Actually Additions-only crystal clusters and giant-chest loot are intentionally omitted.
 */
public final class LushTreeCaveWorldGenerator implements IWorldGenerator {
    private static final long CAVE_RANDOM_SALT = 0x969CE69DL;
    private static final int SAFE_REGION_SIZE = 32;
    private static final int TREE_REGION_INSET = 8;

    private final IntSet dimensionWhitelist;
    private final IntSet dimensionBlacklist;
    private final IntSet biomeWhitelist;
    private final IntSet biomeBlacklist;
    private final boolean hasDimensionWhitelist;
    private final boolean hasBiomeWhitelist;
    private final ConfiguredBlock[] wallBlocks;

    public LushTreeCaveWorldGenerator() {
        this.dimensionWhitelist = toIntSet(ModConfig.lushTreeCaveDimensionWhitelist);
        this.dimensionBlacklist = toIntSet(ModConfig.lushTreeCaveDimensionBlacklist);
        this.hasDimensionWhitelist = !this.dimensionWhitelist.isEmpty();

        this.biomeWhitelist = resolveBiomeIds(ModConfig.lushTreeCaveBiomeWhitelist);
        this.biomeBlacklist = resolveBiomeIds(ModConfig.lushTreeCaveBiomeBlacklist);
        this.hasBiomeWhitelist = hasEntries(ModConfig.lushTreeCaveBiomeWhitelist);
        this.wallBlocks = resolveWallBlocks(ModConfig.lushTreeCaveWallBlocks);
    }

    @Override
    public void generate(
            Random random,
            int chunkX,
            int chunkZ,
            World world,
            IChunkProvider chunkGenerator,
            IChunkProvider chunkProvider) {
        if (world == null
                || world.provider == null
                || !isDimensionAllowed(world.provider.dimensionId)
                || (!ModConfig.lushTreeCaveGenerateInFlatWorlds
                && world.getWorldInfo().getTerrainType() == WorldType.FLAT)) {
            return;
        }

        Random caveRandom = new Random(
                CAVE_RANDOM_SALT ^ world.getSeed() ^ ((long) chunkX * 29L + (long) chunkZ * 31L));
        if (caveRandom.nextInt(Math.max(1, ModConfig.lushTreeCaveChance)) != 0) {
            return;
        }

        int generationMinX = chunkX << 4;
        int generationMinZ = chunkZ << 4;
        int centerX = generationMinX + nextIntInclusive(random, 14, 17);
        int centerZ = generationMinZ + nextIntInclusive(random, 14, 17);
        BiomeGenBase biome = world.getBiomeGenForCoords(centerX, centerZ);
        if (!isBiomeAllowed(biome)) {
            return;
        }

        int minRadius = Math.min(ModConfig.lushTreeCaveMinSphereRadius, ModConfig.lushTreeCaveMaxSphereRadius);
        int maxRadius = Math.max(ModConfig.lushTreeCaveMinSphereRadius, ModConfig.lushTreeCaveMaxSphereRadius);
        int minY = Math.max(ModConfig.lushTreeCaveMinY, maxRadius + 3);
        int surfaceY = world.getTopSolidOrLiquidBlock(centerX, centerZ);
        int maxY = Math.min(
                Math.min(ModConfig.lushTreeCaveMaxY, world.getActualHeight() - maxRadius - 3),
                surfaceY - ModConfig.lushTreeCaveMinSurfaceClearance);
        if (maxY < minY) {
            return;
        }

        int centerY = nextIntInclusive(caveRandom, minY, maxY);
        Region sphereRegion = new Region(
                generationMinX,
                0,
                generationMinZ,
                generationMinX + SAFE_REGION_SIZE - 1,
                world.getActualHeight() - 1,
                generationMinZ + SAFE_REGION_SIZE - 1);
        Region treeRegion = sphereRegion.insetHorizontal(TREE_REGION_INSET);

        int minSpheres = Math.min(ModConfig.lushTreeCaveMinSpheres, ModConfig.lushTreeCaveMaxSpheres);
        int maxSpheres = Math.max(ModConfig.lushTreeCaveMinSpheres, ModConfig.lushTreeCaveMaxSpheres);
        int sphereCount = nextIntInclusive(caveRandom, minSpheres, maxSpheres);
        for (int i = 0; i < sphereCount; i++) {
            int radius = nextIntInclusive(caveRandom, minRadius, maxRadius);
            int sphereX = sphereRegion.clampX(centerX + caveRandom.nextInt(11) - 5, radius);
            int sphereY = sphereRegion.clampY(centerY + caveRandom.nextInt(7) - 3, radius);
            int sphereZ = sphereRegion.clampZ(centerZ + caveRandom.nextInt(11) - 5, radius);
            carveSphereWithGrassFloor(world, sphereX, sphereY, sphereZ, radius, sphereRegion);
        }

        placeWallBlocks(world, caveRandom, centerX, centerY, centerZ, maxRadius, sphereRegion);
        decorate(world, caveRandom, centerX, centerY, centerZ, maxRadius, treeRegion, sphereRegion);
    }

    private void carveSphereWithGrassFloor(
            World world,
            int centerX,
            int centerY,
            int centerZ,
            int radius,
            Region region) {
        int radiusSquared = radius * radius;
        for (int offsetX = -radius; offsetX < radius; offsetX++) {
            for (int offsetY = -radius; offsetY < radius; offsetY++) {
                for (int offsetZ = -radius; offsetZ < radius; offsetZ++) {
                    if (offsetX * offsetX + offsetY * offsetY + offsetZ * offsetZ >= radiusSquared) {
                        continue;
                    }
                    int x = centerX + offsetX;
                    int y = centerY + offsetY;
                    int z = centerZ + offsetZ;
                    if (region.contains(x, y, z) && !isIndestructible(world, x, y, z)) {
                        world.setBlockToAir(x, y, z);
                    }
                }
            }
        }

        for (int offsetX = -radius; offsetX < radius; offsetX++) {
            for (int offsetZ = -radius; offsetZ < radius; offsetZ++) {
                for (int offsetY = -radius; offsetY <= -3; offsetY++) {
                    int x = centerX + offsetX;
                    int y = centerY + offsetY;
                    int z = centerZ + offsetZ;
                    if (!region.contains(x, y, z)
                            || isIndestructible(world, x, y, z)
                            || isIndestructible(world, x, y + 1, z)) {
                        continue;
                    }
                    if (!world.isAirBlock(x, y, z) && world.isAirBlock(x, y + 1, z)) {
                        world.setBlock(x, y, z, Blocks.grass, 0, 2);
                    }
                }
            }
        }
    }

    private void decorate(
            World world,
            Random random,
            int centerX,
            int centerY,
            int centerZ,
            int maxRadius,
            Region treeRegion,
            Region sphereRegion) {
        int horizontalReach = maxRadius + 5;
        int verticalReach = maxRadius + 3;

        if (ModConfig.lushTreeCaveGenerateTrees && ModConfig.lushTreeCaveDecorationAttempts > 0) {
            LongArrayList treeFloors = collectGrassFloors(
                    world, centerX, centerY, centerZ, horizontalReach, verticalReach, treeRegion);
            for (int i = 0; i < ModConfig.lushTreeCaveDecorationAttempts && !treeFloors.isEmpty(); i++) {
                long packed = treeFloors.getLong(random.nextInt(treeFloors.size()));
                createRandomTree(random).generate(
                        world, random, unpackX(packed), unpackY(packed) + 1, unpackZ(packed));
            }
        }

        if (ModConfig.lushTreeCaveGenerateVegetation && ModConfig.lushTreeCaveFoliageAttempts > 0) {
            Region foliageRegion = sphereRegion.insetHorizontal(4);
            LongArrayList foliageFloors = collectGrassFloors(
                    world, centerX, centerY, centerZ, horizontalReach, verticalReach, foliageRegion);
            for (int i = 0; i < ModConfig.lushTreeCaveFoliageAttempts && !foliageFloors.isEmpty(); i++) {
                long packed = foliageFloors.getLong(random.nextInt(foliageFloors.size()));
                int x = unpackX(packed);
                int y = unpackY(packed);
                int z = unpackZ(packed);
                if (world.isAirBlock(x, y + 1, z)) {
                    Blocks.grass.func_149853_b(world, random, x, y, z);
                }
            }
        }
    }

    private static LongArrayList collectGrassFloors(
            World world,
            int centerX,
            int centerY,
            int centerZ,
            int horizontalReach,
            int verticalReach,
            Region region) {
        LongArrayList grassFloors = new LongArrayList();
        for (int x = centerX - horizontalReach; x <= centerX + horizontalReach; x++) {
            for (int y = centerY - verticalReach; y <= centerY + verticalReach; y++) {
                for (int z = centerZ - horizontalReach; z <= centerZ + horizontalReach; z++) {
                    if (region.contains(x, y, z)
                            && world.getBlock(x, y, z) == Blocks.grass
                            && world.isAirBlock(x, y + 1, z)) {
                        grassFloors.add(packPosition(x, y, z));
                    }
                }
            }
        }
        return grassFloors;
    }

    private void placeWallBlocks(
            World world,
            Random random,
            int centerX,
            int centerY,
            int centerZ,
            int maxRadius,
            Region region) {
        if (ModConfig.lushTreeCaveWallBlocksPerCave <= 0 || this.wallBlocks.length == 0) {
            return;
        }

        int horizontalReach = maxRadius + 5;
        int verticalReach = maxRadius + 3;
        LongArrayList wallDecorations = new LongArrayList();
        for (int x = centerX - horizontalReach; x <= centerX + horizontalReach; x++) {
            for (int y = centerY - verticalReach; y <= centerY + verticalReach; y++) {
                for (int z = centerZ - horizontalReach; z <= centerZ + horizontalReach; z++) {
                    if (!region.contains(x, y, z)
                            || !world.isAirBlock(x, y, z)
                            || !hasWallOrCeilingSupport(world, x, y, z)) {
                        continue;
                    }
                    wallDecorations.add(packPosition(x, y, z));
                }
            }
        }

        int amount = Math.min(ModConfig.lushTreeCaveWallBlocksPerCave, wallDecorations.size());
        for (int i = 0; i < amount; i++) {
            int index = random.nextInt(wallDecorations.size());
            long packed = wallDecorations.removeLong(index);
            ConfiguredBlock configured = this.wallBlocks[random.nextInt(this.wallBlocks.length)];
            world.setBlock(
                    unpackX(packed),
                    unpackY(packed),
                    unpackZ(packed),
                    configured.block,
                    configured.metadata,
                    2);
        }
    }

    private static boolean hasWallOrCeilingSupport(World world, int x, int y, int z) {
        return isSolidSupport(world, x + 1, y, z)
                || isSolidSupport(world, x - 1, y, z)
                || isSolidSupport(world, x, y + 1, z)
                || isSolidSupport(world, x, y, z + 1)
                || isSolidSupport(world, x, y, z - 1);
    }

    private static boolean isSolidSupport(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        return block != null && !block.isAir(world, x, y, z) && block.getMaterial().isSolid();
    }

    private static WorldGenerator createRandomTree(Random random) {
        return random.nextInt(3) == 0 ? new WorldGenBigTree(false) : new WorldGenTrees(false);
    }

    private static boolean isIndestructible(World world, int x, int y, int z) {
        // 1.7.10 has no ILootContainer marker. Protect every tile entity at this carving boundary.
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile != null) {
            return true;
        }

        Block block = world.getBlock(x, y, z);
        if (block == null) {
            return true;
        }
        if (block == Blocks.log || block == Blocks.log2 || block == Blocks.leaves
                || block == Blocks.leaves2 || block == Blocks.tallgrass) {
            return true;
        }
        return !block.isAir(world, x, y, z) && block.getHarvestLevel(world.getBlockMetadata(x, y, z)) < 0;
    }

    private boolean isDimensionAllowed(int dimensionId) {
        return !this.dimensionBlacklist.contains(dimensionId)
                && (!this.hasDimensionWhitelist || this.dimensionWhitelist.contains(dimensionId));
    }

    private boolean isBiomeAllowed(BiomeGenBase biome) {
        if (biome == null || this.biomeBlacklist.contains(biome.biomeID)) {
            return false;
        }
        return !this.hasBiomeWhitelist || this.biomeWhitelist.contains(biome.biomeID);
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

    private static ConfiguredBlock[] resolveWallBlocks(String[] entries) {
        if (!hasEntries(entries)) {
            return new ConfiguredBlock[0];
        }

        ConfiguredBlock[] resolved = new ConfiguredBlock[entries.length];
        int count = 0;
        for (String entry : entries) {
            ConfiguredBlock configured = resolveWallBlock(entry);
            if (configured != null) {
                resolved[count++] = configured;
            }
        }
        if (count == resolved.length) {
            return resolved;
        }

        ConfiguredBlock[] trimmed = new ConfiguredBlock[count];
        System.arraycopy(resolved, 0, trimmed, 0, count);
        return trimmed;
    }

    private static ConfiguredBlock resolveWallBlock(String entry) {
        if (entry == null) {
            return null;
        }
        String trimmed = entry.trim();
        int namespaceSeparator = trimmed.indexOf(':');
        if (namespaceSeparator <= 0 || namespaceSeparator >= trimmed.length() - 1) {
            logInvalidWallBlock(entry, "expected modid:block[:metadata]");
            return null;
        }

        String modId = trimmed.substring(0, namespaceSeparator);
        String blockName = trimmed.substring(namespaceSeparator + 1);
        int metadata = 0;
        int metadataSeparator = blockName.lastIndexOf(':');
        if (metadataSeparator >= 0) {
            String metadataToken = blockName.substring(metadataSeparator + 1);
            blockName = blockName.substring(0, metadataSeparator);
            try {
                metadata = Integer.parseInt(metadataToken);
            } catch (NumberFormatException ignored) {
                logInvalidWallBlock(entry, "metadata must be an integer from 0 to 15");
                return null;
            }
            if (metadata < 0 || metadata > 15) {
                logInvalidWallBlock(entry, "metadata must be from 0 to 15");
                return null;
            }
        }

        Block block = GameRegistry.findBlock(modId, blockName);
        if (block == null || block == Blocks.air) {
            logInvalidWallBlock(entry, "block is not registered");
            return null;
        }
        return new ConfiguredBlock(block, metadata);
    }

    private static void logInvalidWallBlock(String entry, String reason) {
        FMLLog.warning("[RiftFlux] Ignoring lush tree cave WallBlocks entry '%s': %s.", entry, reason);
    }

    private static IntSet toIntSet(int[] values) {
        return values == null ? new IntOpenHashSet() : new IntOpenHashSet(values);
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

    private static int nextIntInclusive(Random random, int min, int max) {
        return min + random.nextInt(max - min + 1);
    }

    private static long packPosition(int x, int y, int z) {
        return ((long) x & 0x3FFFFFFL) << 38
                | ((long) z & 0x3FFFFFFL) << 12
                | (long) y & 0xFFFL;
    }

    private static int unpackX(long packed) {
        return (int) (packed >> 38);
    }

    private static int unpackY(long packed) {
        return (int) (packed & 0xFFFL);
    }

    private static int unpackZ(long packed) {
        return (int) (packed << 26 >> 38);
    }

    private static final class Region {
        private final int minX;
        private final int minY;
        private final int minZ;
        private final int maxX;
        private final int maxY;
        private final int maxZ;

        private Region(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
            this.minX = minX;
            this.minY = minY;
            this.minZ = minZ;
            this.maxX = maxX;
            this.maxY = maxY;
            this.maxZ = maxZ;
        }

        private Region insetHorizontal(int amount) {
            return new Region(
                    this.minX + amount,
                    this.minY,
                    this.minZ + amount,
                    this.maxX - amount,
                    this.maxY,
                    this.maxZ - amount);
        }

        private int clampX(int center, int radius) {
            return clamp(center, this.minX + radius, this.maxX - radius + 1);
        }

        private int clampY(int center, int radius) {
            return clamp(center, this.minY + radius, this.maxY - radius + 1);
        }

        private int clampZ(int center, int radius) {
            return clamp(center, this.minZ + radius, this.maxZ - radius + 1);
        }

        private boolean contains(int x, int y, int z) {
            return x >= this.minX && x <= this.maxX
                    && y >= this.minY && y <= this.maxY
                    && z >= this.minZ && z <= this.maxZ;
        }

        private static int clamp(int value, int min, int max) {
            return Math.max(min, Math.min(max, value));
        }
    }

    private static final class ConfiguredBlock {
        private final Block block;
        private final int metadata;

        private ConfiguredBlock(Block block, int metadata) {
            this.block = block;
            this.metadata = metadata;
        }
    }
}
