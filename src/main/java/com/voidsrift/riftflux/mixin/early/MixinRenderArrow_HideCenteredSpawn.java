package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.render.CenteredProjectileRenderHelper;
import net.minecraft.client.renderer.entity.RenderArrow;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zairus.worldexplorer.archery.items.LongBow;

@Mixin(RenderArrow.class)
public class MixinRenderArrow_HideCenteredSpawn {
    @Inject(
            method = "doRender(Lnet/minecraft/entity/projectile/EntityArrow;DDDFF)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void riftflux$hideCenteredArrowNearCamera(
            EntityArrow arrow,
            double x,
            double y,
            double z,
            float yaw,
            float partialTicks,
            CallbackInfo ci
    ) {
        boolean fromLongbow = false;
        if (arrow.shootingEntity instanceof EntityLivingBase) {
            ItemStack held = ((EntityLivingBase)arrow.shootingEntity).getHeldItem();
            fromLongbow = held != null && held.getItem() instanceof LongBow;
        }
        boolean centered = fromLongbow
                ? ModConfig.riftExplorerLongbowArrowsFromScreenCenter
                : ModConfig.bowArrowsFromScreenCenter;
        double renderDistance = fromLongbow
                ? ModConfig.riftExplorerLongbowProjectileRenderDistance
                : ModConfig.bowProjectileRenderDistance;
        if (CenteredProjectileRenderHelper.shouldHide(
                arrow.shootingEntity,
                centered,
                renderDistance,
                x,
                y,
                z
        )) {
            ci.cancel();
        }
    }
}
