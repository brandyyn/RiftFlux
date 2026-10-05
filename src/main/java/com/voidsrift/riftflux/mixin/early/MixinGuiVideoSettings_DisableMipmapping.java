package com.voidsrift.riftflux.mixin.early;

import java.util.Arrays;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.settings.GameSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(GuiVideoSettings.class)
public abstract class MixinGuiVideoSettings_DisableMipmapping {
    @ModifyArg(method = "initGui", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiOptionsRowList;<init>(Lnet/minecraft/client/Minecraft;IIIII[Lnet/minecraft/client/settings/GameSettings$Options;)V"), index = 6)
    private GameSettings.Options[] riftflux$removeMipmapControl(GameSettings.Options[] options) {
        GameSettings.Options[] filtered = new GameSettings.Options[options.length];
        int count = 0;
        for (GameSettings.Options option : options) {
            if (option != GameSettings.Options.MIPMAP_LEVELS) {
                filtered[count++] = option;
            }
        }
        return Arrays.copyOf(filtered, count);
    }
}
