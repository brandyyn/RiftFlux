/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  cpw.mods.fml.common.gameevent.PlayerEvent$PlayerChangedDimensionEvent
 *  cpw.mods.fml.common.gameevent.PlayerEvent$PlayerLoggedInEvent
 *  cpw.mods.fml.common.gameevent.PlayerEvent$PlayerLoggedOutEvent
 *  cpw.mods.fml.common.gameevent.PlayerEvent$PlayerRespawnEvent
 *  net.minecraft.entity.player.EntityPlayerMP
 */
package rpgInventory.handlers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.voidsrift.riftflux.rpginventory.RpgInventoryBaubleBridge;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import net.minecraft.entity.player.EntityPlayerMP;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.handlers.packets.PacketHelper;

public class PlayerTracker {
    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        RpgInventoryBaubleBridge.migrateLegacySlots(e.player, PlayerRpgInventory.get(e.player).armorSlots);
        RpgInventoryBaubleBridge.migrateMisplacedItems(e.player);
        if (!e.player.worldObj.isRemote) {
            PacketHelper.syncOwnInventory((EntityPlayerMP)e.player, PlayerRpgInventory.get(e.player));
        }
        PlayerRpgInventory.get(e.player);
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent e) {
        RpgInventoryBaubleBridge.migrateLegacySlots(e.player, PlayerRpgInventory.get(e.player).armorSlots);
        RpgInventoryBaubleBridge.migrateMisplacedItems(e.player);
        if (!e.player.worldObj.isRemote) {
            PacketHelper.syncOwnInventory((EntityPlayerMP)e.player, PlayerRpgInventory.get(e.player));
        }
        PlayerRpgInventory.get(e.player);
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent e) {
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent e) {
        RpgInventoryBaubleBridge.migrateLegacySlots(e.player, PlayerRpgInventory.get(e.player).armorSlots);
        RpgInventoryBaubleBridge.migrateMisplacedItems(e.player);
        if (!e.player.worldObj.isRemote) {
            PacketHelper.syncOwnInventory((EntityPlayerMP)e.player, PlayerRpgInventory.get(e.player));
        }
        PlayerRpgInventory.get(e.player);
    }
}
