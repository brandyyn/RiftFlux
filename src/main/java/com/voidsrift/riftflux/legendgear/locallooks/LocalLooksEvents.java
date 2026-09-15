package com.voidsrift.riftflux.legendgear.locallooks;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

public final class LocalLooksEvents {
    @SubscribeEvent
    public void onEntityConstructing(EntityEvent.EntityConstructing event) {
        if (ModConfig.enableLocalLooksModule && event != null && event.entity instanceof EntityPlayer) {
            LocalLooksPlayerData.register((EntityPlayer) event.entity);
        }
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        if (!ModConfig.enableLocalLooksModule || event == null) {
            return;
        }
        LocalLooksPlayerData source = LocalLooksPlayerData.get(event.original);
        LocalLooksPlayerData target = LocalLooksContent.get(event.entityPlayer);
        if (source != null && target != null) {
            target.copyFrom(source);
        }
    }
}
