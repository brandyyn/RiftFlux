package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.common.BaublesConfig;
import baubles.common.container.ContainerPlayerExpanded;
import baubles.common.container.InventoryBaubles;
import baubles.common.container.SlotBauble;
import com.voidsrift.riftflux.baubles.BaubleSlotRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds configured Baubles slots beyond Baubles Expanded's legacy first 20. */
@Mixin(value = ContainerPlayerExpanded.class, remap = false)
public abstract class MixinContainerPlayerExpanded_DynamicSlots extends Container {
    @Shadow private int baubleFirstSlotIndex;
    @Shadow private int baubleSlotCount;
    @Shadow private void unequipBauble(ItemStack stack) {
        throw new AssertionError("shadow");
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void rf$addExtraBaubleSlots(InventoryPlayer inventory, boolean localWorld,
                                         EntityPlayer player, CallbackInfo ci) {
        InventoryBaubles baubles = ((ContainerPlayerExpanded) (Object) this).baubles;
        int capacity = BaubleSlotRegistry.capacity();
        int insertionIndex = baubleFirstSlotIndex + baubleSlotCount;
        for (int index = 20; index < capacity; ++index) {
            String type = BaubleSlotRegistry.getSlotType(index);
            if (!BaublesConfig.showUnusedSlots && "unknown".equals(type)) {
                continue;
            }
            SlotBauble slot = new SlotBauble(baubles, type, index, -18, 12 + index * 18);
            inventorySlots.add(insertionIndex, slot);
            inventoryItemStacks.add(insertionIndex, null);
            ++insertionIndex;
            ++baubleSlotCount;
        }
        for (int slotIndex = 0; slotIndex < inventorySlots.size(); ++slotIndex) {
            ((Slot) inventorySlots.get(slotIndex)).slotNumber = slotIndex;
        }
    }

    /**
     * ContainerPlayerExpanded uses vanilla's four-argument merge for several
     * transfer branches. Vanilla assumes its range contains only compatible
     * slots, but the expanded container's calculated ranges can contain
     * SlotBauble instances once custom slots are inserted. Make that merge
     * honor the destination slot's contract at the call site that can reach
     * the Baubles inventory.
     */
    @Redirect(
            method = {"transferStackInSlot", "func_82846_b"},
            require = 0,
            at = @At(
                    value = "INVOKE",
                    target = "Lbaubles/common/container/ContainerPlayerExpanded;mergeItemStack(Lnet/minecraft/item/ItemStack;IIZ)Z"
            )
    )
    private boolean rf$mergeItemStackWithSlotValidity(ContainerPlayerExpanded container,
                                                        ItemStack sourceStack,
                                                        int startIndex,
                                                        int endIndex,
                                                        boolean reverse) {
        return rf$mergeItemStack(container, sourceStack, startIndex, endIndex, reverse);
    }

    /**
     * Baubles routes an IBauble through its private priority helper before it
     * reaches the normal transfer method.  That helper also calls the raw
     * four-argument merge, so it needs the same destination-slot validation or
     * a charm/gauntlet can be written into the wrong Bauble type.
     */
    @Redirect(
            method = "tryMergeIntoBaubleSlotsByPriority",
            require = 0,
            at = @At(
                    value = "INVOKE",
                    target = "Lbaubles/common/container/ContainerPlayerExpanded;mergeItemStack(Lnet/minecraft/item/ItemStack;IIZ)Z"
            )
    )
    private boolean rf$mergePriorityItemStackWithSlotValidity(ContainerPlayerExpanded container,
                                                                ItemStack sourceStack,
                                                                int startIndex,
                                                                int endIndex,
                                                                boolean reverse) {
        return rf$mergeItemStack(container, sourceStack, startIndex, endIndex, reverse);
    }

    @Unique
    private static boolean rf$mergeItemStack(Container container, ItemStack sourceStack,
                                             int startIndex, int endIndex, boolean reverse) {
        ItemStack targetStack;
        Slot targetSlot;
        boolean merged = false;
        int index = reverse ? endIndex - 1 : startIndex;

        if (sourceStack.isStackable()) {
            while (sourceStack.stackSize > 0
                    && ((!reverse && index < endIndex) || (reverse && index >= startIndex))) {
                targetSlot = (Slot) container.inventorySlots.get(index);
                if (rf$isTransferDestination(targetSlot, sourceStack)) {
                    targetStack = targetSlot.getStack();
                    if (targetStack != null
                            && targetStack.getItem() == sourceStack.getItem()
                            && (!sourceStack.getHasSubtypes()
                            || sourceStack.getItemDamage() == targetStack.getItemDamage())
                            && ItemStack.areItemStackTagsEqual(sourceStack, targetStack)) {
                        int combinedSize = targetStack.stackSize + sourceStack.stackSize;
                        if (combinedSize <= sourceStack.getMaxStackSize()) {
                            sourceStack.stackSize = 0;
                            targetStack.stackSize = combinedSize;
                            targetSlot.onSlotChanged();
                            return true;
                        }
                        if (targetStack.stackSize < sourceStack.getMaxStackSize()) {
                            sourceStack.stackSize -= sourceStack.getMaxStackSize() - targetStack.stackSize;
                            targetStack.stackSize = sourceStack.getMaxStackSize();
                            targetSlot.onSlotChanged();
                            merged = true;
                        }
                    }
                }
                index = reverse ? index - 1 : index + 1;
            }
        }

        index = reverse ? endIndex - 1 : startIndex;
        while ((!reverse && index < endIndex) || (reverse && index >= startIndex)) {
            targetSlot = (Slot) container.inventorySlots.get(index);
            if (rf$isTransferDestination(targetSlot, sourceStack) && targetSlot.getStack() == null) {
                targetSlot.putStack(sourceStack.copy());
                targetSlot.onSlotChanged();
                sourceStack.stackSize = 0;
                return true;
            }
            index = reverse ? index - 1 : index + 1;
        }
        return merged;
    }

    /**
     * Baubles Expanded uses this overload for the final shift-click branch,
     * but its implementation never asks the destination slot whether the
     * stack is valid. That lets an unrelated item enter a SlotBauble and
     * corrupt the canonical Baubles inventory before the next sync.
     */
    @Overwrite
    protected boolean mergeItemStack(ItemStack sourceStack, int startIndex, int endIndex,
                                     boolean reverse, Slot sourceSlot) {
        ItemStack targetStack;
        Slot targetSlot;
        boolean merged = false;
        int index = reverse ? endIndex - 1 : startIndex;

        if (sourceStack.isStackable()) {
            while (sourceStack.stackSize > 0
                    && ((!reverse && index < endIndex) || (reverse && index >= startIndex))) {
                targetSlot = (Slot) inventorySlots.get(index);
                if (rf$isTransferDestination(targetSlot, sourceStack)) {
                    targetStack = targetSlot.getStack();
                    if (targetStack != null
                            && targetStack.getItem() == sourceStack.getItem()
                            && (!sourceStack.getHasSubtypes()
                            || sourceStack.getItemDamage() == targetStack.getItemDamage())
                            && ItemStack.areItemStackTagsEqual(sourceStack, targetStack)) {
                        int combinedSize = targetStack.stackSize + sourceStack.stackSize;
                        if (combinedSize <= sourceStack.getMaxStackSize()) {
                            if (sourceSlot instanceof SlotBauble) {
                                unequipBauble(sourceStack);
                            }
                            sourceStack.stackSize = 0;
                            targetStack.stackSize = combinedSize;
                            targetSlot.onSlotChanged();
                            return true;
                        }
                        if (targetStack.stackSize < sourceStack.getMaxStackSize()) {
                            sourceStack.stackSize -= sourceStack.getMaxStackSize() - targetStack.stackSize;
                            targetStack.stackSize = sourceStack.getMaxStackSize();
                            targetSlot.onSlotChanged();
                            merged = true;
                        }
                    }
                }
                index = reverse ? index - 1 : index + 1;
            }
        }

        index = reverse ? endIndex - 1 : startIndex;
        while ((!reverse && index < endIndex) || (reverse && index >= startIndex)) {
            targetSlot = (Slot) inventorySlots.get(index);
            if (rf$isTransferDestination(targetSlot, sourceStack) && targetSlot.getStack() == null) {
                if (sourceSlot instanceof SlotBauble) {
                    unequipBauble(sourceStack);
                }
                targetSlot.putStack(sourceStack.copy());
                targetSlot.onSlotChanged();
                sourceStack.stackSize = 0;
                return true;
            }
            index = reverse ? index - 1 : index + 1;
        }
        return merged;
    }

    @Unique
    private static boolean rf$isTransferDestination(Slot slot, ItemStack stack) {
        // Battlegear's canonical player weapon indices are 150 through 155.
        // Use the inventory/index contract here because Baubles also runs
        // without Battlegear installed; do not link an optional slot class.
        if (slot.inventory instanceof InventoryPlayer) {
            int index = slot.getSlotIndex();
            if (index >= 150 && index < 156) {
                return false;
            }
        }
        return slot.isItemValid(stack);
    }
}
