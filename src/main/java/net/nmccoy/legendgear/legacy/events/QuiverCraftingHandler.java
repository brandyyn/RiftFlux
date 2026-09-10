package net.nmccoy.legendgear.legacy.events;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.items.Quiver;
import net.nmccoy.legendgear.legacy.recipes.QuiverArrowLockRecipe;

/** Keeps the arrow used to select a quiver type; it is not reserve ammunition. */
public final class QuiverCraftingHandler {
    @SubscribeEvent
    public void onQuiverTypeCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event == null || event.player == null || event.crafting == null
                || event.crafting.getItem() != LegendGear.quiver || event.craftMatrix == null) {
            return;
        }

        IInventory matrix = event.craftMatrix;
        boolean locking = QuiverArrowLockRecipe.matchesLocking(matrix, LegendGear.quiver);
        boolean unlocking = QuiverArrowLockRecipe.matchesUnlocking(matrix, LegendGear.quiver);
        if (!locking && !unlocking) {
            return;
        }

        ItemStack arrow = QuiverArrowLockRecipe.findArrow(matrix, LegendGear.quiver);
        if (arrow == null) {
            return;
        }
        if (unlocking) {
            Quiver.markUnlockCrafting(QuiverArrowLockRecipe.findQuiver(matrix, LegendGear.quiver));
        }

        if (!event.player.worldObj.isRemote) {
            giveBackArrow(event.player, arrow);
        }
    }

    private static void giveBackArrow(EntityPlayer player, ItemStack source) {
        ItemStack refund = source.copy();
        refund.stackSize = 1;
        if (!player.inventory.addItemStackToInventory(refund) && refund.stackSize > 0) {
            player.dropPlayerItemWithRandomChoice(refund, false);
        }
    }
}
