package com.voidsrift.riftflux.mixin.early.baubles;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.baubles.BaublesInventoryLayout;
import makamys.satchels.inventory.ContainerSatchels;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Invalidates the client slot layout when Satchels rebuilds its extra inventory slots. */
@Mixin(value = ContainerSatchels.class, remap = false)
public abstract class MixinContainerSatchels_BaublesSlots {
    @Inject(method = "redoSlots()V", at = @At("RETURN"))
    private void rf$markBaubleLayoutDirty(CallbackInfo ci) {
        if (ModConfig.baublesSlotsInInventoryEnabled) {
            BaublesInventoryLayout.markSlotLayoutDirty();
        }
    }
}
