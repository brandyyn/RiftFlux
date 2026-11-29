package com.voidsrift.riftflux.mixin.early.minecart.client;

import com.voidsrift.riftflux.minecart.pattern.client.PatternRenderer;
import net.minecraft.client.renderer.entity.RenderMinecart;
import net.minecraft.entity.item.EntityMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the cart's pattern and paint right after the cart model, in the model's transform, whichever model the renderer holds. */
@Mixin(RenderMinecart.class)
public abstract class MixinRenderMinecart_Pattern {
    @Inject(method = "doRender(Lnet/minecraft/entity/item/EntityMinecart;DDDFF)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/ModelBase;render(Lnet/minecraft/entity/Entity;FFFFFF)V",
            shift = At.Shift.AFTER))
    private void riftflux$renderPattern(EntityMinecart cart, double x, double y, double z, float yaw, float partialTicks,
            CallbackInfo ci) {
        PatternRenderer.renderCartOverlay(cart);
    }
}
