package com.voidsrift.riftflux.bundles;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Container.slotClick hook: right-clicks with or on a bundle fill or empty it instead of the vanilla click. */
public final class BundleSlotClicks {
    private BundleSlotClicks() {
    }

    /** Returns true when the click was consumed by a bundle. Modes 0 (click) and 5 (drag) as on wiki.vg Click Window. */
    public static boolean onSlotClick(Container container, int slotNumber, int button, int mode, EntityPlayer player) {
        if (mode == 5) {
            button = button == 5 ? 1 : -1;
        } else if (mode != 0) {
            return false;
        }
        if (button != 1 || slotNumber < 0 || slotNumber >= container.inventorySlots.size()) {
            return false;
        }
        ItemStack cursor = player.inventory.getItemStack();
        Slot slot = container.getSlot(slotNumber);
        boolean consumed;
        if (cursor != null && cursor.getItem() instanceof ItemBundle) {
            consumed = ((ItemBundle) cursor.getItem()).onStackClicked(cursor, slot, player);
        } else {
            ItemStack inSlot = slot.getStack();
            consumed = inSlot != null && inSlot.getItem() instanceof ItemBundle
                    && ((ItemBundle) inSlot.getItem()).onClicked(inSlot, cursor, slot, player);
        }
        if (consumed) {
            slot.onSlotChanged();
        }
        return consumed;
    }
}
