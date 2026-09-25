package com.voidsrift.riftflux.legendgear.locallooks;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

public final class LocalLooksEvents {
    @SubscribeEvent
    public void onEntityConstructing(EntityEvent.EntityConstructing event) {
        if (ModConfig.enableLocalLooksModule && event != null && event.entity instanceof EntityPlayer) {
            LocalLooksPlayerData.register((EntityPlayer) event.entity);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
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

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlayerLoaded(PlayerEvent.LoadFromFile event) {
        if (!ModConfig.enableLocalLooksModule || event == null) {
            return;
        }
        // The property has just been loaded from playerdata. Restore the
        // server-world value before login synchronization can broadcast it.
        LocalLooksContent.restoreWorldState(event.entityPlayer);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlayerSaved(PlayerEvent.SaveToFile event) {
        if (!ModConfig.enableLocalLooksModule || event == null) {
            return;
        }
        LocalLooksPlayerData data = LocalLooksContent.get(event.entityPlayer);
        if (data != null) {
            // Keep the world record current whenever Forge writes playerdata,
            // including logout saves, so a reconnect cannot resurrect a stale
            // or default skin.
            LocalLooksContent.saveWorldState(event.entityPlayer, data);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
        this.restoreAndSync(event == null ? null : event.player);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
        this.restoreAndSync(event == null ? null : event.player);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        this.restoreAndSync(event == null ? null : event.player);
    }

    private void restoreAndSync(EntityPlayer player) {
        if (!ModConfig.enableLocalLooksModule || !(player instanceof EntityPlayerMP)) {
            return;
        }
        LocalLooksPlayerData data = LocalLooksContent.restoreWorldState(player);
        if (data != null) {
            LocalLooksContent.syncToEveryone((EntityPlayerMP) player, data);
            LocalLooksContent.syncWorldStateTo((EntityPlayerMP) player);
        }
    }
}
