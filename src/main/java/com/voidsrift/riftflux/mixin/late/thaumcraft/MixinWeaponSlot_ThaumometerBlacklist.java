package com.voidsrift.riftflux.mixin.late.thaumcraft;

import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import thaumcraft.common.items.relics.ItemThaumometer;

/** Rejects insertion in both battle hands without preventing extraction. */
@Mixin(targets = "mods.battlegear2.gui.WeaponSlot", remap = false)
public abstract class MixinWeaponSlot_ThaumometerBlacklist {
    @Inject(method = "func_75214_a(Lnet/minecraft/item/ItemStack;)Z", at = @At("HEAD"),
            cancellable = true, remap = false, require = 1)
    private void riftflux$rejectThaumometer(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack != null && stack.getItem() instanceof ItemThaumometer) {
            cir.setReturnValue(false);
        }
    }
}
