package com.voidsrift.riftflux.mixin.early.backhand;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.fishing.FishingBobberPhysics;
import net.minecraft.entity.projectile.EntityFishHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces vanilla hook motion for RiftFlux casts with fluid-aware physics. */
@Mixin(value = EntityFishHook.class, priority = 1500)
public abstract class MixinEntityFishHook_RiftFluxPhysics {
    @Inject(
            method = "onUpdate",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private void riftflux$tickBobber(CallbackInfo ci) {
        EntityFishHook hook = (EntityFishHook) (Object) this;
        if (ModConfig.enableFishingModule && FishingBobberPhysics.isRiftFluxHook(hook)) {
            FishingBobberPhysics.tick(hook);
            ci.cancel();
        }
    }
}
