package com.voidsrift.riftflux.wolfarmor;

import com.attributestudios.wolfarmor.item.WolfArmorItems;
import com.attributestudios.wolfarmor.item.crafting.RecipeWolfArmorDyes;
import com.attributestudios.wolfarmor.item.crafting.WolfArmorRecipes;
import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.RecipeSorter;

public final class WolfArmourStorageContent {
    public static final int GUI_ID = 64;

    private static boolean preInitialized;
    private static boolean initialized;

    private WolfArmourStorageContent() {
    }

    public static void preInit(FMLPreInitializationEvent event) {
        if (preInitialized || !ModConfig.enableWolfArmourStorageModule) {
            return;
        }
        preInitialized = true;
        WolfArmorItems.init();
    }

    public static void init(FMLInitializationEvent event) {
        if (initialized || !preInitialized) {
            return;
        }
        initialized = true;
        WolfStorageItemMatcher.init();
        RecipeSorter.register(
                "wolfarmor:WolfArmorDyes",
                RecipeWolfArmorDyes.class,
                RecipeSorter.Category.SHAPELESS,
                ""
        );
        WolfArmorRecipes.init();
        MinecraftForge.EVENT_BUS.register(new WolfArmourStorageEvents());
    }
}
