package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.AllocationFreeRayIntercept;
import net.minecraft.block.Block;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces Block.collisionRayTrace's two translated endpoints and six Vec3 candidates with
 * local arithmetic. Blocks that override collisionRayTrace are unaffected unless they call
 * super. Result is bit-identical; see {@link AllocationFreeRayIntercept}. Registered only when
 * AllocationFreeRayTests is enabled.
 */
@Mixin(Block.class)
public abstract class MixinBlock_AllocationFreeRayTrace {
    @Shadow protected double minX;
    @Shadow protected double minY;
    @Shadow protected double minZ;
    @Shadow protected double maxX;
    @Shadow protected double maxY;
    @Shadow protected double maxZ;

    @Shadow
    public abstract void setBlockBoundsBasedOnState(net.minecraft.world.IBlockAccess world, int x, int y, int z);

    @Inject(method = "collisionRayTrace", at = @At("HEAD"), cancellable = true)
    private void riftflux$allocationFreeRayTrace(World world, int x, int y, int z, Vec3 start, Vec3 end,
                                                 CallbackInfoReturnable<MovingObjectPosition> cir) {
        // Vanilla order: bounds first, then the translated endpoints (addVector folds -0.0).
        this.setBlockBoundsBasedOnState(world, x, y, z);
        cir.setReturnValue(AllocationFreeRayIntercept.intercept(
                AllocationFreeRayIntercept.positiveZero(start.xCoord + (double) (-x)),
                AllocationFreeRayIntercept.positiveZero(start.yCoord + (double) (-y)),
                AllocationFreeRayIntercept.positiveZero(start.zCoord + (double) (-z)),
                AllocationFreeRayIntercept.positiveZero(end.xCoord + (double) (-x)),
                AllocationFreeRayIntercept.positiveZero(end.yCoord + (double) (-y)),
                AllocationFreeRayIntercept.positiveZero(end.zCoord + (double) (-z)),
                this.minX, this.minY, this.minZ,
                this.maxX, this.maxY, this.maxZ,
                x, y, z));
    }
}
