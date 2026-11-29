package com.voidsrift.riftflux.mixin.early.bundles;

import com.voidsrift.riftflux.bundles.BundleSlotClicks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Right-clicking with or on a bundle moves items in and out of it, as in later versions. */
@Mixin(Container.class)
public abstract class MixinContainer_BundleClicks {
    @Inject(method = "slotClick", at = @At("HEAD"), cancellable = true)
    private void riftflux$bundleClick(int slot, int button, int mode, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
        if (BundleSlotClicks.onSlotClick((Container) (Object) this, slot, button, mode, player)) {
            cir.setReturnValue(null);
        }
    }
}
