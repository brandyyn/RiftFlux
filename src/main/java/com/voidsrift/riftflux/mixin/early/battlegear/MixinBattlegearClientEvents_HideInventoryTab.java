package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import mods.battlegear2.client.BattlegearClientEvents;
import net.minecraft.client.gui.GuiButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** Prevents Battlegear inventory buttons from being created when custom slots are used. */
@Pseudo
@Mixin(value = BattlegearClientEvents.class, remap = false)
public abstract class MixinBattlegearClientEvents_HideInventoryTab {
    /** Blocks both inventory and Sigil buttons before Battlegear creates them. */
    @Inject(method = "onOpenGui", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rf$hideBattlegearInventoryButtons(
            List<GuiButton> buttons, int guiLeft, int guiTop, CallbackInfo ci) {
        if (ModConfig.battlegearSlotsInInventoryEnabled && ModConfig.battlegearHideInventoryTab) {
            ci.cancel();
        }
    }

}
