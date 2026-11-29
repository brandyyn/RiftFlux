package com.voidsrift.riftflux.mixin.early.notenoughpets;

import com.voidsrift.riftflux.notenoughpets.PetBreeds;
import com.voidsrift.riftflux.notenoughpets.WolfBreed;
import net.minecraft.client.renderer.entity.RenderWolf;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Wolf colour and dog breed textures. The normal pale wolf keeps the vanilla textures (and resource packs for them);
 * the collar pass is unchanged.
 */
@Mixin(RenderWolf.class)
public abstract class MixinRenderWolf_DogBreeds {
    @Inject(method = "getEntityTexture(Lnet/minecraft/entity/passive/EntityWolf;)Lnet/minecraft/util/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void riftflux$breedTexture(EntityWolf wolf, CallbackInfoReturnable<ResourceLocation> cir) {
        int id = WolfBreed.get(wolf);
        if (id == PetBreeds.Dog.PALE_WOLF.ordinal()) return;
        PetBreeds.Dog breed = PetBreeds.Dog.byId(id);
        if (breed != null) {
            cir.setReturnValue(wolf.isTamed() ? breed.tame : wolf.isAngry() ? breed.angry : breed.wild);
        }
    }
}
