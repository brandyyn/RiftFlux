package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.render.CenteredProjectileRenderHelper;
import com.voidsrift.riftflux.combat.BowCenteringHelper;
import com.voidsrift.riftflux.combat.CenteredArrowState;
import net.minecraft.client.renderer.entity.RenderArrow;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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
        EntityLivingBase shooter = arrow.shootingEntity instanceof EntityLivingBase
                ? (EntityLivingBase)arrow.shootingEntity
                : null;
        boolean centered = BowCenteringHelper.shouldCenterArrow(shooter);
        double renderDistance = BowCenteringHelper.getArrowRenderDistance(shooter);
        if (arrow instanceof CenteredArrowState) {
            CenteredArrowState state = (CenteredArrowState) arrow;
            if (state.riftFlux$hasCenteringConfig()) {
                centered = state.riftFlux$isCenteredByConfig();
                renderDistance = state.riftFlux$getCenteredRenderDistance();
            }
        }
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
