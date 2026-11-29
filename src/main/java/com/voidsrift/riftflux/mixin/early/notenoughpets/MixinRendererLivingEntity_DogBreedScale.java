package com.voidsrift.riftflux.mixin.early.notenoughpets;

import com.voidsrift.riftflux.notenoughpets.PetBreeds;
import com.voidsrift.riftflux.notenoughpets.WolfBreed;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWolf;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Dog breeds render at their breed size. RenderWolf has no preRenderCallback of its own, so the scale is applied
 * right after the shared one; only the model matrix changes, which Angelica's entity batching captures.
 */
@Mixin(RendererLivingEntity.class)
public abstract class MixinRendererLivingEntity_DogBreedScale {
    @Inject(method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
            at = @At(value = "INVOKE", shift = At.Shift.AFTER,
                    target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;preRenderCallback(Lnet/minecraft/entity/EntityLivingBase;F)V"))
    private void riftflux$dogBreedScale(EntityLivingBase entity, double x, double y, double z, float yaw,
            float partialTicks, CallbackInfo ci) {
        if (!(entity instanceof EntityWolf)) return;
        PetBreeds.Dog breed = PetBreeds.Dog.byId(WolfBreed.get((EntityWolf) entity));
        if (breed != null && breed.scale != 1.0F) {
            GL11.glScalef(breed.scale, breed.scale, breed.scale);
        }
    }
}
