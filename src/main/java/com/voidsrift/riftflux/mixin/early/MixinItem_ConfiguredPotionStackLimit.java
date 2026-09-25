package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies configured potion, TNT, and Eye of Ender limits to vanilla Item APIs
 * as well as ItemStack. The ItemStack mixin remains the final boundary for
 * item subclasses that override these methods themselves.
 */
@Mixin(Item.class)
public abstract class MixinItem_ConfiguredPotionStackLimit {

    @Inject(method = "getItemStackLimit()I", at = @At("HEAD"), cancellable = true)
    private void rf$applyConfiguredStackLimit(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this instanceof ItemPotion) {
            cir.setReturnValue(ModConfig.getPotionMaxStackSize());
        } else if ((Object) this == Item.getItemFromBlock(Blocks.tnt)) {
            cir.setReturnValue(ModConfig.getTntMaxStackSize());
        } else if ((Object) this == Items.ender_eye) {
            cir.setReturnValue(ModConfig.getEyeOfEnderMaxStackSize());
        }
    }

}
