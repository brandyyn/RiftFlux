package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.LowTpsCompensator;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class MixinEntity_LowTpsPortalTimers {
    @Shadow protected boolean inPortal;
    @Shadow protected int portalCounter;
    @Shadow public abstract int getMaxInPortalTime();

    @Inject(method = "onEntityUpdate()V", at = @At("HEAD"))
    private void riftflux$compensatePortalTimers(CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;
        if (!inPortal && entity.timeUntilPortal <= 0) return;
        if (!ModConfig.lowTpsPortalTimers || entity.worldObj.isRemote) return;
        int extra = LowTpsCompensator.extraTicks();
        if (extra <= 0) return;
        if (inPortal) {
            portalCounter = Math.min(getMaxInPortalTime(), portalCounter + extra);
        }
        if (entity.timeUntilPortal > 0) {
            entity.timeUntilPortal = Math.max(0, entity.timeUntilPortal - extra);
        }
    }
}
