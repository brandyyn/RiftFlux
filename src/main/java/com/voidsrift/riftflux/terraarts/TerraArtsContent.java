package com.voidsrift.riftflux.terraarts;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.terramine.TerrariaContent;
import com.voidsrift.riftflux.util.LegacyRegistryAliasHelper;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraftforge.common.MinecraftForge;
import terraWorld.terraArts.Common.Registry.BlockRegistry;
import terraWorld.terraArts.Common.Registry.CommonRegistry;
import terraWorld.terraArts.Common.Registry.EntityRegistry;
import terraWorld.terraArts.Common.Registry.ItemRegistry;
import terraWorld.terraArts.Common.Registry.TileRegistry;
import terraWorld.terraArts.Mod.TerraArts;
import terraWorld.terraArts.Utils.TAConfig;
import terraWorld.terraArts.Utils.TAEventHandler;
import terraWorld.terraArts.Utils.TAPlayerTickHandler;
import terraWorld.terraArts.Utils.TAPlayerTracker;

public final class TerraArtsContent {
    public static final int BLOCK_GUI_ID = 374436;

    private static boolean preInitialized;
    private static boolean initialized;

    private TerraArtsContent() {
    }

    public static boolean isEnabled() {
        return ModConfig.enableTerraArtsModule;
    }

    public static void preInit(FMLPreInitializationEvent event) {
        if (!isEnabled() || preInitialized) {
            return;
        }
        preInitialized = true;

        TerraArts.bootstrap(riftflux.instance);
        TAConfig.syncFromModConfig();
        BlockRegistry.register();
        ItemRegistry.register();
        EntityRegistry.register();
        TileRegistry.register();

        TAEventHandler events = new TAEventHandler();
        TAPlayerTracker tracker = new TAPlayerTracker();
        TAPlayerTickHandler ticks = new TAPlayerTickHandler();
        MinecraftForge.EVENT_BUS.register(events);
        MinecraftForge.EVENT_BUS.register(tracker);
        MinecraftForge.EVENT_BUS.register(ticks);
        FMLCommonHandler.instance().bus().register(tracker);
        FMLCommonHandler.instance().bus().register(ticks);
    }

    public static void init(FMLInitializationEvent event) {
        if (!isEnabled() || initialized) {
            return;
        }
        initialized = true;
        CommonRegistry.register();
    }

    public static Item resolveLegacyItemAlias(String fullName) {
        if (!isTerraArtsName(fullName)) {
            return null;
        }
        String key = fullName.substring(fullName.indexOf(':') + 1);
        if ("ta.key".equalsIgnoreCase(key)) {
            return ItemRegistry.key;
        }
        Item item = ItemRegistry.getByRegistryName(key);
        if (item != null) {
            return item;
        }
        Block chest = resolveChestReplacement(key);
        return chest == null ? null : Item.getItemFromBlock(chest);
    }

    public static Block resolveLegacyBlockAlias(String fullName) {
        if (!isTerraArtsName(fullName)) {
            return null;
        }
        String key = fullName.substring(fullName.indexOf(':') + 1);
        Block block = BlockRegistry.getByRegistryName(key);
        if (block != null) {
            return block;
        }
        return resolveChestReplacement(key);
    }

    public static void registerLegacyAliases() {
        if (!isEnabled()) return;
        LegacyRegistryAliasHelper.registerItemAliases(ItemRegistry.key, "terraarts:ta.key");
        for (String name : ItemRegistry.arts.keySet()) {
            LegacyRegistryAliasHelper.registerItemAliases(ItemRegistry.arts.get(name), "terraarts:" + name);
        }
        String[] blockNames = {"tTable", "ironChest", "goldChest", "diamondChest", "gemChest", "darknessChest"};
        for (String name : blockNames) {
            Block block = BlockRegistry.getByRegistryName(name);
            if (block == null) {
                block = resolveChestReplacement(name);
            }
            LegacyRegistryAliasHelper.registerBlockAliases(block, "terraarts:" + name);
            LegacyRegistryAliasHelper.registerItemAliases(Item.getItemFromBlock(block), "terraarts:" + name);
        }
    }

    private static Block resolveChestReplacement(String name) {
        if (name == null || !ModConfig.enableTerraModule) {
            return null;
        }
        if ("ironChest".equalsIgnoreCase(name)) {
            return TerrariaContent.terraMineChestBlock;
        }
        if ("goldChest".equalsIgnoreCase(name)) {
            return TerrariaContent.terraMineGoldChestBlock;
        }
        if ("diamondChest".equalsIgnoreCase(name)) {
            return TerrariaContent.terraMineDiamondChestBlock;
        }
        if ("gemChest".equalsIgnoreCase(name)) {
            return TerrariaContent.terraMineGemstoneChestBlock;
        }
        if ("darknessChest".equalsIgnoreCase(name)) {
            return TerrariaContent.terraMineDarknessChestBlock;
        }
        return null;
    }

    private static boolean isTerraArtsName(String fullName) {
        return fullName != null && fullName.regionMatches(true, 0, "terraarts:", 0, "terraarts:".length());
    }
}
