package com.voidsrift.riftflux.mixin.late.millenaire;

import com.voidsrift.riftflux.optimization.AsyncMobPathfinding;
import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;
import org.millenaire.common.pathing.atomicstryker.AStarConfig;
import org.millenaire.common.pathing.atomicstryker.AStarNode;
import org.millenaire.common.pathing.atomicstryker.AStarPathPlanner;
import org.millenaire.common.pathing.atomicstryker.AStarStatic;
import org.millenaire.common.pathing.atomicstryker.IAStarPathedEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;

@Mixin(value = AStarPathPlanner.class, remap = false)
public abstract class MixinAStarPathPlanner {
    @Shadow @Final private World worldObj;
    @Shadow @Final private IAStarPathedEntity pathedEntity;
    @Shadow public AStarConfig config;

    @Unique private long riftflux$requestId;
    @Unique private boolean riftflux$pathPending;

    @Inject(method = "getPath(IIIIIILorg/millenaire/common/pathing/atomicstryker/AStarConfig;)V",
            at = @At("HEAD"), cancellable = true)
    private void riftflux$requireServerThread(int sx, int sy, int sz, int tx, int ty, int tz,
                                              AStarConfig options, CallbackInfo ci) {
        // Millénaire's coordinate overload probes the live world to adjust the starting height.
        if (!AsyncMobPathfinding.isServerThread() || worldObj.isRemote) {
            ci.cancel();
        }
    }

    @Inject(method = "getPath(Lorg/millenaire/common/pathing/atomicstryker/AStarNode;"
            + "Lorg/millenaire/common/pathing/atomicstryker/AStarNode;"
            + "Lorg/millenaire/common/pathing/atomicstryker/AStarConfig;)V",
            at = @At("HEAD"), cancellable = true)
    private void riftflux$submitPath(AStarNode start, AStarNode target, AStarConfig options, CallbackInfo ci) {
        ci.cancel();
        if (!AsyncMobPathfinding.isServerThread() || worldObj.isRemote) {
            return;
        }
        long requestId = ++riftflux$requestId;
        config = options;
        riftflux$pathPending = AsyncMobPathfinding.submitBlockPath(worldObj,
                start.x, start.y, start.z, target.x, target.y, target.z,
                options.canUseDoors, options.canSwim, options.allowDropping,
                options.tolerance ? options.toleranceHorizontal : 0,
                options.tolerance ? options.toleranceVertical : 0,
                path -> riftflux$completePath(requestId, options, path));
        if (!riftflux$pathPending && pathedEntity != null) {
            pathedEntity.onNoPathAvailable();
        }
    }

    @Inject(method = "isBusy", at = @At("HEAD"), cancellable = true)
    private void riftflux$reportPending(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(riftflux$pathPending);
    }

    @Inject(method = "stopPathSearch", at = @At("HEAD"), cancellable = true)
    private void riftflux$cancelPath(boolean silent, CallbackInfo ci) {
        ci.cancel();
        if (!AsyncMobPathfinding.isServerThread() || worldObj.isRemote) {
            return;
        }
        ++riftflux$requestId;
        riftflux$pathPending = false;
        if (!silent && pathedEntity != null) {
            pathedEntity.onNoPathAvailable();
        }
    }

    @Unique
    private void riftflux$completePath(long requestId, AStarConfig options, PathEntity path) {
        if (requestId != riftflux$requestId) {
            return;
        }
        riftflux$pathPending = false;
        if (pathedEntity == null || DimensionManager.getWorld(worldObj.provider.dimensionId) != worldObj
                || (pathedEntity instanceof Entity && ((Entity) pathedEntity).isDead)) {
            return;
        }
        if (path == null) {
            pathedEntity.onNoPathAvailable();
            return;
        }
        // Millénaire consumes nodes in goal-to-start order and translates them on the server.
        ArrayList<AStarNode> nodes = new ArrayList<>(path.getCurrentPathLength());
        for (int index = path.getCurrentPathLength() - 1; index >= 0; index--) {
            PathPoint point = path.getPathPointFromIndex(index);
            if (!worldObj.blockExists(point.xCoord, point.yCoord, point.zCoord)
                    || !AStarStatic.isViable(worldObj, point.xCoord, point.yCoord, point.zCoord, 0, options)) {
                pathedEntity.onNoPathAvailable();
                return;
            }
            nodes.add(new AStarNode(point.xCoord, point.yCoord, point.zCoord));
        }
        pathedEntity.onFoundPath(nodes);
    }
}
