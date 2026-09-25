package com.voidsrift.riftflux.mixin.late.hbm;

import com.voidsrift.riftflux.client.PostProcessRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.hbm.render.world.RenderNTMSkyboxChainloader", remap = false)
public abstract class MixinRenderNTMSkyboxChainloader_PostProcessSkyBloom {

    @Inject(
            method = "render(FLnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/client/Minecraft;)V",
            at = @At("HEAD"),
            require = 0
    )
    private void riftflux$beginCompleteSkyPass(
            float partialTicks,
            WorldClient world,
            Minecraft mc,
            CallbackInfo ci
    ) {
        PostProcessRenderer.beginDeferredSkyRenderer();
    }

    @Inject(
            method = "render(FLnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/client/Minecraft;)V",
            at = @At("RETURN"),
            require = 0
    )
    private void riftflux$finishCompleteSkyPass(
            float partialTicks,
            WorldClient world,
            Minecraft mc,
            CallbackInfo ci
    ) {
        PostProcessRenderer.finishDeferredSkyRenderer(partialTicks);
    }
}
