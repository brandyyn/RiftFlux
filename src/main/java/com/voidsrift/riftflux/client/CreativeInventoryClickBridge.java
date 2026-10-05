package com.voidsrift.riftflux.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.net.MsgCreativeAccessoryClick;
import net.minecraft.item.ItemStack;

/** Sends a Creative click through the player's real container. */
public final class CreativeInventoryClickBridge {
    private CreativeInventoryClickBridge() {
    }

    /**
     * GuiContainerCreative replaces the client's openContainer with its fake
     * item-list container and creates catalogue cursors locally. Send the
     * cursor with the click, and predict against the canonical container so
     * both sides operate on the same real Baubles/Battlegear slots.
     */
    public static boolean click(EntityPlayer player, Container source,
                                int slotNumber, int mouseButton, int mode) {
        if (player == null || source == null || slotNumber < 0) {
            return false;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        PlayerControllerMP controller = minecraft == null ? null : minecraft.playerController;
        if (controller == null) {
            return false;
        }

        Container previous = player.openContainer;
        try {
            player.openContainer = source;
            // Creative's catalogue cursor exists only on the client. Include
            // it with this click before local prediction consumes the stack.
            RFNetwork.CH.sendToServer(new MsgCreativeAccessoryClick(slotNumber, mouseButton, mode,
                    ItemStack.copyItemStack(player.inventory.getItemStack())));
            source.slotClick(slotNumber, mouseButton, mode, player);
        } finally {
            player.openContainer = previous;
        }
        source.detectAndSendChanges();
        return true;
    }
}
