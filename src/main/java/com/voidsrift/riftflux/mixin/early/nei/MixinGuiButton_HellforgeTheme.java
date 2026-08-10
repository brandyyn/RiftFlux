package com.voidsrift.riftflux.mixin.early.nei;

import com.voidsrift.riftflux.nei.HellforgeNeiTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiButton.class)
public abstract class MixinGuiButton_HellforgeTheme {
    @Inject(
            method = "drawButton",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
                    shift = At.Shift.AFTER
            )
    )
    private void riftflux$startHellforgeButtonTint(
            Minecraft minecraft,
            int mouseX,
            int mouseY,
            CallbackInfo ci
    ) {
        if (HellforgeNeiTheme.isHellforgeScreenActive()) {
            HellforgeNeiTheme.applyColor();
        }
    }

    @Inject(
            method = "drawButton",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiButton;mouseDragged(Lnet/minecraft/client/Minecraft;II)V",
                    shift = At.Shift.BEFORE
            )
    )
    private void riftflux$finishHellforgeButtonTint(
            Minecraft minecraft,
            int mouseX,
            int mouseY,
            CallbackInfo ci
    ) {
        if (HellforgeNeiTheme.isHellforgeScreenActive()) {
            HellforgeNeiTheme.resetColor();
        }
    }
}
