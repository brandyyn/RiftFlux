package com.voidsrift.riftflux.bubblewand.client;

import com.voidsrift.riftflux.bubblewand.ItemBubbleBlower;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.MouseEvent;

/** Ends bubble-wand use when vanilla transfers input ownership to a GUI. */
public final class BubbleWandClientEvents {

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.gui == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayer player = minecraft.thePlayer;
        if (player == null || minecraft.playerController == null) {
            return;
        }
        ItemStack using = player.getItemInUse();
        ItemStack held = player.getHeldItem();
        if (isBubbleBlower(using) || (!player.isUsingItem() && isBubbleBlower(held))) {
            minecraft.playerController.onStoppedUsingItem(player);
        }
    }

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (event.button != 1 || event.buttonstate) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayer player = minecraft.thePlayer;
        if (player == null || minecraft.playerController == null || !isBubbleBlower(player.getItemInUse())) {
            return;
        }
        minecraft.playerController.onStoppedUsingItem(player);
    }

    private static boolean isBubbleBlower(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemBubbleBlower;
    }
}
