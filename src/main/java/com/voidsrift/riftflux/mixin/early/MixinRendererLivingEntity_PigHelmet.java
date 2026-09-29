package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.pigs.client.PigHelmetRenderer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelQuadruped;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityPig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pigs module: draws a pet pig's helmet on the posed pig head, right after the pig model. */
@Mixin(RendererLivingEntity.class)
public abstract class MixinRendererLivingEntity_PigHelmet {
    @Shadow
    protected ModelBase mainModel;

    @Inject(method = "renderModel(Lnet/minecraft/entity/EntityLivingBase;FFFFFF)V", at = @At("RETURN"))
    private void riftflux$renderPigHelmet(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float age,
                                          float headYaw, float headPitch, float scale, CallbackInfo ci) {
        if (entity instanceof EntityPig && this.mainModel instanceof ModelQuadruped && !entity.isInvisible()) {
            PigHelmetRenderer.render((EntityPig) entity, (ModelQuadruped) this.mainModel, scale);
        }
    }
}
