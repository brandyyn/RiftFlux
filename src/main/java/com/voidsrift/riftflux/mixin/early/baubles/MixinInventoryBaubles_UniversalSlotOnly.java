package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.common.container.InventoryBaubles;
import com.voidsrift.riftflux.baubles.BaubleSlotCompatibility;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = InventoryBaubles.class, remap = false)
public abstract class MixinInventoryBaubles_UniversalSlotOnly {

    @Inject(
            method = "isItemValidForSlot(ILnet/minecraft/item/ItemStack;)Z",
            at = @org.spongepowered.asm.mixin.injection.At("HEAD"),
            cancellable = true
    )
    private void rf$allowConfiguredCompatibleType(int slot, ItemStack stack,
            CallbackInfoReturnable<Boolean> cir) {
        InventoryBaubles inventory = (InventoryBaubles) (Object) this;
        EntityLivingBase player = inventory.player == null ? null : inventory.player.get();
        String slotType = baubles.api.expanded.BaubleExpandedSlots.getSlotType(slot);
        if (BaubleSlotCompatibility.isItemValidForSlot(stack, player, slotType)) {
            cir.setReturnValue(true);
            return;
        }
        // The legacy Baubles check below only knows the old amulet/ring
        // enum.  RPGInventory items expose those enums for old API callers,
        // but their actual storage is the dedicated gem_* family.  Stop the
        // legacy path from accepting them in a non-gem slot.
        if (stack != null && stack.getItem() instanceof rpgInventory.item.armor.ItemRpgInvArmor) {
            cir.setReturnValue(false);
        }
    }

    @ModifyConstant(
            method = "isItemValidForSlot",
            constant = @Constant(stringValue = "universal")
    )
    private String rf$makeUniversalTypeExact(String constant) {
        return "riftflux:no_universal_wildcard";
    }
}
