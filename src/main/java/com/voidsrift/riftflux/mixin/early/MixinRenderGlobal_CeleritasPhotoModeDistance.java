package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Angelica's Celeritas RenderGlobal mixin installs its own distance redirect at priority 900.
 * Keep this compatibility redirect separate so it can win that conflict without changing the
 * priority of the general RenderGlobal photo-mode mixin and its unrelated redirects.
 */
@Mixin(value = RenderGlobal.class, priority = 1100)
public abstract class MixinRenderGlobal_CeleritasPhotoModeDistance {

    @Redirect(
            method = "renderEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;isInRangeToRender3d(DDD)Z"
            ),
            require = 0
    )
    private boolean riftflux$disableCeleritasEntityDistanceCulling(
            Entity entity,
            double x,
            double y,
            double z
    ) {
        if (IsometricPhotoModeController.instance().isActive()) {
            return true;
        }

        return entity.isInRangeToRender3d(x, y, z);
    }
}
