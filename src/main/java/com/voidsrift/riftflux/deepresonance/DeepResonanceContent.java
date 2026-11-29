package com.voidsrift.riftflux.deepresonance;

import com.voidsrift.riftflux.deepresonance.block.BlockCollector;
import com.voidsrift.riftflux.deepresonance.block.BlockCrystal;
import com.voidsrift.riftflux.deepresonance.block.BlockDRMachine;
import com.voidsrift.riftflux.deepresonance.block.BlockDRSimple;
import com.voidsrift.riftflux.deepresonance.block.BlockGenerator;
import com.voidsrift.riftflux.deepresonance.block.BlockLaser;
import com.voidsrift.riftflux.deepresonance.block.BlockLens;
import com.voidsrift.riftflux.deepresonance.block.BlockTank;
import com.voidsrift.riftflux.deepresonance.generator.TileEnergyCollector;
import com.voidsrift.riftflux.deepresonance.generator.TileGenerator;
import com.voidsrift.riftflux.deepresonance.generator.TileGeneratorController;
import com.voidsrift.riftflux.deepresonance.item.ItemBlockCrystal;
import com.voidsrift.riftflux.deepresonance.item.ItemBlockDR;
import com.voidsrift.riftflux.deepresonance.tile.TileCrystal;
import com.voidsrift.riftflux.deepresonance.tile.TileCrystalizer;
import com.voidsrift.riftflux.deepresonance.tile.TileLaser;
import com.voidsrift.riftflux.deepresonance.tile.TilePedestal;
import com.voidsrift.riftflux.deepresonance.tile.TilePurifier;
import com.voidsrift.riftflux.deepresonance.tile.TileSmelter;
import com.voidsrift.riftflux.deepresonance.tile.TileTank;
import com.voidsrift.riftflux.deepresonance.tile.TileValve;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.oredict.OreDictionary;

/** Deep Resonance blocks, items, recipes and worldgen. Nothing is registered when the module is disabled. */
public final class DeepResonanceContent {
    public static final int GUI_ID = 17001;
    private static final ForgeDirection[] HORIZONTAL = {
            ForgeDirection.NORTH, ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.EAST
    };

    public static CreativeTabs tab;
    public static int renderId = -1;

    public static Block ore;
    public static Block plateBlock;
    public static Block denseObsidian;
    public static Block denseGlass;
    public static Block machineFrame;
    public static BlockCrystal crystal;
    public static BlockGenerator generator;
    public static BlockDRMachine controller;
    public static BlockCollector collector;
    public static BlockTank tank;
    public static BlockDRMachine smelter;
    public static BlockDRMachine purifier;
    public static BlockDRMachine crystalizer;
    public static BlockLaser laser;
    public static BlockLens lens;
    public static BlockDRMachine pedestal;
    public static BlockDRMachine valve;
    public static Item resonatingPlate;
    public static Item filterMaterial;
    public static Item spentFilterMaterial;
    public static Block poisonedDirt;
    public static Item radiationMonitor;
    public static Item liquidInjector;
    public static Item manual;
    public static final Item[] radiationSuit = new Item[4];

    private DeepResonanceContent() {
    }

    public static boolean isEnabled() {
        return crystal != null;
    }

    public static String tex(String name) {
        return "riftflux:deepresonance/" + name;
    }

    public static void preInit() {
        if (!DeepResonanceConfig.enabled || crystal != null) {
            return;
        }
        tab = new CreativeTabs("riftflux.deepresonance") {
            @Override
            public Item getTabIconItem() {
                return Item.getItemFromBlock(crystal);
            }
        };
        LiquidCrystal.register();

        ore = register(new BlockDRSimple(Material.rock, "resonatingOre", 3.0F, 5.0F, 2, Block.soundTypeStone, false, true)
                .withGlow("resonatingOre_glow"), "ore");
        plateBlock = register(new com.voidsrift.riftflux.deepresonance.block.BlockResonatingPlate(), "plate_block");
        poisonedDirt = register(new BlockDRSimple(Material.ground, "poisoneddirt", 3.0F, 5.0F, 2, Block.soundTypeGravel, false, true), "poisoned_dirt");
        denseObsidian = register(new BlockDRSimple(Material.rock, "denseobsidian", 50.0F, 2000.0F, 3, Block.soundTypePiston, false, true), "dense_obsidian");
        denseGlass = register(new BlockDRSimple(Material.glass, "denseglass", 3.0F, 500.0F, 2, Block.soundTypeGlass, true, true), "dense_glass");
        machineFrame = register(new BlockDRSimple(Material.iron, "machineSide", 2.0F, 4.5F, -1, Block.soundTypeMetal, false, false), "machine_frame");

        crystal = new BlockCrystal();
        crystal.setBlockName("riftflux.deepresonance.crystal");
        GameRegistry.registerBlock(crystal, ItemBlockCrystal.class, "deepresonance_crystal");
        generator = register(new BlockGenerator(), "generator");
        controller = register(new BlockDRMachine(TileGeneratorController::new, "generatorControllerOff", "generatorControllerOn",
                "machineSide", false, false), "generator_controller");
        collector = register(new BlockCollector(), "energy_collector");
        tank = register(new BlockTank(), "tank");
        smelter = register(new BlockDRMachine(TileSmelter::new, "smelterInactive", "smelterActive", "machineSide", false, true), "smelter");
        purifier = register(new BlockDRMachine(TilePurifier::new, "purifier", null, "purifier", false, true), "purifier");
        crystalizer = register(new BlockDRMachine(TileCrystalizer::new, "crystalizer", null, "crystalizer", false, true), "crystalizer");
        laser = register(new BlockLaser(), "laser");
        lens = register(new BlockLens(), "lens");
        pedestal = register(new BlockDRMachine(TilePedestal::new, "pedestal", null, "machineSide", true, true), "pedestal");
        valve = register(new BlockDRMachine(TileValve::new, "valve", null, "valve", false, true), "valve");

        GameRegistry.registerTileEntity(TileCrystal.class, "riftflux_dr_crystal");
        GameRegistry.registerTileEntity(TileGenerator.class, "riftflux_dr_generator");
        GameRegistry.registerTileEntity(TileGeneratorController.class, "riftflux_dr_controller");
        GameRegistry.registerTileEntity(TileEnergyCollector.class, "riftflux_dr_collector");
        GameRegistry.registerTileEntity(TileTank.class, "riftflux_dr_tank");
        GameRegistry.registerTileEntity(TileSmelter.class, "riftflux_dr_smelter");
        GameRegistry.registerTileEntity(TilePurifier.class, "riftflux_dr_purifier");
        GameRegistry.registerTileEntity(TileCrystalizer.class, "riftflux_dr_crystalizer");
        GameRegistry.registerTileEntity(TileLaser.class, "riftflux_dr_laser");
        GameRegistry.registerTileEntity(TilePedestal.class, "riftflux_dr_pedestal");
        GameRegistry.registerTileEntity(TileValve.class, "riftflux_dr_valve");

        resonatingPlate = item("resonating_plate", "resonatingPlate");
        filterMaterial = item("filter_material", "filterMaterial");
        spentFilterMaterial = item("spent_filter_material", "spentFilterMaterial");
        radiationMonitor = new com.voidsrift.riftflux.deepresonance.item.ItemRadiationMonitor();
        GameRegistry.registerItem(radiationMonitor, "deepresonance_radiation_monitor");
        for (int i = 0; i < 4; i++) {
            radiationSuit[i] = new com.voidsrift.riftflux.deepresonance.item.ItemRadiationSuit(i);
            GameRegistry.registerItem(radiationSuit[i], "deepresonance_radiation_suit_" + i);
        }
        liquidInjector = new com.voidsrift.riftflux.deepresonance.item.ItemLiquidInjector();
        GameRegistry.registerItem(liquidInjector, "deepresonance_liquid_injector");
        manual = new com.voidsrift.riftflux.deepresonance.item.ItemManual();
        GameRegistry.registerItem(manual, "deepresonance_manual");

        OreDictionary.registerOre("oreResonating", ore);
    }

    private static <T extends Block> T register(T block, String name) {
        block.setBlockName("riftflux.deepresonance." + name);
        GameRegistry.registerBlock(block, ItemBlockDR.class, "deepresonance_" + name);
        return block;
    }

    private static Item item(String name, String texture) {
        Item item = new Item().setUnlocalizedName("riftflux.deepresonance." + name)
                .setTextureName("riftflux:deepresonance/" + texture).setCreativeTab(tab);
        GameRegistry.registerItem(item, "deepresonance_" + name);
        return item;
    }

    public static void init() {
        if (!isEnabled()) {
            return;
        }
        LaserCatalysts.load();
        com.voidsrift.riftflux.deepresonance.tile.TankGroups.register();
        com.voidsrift.riftflux.deepresonance.radiation.RadiationEvents.register();
        recipes();
        GameRegistry.registerWorldGenerator(new DeepResonanceWorldGen(), 5);
    }

    private static void recipes() {
        ItemStack plate = new ItemStack(resonatingPlate);
        ItemStack frame = new ItemStack(machineFrame);
        GameRegistry.addSmelting(ore, new ItemStack(resonatingPlate, 8), 0.0F);
        GameRegistry.addRecipe(new ItemStack(plateBlock), "ppp", "ppp", "ppp", 'p', plate);
        GameRegistry.addShapelessRecipe(new ItemStack(resonatingPlate, 9), plateBlock);
        GameRegistry.addRecipe(frame, "ioi", "oso", "ioi", 'i', Items.iron_ingot, 's', Blocks.stone, 'o', plate);
        GameRegistry.addRecipe(new ItemStack(filterMaterial, 8), "gcg", "csc", "gcg", 'g', Blocks.gravel, 'c', new ItemStack(Items.coal, 1, OreDictionary.WILDCARD_VALUE), 's', Blocks.sand);
        GameRegistry.addRecipe(new ItemStack(denseObsidian, 4), "sos", "oso", "sos", 's', spentFilterMaterial, 'o', Blocks.obsidian);
        GameRegistry.addRecipe(new ItemStack(denseGlass, 4), "sgs", "gog", "sgs", 's', spentFilterMaterial, 'o', Blocks.obsidian, 'g', Blocks.glass);
        GameRegistry.addRecipe(new ItemStack(generator), "nRn", "iMi", "nRn", 'M', frame, 'n', Items.gold_nugget, 'R', Blocks.redstone_block, 'i', Items.iron_ingot);
        GameRegistry.addRecipe(new ItemStack(controller), "rCr", "iMi", "rir", 'M', frame, 'r', Items.redstone, 'C', Items.comparator, 'i', Items.iron_ingot);
        GameRegistry.addRecipe(new ItemStack(collector), " q ", "qMq", "ggg", 'M', frame, 'g', Items.gold_ingot, 'q', Items.quartz);
        GameRegistry.addRecipe(new ItemStack(crystalizer), "ggg", "qMq", "iii", 'M', frame, 'g', Blocks.glass, 'q', Items.quartz, 'i', Items.iron_ingot);
        GameRegistry.addRecipe(new ItemStack(smelter), "ppp", "iMi", "nnn", 'M', frame, 'n', Blocks.nether_brick, 'p', plate, 'i', Items.iron_ingot);
        GameRegistry.addRecipe(new ItemStack(tank), "iii", "ggg", "ipi", 'g', Blocks.glass, 'p', plate, 'i', Items.iron_ingot);
        GameRegistry.addRecipe(new ItemStack(purifier), "ggg", "iMi", "ggg", 'M', frame, 'g', filterMaterial, 'i', Items.iron_ingot);
        GameRegistry.addRecipe(new ItemStack(pedestal), "idi", "iMi", "iCi", 'M', frame, 'd', Blocks.dispenser, 'C', Items.comparator, 'i', Items.iron_ingot);
        GameRegistry.addRecipe(new ItemStack(valve), "gtg", "fMf", "gCg", 'M', frame, 'f', filterMaterial, 'g', Items.gold_nugget, 't', tank, 'C', Items.comparator);
        GameRegistry.addRecipe(new ItemStack(lens), "gpg", "pXp", "gpg", 'g', Blocks.glass_pane, 'p', plate, 'X', Items.emerald);
        GameRegistry.addRecipe(new ItemStack(laser), "ggg", "eMe", "ddd", 'M', frame, 'g', Blocks.glass, 'e', Items.emerald, 'd', Items.diamond);
        GameRegistry.addRecipe(new ItemStack(manual), " o ", "rbr", " r ", 'r', Items.redstone, 'b', Items.book, 'o', ore);
        GameRegistry.addRecipe(new ItemStack(radiationMonitor), "qcq", "tot", "qrq", 'r', Items.redstone, 'q', Items.quartz, 'o', plate, 'c', Items.clock, 't', Items.compass);
        GameRegistry.addRecipe(new ItemStack(radiationSuit[0]), "ppp", "p p", 'p', plate);
        GameRegistry.addRecipe(new ItemStack(radiationSuit[1]), "p p", "ppp", "ppp", 'p', plate);
        GameRegistry.addRecipe(new ItemStack(radiationSuit[2]), "ppp", "p p", "p p", 'p', plate);
        GameRegistry.addRecipe(new ItemStack(radiationSuit[3]), "p p", "p p", 'p', plate);
    }

    public static void initClient() {
        if (!isEnabled() || renderId >= 0) {
            return;
        }
        com.voidsrift.riftflux.deepresonance.client.DeepResonanceClient.init();
    }

    // Shared helpers

    /** Horizontal facing from metadata bits 0-1 (north, south, west, east). */
    public static ForgeDirection facing(int meta) {
        return HORIZONTAL[meta & 3];
    }

    /** Full facing from metadata bits 0-2 (ForgeDirection ordinal). */
    public static ForgeDirection facingFull(int meta) {
        return ForgeDirection.getOrientation(meta & 7);
    }

    /** Sets or clears the active bit (2) of a horizontal machine, only when it changes. */
    public static void setActiveMeta(World world, int x, int y, int z, boolean active) {
        int meta = world.getBlockMetadata(x, y, z);
        int next = active ? meta | 4 : meta & ~4;
        if (next != meta) {
            world.setBlockMetadataWithNotify(x, y, z, next, 2);
        }
    }

    /** Crystal item carrying the tile's stats. */
    public static ItemStack crystalStack(TileCrystal tile) {
        ItemStack stack = new ItemStack(crystal, 1, tile.getColor());
        NBTTagCompound tag = new NBTTagCompound();
        tile.writeStats(tag);
        stack.setTagCompound(tag);
        return stack;
    }

    /** Inserts into an adjacent inventory (not other module machines) or drops above the block. */
    public static void eject(TileEntity from, ItemStack stack) {
        World world = from.getWorldObj();
        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            TileEntity te = world.getTileEntity(from.xCoord + dir.offsetX, from.yCoord + dir.offsetY, from.zCoord + dir.offsetZ);
            if (te instanceof IInventory && !(te instanceof com.voidsrift.riftflux.deepresonance.tile.TileDRInventory)) {
                stack = insert((IInventory) te, stack);
                if (stack == null) {
                    return;
                }
            }
        }
        EntityItem item = new EntityItem(world, from.xCoord + 0.5D, from.yCoord + 1.2D, from.zCoord + 0.5D, stack);
        world.spawnEntityInWorld(item);
    }

    private static ItemStack insert(IInventory inv, ItemStack stack) {
        for (int i = 0; i < inv.getSizeInventory() && stack != null; i++) {
            if (!inv.isItemValidForSlot(i, stack)) {
                continue;
            }
            ItemStack existing = inv.getStackInSlot(i);
            int limit = Math.min(inv.getInventoryStackLimit(), stack.getMaxStackSize());
            if (existing == null) {
                int moved = Math.min(limit, stack.stackSize);
                ItemStack put = stack.copy();
                put.stackSize = moved;
                inv.setInventorySlotContents(i, put);
                stack.stackSize -= moved;
            } else if (existing.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(existing, stack) && existing.stackSize < limit) {
                int moved = Math.min(limit - existing.stackSize, stack.stackSize);
                existing.stackSize += moved;
                stack.stackSize -= moved;
                inv.markDirty();
            }
            if (stack.stackSize <= 0) {
                stack = null;
            }
        }
        return stack;
    }
}
