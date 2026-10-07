package com.voidsrift.riftflux.mixin.early;

import java.util.Arrays;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiOptionSlider;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.settings.GameSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiVideoSettings.class, priority = 2000)
public abstract class MixinGuiVideoSettings_DisableMipmapping extends GuiScreen {
    @ModifyArg(method = "initGui", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiOptionsRowList;<init>(Lnet/minecraft/client/Minecraft;IIIII[Lnet/minecraft/client/settings/GameSettings$Options;)V"), index = 6, require = 0)
    private GameSettings.Options[] riftflux$removeMipmapControl(GameSettings.Options[] options) {
        GameSettings.Options[] filtered = new GameSettings.Options[options.length];
        int count = 0;
        for (GameSettings.Options option : options) {
            if (option != null && option != GameSettings.Options.MIPMAP_LEVELS) {
                filtered[count++] = option;
            }
        }
        return Arrays.copyOf(filtered, count);
    }

    @Inject(method = "initGui", at = @At("RETURN"))
    private void riftflux$compactDirectButtons(CallbackInfo ci) {
        // Some transformed screens use GuiScreen.buttonList instead of
        // vanilla's private optionsRowList. Do not shadow that optional field.
        int mipmapId = GameSettings.Options.MIPMAP_LEVELS.returnEnumOrdinal();
        boolean hasMipmap = false;
        for (Object entry : buttonList) {
            GuiButton button = (GuiButton) entry;
            if (button.id == mipmapId
                    && (button instanceof GuiOptionButton || button instanceof GuiOptionSlider)) {
                hasMipmap = true;
                break;
            }
        }
        if (!hasMipmap) return;
        // Reuse this screen's existing slots, including custom spacing, rather
        // than guessing a layout for a third-party replacement screen.
        int[] slotX = new int[buttonList.size()];
        int[] slotY = new int[buttonList.size()];
        int slots = 0;
        for (Object entry : buttonList) {
            GuiButton button = (GuiButton) entry;
            if (button instanceof GuiOptionButton || button instanceof GuiOptionSlider) {
                slotX[slots] = button.xPosition;
                slotY[slots++] = button.yPosition;
            }
        }
        for (int index = buttonList.size() - 1; index >= 0; --index) {
            GuiButton button = (GuiButton) buttonList.get(index);
            if (button.id == mipmapId
                    && (button instanceof GuiOptionButton || button instanceof GuiOptionSlider)) {
                buttonList.remove(index);
            }
        }
        int position = 0;
        for (Object entry : buttonList) {
            GuiButton button = (GuiButton) entry;
            if (button instanceof GuiOptionButton || button instanceof GuiOptionSlider) {
                button.xPosition = slotX[position];
                button.yPosition = slotY[position];
                position++;
            }
        }
    }
}
