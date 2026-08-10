package com.voidsrift.riftflux.chronos;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import net.minecraft.entity.player.EntityPlayerMP;

/** Registers server-to-client scale synchronization for integrated Chronos. */
public final class ChronosContent {
    private static boolean initialized;

    private ChronosContent() {
    }

    public static void init() {
        if (initialized || !ModConfig.enableChronosModule) {
            return;
        }
        initialized = true;
        FMLCommonHandler.instance().bus().register(new ChronosContent());
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        sync(event.player);
    }

    @SubscribeEvent
    public void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        sync(event.player);
    }

    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event.player);
    }

    private static void sync(net.minecraft.entity.player.EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            ChronosClock.syncPlayer((EntityPlayerMP) player);
        }
    }
}
