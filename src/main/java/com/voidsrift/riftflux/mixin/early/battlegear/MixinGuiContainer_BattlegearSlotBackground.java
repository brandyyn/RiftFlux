package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.battlegear.BattlegearSlotBackgroundRenderer;
import com.voidsrift.riftflux.baubles.BaublesAlwaysVisibleOverlay;
import net.minecraft.client.gui.inventory.GuiContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws Battlegear backgrounds after the container background and before items. */
@Mixin(GuiContainer.class)
public abstract class MixinGuiContainer_BattlegearSlotBackground {
    @Inject(
            method = "drawScreen(IIF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/inventory/GuiContainer;drawGuiContainerBackgroundLayer(FII)V",
                    shift = At.Shift.AFTER
            )
    )
    private void rf$drawBattlegearSlotBackground(int mouseX, int mouseY, float partialTicks,
                                                  CallbackInfo ci) {
        if (!ModConfig.battlegearSlotsInInventoryEnabled
                || BaublesAlwaysVisibleOverlay.isNeiRecipeGuiActive()) {
            return;
        }
        BattlegearSlotBackgroundRenderer.draw((GuiContainer) (Object) this);
    }
}
