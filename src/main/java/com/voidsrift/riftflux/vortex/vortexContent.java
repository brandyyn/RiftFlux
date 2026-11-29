package com.voidsrift.riftflux.vortex;

import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.rose.RiftRoseContent;
import com.voidsrift.riftflux.vortex.block.ModBlocks;
import com.voidsrift.riftflux.vortex.event.EntityEventHandler;
import com.voidsrift.riftflux.vortex.event.KeyEventHandler;
import com.voidsrift.riftflux.vortex.event.ModEvents;
import com.voidsrift.riftflux.vortex.event.RespawnDelayEventHandler;
import com.voidsrift.riftflux.vortex.event.StarmetalEvents;
import com.voidsrift.riftflux.vortex.event.WorldEventHandler;
import com.voidsrift.riftflux.vortex.enchantment.StarSparkleContent;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.hellforge.HellforgeContent;
import com.voidsrift.riftflux.vortex.hexxitgear.HexxitGearContent;
import com.voidsrift.riftflux.vortex.lib.crafting.ModRecipes;
import com.voidsrift.riftflux.vortex.lib.helper.ModHelpers;
import com.voidsrift.riftflux.vortex.network.ModPackets;
import com.voidsrift.riftflux.vortex.proxy.GuiProxy;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.relauncher.Side;
import net.minecraftforge.common.MinecraftForge;


public final class vortexContent {
    private static boolean clientHooksRegistered = false;

    private vortexContent() {
    }

    public static void preInit(FMLPreInitializationEvent event) {
        // Potions are referenced by several items (e.g. Highland Spirit). If this isn't
        // initialized, those items will NPE on the server.
        com.voidsrift.riftflux.vortex.potion.ModPotions.init();
        ModBlocks.init();
        ModItems.init();
        ModBlocks.registerGlintTorchRecipes();
        HellforgeContent.preInit();
        RiftRoseContent.preInit();
        StarSparkleContent.preInit();
        HexxitGearContent.preInit();
        ModPackets.init();
        ModHelpers.init();
    }

    public static void init(FMLInitializationEvent event) {
        ModRecipes.init();
        RiftRoseContent.init();
        HexxitGearContent.init();
        StarSparkleContent.init();

        // Events
        MinecraftForge.EVENT_BUS.register(new com.voidsrift.riftflux.vortex.event.CraftingEventHandler());
        // Placed TNT ignition must be on Forge's authoritative server event bus.
        // Register explicitly instead of relying on annotation discovery, which
        // is not guaranteed for every dev or packaged installation.
        MinecraftForge.EVENT_BUS.register(new com.voidsrift.riftflux.entity.TntIgnitionEvents());
        MinecraftForge.EVENT_BUS.register(new StarmetalEvents());
        MinecraftForge.EVENT_BUS.register(new EntityEventHandler());
        // Zero cost when off: the respawn delay is disabled by default (DeathRespawnDelaySeconds = 0),
        // matching the respawn-blocking mixin, which is also registered only when enabled.
        if (com.voidsrift.riftflux.vortex.respawn.RespawnDelayHelper.isEnabled()) {
            RespawnDelayEventHandler respawnDelayEventHandler = new RespawnDelayEventHandler();
            MinecraftForge.EVENT_BUS.register(respawnDelayEventHandler);
            FMLCommonHandler.instance().bus().register(respawnDelayEventHandler);
        }
        if (com.voidsrift.riftflux.ModConfig.enableUnloader) {
            WorldEventHandler worldEventHandler = new WorldEventHandler();
            MinecraftForge.EVENT_BUS.register(worldEventHandler);
            FMLCommonHandler.instance().bus().register(worldEventHandler);
        }

        // GUI
        NetworkRegistry.INSTANCE.registerGuiHandler(riftflux.instance, new GuiProxy());

        // Client-only
        if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
            initClient();
        }
    }

    public static void initClient() {
        if (clientHooksRegistered) {
            return;
        }
        clientHooksRegistered = true;

        try {
            FMLCommonHandler.instance().bus().register(new KeyEventHandler());
            // Key bindings are client-only and must be registered explicitly.
            KeyEventHandler.registerKeyBindings();
            com.voidsrift.riftflux.vortex.client.ArmourSetAbilityKeyHandler.register();
        } catch (Throwable ignored) {
        }
        ModBlocks.initClient();
        HellforgeContent.initClient();
        HexxitGearContent.initClient();
        try {
            com.voidsrift.riftflux.vortex.client.render.ModRenderers.init();
        } catch (Throwable ignored) {
        }

        // Client-only GUI hooks (e.g. Rucksack inventory button).
        try {
            com.voidsrift.riftflux.vortex.event.GuiEventHandler guiEventHandler =
                    new com.voidsrift.riftflux.vortex.event.GuiEventHandler();
            MinecraftForge.EVENT_BUS.register(guiEventHandler);
            FMLCommonHandler.instance().bus().register(guiEventHandler);
            MinecraftForge.EVENT_BUS.register(new com.voidsrift.riftflux.vortex.event.RenderEventHandler());
        } catch (Throwable ignored) {
        }
    }

    public static void postInit(FMLPostInitializationEvent event) {
        // Preserve optional compat hooks inside their own modules.
        ModItems.postInitCompat();
        ModRecipes.postInit();
        HellforgeContent.postInit();
        HexxitGearContent.postInit();
        // Register after Spice of Life's init-time food duration handler so this
        // bonus scales its final eating duration instead of replacing it.
        MinecraftForge.EVENT_BUS.register(new com.voidsrift.riftflux.vortex.event.GluttonyCharmEatingSpeedHandler());
    }

}
