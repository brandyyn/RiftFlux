package com.voidsrift.riftflux.baubles;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.PlayerOpenContainerEvent;

/** Keeps the visible Baubles slots in the server's active window container. */
public final class BaublesContainerEvents {
    @SubscribeEvent
    public void onOpen(PlayerOpenContainerEvent event) {
        if (!ModConfig.baublesSlotsInInventoryEnabled || event == null
                || event.entityPlayer == null || event.entityPlayer.worldObj.isRemote) {
            return;
        }
        EntityPlayer player = event.entityPlayer;
        if (player.openContainer != null) {
            BaublesInventoryBridge.install(player.openContainer, player);
        }
    }
}
