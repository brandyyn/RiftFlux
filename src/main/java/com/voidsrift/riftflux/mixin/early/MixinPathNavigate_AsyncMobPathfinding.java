package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.AsyncMobPathfinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathNavigate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PathNavigate.class)
public abstract class MixinPathNavigate_AsyncMobPathfinding {
    @Shadow private EntityLiving theEntity;

    @Inject(method = "tryMoveToXYZ(DDDD)Z", at = @At("HEAD"))
    private void riftflux$captureCoordinatePathSpeed(double x, double y, double z, double speed,
            CallbackInfoReturnable<Boolean> cir) {
        AsyncMobPathfinding.recordRequestedSpeed(theEntity, speed);
    }

    @Inject(method = "tryMoveToEntityLiving(Lnet/minecraft/entity/Entity;D)Z", at = @At("HEAD"))
    private void riftflux$captureEntityPathSpeed(Entity target, double speed, CallbackInfoReturnable<Boolean> cir) {
        AsyncMobPathfinding.recordRequestedSpeed(theEntity, speed);
    }
}
