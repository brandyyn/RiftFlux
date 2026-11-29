package com.voidsrift.riftflux.mixin.early.notenoughpets;

import com.voidsrift.riftflux.notenoughpets.MooshroomVariant;
import com.voidsrift.riftflux.notenoughpets.PetBreeds;
import net.minecraft.block.BlockBush;
import net.minecraft.client.renderer.entity.RenderMooshroom;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Brown mooshroom texture and brown mushrooms on its back and head. */
@Mixin(RenderMooshroom.class)
public abstract class MixinRenderMooshroom_Brown {
    @Inject(method = "getEntityTexture(Lnet/minecraft/entity/passive/EntityMooshroom;)Lnet/minecraft/util/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void riftflux$brownTexture(EntityMooshroom mooshroom, CallbackInfoReturnable<ResourceLocation> cir) {
        if (((MooshroomVariant) mooshroom).riftflux$getMooshroomType() == MooshroomVariant.BROWN) {
            cir.setReturnValue(PetBreeds.BROWN_MOOSHROOM);
        }
    }

    @Redirect(method = "renderEquippedItems(Lnet/minecraft/entity/passive/EntityMooshroom;F)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/init/Blocks;red_mushroom:Lnet/minecraft/block/BlockBush;"))
    private BlockBush riftflux$backMushroom(EntityMooshroom mooshroom, float partialTicks) {
        return ((MooshroomVariant) mooshroom).riftflux$getMooshroomType() == MooshroomVariant.BROWN
                ? Blocks.brown_mushroom : Blocks.red_mushroom;
    }
}
