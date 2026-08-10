package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.chronos.ChronosClock;
import net.minecraft.client.multiplayer.WorldClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Client counterpart keeps celestial motion between normal server time updates smooth. */
@Mixin(WorldClient.class)
public abstract class MixinWorldClient_ChronosTime {
    @ModifyArg(
            method = "tick()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/WorldClient;setWorldTime(J)V"
            ),
            index = 0
    )
    private long riftflux$applyChronosScale(long vanillaNextTime) {
        return ChronosClock.advanceClient((WorldClient) (Object) this, vanillaNextTime);
    }
}
