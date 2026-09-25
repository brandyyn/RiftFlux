package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Enforces RiftFlux's configured potion, TNT, and Eye of Ender stack limits at
 * the ItemStack boundary. Mods can override an item's item-level limit, but
 * inventory and transfer code all consult ItemStack.getMaxStackSize(), so this
 * remains authoritative.
 */
@Mixin(ItemStack.class)
public abstract class MixinItemStack_ConfiguredStackLimits {

    @Inject(method = "getMaxStackSize()I", at = @At("HEAD"), cancellable = true)
    private void rf$applyConfiguredStackLimit(CallbackInfoReturnable<Integer> cir) {
        ItemStack self = (ItemStack) (Object) this;
        Item item = self.getItem();
        if (item instanceof ItemPotion) {
            cir.setReturnValue(ModConfig.getPotionMaxStackSize());
        } else if (item == Item.getItemFromBlock(Blocks.tnt)) {
            cir.setReturnValue(ModConfig.getTntMaxStackSize());
        } else if (item == Items.ender_eye) {
            cir.setReturnValue(ModConfig.getEyeOfEnderMaxStackSize());
        }
    }
}
