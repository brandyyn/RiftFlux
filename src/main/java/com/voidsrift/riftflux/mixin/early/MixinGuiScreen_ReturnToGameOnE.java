package com.voidsrift.riftflux.mixin.early;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiScreen.class)
public abstract class MixinGuiScreen_ReturnToGameOnE {

    @Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
    private void riftflux$returnToGameOnE(char typedChar, int keyCode, CallbackInfo ci) {
        if (!((Object) this instanceof GuiIngameMenu) || keyCode != Keyboard.KEY_E) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        minecraft.displayGuiScreen(null);
        minecraft.setIngameFocus();
        ci.cancel();
    }
}
