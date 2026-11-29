package com.voidsrift.riftflux.mixin.early;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.GuiIngameForge;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiIngameForge.class, remap = false)
public abstract class MixinGuiIngameForge_HorseExperienceBar {
    @Shadow(remap = false)
    public static boolean renderJumpBar;

    @Inject(
            method = "renderGameOverlay(FZII)V",
            at = @At(value = "FIELD", target = "Lnet/minecraftforge/client/GuiIngameForge;renderJumpBar:Z",
                    opcode = Opcodes.PUTSTATIC, shift = At.Shift.AFTER, remap = false),
            remap = true
    )
    private void riftflux$showExperienceUntilJumping(float partialTicks, boolean hasScreen,
                                                     int mouseX, int mouseY, CallbackInfo ci) {
        // Forge draws the jump bar in place of the experience bar for the whole ride.
        // Keep experience visible and swap to the jump bar only while jump is held.
        // Runs before Pre ALL, so DualHotbar's EXPERIENCE/JUMPBAR shifting and other
        // HUD mods still see the final choice.
        if (renderJumpBar) {
            renderJumpBar = Minecraft.getMinecraft().gameSettings.keyBindJump.getIsKeyPressed();
        }
    }
}
