package com.voidsrift.riftflux.morecreeps.world;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.entity.EntityBabyMummy;
import com.voidsrift.riftflux.morecreeps.entity.EntityBlackSoul;
import com.voidsrift.riftflux.morecreeps.entity.EntityMummy;
import com.voidsrift.riftflux.morecreeps.entity.EntityPyramidGuardian;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.network.MessagePlayPyramidDiscoveredSound;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.world.World;

import java.util.Random;

/**
 * The bedrock maze pyramid (1.12.2 {@code WorldGenPyramid}) with the 1.2.5 site test (sand under the base level) and
 * the 1.2.5 chest loot, built slice by slice ({@link SlicedStructure}) so it never causes cascading chunk generation.
 * Every slice regenerates the same maze and rolls from the plan seed and places only the columns in its window.
 * The biome filter is the {@code PyramidBiomeWhitelist}/{@code Blacklist} config; 1.2.5 itself only required sand.
 */
public class WorldGenPyramid extends SlicedStructure {
    private static final int rows = 35;

    private static final int columns = 35;

    /** 1.2.5 base level of the maze floor. */
    private static final int BASE_Y = 65;

    /** Random columns sampled for sand when the plan is made (1.2.5 tested one column). */
    private static final int SAND_SAMPLES = 8;

    private static final int wallCode = 7;

    private static final int pathCode = 15;

    private static final int emptyCode = 0;

    private static final int visitedCode = 4;

    private static WorldGenPyramid instance;

    private final int[][] maze = new int[rows + 1][columns + 1];

    /** Footprint relative to the origin: x-4..x+38, z-5..z+38 (entrance shaft and torches included). */
    private WorldGenPyramid() {
        super("pyramid", 0x7079726D6964L, -4, -5, rows + 3, columns + 3);
    }

    public static WorldGenPyramid get() {
        if (instance == null) {
            instance = new WorldGenPyramid();
        }
        return instance;
    }

    @Override
    protected boolean isEnabled(World world) {
        return MoreCreepsConfig.pyramidGen && WorldGenStructures.Rules.PYRAMID.isDimensionAllowed(world.provider.dimensionId);
    }

    @Override
    protected float getChancePerChunk() {
        return Math.max(0.0F, MoreCreepsConfig.pyramidRarityChance / 100.0F);
    }

    /** The biome at the origin comes from the chunk manager, which never loads chunks. */
    @Override
    protected boolean rollStart(World world, Random rand, int chunkX, int chunkZ, int[] out) {
        return super.rollStart(world, rand, chunkX, chunkZ, out)
                && WorldGenStructures.Rules.PYRAMID.isBiomeAllowed(world.getBiomeGenForCoords(out[0], out[1]));
    }

    /**
     * 1.2.5 accepted a site when a random column under the base level was sand. Only this window is readable, so a few
     * columns of the footprint inside it are sampled instead.
     */
    @Override
    protected boolean createPlan(World world, Plan plan, Window window) {
        plan.originY = BASE_Y;
        int minX = Math.max(window.minX, plan.originX);
        int maxX = Math.min(window.maxX, plan.originX + rows - 1);
        int minZ = Math.max(window.minZ, plan.originZ);
        int maxZ = Math.min(window.maxZ, plan.originZ + columns - 1);
        if (minX > maxX || minZ > maxZ) {
            // Only the entrance shaft reaches this window; sample where the maze starts instead.
            minX = maxX = Math.min(Math.max(plan.originX, window.minX), window.maxX);
            minZ = maxZ = Math.min(Math.max(plan.originZ, window.minZ), window.maxZ);
        }
        Random rand = new Random(plan.seed ^ 0x5A4DL);
        for (int i = 0; i < SAND_SAMPLES; i++) {
            int x = minX + rand.nextInt(maxX - minX + 1);
            int z = minZ + rand.nextInt(maxZ - minZ + 1);
            if (world.getBlock(x, BASE_Y - 1, z) == Blocks.sand) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void onPlanCreated(World world, Plan plan) {
        WorldGenStructures.notifyPlayers(world, plan.originX, plan.originY, plan.originZ, new MessagePlayPyramidDiscoveredSound());
    }

    @Override
    protected void placeSlice(World world, Plan plan, Window window) {
        Random rand = new Random(plan.seed);
        int x = plan.originX;
        int y = plan.originY;
        int z = plan.originZ;

        makeMaze(rand);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                maze[33 - i][33 - j] = 0;
            }
        }

        for (int i = -2; i < 21; i++) {
            int rowCount = (rows - i) + 2;

            for (int j = (-2 + i); j < rowCount; j++) {
                int columnCount = (columns - i) + 2;

                for (int q = (-2 + i); q < columnCount; q++) {
                    set(world, window, x + j, y + i, z + q, Blocks.sandstone, 0);
                }
            }
        }

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                Block mazeBlock = mazeBlock(maze[i][j]);
                set(world, window, x + i, y, z + j, mazeBlock, 0);
                set(world, window, x + i, y - 1, z + j, mazeBlock, 0);
                set(world, window, x + i, y - 2, z + j, Blocks.bedrock, 0);
            }
        }

        for (int i = 0; i < 30; i++) {
            int i2 = rand.nextInt(rows - 6) + 3;
            int i3 = rand.nextInt(columns - 6) + 3;
            if (maze[i2][i3] == 7) {
                // 1.12.2 used z + 16 here, putting every skylight in one row; the 1.2.5 original used the rolled column.
                set(world, window, x + i2, y, z + i3, Blocks.glass, 0);
            }
        }

        for (int i = 0; i < 15; i++) {
            int i2 = rand.nextInt(rows - 6) + 3;
            int i3 = rand.nextInt(columns - 6) + 3;
            if (maze[i2][i3] == 7) {
                set(world, window, x + i2, y - 1, z + i3, Blocks.sandstone, 0);
                set(world, window, x + i2, y, z + i3, Blocks.sandstone, 0);
            }
        }

        for (int i = 0; i < 20; i++) {
            int i2 = rand.nextInt(rows - 3) + 3;
            int i3 = rand.nextInt(columns - 3) + 3;
            if (maze[i2][i3] != 0) {
                continue;
            }
            set(world, window, x + i2, y - 1, z + i3, Blocks.web, 0);
            if (rand.nextInt(4) == 0) {
                set(world, window, x + i2, y, z + i3, Blocks.web, 0);
            }
        }

        for (int i = 0; i < 30; i++) {
            int i2 = rand.nextInt(rows - 6) + 3;
            int i3 = rand.nextInt(columns - 6) + 3;
            if (maze[i2][i3] == 7) {
                placeTorch(world, window, x + i2, y, z + i3);
            }
        }

        int mobCounter = 0;
        while (mobCounter < 6) {
            int i = rand.nextInt(rows - 3) + 1;
            int i2 = rand.nextInt(columns - 3) + 1;

            if (maze[i][i2] == wallCode) {
                mobCounter++;
                // Rolled before the window test so every slice consumes the same random numbers.
                int kind = rand.nextInt(5);

                set(world, window, x + i, y, z + i2, Blocks.air, 0);
                if (set(world, window, x + i, y - 1, z + i2, Blocks.mob_spawner, 0)) {
                    TileEntityMobSpawner mobSpawner = (TileEntityMobSpawner) world.getTileEntity(x + i, y - 1, z + i2);
                    if (mobSpawner != null) {
                        mobSpawner.func_145881_a().setEntityName(entityName(
                                kind == 0 ? EntityBlackSoul.class : kind == 1 ? EntityBabyMummy.class : EntityMummy.class));
                    }
                }
            }
        }

        set(world, window, x + 1, y - 1, z, Blocks.air, 0);
        set(world, window, x + 1, y, z, Blocks.air, 0);

        for (int i = 0; i < 5; i++) {
            set(world, window, x + 1, y - 1, z - i, Blocks.air, 0);
            set(world, window, x + 1, y, z - i, Blocks.air, 0);
            placeTorch(world, window, x + 1, y, z - i);
        }

        placeTorch(world, window, x - 1, y, z - 5);
        placeTorch(world, window, x + 1, y, z - 5);
        placeTorch(world, window, x, y, z - 5);

        for (int i = 1; i < 25; i++) {
            set(world, window, x - 1, y + i, z - 5, Blocks.air, 0);
            set(world, window, x + 1, y + i, z - 5, Blocks.air, 0);
            set(world, window, x, y + i, z - 5, Blocks.air, 0);
        }

        placeTorch(world, window, x, y + 26, z - 5);

        double boneX = ((double) x + (double) (rand.nextFloat() * 0.7F) + (double) (1.0F - 0.7F) * 0.5D) - 2.0D;
        double boneY = (double) y + (double) (rand.nextFloat() * 0.7F) + (double) (1.0F - 0.7F) * 0.2D + 0.6D;
        double boneZ = ((double) z + (double) (rand.nextFloat() * 0.7F) + (double) (1.0F - 0.7F) * 0.5D) - 2.0D;
        if (window.contains((int) Math.floor(boneX), (int) Math.floor(boneZ))) {
            EntityItem entityItem = new EntityItem(world, boneX, boneY, boneZ, new ItemStack(Items.bone, 5));
            entityItem.delayBeforeCanPickup = 10;
            world.spawnEntityInWorld(entityItem);
        }

        set(world, window, x + rows - 2, y - 1, z + columns - 2, Blocks.chest, 0);

        // Last use of the plan random, so skipping it outside the chest's slice keeps the other slices identical.
        TileEntityChest chest = window.contains(x + rows - 2, z + columns - 2)
                ? (TileEntityChest) world.getTileEntity(x + rows - 2, y - 1, z + columns - 2)
                : null;

        // 1.2.5 left the first slot empty.
        for (int i = 1; chest != null && i < chest.getSizeInventory(); i++) {
            switch (rand.nextInt(50)) {
                case 0:
                    chest.setInventorySlotContents(i, new ItemStack(CreepsItems.gooDonut, rand.nextInt(15) + 1));

                    break;
                case 1:
                    chest.setInventorySlotContents(i, new ItemStack(CreepsItems.bandaid, rand.nextInt(15) + 1));

                    break;
                case 2:
                    chest.setInventorySlotContents(i, new ItemStack(CreepsItems.raygun, 1));

                    break;
                case 3:
                    chest.setInventorySlotContents(i, new ItemStack(CreepsItems.money, rand.nextInt(15) + 1));

                    break;
                case 4:
                    chest.setInventorySlotContents(i, new ItemStack(CreepsItems.blorpCola, rand.nextInt(10) + 5));

                    break;
                case 5:
                    chest.setInventorySlotContents(i, new ItemStack(Items.bread, 1));

                    break;
                case 6:
                    chest.setInventorySlotContents(i, new ItemStack(Items.golden_apple, 1));

                    break;
                case 7:
                    chest.setInventorySlotContents(i, new ItemStack(Items.gold_ingot, rand.nextInt(3) + 2));

                    break;
                case 8:
                    chest.setInventorySlotContents(i, new ItemStack(Items.iron_ingot, rand.nextInt(5) + 2));

                    break;
                case 9:
                    chest.setInventorySlotContents(i, new ItemStack(Items.gunpowder, rand.nextInt(4) + 2));

                    break;
                case 10:
                    chest.setInventorySlotContents(i, new ItemStack(Items.egg, rand.nextInt(3) + 1));

                    break;
                case 11:
                    chest.setInventorySlotContents(i, new ItemStack(Items.wheat, rand.nextInt(12) + 2));

                    break;
                case 12:
                    chest.setInventorySlotContents(i, new ItemStack(CreepsItems.evilEgg, rand.nextInt(15) + 1));

                    break;
                case 13:
                    chest.setInventorySlotContents(i, new ItemStack(Items.diamond, rand.nextInt(2) + 1));

                    break;
                case 14:
                    chest.setInventorySlotContents(i, new ItemStack(Items.iron_sword, 1));

                    break;
                case 15:
                    chest.setInventorySlotContents(i, new ItemStack(Items.diamond_sword, 1));

                    break;
                case 16:
                    chest.setInventorySlotContents(i, new ItemStack(Items.bone, 1));

                    break;
                case 17:
                    chest.setInventorySlotContents(i, new ItemStack(Items.arrow, rand.nextInt(30) + 10));

                    break;
                case 18:
                    chest.setInventorySlotContents(i, new ItemStack(Items.stick, 1));

                    break;
                case 19:
                    chest.setInventorySlotContents(i, new ItemStack(Items.milk_bucket, 1));

                    break;
                case 20:
                    chest.setInventorySlotContents(i, new ItemStack(Items.wheat_seeds, rand.nextInt(6) + 6));

                    break;
                case 21:
                    chest.setInventorySlotContents(i, new ItemStack(Items.paper, rand.nextInt(16) + 6));

                    break;
                case 22:
                    chest.setInventorySlotContents(i, new ItemStack(Items.book, 1));

                    break;
                case 23:
                    chest.setInventorySlotContents(i, new ItemStack(Items.cookie, rand.nextInt(6) + 6));

                    break;
                case 24:
                    chest.setInventorySlotContents(i, new ItemStack(Items.cake, rand.nextInt(6) + 6));

                    break;
                case 25:
                    chest.setInventorySlotContents(i, new ItemStack(Items.bucket, rand.nextInt(6) + 6));

                    break;
                case 26:
                    chest.setInventorySlotContents(i, new ItemStack(CreepsItems.evilEgg, rand.nextInt(40) + 1));

                    break;
                default:
                    break;
            }
        }

        if (window.contains(x + rows - 2, z + columns - 3)) {
            EntityPyramidGuardian guardian = new EntityPyramidGuardian(world);
            guardian.setLocationAndAngles(x + rows - 2, y - 1, z + columns - 3, 300.0F, 0.0F);
            guardian.determineBaseTexture();
            guardian.setInitialHealth();
            guardian.func_110163_bv();
            world.spawnEntityInWorld(guardian);
        }

        for (int i = 0; i < rows; i++) {
            for (int q = 0; q < columns; q++) {
                set(world, window, x + i, y + 1, z + q, Blocks.bedrock, 0);
            }
        }
    }

    /** Sets a block when its column is inside this slice's window; flag 2, so no neighbour updates cross the edge. */
    private static boolean set(World world, Window window, int x, int y, int z, Block block, int meta) {
        if (!window.contains(x, z)) {
            return false;
        }
        world.setBlock(x, y, z, block, meta, 2);
        return true;
    }

    /**
     * 1.12.2 set a standing torch without a support check; in 1.7.10 an unsupported torch drops as an item, so those
     * (e.g. the floating marker above the entrance) are skipped. Pyramid torches stand on the block below, which is in
     * the same column and therefore already placed by this slice.
     */
    private static void placeTorch(World world, Window window, int x, int y, int z) {
        if (window.contains(x, z) && Blocks.torch.canPlaceBlockAt(world, x, y, z)) {
            world.setBlock(x, y, z, Blocks.torch, 5, 2);
        }
    }

    /** 1.12.2 placed maze codes as block ids: 7 (wall) is bedrock, 0 (path) is air. */
    private static Block mazeBlock(int code) {
        return code == wallCode ? Blocks.bedrock : Blocks.air;
    }

    private static String entityName(Class<? extends Entity> entityClass) {
        return (String) EntityList.classToStringMapping.get(entityClass);
    }

    /** Randomized Kruskal maze; 1.12.2 shuffled with {@code Math.random()}, the world RNG keeps it seed-stable. */
    private void makeMaze(Random rand) {
        int maze1 = 0;

        int maze2 = 0;

        int[] ai = new int[(rows * columns) / 2];

        int[] ai2 = new int[(rows * columns) / 2];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                maze[i][j] = wallCode;
            }
        }

        int rowsMax = rows - 1;

        int columnsMax = columns - 1;

        for (int i = 1; i < rowsMax; i += 2) {
            for (int j = 1; j < columnsMax; j += 2) {
                maze1++;

                maze[i][j] = -maze1;

                if (i < (rows - 2)) {
                    ai[maze2] = i + 1;

                    ai2[maze2] = j;

                    maze2++;
                }

                if (j < (columns - 2)) {
                    ai[maze2] = i;

                    ai2[maze2] = j + 1;

                    maze2++;
                }
            }
        }

        for (int i = (maze2 - 1); i > 0; i--) {
            int j = (int) (rand.nextDouble() * (double) i);

            if ((ai[j] % 2) == 1 && maze[ai[j]][ai2[j] - 1] != maze[ai[j]][ai2[j] + 1]) {
                fill(ai[j], ai2[j] - 1, maze[ai[j]][ai2[j] - 1], maze[ai[j]][ai2[j] + 1]);

                maze[ai[j]][ai2[j]] = maze[ai[j]][ai2[j] + 1];
            } else if ((ai[j] % 2) == 0 && maze[ai[j] - 1][ai2[j]] != maze[ai[j] + 1][ai2[j]]) {
                fill(ai[j] - 1, ai2[j], maze[ai[j] - 1][ai2[j]], maze[ai[j] + 1][ai2[j]]);

                maze[ai[j]][ai2[j]] = maze[ai[j] + 1][ai2[j]];
            }

            ai[j] = ai[i];

            ai2[j] = ai2[i];
        }

        for (int i = 0; i < rowsMax; i++) {
            for (int j = 1; j < columnsMax; j++) {
                if (maze[i][j] < 0) {
                    maze[i][j] = emptyCode;
                }
            }
        }
    }

    private void fill(int i, int x, int y, int z) {
        if (i < 0) {
            i = 0;
        }

        if (x < 0) {
            x = 0;
        }

        if (i > rows) {
            i = rows;
        }

        if (x > columns) {
            x = columns;
        }

        if (maze[i][x] == y) {
            maze[i][x] = z;

            fill(i + 1, x, y, z);

            fill(i - 1, x, y, z);

            fill(i, x + 1, y, z);

            fill(i, x - 1, y, z);
        }
    }
}
