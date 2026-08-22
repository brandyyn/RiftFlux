package net.mcft.copy.betterstorage;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.CreativeTabRegistry;
import net.mcft.copy.betterstorage.addon.Addon;
import net.mcft.copy.betterstorage.config.Config;
import net.mcft.copy.betterstorage.config.GlobalConfig;
import net.mcft.copy.betterstorage.content.BetterStorageEntities;
import net.mcft.copy.betterstorage.content.BetterStorageItems;
import net.mcft.copy.betterstorage.content.BetterStorageTileEntities;
import net.mcft.copy.betterstorage.content.BetterStorageTiles;
import net.mcft.copy.betterstorage.item.EnchantmentBetterStorage;
import net.mcft.copy.betterstorage.misc.CreativeTabBetterStorage;
import net.mcft.copy.betterstorage.misc.DungeonLoot;
import net.mcft.copy.betterstorage.misc.Recipes;
import net.mcft.copy.betterstorage.network.ChannelHandler;
import net.mcft.copy.betterstorage.proxy.CommonProxy;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraftforge.common.config.Configuration;

import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public final class BetterStorage {

	public static CommonProxy proxy;
	
	public static ChannelHandler networkChannel;
	
	public static Logger log;
	
	public static CreativeTabs creativeTab;
	
	public static Config globalConfig;
	
	private BetterStorage() { }

	public static void unregisterCreativeTab() {
		CreativeTabRegistry.unregister(creativeTab);
		creativeTab = null;
	}

	public static void preInit(FMLPreInitializationEvent event, CommonProxy moduleProxy,
	                           Configuration riftFluxConfig) {
		if (!ModConfig.enableBetterStorageModule) {
			unregisterCreativeTab();
			return;
		}
		
		proxy = moduleProxy;
		networkChannel = new ChannelHandler();
		log = event.getModLog();
		creativeTab = new CreativeTabBetterStorage();
		
		Addon.initialize();
		
		globalConfig = new GlobalConfig(riftFluxConfig, "BetterStorage");
		Addon.setupConfigsAll();
		globalConfig.load();
		globalConfig.save();
		
		BetterStorageTiles.initialize();
		BetterStorageItems.initialize();
		
		EnchantmentBetterStorage.initialize();
		
		BetterStorageTileEntities.register();
		BetterStorageEntities.register();
		DungeonLoot.add();
		
	}
	
	public static void load(FMLInitializationEvent event) {
		
		Recipes.add();
		proxy.initialize();
		
	}
	
	public static void postInit(FMLPostInitializationEvent event) {
		Addon.postInitializeAll();
	}
	
}
