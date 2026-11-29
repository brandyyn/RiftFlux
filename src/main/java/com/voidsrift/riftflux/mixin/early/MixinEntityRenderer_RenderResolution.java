package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.client.RenderResolution;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Renders the world into RenderResolution's reduced target; the HUD and menus that follow stay at window size.
 *
 * <p>DragonAPI's WORLDRENDERHOOK ASM patch rewrites the renderWorld call in updateCameraAndRender into the static
 * {@code ASMCallsClient.onRenderWorld(EntityRenderer, float, long)}, which calls renderWorld and then runs its world
 * shaders on the main framebuffer. Exactly one of the two calls exists, so both are targeted and one wrap is required.
 * Wrapping DragonAPI's call keeps its world shaders on the reduced target, like the world itself.
 */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer_RenderResolution {
    @Shadow
    private Minecraft mc;

    @WrapOperation(method = "updateCameraAndRender(F)V", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/EntityRenderer;renderWorld(FJ)V"),
            @At(value = "INVOKE", remap = false,
                    target = "LReika/DragonAPI/ASM/ASMCallsClient;onRenderWorld(Lnet/minecraft/client/renderer/EntityRenderer;FJ)V")
    }, require = 1)
    private void riftflux$renderWorldAtRenderResolution(EntityRenderer renderer, float partialTicks, long finishTimeNano,
                                                        Operation<Void> original) {
        RenderResolution.begin(this.mc);
        try {
            original.call(renderer, partialTicks, finishTimeNano);
        } finally {
            // Restores the window size and main framebuffer even if the world pass throws.
            RenderResolution.end(this.mc);
        }
    }
}
