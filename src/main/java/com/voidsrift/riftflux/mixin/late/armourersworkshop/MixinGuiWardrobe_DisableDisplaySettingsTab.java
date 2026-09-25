package com.voidsrift.riftflux.mixin.late.armourersworkshop;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.voidsrift.riftflux.ModConfig;

import riskyken.armourersWorkshop.client.gui.controls.GuiTab;
import riskyken.armourersWorkshop.client.gui.controls.GuiTabController;
import riskyken.armourersWorkshop.client.gui.wardrobe.GuiWardrobe;
import riskyken.armourersWorkshop.client.gui.wardrobe.tab.GuiTabWardrobeDisplaySettings;

/** Removes Armourer's Workshop's optional wardrobe display-settings tab. */
@Pseudo
@Mixin(value = GuiWardrobe.class, remap = false)
public abstract class MixinGuiWardrobe_DisableDisplaySettingsTab {
    @Shadow
    @Final
    private GuiTabWardrobeDisplaySettings tabDisplaySettings;

    @Redirect(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lriskyken/armourersWorkshop/client/gui/controls/GuiTabController;addTab(Lriskyken/armourersWorkshop/client/gui/controls/GuiTab;)V",
                    ordinal = 2,
                    remap = false
            ),
            remap = false
    )
    private void riftflux$skipDisplaySettingsTab(GuiTabController controller, GuiTab tab) {
        if (!ModConfig.armourersWorkshopDisableWardrobeDisplaySettingsTab) {
            controller.addTab(tab);
        }
    }

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void riftflux$removeDisplaySettingsPanel(CallbackInfo ci) {
        if (!ModConfig.armourersWorkshopDisableWardrobeDisplaySettingsTab) {
            return;
        }

        ((GuiTabbedAccessor) (Object) this).riftflux$getTabList().remove(this.tabDisplaySettings);
    }
}
