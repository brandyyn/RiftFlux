package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.LowTpsCompensator;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(WorldServer.class)
public abstract class MixinWorldServer_LowTpsTime {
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
    private long riftflux$compensateWorldTime(long vanillaNextTime) {
        return ModConfig.lowTpsWorldTime ? vanillaNextTime + LowTpsCompensator.extraTicks() : vanillaNextTime;
    }
}
