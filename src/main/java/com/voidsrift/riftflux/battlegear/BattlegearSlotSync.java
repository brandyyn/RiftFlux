package com.voidsrift.riftflux.battlegear;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import mods.battlegear2.Battlegear;
import mods.battlegear2.packet.BattlegearSyncItemPacket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

/**
 * Sends Battlegear's extended inventory to the owning client at lifecycle
 * boundaries.  Battlegear's normal dirty/update-rate packet is broadcast to
 * tracking players, not the player who owns the inventory, so the owner can
 * otherwise see empty weapon slots until the next periodic packet.
 */
public final class BattlegearSlotSync {
    public static final BattlegearSlotSync INSTANCE = new BattlegearSlotSync();

    private BattlegearSlotSync() {
    }

    public static void syncToOwner(EntityPlayer player) {
        if (!(player instanceof EntityPlayerMP)
                || player.worldObj == null
                || player.worldObj.isRemote
                || Battlegear.packetHandler == null) {
            return;
        }

        EntityPlayerMP owner = (EntityPlayerMP) player;
        Battlegear.packetHandler.sendPacketToPlayer(
                new BattlegearSyncItemPacket(owner).generatePacket(), owner);
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
        syncToOwner(event.player);
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
        syncToOwner(event.player);
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        syncToOwner(event.player);
    }
}
