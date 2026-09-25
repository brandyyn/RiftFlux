package com.voidsrift.riftflux.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;

/** Sends a Creative click through the player's real container. */
public final class CreativeInventoryClickBridge {
    private CreativeInventoryClickBridge() {
    }

    /**
     * GuiContainerCreative replaces the client's openContainer with its fake
     * item-list container. PlayerControllerMP.windowClick uses that field,
     * even when the caller supplies a different window id. Temporarily bind
     * the canonical player container so the local click and packet target the
     * same real Baubles/Battlegear slots.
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
            controller.windowClick(source.windowId, slotNumber, mouseButton, mode, player);
        } finally {
            player.openContainer = previous;
        }
        source.detectAndSendChanges();
        return true;
    }
}
