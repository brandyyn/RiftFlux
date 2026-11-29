package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.api.IBauble;
import baubles.api.expanded.BaubleExpandedSlots;
import baubles.common.container.InventoryBaubles;
import com.voidsrift.riftflux.baubles.BaubleDuplicateRule;
import com.voidsrift.riftflux.baubles.BaubleSlotCompatibility;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import baubles.common.container.SlotBauble;

@Mixin(value = SlotBauble.class, remap = false)
public abstract class MixinSlotBauble_UniversalSlotOnly {

    @Inject(method = "isItemValid", at = @At("HEAD"), cancellable = true)
    private void rf$restrictRpgInventoryItems(ItemStack stack,
            CallbackInfoReturnable<Boolean> cir) {
        if (stack == null || !(stack.getItem() instanceof IBauble)) {
            return;
        }
        Slot slot = (Slot) (Object) this;
        if (!(slot.inventory instanceof InventoryBaubles)) {
            return;
        }
        InventoryBaubles baubles = (InventoryBaubles) slot.inventory;
        EntityLivingBase player = baubles.player == null ? null : baubles.player.get();
        // slotNumber is the container-wide index. SlotBauble's slot index is
        // the canonical Baubles inventory index used by BaubleExpandedSlots.
        String slotType = BaubleExpandedSlots.getSlotType(slot.getSlotIndex());
        cir.setReturnValue(!BaubleDuplicateRule.isBlocked(baubles, slot.getSlotIndex(), stack)
                && BaubleSlotCompatibility.isItemValidForSlot(stack, player, slotType));
    }

    @ModifyConstant(
            method = "isItemValid",
            constant = @Constant(stringValue = "universal")
    )
    private String rf$makeUniversalTypeExact(String constant) {
        return "riftflux:no_universal_wildcard";
    }
}
