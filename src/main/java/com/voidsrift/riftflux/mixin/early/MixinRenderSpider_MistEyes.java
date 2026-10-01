package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mist.MistRenderer;
import net.minecraft.client.renderer.entity.RenderSpider;
import net.minecraft.entity.monster.EntitySpider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keep additive spider eyes from adding fog-colored silhouettes over the body. */
@Mixin(RenderSpider.class)
public abstract class MixinRenderSpider_MistEyes {
    @Unique
    private boolean riftflux$mistEyesFog;

    @Inject(method = "shouldRenderPass(Lnet/minecraft/entity/monster/EntitySpider;IF)I", at = @At("HEAD"))
    private void riftflux$restoreSurfaceFog(EntitySpider spider, int pass, float partialTicks,
            CallbackInfoReturnable<Integer> cir) {
        if (this.riftflux$mistEyesFog) {
            MistRenderer.endAdditiveObjectFog();
            this.riftflux$mistEyesFog = false;
        }
    }

    @Inject(method = "shouldRenderPass(Lnet/minecraft/entity/monster/EntitySpider;IF)I", at = @At("RETURN"))
    private void riftflux$fogAdditiveEyes(EntitySpider spider, int pass, float partialTicks,
            CallbackInfoReturnable<Integer> cir) {
        if (cir.getReturnValue() >= 0) {
            this.riftflux$mistEyesFog = MistRenderer.beginAdditiveObjectFog();
        }
    }
}
