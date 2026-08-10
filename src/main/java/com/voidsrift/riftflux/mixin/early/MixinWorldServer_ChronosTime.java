package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.chronos.ChronosClock;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

/** Replaces only vanilla's daylight-cycle +1 argument, leaving total world time untouched. */
@Mixin(WorldServer.class)
public abstract class MixinWorldServer_ChronosTime {
    @ModifyArg(
            method = "tick()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/storage/WorldInfo;setWorldTime(J)V",
                    ordinal = 0
            ),
            slice = @Slice(from = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/storage/WorldInfo;incrementTotalWorldTime(J)V"
            )),
            index = 0
    )
    private long riftflux$applyChronosScale(long vanillaNextTime) {
        return ChronosClock.advanceServer((WorldServer) (Object) this, vanillaNextTime);
    }
}
