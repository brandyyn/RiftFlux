package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.client.gui.GuiEvents;
import baubles.client.gui.GuiPlayerExpanded;
import com.voidsrift.riftflux.ModConfig;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraftforge.client.event.GuiScreenEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hides Baubles Expanded's inventory toggle button and action. */
@Mixin(value = GuiEvents.class, remap = false)
public abstract class MixinGuiEvents_HideBaublesGuiButton {
    @Inject(method = "guiPostInit", at = @At("HEAD"), cancellable = true)
    private void rf$hideBaublesButton(GuiScreenEvent.InitGuiEvent.Post event, CallbackInfo ci) {
        if (ModConfig.baublesSlotsInInventoryEnabled && isBaublesScreen(event == null ? null : event.gui)) {
            ci.cancel();
        }
    }

    @Inject(method = "guiPostAction", at = @At("HEAD"), cancellable = true)
    private void rf$blockBaublesButtonAction(GuiScreenEvent.ActionPerformedEvent.Post event, CallbackInfo ci) {
        if (ModConfig.baublesSlotsInInventoryEnabled && isBaublesScreen(event == null ? null : event.gui)) {
            ci.cancel();
        }
    }

    private static boolean isBaublesScreen(GuiScreen screen) {
        return screen instanceof GuiInventory || screen instanceof GuiPlayerExpanded;
    }
}
