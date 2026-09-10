package com.voidsrift.riftflux.baubles;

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
        // RPGInventory accessories may only enter their dedicated gem_* slot.
        // Check this before SlotBauble's legacy type logic, which can treat
        // them as ordinary amulets/rings based on their old BaubleType.
        if (stack != null && stack.getItem() instanceof rpgInventory.item.armor.ItemRpgInvArmor) {
            InventoryBaubles baubles = (InventoryBaubles) inventory;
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
