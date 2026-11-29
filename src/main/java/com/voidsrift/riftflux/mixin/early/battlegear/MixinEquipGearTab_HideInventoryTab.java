package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hides both Battlegear TConstruct tabs when the custom inventory slots are used. */
@Pseudo
@Mixin(targets = {
        "mods.battlegear2.client.gui.controls.EquipGearTab",
        "mods.battlegear2.client.gui.controls.SigilTab"
}, remap = false)
public abstract class MixinEquipGearTab_HideInventoryTab {
    @Inject(method = "shouldAddToList", at = @At("HEAD"), cancellable = true, remap = false)
    private void rf$hideBattlegearEquipTab(CallbackInfoReturnable<Boolean> cir) {
        if (ModConfig.battlegearSlotsInInventoryEnabled && ModConfig.battlegearHideInventoryTab) {
            cir.setReturnValue(false);
        }
    }
}
