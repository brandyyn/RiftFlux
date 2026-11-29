package com.voidsrift.riftflux.mixin.early;

import net.minecraftforge.client.GuiIngameForge;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiIngameForge.class, remap = false)
public abstract class MixinGuiIngameForge_HungerWhileRiding {
    @Shadow(remap = false)
    public static boolean renderFood;

    @Inject(
            method = "renderGameOverlay(FZII)V",
            at = @At(value = "FIELD", target = "Lnet/minecraftforge/client/GuiIngameForge;renderFood:Z",
                    opcode = Opcodes.PUTSTATIC, shift = At.Shift.AFTER, remap = false),
            remap = true
    )
    private void riftflux$keepHungerVisible(float partialTicks, boolean hasScreen,
                                           int mouseX, int mouseY, CallbackInfo ci) {
        // Keep Forge's FOOD events and right_height stacking for both HUD layouts.
        // Run before Pre ALL so other HUD mods can still disable food rendering.
        renderFood = true;
    }
}
