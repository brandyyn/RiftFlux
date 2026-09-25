package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.dualhotbar.HotbarSelectorRenderer;
import net.minecraftforge.client.GuiIngameForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiIngameForge.class, remap = false)
public abstract class MixinGuiIngame_HotbarSelectorTexture {
    @Unique
    private int riftflux$selectorX;
    @Unique
    private int riftflux$selectorY;
    @Unique
    private boolean riftflux$hasSelector;

    @Inject(method = "renderHotbar", at = @At("HEAD"))
    private void riftflux$resetSelectorPosition(int width, int height, float partialTicks,
                                                CallbackInfo ci) {
        riftflux$hasSelector = false;
        HotbarSelectorRenderer.clearScheduled();
    }

    @Redirect(
            method = "renderHotbar",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/client/GuiIngameForge;func_73729_b(IIIIII)V"
            )
    )
    private void riftflux$replaceVanillaHotbarSelector(
            GuiIngameForge instance, int x, int y, int u, int v, int w, int h) {
        if (u == 0 && v == 22) {
            riftflux$selectorX = x;
            riftflux$selectorY = y;
            riftflux$hasSelector = true;
            if (!ModConfig.hotbarSelectorAboveItemText) {
                HotbarSelectorRenderer.draw(riftflux$selectorX, riftflux$selectorY);
                riftflux$hasSelector = false;
            }
            return;
        }
        instance.drawTexturedModalRect(x, y, u, v, w, h);
    }

    @Inject(method = "renderHotbar", at = @At("RETURN"))
    private void riftflux$drawSelectorAboveItemText(int width, int height, float partialTicks,
                                                   CallbackInfo ci) {
        if (ModConfig.hotbarSelectorAboveItemText && riftflux$hasSelector) {
            HotbarSelectorRenderer.schedule(riftflux$selectorX, riftflux$selectorY);
        }
        riftflux$hasSelector = false;
    }

    @Inject(method = "renderGameOverlay(FZII)V", at = @At("RETURN"), remap = true)
    private void riftflux$drawSelectorAboveHudText(float partialTicks, boolean hasScreen,
                                                   int mouseX, int mouseY, CallbackInfo ci) {
        if (ModConfig.hotbarSelectorAboveItemText) {
            HotbarSelectorRenderer.drawScheduled();
        } else {
            HotbarSelectorRenderer.clearScheduled();
        }
    }
}
