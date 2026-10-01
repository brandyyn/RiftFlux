package com.voidsrift.riftflux.lushcaves;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.terramine.TerrariaContent;
import com.voidsrift.riftflux.terramine.TileEntityTerraMineWoodChest;
import com.voidsrift.riftflux.terraarts.TerraArtsChestDimensionSettings;
import com.voidsrift.riftflux.terraarts.TerraArtsChestLoot;
import com.voidsrift.riftflux.util.ConfigResolver;
import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.registry.GameRegistry;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenBigTree;
import net.minecraft.world.gen.feature.WorldGenTrees;
import net.minecraft.world.gen.feature.WorldGenerator;
import terraWorld.terraArts.Common.Registry.ItemRegistry;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;
import terraWorld.terraArts.Utils.TAConfig;

import java.util.Random;

/**
 * Minecraft 1.7.10 port of Actually Additions' overlapping-sphere lush cave idea.
 * Actually Additions-only crystal clusters and giant-chest loot are intentionally omitted.
 */
public final class LushTreeCaveWorldGenerator implements IWorldGenerator {
    private static final long CAVE_RANDOM_SALT = 0x969CE69DL;
    private static final int SAFE_REGION_SIZE = 32;
    private static final int TREE_REGION_INSET = 8;
    private static final int[][] ADJACENT_OFFSETS = {
            {1, 0, 0}, {-1, 0, 0},
            {0, 1, 0}, {0, -1, 0},
            {0, 0, 1}, {0, 0, -1}
    };
    private static final IntSet PROTECTED_WALL_STATES = new IntOpenHashSet();

    private final IntSet dimensionWhitelist;
    private final IntSet dimensionBlacklist;
    private final IntSet biomeWhitelist;
    private final IntSet biomeBlacklist;
    private final boolean hasDimensionWhitelist;
    private final boolean hasBiomeWhitelist;
    private final Int2ObjectMap<HeightRange> dimensionHeightRanges;
    private final ConfiguredBlock[] wallBlocks;

    public LushTreeCaveWorldGenerator() {
        this.dimensionWhitelist = toIntSet(ModConfig.lushTreeCaveDimensionWhitelist);
        this.dimensionBlacklist = toIntSet(ModConfig.lushTreeCaveDimensionBlacklist);
        this.hasDimensionWhitelist = !this.dimensionWhitelist.isEmpty();

        this.biomeWhitelist = resolveBiomeIds(ModConfig.lushTreeCaveBiomeWhitelist);
        this.biomeBlacklist = resolveBiomeIds(ModConfig.lushTreeCaveBiomeBlacklist);
        this.hasBiomeWhitelist = hasEntries(ModConfig.lushTreeCaveBiomeWhitelist);
        this.dimensionHeightRanges = parseDimensionHeightRanges(ModConfig.lushTreeCaveDimensionHeightRanges);
        this.wallBlocks = resolveWallBlocks(ModConfig.lushTreeCaveWallBlocks);
        for (ConfiguredBlock configured : this.wallBlocks) {
            PROTECTED_WALL_STATES.add(packBlockState(configured.block, configured.metadata));
        }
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
        HeightRange dimensionHeightRange = this.dimensionHeightRanges.get(world.provider.dimensionId);
        int configuredMinY = dimensionHeightRange == null
                ? ModConfig.lushTreeCaveMinY
                : dimensionHeightRange.minY;
        int configuredMaxY = dimensionHeightRange == null
                ? ModConfig.lushTreeCaveMaxY
                : dimensionHeightRange.maxY;
        int minY = Math.max(configuredMinY, maxRadius + 3);
        int surfaceY = getLoadedTopSolidOrLiquidBlock(world, centerX, centerZ);
        if (surfaceY <= 0) {
            return;
        }
        int maxY = Math.min(
                Math.min(configuredMaxY, world.getActualHeight() - maxRadius - 3),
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
        decorate(world, caveRandom, centerX, centerY, centerZ, maxRadius, treeRegion, sphereRegion, chunkX, chunkZ);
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
                    if (region.contains(x, y, z)
                            && isLoadedBlock(world, x, y, z)
                            && !isIndestructible(world, x, y, z)) {
                        // Flag 2 updates the chunk/render state without
                        // notifying six neighbors.  setBlockToAir uses flag
                        // 3 and can recursively load an edge neighbor.
                        world.setBlock(x, y, z, Blocks.air, 0, 2);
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
                            || !isLoadedBlock(world, x, y, z)
                            || !isLoadedBlock(world, x, y + 1, z)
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
            Region sphereRegion,
            int chunkX,
            int chunkZ) {
        int horizontalReach = maxRadius + 5;
        int verticalReach = maxRadius + 3;

        if (ModConfig.lushTreeCaveGenerateTrees && ModConfig.lushTreeCaveDecorationAttempts > 0) {
            LongArrayList treeFloors = collectGrassFloors(
                    world, centerX, centerY, centerZ, horizontalReach, verticalReach, treeRegion);
            for (int i = 0; i < ModConfig.lushTreeCaveDecorationAttempts && !treeFloors.isEmpty(); i++) {
                long packed = treeFloors.getLong(random.nextInt(treeFloors.size()));
                int treeX = unpackX(packed);
                int treeY = unpackY(packed) + 1;
                int treeZ = unpackZ(packed);
                // Vanilla tree/leaf generators can probe several blocks
                // horizontally (and use neighbor-notifying writes).
                // Only invoke them when that complete radius is already
                // loaded; otherwise their World access would cascade.
                if (hasLoadedHorizontalArea(world, treeX, treeZ, 8)) {
                    createRandomTree(random).generate(world, random, treeX, treeY, treeZ);
                }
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
                // Bonemeal can wander up to eight blocks from its origin.
                if (hasLoadedHorizontalArea(world, x, z, 8) && world.isAirBlock(x, y + 1, z)) {
                    Blocks.grass.func_149853_b(world, random, x, y, z);
                }
            }
        }

        placeWoodChest(
                world,
                random,
                centerX,
                centerY,
                centerZ,
                horizontalReach,
                verticalReach,
                sphereRegion,
                chunkX,
                chunkZ);
    }

    /**
     * Places one fixed-tier TerraMine wooden chest after cave decoration. The
     * floor scan keeps it on grass and avoids tree/vegetation blocks already
     * generated in the cave.
     */
    private static void placeWoodChest(
            World world,
            Random random,
            int centerX,
            int centerY,
            int centerZ,
            int horizontalReach,
            int verticalReach,
            Region region,
            int chunkX,
            int chunkZ) {
        if (!ModConfig.enableTerraArtsModule
                || !ModConfig.enableTerraModule
                || world.provider == null
                || !TAConfig.isChestDimensionAllowed(world.provider.dimensionId)
                || ModConfig.lushTreeCaveWoodChestChance <= 0.0F
                || (ModConfig.lushTreeCaveWoodChestChance < 1.0F
                && random.nextFloat() >= ModConfig.lushTreeCaveWoodChestChance)) {
            return;
        }

        Block chestBlock = TerrariaContent.getTerraArtsChestBlock(0);
        if (chestBlock == null) {
            return;
        }

        TerraArtsChestDimensionSettings dimensionSettings =
                TAConfig.getChestDimensionSettings(world.provider.dimensionId);
        int configuredWoodMinY = dimensionSettings == null
                ? TAConfig.woodChestMinY
                : dimensionSettings.woodMinY;
        int configuredWoodMaxY = dimensionSettings == null
                ? TAConfig.woodChestMaxY
                : dimensionSettings.woodMaxY;
        int minChestY = Math.min(configuredWoodMinY, configuredWoodMaxY);
        int maxChestY = Math.max(configuredWoodMinY, configuredWoodMaxY);
        int minFloorY = Math.max(0, minChestY - 1);
        int maxFloorY = Math.min(world.getActualHeight() - 2, maxChestY - 1);
        if (maxFloorY < minFloorY) {
            return;
        }

        // Cave carving intentionally spans 32x32 blocks, but this chest is a
        // single-block feature. Restrict its candidate scan to the chunk that
        // owns this generator invocation so it cannot load a neighbor.
        int chunkMinX = chunkX << 4;
        int chunkMinZ = chunkZ << 4;
        Region chestRegion = new Region(
                chunkMinX,
                region.minY,
                chunkMinZ,
                chunkMinX + 15,
                region.maxY,
                chunkMinZ + 15).insetHorizontal(2);
        LongArrayList grassFloors = collectGrassFloors(
                world,
                centerX,
                centerY,
                centerZ,
                horizontalReach,
                verticalReach,
                chestRegion,
                minFloorY,
                maxFloorY);
        while (!grassFloors.isEmpty()) {
            long packed = removeRandom(grassFloors, random);
            int x = unpackX(packed);
            int y = unpackY(packed);
            int z = unpackZ(packed);
            int chestY = y + 1;
            if (chestY < minChestY || chestY > maxChestY) {
                continue;
            }
            if (!world.isAirBlock(x, y + 1, z)
                    || !world.isAirBlock(x, y + 2, z)
                    || world.getBlock(x, y, z) != Blocks.grass) {
                continue;
            }

            world.setBlock(x, chestY, z, chestBlock, random.nextInt(4), 2);
            TileEntity tile = world.getTileEntity(x, chestY, z);
            TileEntityTAChest chest;
            if (tile instanceof TileEntityTAChest) {
                chest = (TileEntityTAChest) tile;
            } else {
                chest = new TileEntityTerraMineWoodChest();
                chest.xCoord = x;
                chest.yCoord = chestY;
                chest.zCoord = z;
                world.setTileEntity(x, chestY, z, chest);
            }

            chest.rarity = 0;
            com.voidsrift.riftflux.terraarts.TerraArtsChestNaturalTint.apply(random, chest);
            TerraArtsChestLoot.populate(random, chest, 0);
            if (TerraArtsChestLoot.guaranteesTierItem()) {
                ItemStack artifact = TerraArtsChestLoot.chooseTerraArtsItem(random, 0);
                if (artifact != null) {
                    chest.setInventorySlotContents(0, artifact);
                }
            }
            if (ItemRegistry.key != null
                    && random.nextFloat() < TAConfig.keyChance) {
                chest.setInventorySlotContents(1, new ItemStack(ItemRegistry.key, 1, 1));
            }
            chest.initChest();
            chest.onPlaced();
            if (TAConfig.showGenerationInformation) {
                FMLLog.info(
                        "[TerraArts] Generated wooden lush cave chest at %d,%d,%d rarity=0",
                        x,
                        chestY,
                        z);
            }
            return;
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
        return collectGrassFloors(
                world,
                centerX,
                centerY,
                centerZ,
                horizontalReach,
                verticalReach,
                region,
                Integer.MIN_VALUE,
                Integer.MAX_VALUE);
    }

    /**
     * Collects grass floors, optionally restricting the vertical scan.  Chest
     * placement only needs floors whose block above lies in the configured
     * chest range; avoiding unrelated Y levels removes most of that scan for
     * caves whose center is far from the configured range.
     */
    private static LongArrayList collectGrassFloors(
            World world,
            int centerX,
            int centerY,
            int centerZ,
            int horizontalReach,
            int verticalReach,
            Region region,
            int minFloorY,
            int maxFloorY) {
        LongArrayList grassFloors = new LongArrayList();
        int minY = Math.max(centerY - verticalReach, Math.max(region.minY, minFloorY));
        int maxY = Math.min(centerY + verticalReach, Math.min(region.maxY, maxFloorY));
        if (maxY < minY) {
            return grassFloors;
        }
        for (int x = centerX - horizontalReach; x <= centerX + horizontalReach; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = centerZ - horizontalReach; z <= centerZ + horizontalReach; z++) {
                    if (region.contains(x, y, z)
                            && isLoadedBlock(world, x, y, z)
                            && isLoadedBlock(world, x, y + 1, z)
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
        if (this.wallBlocks.length == 0
                || (ModConfig.lushTreeCaveWallBlocksPerCave <= 0
                && ModConfig.lushTreeCaveCeilingCoveragePercent <= 0
                && ModConfig.lushTreeCaveWallCoveragePercent <= 0)) {
            return;
        }

        int horizontalReach = maxRadius + 5;
        int verticalReach = maxRadius + 3;
        LongArrayList ceilingSurfaces = new LongArrayList();
        LongSet availableCeilings = new LongOpenHashSet();
        LongArrayList wallSurfaces = new LongArrayList();
        LongSet availableWalls = new LongOpenHashSet();
        for (int x = centerX - horizontalReach; x <= centerX + horizontalReach; x++) {
            for (int y = centerY - verticalReach; y <= centerY + verticalReach; y++) {
                for (int z = centerZ - horizontalReach; z <= centerZ + horizontalReach; z++) {
                    if (!region.contains(x, y, z)
                            || !isLoadedBlock(world, x, y, z)
                            || !isLoadedBlock(world, x, y - 1, z)
                            || !isReplaceableSurface(world, x, y, z)) {
                        continue;
                    }
                    long packed = packPosition(x, y, z);
                    if (world.isAirBlock(x, y - 1, z)) {
                        ceilingSurfaces.add(packed);
                        availableCeilings.add(packed);
                    } else if (hasHorizontalAir(world, x, y, z)) {
                        wallSurfaces.add(packed);
                        availableWalls.add(packed);
                    }
                }
            }
        }

        int minimumCeilings = (ModConfig.lushTreeCaveWallBlocksPerCave * 2 + 2) / 3;
        int ceilingAmount = Math.min(
                ceilingSurfaces.size(),
                Math.max(
                        percentageAmount(ceilingSurfaces.size(), ModConfig.lushTreeCaveCeilingCoveragePercent),
                        minimumCeilings));
        int wallAmount = Math.min(
                wallSurfaces.size(),
                Math.max(
                        percentageAmount(wallSurfaces.size(), ModConfig.lushTreeCaveWallCoveragePercent),
                        Math.max(0, ModConfig.lushTreeCaveWallBlocksPerCave - ceilingAmount)));
        placeSurfacePatches(world, random, ceilingSurfaces, availableCeilings, ceilingAmount);
        placeSurfacePatches(world, random, wallSurfaces, availableWalls, wallAmount);
    }

    private void placeSurfacePatches(
            World world,
            Random random,
            LongArrayList surfaces,
            LongSet availableSurfaces,
            int amount) {
        int placed = 0;
        while (placed < amount && !surfaces.isEmpty()) {
            long packed = removeRandom(surfaces, random);
            if (!availableSurfaces.remove(packed)) {
                continue;
            }

            ConfiguredBlock configured = this.wallBlocks[random.nextInt(this.wallBlocks.length)];
            placeConfiguredBlock(world, packed, configured);
            placed++;

            int veinSize = 10 + random.nextInt(15);
            long current = packed;
            for (int segment = 1; segment < veinSize && placed < amount; segment++) {
                long next = findConnectedSurface(current, availableSurfaces, random);
                if (next == Long.MIN_VALUE) {
                    break;
                }
                availableSurfaces.remove(next);
                placeConfiguredBlock(world, next, configured);
                current = next;
                placed++;
            }
        }
    }

    /** Removes a random element without shifting the remainder of the list. */
    private static long removeRandom(LongArrayList values, Random random) {
        int index = random.nextInt(values.size());
        int lastIndex = values.size() - 1;
        long value = values.getLong(index);
        if (index != lastIndex) {
            values.set(index, values.getLong(lastIndex));
        }
        values.removeLong(lastIndex);
        return value;
    }

    private static boolean isReplaceableSurface(World world, int x, int y, int z) {
        if (world.getBlock(x, y, z) == Blocks.grass
                || isIndestructible(world, x, y, z)
                || !isSolidSupport(world, x, y, z)) {
            return false;
        }

        // Air below exposes a ceiling; horizontal air exposes a wall. Air only above is a floor.
        return world.isAirBlock(x, y - 1, z) || hasHorizontalAir(world, x, y, z);
    }

    private static boolean hasHorizontalAir(World world, int x, int y, int z) {
        return isLoadedAirBlock(world, x + 1, y, z)
                || isLoadedAirBlock(world, x - 1, y, z)
                || isLoadedAirBlock(world, x, y, z + 1)
                || isLoadedAirBlock(world, x, y, z - 1);
    }

    private static boolean isLoadedBlock(World world, int x, int y, int z) {
        return world != null && world.blockExists(x, y, z);
    }

    private static boolean isLoadedAirBlock(World world, int x, int y, int z) {
        return isLoadedBlock(world, x, y, z) && world.isAirBlock(x, y, z);
    }

    private static boolean hasLoadedHorizontalArea(World world, int x, int z, int radius) {
        for (int offsetX = -radius; offsetX <= radius; offsetX++) {
            for (int offsetZ = -radius; offsetZ <= radius; offsetZ++) {
                if (!world.blockExists(x + offsetX, 0, z + offsetZ)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static int getLoadedTopSolidOrLiquidBlock(World world, int x, int z) {
        return isLoadedBlock(world, x, 0, z) ? world.getTopSolidOrLiquidBlock(x, z) : -1;
    }

    private static int percentageAmount(int size, int percent) {
        return (size * percent + 99) / 100;
    }

    public static boolean isConfiguredWallBlock(Block block, int metadata) {
        return block != null && PROTECTED_WALL_STATES.contains(packBlockState(block, metadata));
    }

    private static int packBlockState(Block block, int metadata) {
        return Block.getIdFromBlock(block) << 4 | metadata & 15;
    }

    private static long findConnectedSurface(long current, LongSet availableSurfaces, Random random) {
        int x = unpackX(current);
        int y = unpackY(current);
        int z = unpackZ(current);
        int firstDirection = random.nextInt(ADJACENT_OFFSETS.length);
        for (int i = 0; i < ADJACENT_OFFSETS.length; i++) {
            int[] offset = ADJACENT_OFFSETS[(firstDirection + i) % ADJACENT_OFFSETS.length];
            long candidate = packPosition(x + offset[0], y + offset[1], z + offset[2]);
            if (availableSurfaces.contains(candidate)) {
                return candidate;
            }
        }
        return Long.MIN_VALUE;
    }

    private static void placeConfiguredBlock(World world, long packed, ConfiguredBlock configured) {
        world.setBlock(
                unpackX(packed),
                unpackY(packed),
                unpackZ(packed),
                configured.block,
                configured.metadata,
                2);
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
        // Harvest level controls tool requirements; negative hardness marks blocks that worldgen must preserve.
        return !block.isAir(world, x, y, z) && block.getBlockHardness(world, x, y, z) < 0.0F;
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

    private static Int2ObjectMap<HeightRange> parseDimensionHeightRanges(String[] entries) {
        Int2ObjectMap<HeightRange> ranges = new Int2ObjectOpenHashMap<HeightRange>();
        if (entries == null) {
            return ranges;
        }

        for (String entry : entries) {
            if (entry == null || entry.trim().isEmpty()) {
                continue;
            }

            String[] fields = entry.split("\\|", -1);
            if (fields.length != 3) {
                logInvalidDimensionHeightRange(entry, "expected dimensionId|minY|maxY");
                continue;
            }

            try {
                int dimensionId = Integer.parseInt(fields[0].trim());
                int minY = parseConfiguredHeight(fields[1]);
                int maxY = parseConfiguredHeight(fields[2]);
                if (minY > maxY) {
                    int swap = minY;
                    minY = maxY;
                    maxY = swap;
                }
                ranges.put(dimensionId, new HeightRange(minY, maxY));
            } catch (NumberFormatException ignored) {
                logInvalidDimensionHeightRange(entry, "dimension ID and Y values must be integers from 0 to 255");
            }
        }
        return ranges;
    }

    private static int parseConfiguredHeight(String raw) {
        int y = Integer.parseInt(raw.trim());
        if (y < 0 || y > 255) {
            throw new NumberFormatException(raw);
        }
        return y;
    }

    private static void logInvalidDimensionHeightRange(String entry, String reason) {
        FMLLog.warning("[RiftFlux] Ignoring lush tree cave DimensionHeightRanges entry '%s': %s.", entry, reason);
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

    private static final class HeightRange {
        private final int minY;
        private final int maxY;

        private HeightRange(int minY, int maxY) {
            this.minY = minY;
            this.maxY = maxY;
        }
    }
}
