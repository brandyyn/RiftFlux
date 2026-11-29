package com.voidsrift.riftflux.mixin.late.millenaire;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.millenaire.common.MillWorldInfo", remap = false)
public abstract class MixinMillWorldInfo_ServerThread {
    @Shadow public int lastUpdatedX;
    @Shadow public int lastUpdatedZ;

    @Shadow
    private void updateChunk(int x, int z) {
        throw new AssertionError();
    }

    @Inject(method = "updateNextChunk", at = @At(value = "NEW",
            target = "org/millenaire/common/MillWorldInfo$UpdateThread"), cancellable = true, require = 1)
    private void riftflux$scanOnServerThread(CallbackInfo ci) {
        // Keep Millenaire's cadence and cursor advancement. Its existing
        // updateChunk method checks the surrounding loaded chunks before scanning.
        updateChunk(lastUpdatedX << 4, lastUpdatedZ << 4);
        ci.cancel();
    }
}
