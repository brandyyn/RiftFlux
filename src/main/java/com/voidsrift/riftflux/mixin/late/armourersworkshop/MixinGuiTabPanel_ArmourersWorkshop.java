package com.voidsrift.riftflux.mixin.late.armourersworkshop;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.voidsrift.riftflux.ModConfig;

import riskyken.armourersWorkshop.client.gui.controls.GuiTabPanel;
import riskyken.armourersWorkshop.client.gui.wardrobe.tab.GuiTabWardrobeColourSettings;

/** Keeps the colour panel reachable after the display-settings tab is removed. */
@Pseudo
@Mixin(value = GuiTabPanel.class, remap = false)
public abstract class MixinGuiTabPanel_ArmourersWorkshop {
    @Inject(method = "getTabId", at = @At("RETURN"), cancellable = true, remap = false)
    private void riftflux$shiftColourSettingsTabId(CallbackInfoReturnable<Integer> cir) {
        if (ModConfig.armourersWorkshopDisableWardrobeDisplaySettingsTab
                && cir.getReturnValue() == 3
                && (Object) this instanceof GuiTabWardrobeColourSettings) {
            cir.setReturnValue(2);
        }
    }
}
