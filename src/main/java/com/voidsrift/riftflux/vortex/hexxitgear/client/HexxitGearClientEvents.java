package com.voidsrift.riftflux.vortex.hexxitgear.client;

import com.voidsrift.riftflux.vortex.hexxitgear.item.ItemHexxitCape;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.client.event.RenderPlayerEvent;
import rpgInventory.gui.rpginv.PlayerRpgInventory;

public final class HexxitGearClientEvents {
    private static final HexxitGearClientEvents INSTANCE = new HexxitGearClientEvents();

    private HexxitGearClientEvents() {
    }

    public static void init() {
        if (MoonlitVoidLotusRenderIds.renderId < 0) {
            MoonlitVoidLotusRenderIds.renderId = RenderingRegistry.getNextAvailableRenderId();
            RenderingRegistry.registerBlockHandler(new RenderMoonlitVoidLotus());
        }
        MinecraftForge.EVENT_BUS.register(INSTANCE);
    }

    /** Equipped Hexxit capes always suppress the player's Mojang profile cape. */
    @SubscribeEvent
    public void onRenderCape(RenderPlayerEvent.Specials.Pre event) {
        PlayerRpgInventory inventory = PlayerRpgInventory.get(event.entityPlayer);
        ItemStack cloak = inventory == null ? null : inventory.getCloak();
        if (cloak != null && cloak.getItem() instanceof ItemHexxitCape) {
            event.renderCape = false;
        }
    }

}
