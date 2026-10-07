package com.voidsrift.riftflux.baubles;

import baubles.api.IBauble;
import baubles.common.Baubles;
import baubles.common.container.InventoryBaubles;
import baubles.common.lib.PlayerHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Applies a Baubles packet after it has been moved to the client thread. */
public final class BaublesPacketSyncClient {
    private BaublesPacketSyncClient() {
    }

    public static void apply(int slot, int playerId, ItemStack bauble, boolean initial) {
        if (Baubles.proxy == null) {
            return;
        }
        World world = Baubles.proxy.getClientWorld();
        if (world == null) {
            return;
        }
        Entity entity = world.getEntityByID(playerId);
        if (!(entity instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) entity;
        InventoryBaubles inventory = PlayerHandler.getPlayerBaubles(player);
        if (inventory == null) {
            return;
        }

        // Packet data is external to the container and older saves can carry
        // a normal inventory item in a Baubles slot. Never install that item
        // directly into the canonical array; InventoryBaubles assumes every
        // non-null entry implements IBauble during its next update.
        if (bauble != null && !(bauble.getItem() instanceof IBauble)) {
            bauble = null;
        }

        if (initial) {
            if (slot == 0) {
                PlayerHandler.clearClientPlayerBaubles();
            }
            inventory = PlayerHandler.getPlayerBaubles(player);
            if (inventory == null) {
                return;
            }
            BaubleSlotRegistry.ensureInventoryCapacity(inventory);
            if (slot < 0 || slot >= inventory.stackList.length) {
                return;
            }
            inventory.stackList[slot] = bauble;
            if (bauble != null && bauble.getItem() instanceof IBauble) {
                ((IBauble) bauble.getItem()).onPlayerLoad(bauble, player);
            }
        } else {
            BaubleSlotRegistry.ensureInventoryCapacity(inventory);
            if (slot < 0 || slot >= inventory.getSizeInventory()) {
                return;
            }
            inventory.setInventorySlotContents(slot, bauble);
        }

        BaublesInventoryBridge.rebindPlayer(player);
        // Legacy initial packets write directly into stackList, bypassing setters.
        if (initial) makamys.satchels.Satchels.onEquipmentChanged(player);
    }
}
