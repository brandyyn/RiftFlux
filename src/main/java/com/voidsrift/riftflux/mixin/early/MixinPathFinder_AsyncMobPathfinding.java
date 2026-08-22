package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.AsyncMobPathfinding;
import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PathFinder.class)
public abstract class MixinPathFinder_AsyncMobPathfinding {
    @Shadow private IBlockAccess worldMap;
    @Shadow private boolean isWoddenDoorAllowed;
    @Shadow private boolean isMovementBlockAllowed;
    @Shadow private boolean isPathingInWater;
    @Shadow private boolean canEntityDrown;

    @Inject(
            method = "createEntityPathTo(Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/Entity;F)Lnet/minecraft/pathfinding/PathEntity;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void riftflux$pathToEntity(Entity entity, Entity target, float maxDistance,
            CallbackInfoReturnable<PathEntity> cir) {
        dispatch(entity, target.posX, target.boundingBox.minY, target.posZ, maxDistance, cir);
    }

    @Inject(
            method = "createEntityPathTo(Lnet/minecraft/entity/Entity;IIIF)Lnet/minecraft/pathfinding/PathEntity;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void riftflux$pathToCoordinates(Entity entity, int x, int y, int z, float maxDistance,
            CallbackInfoReturnable<PathEntity> cir) {
        dispatch(entity, x + 0.5D, y + 0.5D, z + 0.5D, maxDistance, cir);
    }

    private void dispatch(Entity entity, double targetX, double targetY, double targetZ, float maxDistance,
            CallbackInfoReturnable<PathEntity> cir) {
        AsyncMobPathfinding.DispatchResult result = AsyncMobPathfinding.request(
                entity,
                worldMap,
                targetX,
                targetY,
                targetZ,
                maxDistance,
                isWoddenDoorAllowed,
                isMovementBlockAllowed,
                isPathingInWater,
                canEntityDrown
        );
        if (result.status == AsyncMobPathfinding.READY) {
            cir.setReturnValue(result.path);
        } else if (result.status == AsyncMobPathfinding.PENDING) {
            cir.setReturnValue(null);
        }
    }
}
