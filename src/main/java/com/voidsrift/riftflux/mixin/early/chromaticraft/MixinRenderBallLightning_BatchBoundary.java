package com.voidsrift.riftflux.mixin.early.chromaticraft;

import Reika.ChromatiCraft.Render.Entity.RenderBallLightning;
import com.voidsrift.riftflux.client.ChromaticraftLightningBoundary;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RenderBallLightning.class)
public abstract class MixinRenderBallLightning_BatchBoundary {
    @Inject(method = "doRender", at = @At("HEAD"), cancellable = true)
    private void riftflux$drawAfterEntityModels(Entity entity, double x, double y, double z,
            float yaw, float partialTicks, CallbackInfo ci) {
        if (ChromaticraftLightningBoundary.enqueue((Render) (Object) this, entity, x, y, z, yaw, partialTicks)) {
            ci.cancel();
        }
    }
}
