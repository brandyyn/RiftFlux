package com.voidsrift.riftflux.baubles;

import baubles.api.IBauble;
import baubles.common.container.InventoryBaubles;
import baubles.common.container.SlotBauble;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

/** Marker slot used only by Rift Flux's normal-inventory Baubles view. */
public final class RiftFluxBaubleSlot extends SlotBauble {
    private final int baubleIndex;
    private final String riftFluxSlotType;

    public RiftFluxBaubleSlot(InventoryBaubles inventory, String slotType, int index, int x, int y) {
        super(inventory, slotType, index, x, y);
        this.baubleIndex = index;
        this.riftFluxSlotType = slotType;
    }

    public int getBaubleIndex() {
        return baubleIndex;
    }

    public String getRiftFluxSlotType() {
        return riftFluxSlotType;
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        // Every Bauble item goes through Rift Flux's expanded/configured type
        // resolver. SlotBauble's legacy implementation treats UNIVERSAL as a
        // wildcard and cannot distinguish the gem_charm/charm families.
        if (stack != null && stack.getItem() instanceof IBauble) {
            InventoryBaubles baubles = (InventoryBaubles) inventory;
            if (BaubleDuplicateRule.isBlocked(baubles, baubleIndex, stack)) {
                return false;
            }
            EntityLivingBase player = baubles.player == null ? null : baubles.player.get();
            return BaubleSlotCompatibility.isItemValidForSlot(stack, player, riftFluxSlotType);
        }
        if (super.isItemValid(stack)) {
            return true;
        }
        InventoryBaubles baubles = (InventoryBaubles) inventory;
        EntityLivingBase player = baubles.player == null ? null : baubles.player.get();
        return BaubleSlotCompatibility.isItemValidForSlot(stack, player, riftFluxSlotType);
    }

    @Override
    public boolean canTakeStack(EntityPlayer player) {
        ItemStack stack = getStack();
        if (stack != null && stack.getItem() instanceof rpgInventory.item.armor.ItemRpgInvArmor) {
            return ((rpgInventory.item.armor.ItemRpgInvArmor) stack.getItem()).canUnequip(stack, player);
        }
        return super.canTakeStack(player);
    }
}
