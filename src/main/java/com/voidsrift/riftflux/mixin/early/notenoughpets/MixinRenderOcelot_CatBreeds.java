package com.voidsrift.riftflux.mixin.early.notenoughpets;

import com.voidsrift.riftflux.notenoughpets.PetBreeds;
import net.minecraft.client.renderer.entity.RenderOcelot;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Cat breed textures (wild strays and tamed cats) for the vanilla ocelot renderer. */
@Mixin(RenderOcelot.class)
public abstract class MixinRenderOcelot_CatBreeds {
    @Inject(method = "getEntityTexture(Lnet/minecraft/entity/passive/EntityOcelot;)Lnet/minecraft/util/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void riftflux$breedTexture(EntityOcelot ocelot, CallbackInfoReturnable<ResourceLocation> cir) {
        PetBreeds.Cat breed = PetBreeds.Cat.byId(ocelot.getTameSkin());
        if (breed != null) {
            cir.setReturnValue(ocelot.isTamed() ? breed.tame : breed.wild);
        }
    }
}
