package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.SessionLockStatus;
import net.minecraft.world.storage.SaveHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SaveHandler.class)
public abstract class MixinSaveHandler_SessionLockThrottle implements SessionLockStatus {
    @Unique private volatile long riftflux$sessionLockValidUntil;

    @Override
    public boolean riftflux$recentSessionCheck() {
        long until = riftflux$sessionLockValidUntil;
        return until != 0L && System.nanoTime() - until < 0L;
    }

    @Inject(method = "checkSessionLock", at = @At("HEAD"), require = 1)
    private void riftflux$invalidateBeforeCheck(CallbackInfo ci) {
        // A failed level save must invalidate even an unexpired chunk-write deadline.
        riftflux$sessionLockValidUntil = 0L;
    }

    @Inject(method = "checkSessionLock", at = @At("RETURN"), require = 1)
    private void riftflux$rememberPassedCheck(CallbackInfo ci) {
        riftflux$sessionLockValidUntil = System.nanoTime() + ModConfig.sessionLockReuseMillis * 1_000_000L;
    }
}
