package com.voidsrift.riftflux.mixin.early.minecart.client;

import com.voidsrift.riftflux.minecart.client.GhostCartRenderer;
import net.minecraft.client.renderer.entity.RenderMinecart;
import net.minecraft.entity.item.EntityMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ghost carts drawn by vanilla's cart renderer (see {@link GhostCartRenderer}). Wraps just the model draw. */
@Mixin(RenderMinecart.class)
public abstract class MixinRenderMinecart_Ghost {
    @Inject(method = "doRender(Lnet/minecraft/entity/item/EntityMinecart;DDDFF)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/ModelBase;render(Lnet/minecraft/entity/Entity;FFFFFF)V"))
    private void riftflux$beginGhost(EntityMinecart cart, double x, double y, double z, float yaw, float partialTicks,
            CallbackInfo ci) {
        GhostCartRenderer.begin(cart);
    }

    @Inject(method = "doRender(Lnet/minecraft/entity/item/EntityMinecart;DDDFF)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/ModelBase;render(Lnet/minecraft/entity/Entity;FFFFFF)V",
            shift = At.Shift.AFTER))
    private void riftflux$endGhost(EntityMinecart cart, double x, double y, double z, float yaw, float partialTicks,
            CallbackInfo ci) {
        GhostCartRenderer.end(cart);
    }
}
