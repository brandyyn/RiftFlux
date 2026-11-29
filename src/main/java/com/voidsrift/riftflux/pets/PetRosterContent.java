package com.voidsrift.riftflux.pets;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;

public final class PetRosterContent {
    public static Item ocarina;
    private static boolean preInitialized;
    private static boolean initialized;

    private PetRosterContent() {
    }

    public static void preInit(FMLPreInitializationEvent event) {
        if (preInitialized) {
            return;
        }
        preInitialized = true;
        if (!ModConfig.enablePetRosterSystem) {
            return;
        }
        ocarina = new ItemPetOcarina();
        GameRegistry.registerItem(ocarina, "pet_ocarina");
    }

    public static void init(FMLInitializationEvent event) {
        if (initialized) {
            return;
        }
        initialized = true;
        if (!ModConfig.enablePetRosterSystem || ocarina == null) {
            return;
        }
        PetRosterEvents events = new PetRosterEvents();
        MinecraftForge.EVENT_BUS.register(events);
        // WorldTickEvent is published on Forge's FML bus, not the
        // MinecraftForge event bus.  PetRosterEvents uses that tick to retry
        // tame discovery after the interaction handler has written ownership
        // and to tick already-tracked pets.  Without this registration newly
        // tamed pets remained pending until the next login/chunk join.
        FMLCommonHandler.instance().bus().register(events);
        GameRegistry.addRecipe(
                new ItemStack(ocarina, 1, 0),
                " C ", "CRC",
                'C', Blocks.hardened_clay,
                'R', Items.reeds
        );
        for (int color = 0; color < 16; ++color) {
            GameRegistry.addRecipe(
                    new ItemStack(ocarina, 1, color + 1),
                    " C ", "CRC",
                    'C', new ItemStack(Blocks.stained_hardened_clay, 1, color),
                    'R', Items.reeds
            );
        }
    }
}
