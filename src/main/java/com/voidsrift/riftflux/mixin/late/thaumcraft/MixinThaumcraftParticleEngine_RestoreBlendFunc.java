package com.voidsrift.riftflux.mixin.late.thaumcraft;

import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restores the standard alpha blend function after Thaumcraft's ParticleEngine finishes
 * rendering world-last particles. Layers 0 and 2 switch to additive blending
 * (GL_SRC_ALPHA, GL_ONE) and onRenderWorldLast disables GL_BLEND on exit without resetting
 * glBlendFunc, which leaks additive blending into subsequent blended passes such as
 * SkinPort's first-person hand renderer when later world-last listeners do not overwrite it.
 */
@Pseudo
@Mixin(targets = "thaumcraft.client.fx.ParticleEngine", remap = false)
public abstract class MixinThaumcraftParticleEngine_RestoreBlendFunc {

    @Inject(method = "onRenderWorldLast", at = @At("RETURN"), require = 1)
    private void riftflux$restoreStandardBlendFunc(RenderWorldLastEvent event, CallbackInfo ci) {
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }
}
