package com.voidsrift.riftflux.morecreeps.world;

import com.voidsrift.riftflux.morecreeps.entity.EntityCamelJockey;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBaseOwnable;
import com.voidsrift.riftflux.morecreeps.entity.EntityGuineaPig;
import com.voidsrift.riftflux.morecreeps.entity.EntityHotdog;
import com.voidsrift.riftflux.morecreeps.entity.EntityLawyerFromHell;
import com.voidsrift.riftflux.morecreeps.entity.EntityMummy;
import com.voidsrift.riftflux.morecreeps.entity.EntityPrisoner;
import com.voidsrift.riftflux.morecreeps.entity.EntityRatMan;
import com.voidsrift.riftflux.morecreeps.entity.Hostiles2Config;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsUtil;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

import java.util.List;
import java.util.Random;

/**
 * The Lawyer From Hell's jail.
 *
 * <p>Default ({@link Hostiles2Config#JAIL_STYLE_BUILT}): the 1.2.5 {@code CREEPSEntityLawyerFromHell.buildJail} jail,
 * built in code 25-44 blocks deep within 100 blocks of the player: a central block holding the player's cell, two
 * long corridors of four cells each side, a spiral staircase to the surface, the confiscation chest, supply chests, a
 * skeleton spawner, cellmates (Rat Men, Prisoners, Camel Jockeys, Mummies), one cell for the player's tamed Hotdogs
 * and Guinea Pigs, scattered treasure and undead lawyer guards. Once built, the jail's position is saved per
 * dimension and reused for every later arrest, exactly like 1.2.5 reused it for the session.</p>
 *
 * <p>Multiplayer changes from 1.2.5: confiscated items fill free slots of the confiscation double chest instead of
 * overwriting it (another player's belongings may still be inside), and anything that does not fit is dropped next to
 * it; supply chests are restocked on each arrest; only the arrested player's own pets are moved into the pet cell.</p>
 *
 * <p>{@link Hostiles2Config#JAIL_STYLE_PRISON_TEMPLATE} keeps the 1.12.2 behaviour: the {@code prison(with mobs)}
 * template is pasted near the player, ten undead lawyers are spawned, nothing is confiscated.</p>
 */
public final class JailManager {
    private static final String STRUCTURE_NAME = "prison(with mobs)";

    /** Jail footprint relative to its origin (1.2.5 shell: x -1..15, z -41..54) plus the staircase column. */
    private static final int MIN_DX = -1;
    private static final int MAX_DX = 16;
    private static final int MIN_DZ = -41;
    private static final int MAX_DZ = 54;

    private JailManager() {
    }

    /**
     * Sends {@code player} to jail. Returns true when the player was jailed; the caller then resets the fine. Server
     * side only.
     */
    public static boolean buildJail(EntityPlayer player, World world, Random rand) {
        if (Hostiles2Config.jailStyle == Hostiles2Config.JAIL_STYLE_PRISON_TEMPLATE) {
            CreepsStructureTemplate structure = CreepsStructureTemplate.get(STRUCTURE_NAME);
            if (structure == null) {
                player.addChatMessage(new ChatComponentTranslation("worldgen.morecreeps.jail.fail2"));
                return false;
            }
            return buildTemplateJail(player, world, rand, structure);
        }
        return buildClassicJail(player, world, rand);
    }

    // ------------------------------------------------------------------------------------------------
    // 1.2.5 built jail
    // ------------------------------------------------------------------------------------------------

    private static boolean buildClassicJail(EntityPlayer player, World world, Random rand) {
        JailData data = JailData.get(world);

        int jailX;
        int jailY;
        int jailZ;
        boolean build;

        if (data.built) {
            jailX = data.x;
            jailY = data.y;
            jailZ = data.z;
            if (!isAreaLoaded(world, jailX, jailY, jailZ)) {
                return false;
            }
            // 1.2.5 reused the saved spot blindly; rebuild it when players have filled in the player's cell.
            build = !world.isAirBlock(jailX + 7, jailY, jailZ + 7) || !world.isAirBlock(jailX + 7, jailY + 1, jailZ + 7);
        } else {
            int sweep = rand.nextInt(200) - 100;
            if (rand.nextInt(2) == 0) {
                sweep *= -1;
            }
            jailX = (int) player.posX + sweep;
            jailY = rand.nextInt(20) + 25;
            jailZ = (int) player.posZ + sweep;
            // 1.2.5 only probed four corners; the whole build area must be loaded so building never generates chunks.
            if (!isAreaLoaded(world, jailX, jailY, jailZ)) {
                return false;
            }
            build = true;
        }

        if (player.ridingEntity != null) {
            player.mountEntity(null);
        }
        player.fallDistance = -25.0F;

        if (build) {
            buildStructure(world, rand, jailX, jailY, jailZ);
            world.playSoundAtEntity(player, CreepsSounds.lawyerBustedSound, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
        }

        furnish(player, world, rand, jailX, jailY, jailZ);

        data.built = true;
        data.x = jailX;
        data.y = jailY;
        data.z = jailZ;
        data.markDirty();
        return true;
    }

    private static boolean isAreaLoaded(World world, int jailX, int jailY, int jailZ) {
        // One extra block for neighbour updates of the edge blocks.
        return world.checkChunksExist(jailX + MIN_DX - 1, 0, jailZ + MIN_DZ - 1, jailX + MAX_DX + 1, 255, jailZ + MAX_DZ + 1);
    }

    private static void set(World world, int x, int y, int z, Block block, int meta) {
        world.setBlock(x, y, z, block, meta, 2);
    }

    private static void air(World world, int x, int y, int z) {
        world.setBlock(x, y, z, Blocks.air, 0, 2);
    }

    /** The 1.2.5 block layout, in the 1.2.5 order. */
    private static void buildStructure(World world, Random rand, int jailX, int jailY, int jailZ) {
        // Rock shell: stone with some mossy cobblestone and gravel.
        for (int b = -1; b < 6; b++) {
            for (int c = -41; c < 55; c++) {
                for (int d = -1; d < 16; d++) {
                    int r = rand.nextInt(100);
                    Block block = r < 1 ? Blocks.gravel : (r < 15 ? Blocks.mossy_cobblestone : Blocks.stone);
                    set(world, jailX + d, jailY + b, jailZ + c, block, 0);
                }
            }
        }

        // Central block: ring corridor around the stone core that holds the player's cell.
        for (int b = 0; b < 5; b++) {
            for (int c = 0; c < 13; c++) {
                for (int d = 0; d < 13; d++) {
                    air(world, jailX + d, jailY + b, jailZ + c + 1);
                }
            }
        }
        for (int b = 0; b < 5; b++) {
            for (int c = 3; c < 11; c++) {
                for (int d = 3; d < 11; d++) {
                    set(world, jailX + d, jailY + b, jailZ + c + 1, Blocks.stone, 0);
                }
            }
        }
        for (int b = 0; b < 5; b++) {
            for (int c = 5; c < 9; c++) {
                for (int d = 5; d < 9; d++) {
                    air(world, jailX + d, jailY + b, jailZ + c + 1);
                }
            }
        }

        air(world, jailX + 7, jailY + 1, jailZ + 4);
        set(world, jailX + 7, jailY + 1, jailZ + 5, Blocks.iron_bars, 0);
        set(world, jailX + 3, jailY + 1, jailZ + 7, Blocks.glass, 0);
        set(world, jailX + 4, jailY + 1, jailZ + 7, Blocks.glass, 0);
        air(world, jailX + 10, jailY + 1, jailZ + 7);
        set(world, jailX + 9, jailY + 1, jailZ + 7, Blocks.iron_bars, 0);
        air(world, jailX + 7, jailY + 1, jailZ + 11);
        set(world, jailX + 7, jailY + 1, jailZ + 10, Blocks.iron_bars, 0);
        air(world, jailX + 4, jailY, jailZ + 8);
        air(world, jailX + 3, jailY, jailZ + 8);
        air(world, jailX + 4, jailY + 1, jailZ + 8);
        air(world, jailX + 3, jailY + 1, jailZ + 8);
        door(world, Blocks.wooden_door, jailX + 3, jailY, jailZ + 8, 0);

        // Spiral staircase from the jail up to the surface.
        int offX = 15;
        int offZ = 7;
        // 1.2.5 started the search at y = 80 and ended inside hills taller than that; start at the column's top.
        int stairHeight = world.getHeightValue(jailX + offX, jailZ + offZ);
        while (stairHeight > jailY && isStairSkyBlock(world.getBlock(jailX + offX, stairHeight, jailZ + offZ))) {
            stairHeight--;
        }
        for (int b = 0; b < stairHeight - jailY; b++) {
            for (int c = 0; c < 2; c++) {
                for (int d = 0; d < 2; d++) {
                    air(world, jailX + c + offX, jailY + b, jailZ + offZ + d);
                }
            }
        }
        int side = 0;
        for (int d = 0; d < stairHeight - jailY; d++) {
            switch (side) {
                case 0:
                    set(world, jailX + offX, jailY + d, jailZ + offZ, Blocks.stone_stairs, 3);
                    break;
                case 1:
                    set(world, jailX + offX + 1, jailY + d, jailZ + offZ, Blocks.stone_stairs, 0);
                    break;
                case 2:
                    set(world, jailX + offX + 1, jailY + d, jailZ + offZ + 1, Blocks.stone_stairs, 2);
                    break;
                default:
                    set(world, jailX + offX, jailY + d, jailZ + offZ + 1, Blocks.stone_stairs, 1);
                    break;
            }
            side = (side + 1) & 3;
        }
        for (int d = 0; d < 3; d++) {
            air(world, jailX + 13 + d, jailY, jailZ + 7);
            air(world, jailX + 13 + d, jailY + 1, jailZ + 7);
        }
        door(world, Blocks.iron_door, jailX + 13, jailY, jailZ + offZ, 0);
        set(world, jailX + 15, jailY, jailZ + offZ, Blocks.stone_stairs, 0);
        air(world, jailX + 14, jailY + 2, jailZ + offZ);

        // Corridors north and south of the central block.
        for (int b = 0; b < 32; b++) {
            for (int c = 6; c < 9; c++) {
                for (int d = 0; d < 4; d++) {
                    air(world, jailX + c, jailY + d, jailZ - b - 1);
                    air(world, jailX + c, jailY + d, jailZ + b + 15);
                }
            }
        }

        // Four cells on each side of both corridors.
        for (int a = 1; a < 5; a++) {
            for (int b = 0; b < 3; b++) {
                for (int c = 0; c < 3; c++) {
                    for (int d = 0; d < 4; d++) {
                        air(world, jailX + 10 + c, jailY + d, jailZ - a * 7 + b);
                        air(world, jailX + 2 + c, jailY + d, jailZ - a * 7 + b);
                        air(world, jailX + 10 + c, jailY + d, jailZ + a * 7 + 12 + b);
                        air(world, jailX + 2 + c, jailY + d, jailZ + a * 7 + 12 + b);
                    }
                }
            }
        }

        air(world, jailX + 7, jailY, jailZ);
        air(world, jailX + 7, jailY + 1, jailZ);
        air(world, jailX + 7, jailY, jailZ + 14);
        air(world, jailX + 7, jailY + 1, jailZ + 14);

        for (int a = 0; a < 4; a++) {
            int north = jailZ - a * 7 - 5;
            int south = jailZ + a * 7 + 19;

            set(world, jailX + 5, jailY + 1, north - 2, Blocks.iron_bars, 0);
            door(world, Blocks.wooden_door, jailX + 5, jailY, north, 2);
            set(world, jailX + 9, jailY + 1, north - 2, Blocks.iron_bars, 0);
            door(world, Blocks.wooden_door, jailX + 9, jailY, north, 0);

            set(world, jailX + 5, jailY + 1, south + 2, Blocks.iron_bars, 0);
            door(world, Blocks.wooden_door, jailX + 5, jailY, south, 2);
            set(world, jailX + 9, jailY + 1, south + 2, Blocks.iron_bars, 0);
            door(world, Blocks.wooden_door, jailX + 9, jailY, south, 0);

            CreepsUtil.tryPlaceTorch(world, jailX + 12, jailY + 2, north);
            CreepsUtil.tryPlaceTorch(world, jailX + 2, jailY + 2, north);
            CreepsUtil.tryPlaceTorch(world, jailX + 12, jailY + 2, south);
            CreepsUtil.tryPlaceTorch(world, jailX + 2, jailY + 2, south);
        }

        for (int a = 0; a < 9; a++) {
            if (rand.nextInt(2) == 0) {
                CreepsUtil.tryPlaceTorch(world, jailX + 6, jailY + 2, jailZ - a * 4 - 2);
            }
            if (rand.nextInt(2) == 0) {
                CreepsUtil.tryPlaceTorch(world, jailX + 8, jailY + 2, jailZ - a * 4 - 2);
            }
            if (rand.nextInt(2) == 0) {
                CreepsUtil.tryPlaceTorch(world, jailX + 6, jailY + 2, jailZ + a * 4 + 18);
            }
            if (rand.nextInt(2) == 0) {
                CreepsUtil.tryPlaceTorch(world, jailX + 8, jailY + 2, jailZ + a * 4 + 18);
            }
        }
    }

    /** Air, leaves and logs are skipped when looking for the surface above the staircase (1.2.5). */
    private static boolean isStairSkyBlock(Block block) {
        return block == Blocks.air || block == Blocks.leaves || block == Blocks.leaves2
                || block == Blocks.log || block == Blocks.log2;
    }

    /** A two-block door; {@code lowerMeta} is the 1.2.5/1.7.10 facing of the lower half (upper half: left hinge). */
    private static void door(World world, Block door, int x, int y, int z, int lowerMeta) {
        set(world, x, y, z, door, lowerMeta);
        set(world, x, y + 1, z, door, 8);
    }

    /** Everything 1.2.5 redid on every arrest: chests, spawner, cellmates, pets, treasure, guards, the player. */
    private static void furnish(EntityPlayer player, World world, Random rand, int jailX, int jailY, int jailZ) {
        TileEntityChest confiscation = chestAt(world, jailX + 12, jailY, jailZ + 12);
        TileEntityChest confiscation2 = chestAt(world, jailX + 12, jailY, jailZ + 13);
        TileEntityChest supplies = chestAt(world, jailX + 12, jailY, jailZ + 1);
        TileEntityChest tools = chestAt(world, jailX, jailY, jailZ + 13);
        TileEntityChest bandages = chestAt(world, jailX, jailY, jailZ + 1);

        confiscate(player, world, confiscation, confiscation2, jailX + 12, jailY + 1, jailZ + 12);

        clear(supplies);
        clear(tools);
        clear(bandages);
        for (int slot = 1; slot < bandages.getSizeInventory(); slot++) {
            int b = rand.nextInt(10);
            if (b == 1) {
                bandages.setInventorySlotContents(slot, new ItemStack(CreepsItems.bandaid, rand.nextInt(2) + 1));
            } else if (b == 2) {
                bandages.setInventorySlotContents(slot, new ItemStack(CreepsItems.money, rand.nextInt(24) + 1));
            }
        }

        world.setBlock(jailX + 11, jailY, jailZ + 13, Blocks.mob_spawner, 0, 2);
        TileEntity spawner = world.getTileEntity(jailX + 11, jailY, jailZ + 13);
        if (spawner instanceof TileEntityMobSpawner) {
            ((TileEntityMobSpawner) spawner).func_145881_a().setEntityName("Skeleton");
        }

        supplies.setInventorySlotContents(rand.nextInt(5), new ItemStack(Items.stone_pickaxe, 1));
        supplies.setInventorySlotContents(rand.nextInt(5) + 5, new ItemStack(Items.apple, 1));
        int torches = rand.nextInt(16);
        if (torches > 0) {
            tools.setInventorySlotContents(rand.nextInt(5) + 5, new ItemStack(Blocks.torch, torches));
        }
        tools.setInventorySlotContents(rand.nextInt(5), new ItemStack(Items.apple, 1));

        CreepsUtil.tryPlaceTorch(world, jailX + 6, jailY + 2, jailZ + 9);

        int petRoom = rand.nextInt(11);
        for (int a = 0; a < 4; a++) {
            for (int cell = 0; cell < 4; cell++) {
                int placeX;
                int placeZ;
                switch (cell) {
                    case 1:
                        placeX = jailX + 2;
                        placeZ = jailZ - a * 7 - 5;
                        break;
                    case 2:
                        placeX = jailX + 12;
                        placeZ = jailZ + a * 7 + 19;
                        break;
                    case 3:
                        placeX = jailX + 2;
                        placeZ = jailZ + a * 7 + 19;
                        break;
                    default:
                        placeX = jailX + 12;
                        placeZ = jailZ - a * 7 - 5;
                        break;
                }

                populateCell(player, world, rand, placeX, jailY, placeZ, a * 4 + cell == petRoom);

                if (rand.nextInt(3) == 0) {
                    dropTreasure(world, rand, jailX + 12, jailY + 2, jailZ - a * 7 - 6);
                }
                if (rand.nextInt(3) == 0) {
                    dropTreasure(world, rand, jailX + 2, jailY + 2, jailZ - a * 7 - 6);
                }
                if (rand.nextInt(3) == 0) {
                    dropTreasure(world, rand, jailX + 12, jailY + 2, jailZ + a * 7 + 20);
                }
                if (rand.nextInt(3) == 0) {
                    dropTreasure(world, rand, jailX + 2, jailY + 2, jailZ + a * 7 + 20);
                }
            }
        }

        // 1.2.5 re-rolled the loop bound on every pass; that roll is kept.
        for (int m = 1; m < rand.nextInt(5) + 3; m++) {
            spawnGuard(world, jailX + 8, jailY + 1, jailZ - 12, player.rotationYaw);
            spawnGuard(world, jailX + 8, jailY + 1, jailZ + 26, player.rotationYaw);
        }
        for (int m = 2; m < rand.nextInt(3) + 3; m++) {
            spawnGuard(world, jailX + m, jailY + 2, jailZ + 2, player.rotationYaw);
            spawnGuard(world, jailX + 2, jailY + 2, jailZ + m, player.rotationYaw);
        }

        // Hostile leftovers in the player's cell (from an earlier arrest) are cleared, as 1.2.5 cleared the cell.
        @SuppressWarnings("unchecked")
        List<Entity> inCell = world.getEntitiesWithinAABB(Entity.class, net.minecraft.util.AxisAlignedBB.getBoundingBox(
                jailX + 5, jailY, jailZ + 6, jailX + 9, jailY + 5, jailZ + 10));
        for (Entity entity : inCell) {
            if (entity instanceof IMob && !(entity instanceof EntityPlayer)) {
                entity.setDead();
            }
        }

        player.setPositionAndUpdate(jailX + 7.5D, jailY, jailZ + 7.5D);
        player.fallDistance = 0.0F;
        player.setHealth(player.getMaxHealth());

        if (rand.nextInt(5) == 0) {
            dropTreasure(world, rand, jailX + 8, jailY + 2, jailZ + 8);
        }
    }

    private static TileEntityChest chestAt(World world, int x, int y, int z) {
        if (world.getBlock(x, y, z) != Blocks.chest) {
            world.setBlock(x, y, z, Blocks.chest, 0, 3);
        }
        TileEntity tileEntity = world.getTileEntity(x, y, z);
        if (!(tileEntity instanceof TileEntityChest)) {
            tileEntity = new TileEntityChest();
            world.setTileEntity(x, y, z, tileEntity);
        }
        return (TileEntityChest) tileEntity;
    }

    private static void clear(TileEntityChest chest) {
        for (int slot = 0; slot < chest.getSizeInventory(); slot++) {
            chest.setInventorySlotContents(slot, null);
        }
    }

    /** Moves the player's main inventory into free slots of the confiscation chests; overflow drops beside them. */
    private static void confiscate(EntityPlayer player, World world, TileEntityChest first, TileEntityChest second,
                                   int dropX, int dropY, int dropZ) {
        ItemStack[] inventory = player.inventory.mainInventory;
        for (int i = 0; i < inventory.length; i++) {
            ItemStack stack = inventory[i];
            if (stack == null) {
                continue;
            }
            inventory[i] = null;
            if (!putInFreeSlot(first, stack) && !putInFreeSlot(second, stack)) {
                EntityItem item = new EntityItem(world, dropX + 0.5D, dropY + 0.5D, dropZ + 0.5D, stack);
                item.delayBeforeCanPickup = 10;
                world.spawnEntityInWorld(item);
            }
        }
        player.inventory.markDirty();
        player.inventoryContainer.detectAndSendChanges();
    }

    private static boolean putInFreeSlot(TileEntityChest chest, ItemStack stack) {
        for (int slot = 0; slot < chest.getSizeInventory(); slot++) {
            if (chest.getStackInSlot(slot) == null) {
                chest.setInventorySlotContents(slot, stack);
                return true;
            }
        }
        return false;
    }

    private static void spawnGuard(World world, double x, double y, double z, float yaw) {
        EntityLawyerFromHell lawyer = new EntityLawyerFromHell(world);
        lawyer.setLocationAndAngles(x + 0.5D, y, z + 0.5D, yaw, 0.0F);
        lawyer.setUndead(true);
        lawyer.determineBaseTexture();
        lawyer.setInitialHealth();
        world.spawnEntityInWorld(lawyer);
    }

    /** 1.2.5 treasure table; {@code nextInt(12)} never rolls the goo donut entry, which is kept unreachable as in 1.2.5. */
    private static void dropTreasure(World world, Random rand, int x, int y, int z) {
        ItemStack stack;
        switch (rand.nextInt(12)) {
            case 1:
                stack = new ItemStack(Items.wheat, rand.nextInt(2) + 1);
                break;
            case 2:
                stack = new ItemStack(Items.cookie, rand.nextInt(3) + 3);
                break;
            case 3:
                stack = new ItemStack(Items.paper, 1);
                break;
            case 4:
                stack = new ItemStack(CreepsItems.blorpCola, rand.nextInt(3) + 1);
                break;
            case 5:
                stack = new ItemStack(Items.bread, 1);
                break;
            case 6:
                stack = new ItemStack(CreepsItems.evilEgg, rand.nextInt(2) + 1);
                break;
            case 7:
                stack = new ItemStack(Items.water_bucket, 1);
                break;
            case 8:
            case 11:
                stack = new ItemStack(Items.cake, 1);
                break;
            case 9:
                stack = new ItemStack(CreepsItems.money, rand.nextInt(5) + 5);
                break;
            case 10:
                stack = new ItemStack(CreepsItems.lolly, rand.nextInt(2) + 1);
                break;
            default:
                stack = new ItemStack(Items.cookie, rand.nextInt(2) + 1);
                break;
        }
        EntityItem item = new EntityItem(world, x + 0.5D, y, z + 0.5D, stack);
        item.delayBeforeCanPickup = 10;
        world.spawnEntityInWorld(item);
    }

    private static void populateCell(EntityPlayer player, World world, Random rand, int placeX, int placeY, int placeZ, boolean petCell) {
        double x = placeX + 0.5D;
        double z = placeZ + 0.5D;

        if (petCell) {
            @SuppressWarnings("unchecked")
            List<Entity> nearby = world.getEntitiesWithinAABBExcludingEntity(player, player.boundingBox.expand(26.0D, 26.0D, 26.0D));
            for (Entity entity : nearby) {
                if (!(entity instanceof EntityHotdog) && !(entity instanceof EntityGuineaPig)) {
                    continue;
                }
                EntityCreepBaseOwnable pet = (EntityCreepBaseOwnable) entity;
                if (!pet.isTamed() || !pet.isPlayerOwner(player)) {
                    continue;
                }
                if (pet.ridingEntity != null) {
                    pet.mountEntity(null);
                }
                // 1.2.5 set wander state "stay" and speed 0; stay (0) is the port's standing state.
                pet.setWanderState(0);
                if (pet.getModelSize() > 1.0F) {
                    pet.resetModelSize();
                }
                pet.setLocationAndAngles(x, placeY, z, player.rotationYaw, 0.0F);
                pet.getNavigator().clearPathEntity();
            }
            return;
        }

        EntityCreepBase cellmate;
        switch (rand.nextInt(5)) {
            case 0:
                cellmate = new EntityRatMan(world);
                break;
            case 2:
                cellmate = new EntityCamelJockey(world);
                break;
            case 3:
                cellmate = new EntityMummy(world);
                break;
            default:
                cellmate = new EntityPrisoner(world);
                break;
        }
        cellmate.setLocationAndAngles(x, placeY, z, player.rotationYaw, 0.0F);
        cellmate.determineBaseTexture();
        cellmate.setInitialHealth();
        world.spawnEntityInWorld(cellmate);
    }

    // ------------------------------------------------------------------------------------------------
    // 1.12.2 prison template
    // ------------------------------------------------------------------------------------------------

    private static boolean buildTemplateJail(EntityPlayer player, World world, Random rand, CreepsStructureTemplate structure) {
        int randInt = rand.nextInt(200) - 100;

        if (rand.nextInt(2) == 0) {
            randInt *= -1;
        }

        int jailX = (int) player.posX + randInt;
        int jailY = rand.nextInt(20) + 25;
        int jailZ = (int) player.posZ + randInt;

        // 1.12.2 centred X with the template's Z size (a copy-paste slip); the X size is used here.
        int structureX = jailX - structure.sizeX / 2;
        int structureY = jailY - structure.sizeY / 2;
        int structureZ = jailZ - structure.sizeZ / 2;

        // The template area plus the one-block margin its neighbour updates touch must be loaded, so pasting never
        // generates chunks (1.12.2 probed corners of the old procedural layout instead).
        if (!structure.isAreaLoaded(world, structureX, structureY, structureZ, 1)) {
            player.addChatMessage(new ChatComponentTranslation("worldgen.morecreeps.jail.fail1"));
            return false;
        }

        if (player.ridingEntity != null) {
            player.mountEntity(null);
        }

        structure.addBlocksToWorld(world, structureX, structureY, structureZ, true);

        for (int i = 0; i < 10; ++i) {
            EntityLawyerFromHell lawyer = new EntityLawyerFromHell(world);
            lawyer.setPosition(structureX + 7, jailY - 2, jailZ + 6);
            lawyer.setUndead(true);
            lawyer.setInitialHealth();
            world.spawnEntityInWorld(lawyer);
        }

        player.setPositionAndUpdate(structureX + 7, jailY - 2, jailZ + 2);
        player.heal(20.0F);
        // 1.12.2 used player.playSound, which plays to everyone except that player; the jailed player should hear it.
        world.playSoundAtEntity(player, CreepsSounds.lawyerBustedSound, 1.0F, 1.0F);
        return true;
    }

    /** Per-dimension memory of the 1.2.5 jail (1.2.5 kept it in static fields for the session). */
    public static final class JailData extends WorldSavedData {
        private static final String NAME = "riftflux_morecreeps_jail";

        boolean built;
        int x;
        int y;
        int z;

        public JailData(String name) {
            super(name);
        }

        static JailData get(World world) {
            JailData data = (JailData) world.perWorldStorage.loadData(JailData.class, NAME);
            if (data == null) {
                data = new JailData(NAME);
                world.perWorldStorage.setData(NAME, data);
            }
            return data;
        }

        @Override
        public void readFromNBT(NBTTagCompound tag) {
            built = tag.getBoolean("Built");
            x = tag.getInteger("X");
            y = tag.getInteger("Y");
            z = tag.getInteger("Z");
        }

        @Override
        public void writeToNBT(NBTTagCompound tag) {
            tag.setBoolean("Built", built);
            tag.setInteger("X", x);
            tag.setInteger("Y", y);
            tag.setInteger("Z", z);
        }
    }
}
