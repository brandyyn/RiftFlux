package com.voidsrift.riftflux.chronos;

import com.voidsrift.riftflux.ModConfig;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import net.minecraft.entity.player.EntityPlayerMP;

/** Registers server-to-client scale synchronization for integrated Chronos. */
@EventBusSubscriber
public final class ChronosContent {
    private ChronosContent() {
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        sync(event.player);
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        sync(event.player);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event.player);
    }

    private static void sync(net.minecraft.entity.player.EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            ChronosClock.syncPlayer((EntityPlayerMP) player);
        }
    }

    @EventBusSubscriber.Condition
    public static boolean shouldRegister() {
        return ModConfig.enableChronosModule;
    }
}
