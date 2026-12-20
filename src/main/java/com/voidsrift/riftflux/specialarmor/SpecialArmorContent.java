package com.voidsrift.riftflux.specialarmor;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.EnchantmentIdGuard;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraftforge.common.MinecraftForge;

public final class SpecialArmorContent {
    public static Item slimeHelmet;
    public static Item doubleJumpBoots;
    public static Item skates;
    public static Item heavyBoots;

    private static boolean preInited;
    private static boolean initialized;
    private static boolean clientInited;

    private SpecialArmorContent() {
    }

    public static void preInit(FMLPreInitializationEvent event) {
        if (preInited) {
            return;
        }
        preInited = true;
        if (!ModConfig.enableSpecialArmorModule) {
            return;
        }

        if (ModConfig.slimeyEnchantmentEnabled) {
            int id = ModConfig.slimeyEnchantmentId;
            EnchantmentIdGuard.requireFree(id, "Slimey", "specialarmor.SlimeyEnchantmentId");
            Enchantment.addToBookList(new EnchantmentSlimey(id));
        }

        slimeHelmet = new ItemSpecialArmorPiece(ItemArmor.ArmorMaterial.IRON, 2, 0, "slimehelmet", "slimehelmet", "specialarmor2_1.png", "tooltip.riftflux.specialarmor.slimehelmet");
        doubleJumpBoots = new ItemSpecialArmorPiece(ItemArmor.ArmorMaterial.CHAIN, 1, 3, "doublejumpboots", "doublejumpboots", "specialarmor6_1.png", "tooltip.riftflux.specialarmor.doublejumpboots");
        skates = new ItemSpecialArmorPiece(ItemArmor.ArmorMaterial.IRON, 2, 3, "skates", "skates", "specialarmor5_1.png", "tooltip.riftflux.specialarmor.skates");
        heavyBoots = new ItemSpecialArmorPiece(ItemArmor.ArmorMaterial.IRON, 2, 3, "heavyboots", "heavyboots", "specialarmor_1.png", "tooltip.riftflux.specialarmor.heavyboots");

        GameRegistry.registerItem(slimeHelmet, "slime_helmet");
        GameRegistry.registerItem(doubleJumpBoots, "double_jump_boots");
        GameRegistry.registerItem(skates, "skates");
        GameRegistry.registerItem(heavyBoots, "heavy_boots");
    }

    public static void init(FMLInitializationEvent event) {
        if (initialized) {
            return;
        }
        initialized = true;
        if (!ModConfig.enableSpecialArmorModule) {
            return;
        }
        if (ModConfig.slimeyEnchantmentEnabled) {
            MinecraftForge.EVENT_BUS.register(new SlimeyBootsEvents());
        }
    }

    public static void initClient() {
        if (clientInited) {
            return;
        }
        clientInited = true;
        if (!ModConfig.enableSpecialArmorModule) {
            return;
        }
        FMLCommonHandler.instance().bus().register(new SpecialArmorClientEvents());
    }

}
