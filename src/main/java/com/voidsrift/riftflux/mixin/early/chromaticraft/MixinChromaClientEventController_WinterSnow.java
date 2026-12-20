package com.voidsrift.riftflux.mixin.early.chromaticraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Stop seasonal particle creation before weather checks, random sampling and shader setup. */
@Pseudo
@Mixin(targets = "Reika.ChromatiCraft.ChromaClientEventController", remap = false)
public abstract class MixinChromaClientEventController_WinterSnow {
    @Inject(method = "xmasSnow(Lcpw/mods/fml/common/gameevent/TickEvent$ClientTickEvent;)V",
            at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$skipWinterSnow(CallbackInfo ci) {
        ci.cancel();
    }
}
