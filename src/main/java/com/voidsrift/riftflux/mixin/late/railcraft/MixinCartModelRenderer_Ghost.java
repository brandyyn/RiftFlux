package com.voidsrift.riftflux.mixin.late.railcraft;

import com.llamalad7.mixinextras.sugar.Local;
import com.voidsrift.riftflux.minecart.client.GhostCartRenderer;
import net.minecraft.entity.item.EntityMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ghost carts drawn by Railcraft's cart renderer, which draws every cart (see {@link GhostCartRenderer}). */
@Pseudo
@Mixin(targets = "mods.railcraft.client.render.carts.CartModelRenderer", remap = false)
public abstract class MixinCartModelRenderer_Ghost {
    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/ModelBase;func_78088_a(Lnet/minecraft/entity/Entity;FFFFFF)V"))
    private void riftflux$beginGhost(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) EntityMinecart cart) {
        GhostCartRenderer.begin(cart);
    }

    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/ModelBase;func_78088_a(Lnet/minecraft/entity/Entity;FFFFFF)V",
            shift = At.Shift.AFTER))
    private void riftflux$endGhost(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) EntityMinecart cart) {
        GhostCartRenderer.end(cart);
    }
}
