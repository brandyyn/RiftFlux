package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import mods.battlegear2.client.gui.controls.GuiBGInventoryButton;
import mods.battlegear2.client.gui.controls.GuiPlaceableButton;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hides Battlegear's separate inventory tab at its own render/click boundary. */
@Mixin(value = GuiPlaceableButton.class, remap = false)
public abstract class MixinGuiPlaceableButton_HideInventoryTab {
    @Inject(method = "func_146112_a", at = @At("HEAD"), cancellable = true, remap = false)
    private void rf$hideBattlegearInventoryTab(
            Minecraft minecraft, int mouseX, int mouseY, CallbackInfo ci) {
        if (ModConfig.battlegearSlotsInInventoryEnabled
                && ModConfig.battlegearHideInventoryTab
                && (Object) this instanceof GuiBGInventoryButton) {
            ci.cancel();
        }
    }

    @Inject(method = "func_146116_c", at = @At("HEAD"), cancellable = true, remap = false)
    private void rf$blockBattlegearInventoryTabClick(
            Minecraft minecraft, int mouseX, int mouseY,
            CallbackInfoReturnable<Boolean> cir) {
        if (ModConfig.battlegearSlotsInInventoryEnabled
                && ModConfig.battlegearHideInventoryTab
                && (Object) this instanceof GuiBGInventoryButton) {
            cir.setReturnValue(false);
        }
    }
}
