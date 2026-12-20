package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.AllocationFreeRayIntercept;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces the six temporary Vec3 candidates of calculateIntercept with local arithmetic.
 * Result is bit-identical; see {@link AllocationFreeRayIntercept}. Registered only when
 * AllocationFreeRayTests is enabled.
 */
@Mixin(AxisAlignedBB.class)
public abstract class MixinAxisAlignedBB_AllocationFreeIntercept {
    @Inject(method = "calculateIntercept", at = @At("HEAD"), cancellable = true)
    private void riftflux$allocationFreeIntercept(Vec3 start, Vec3 end, CallbackInfoReturnable<MovingObjectPosition> cir) {
        AxisAlignedBB self = (AxisAlignedBB) (Object) this;
        cir.setReturnValue(AllocationFreeRayIntercept.intercept(
                start.xCoord, start.yCoord, start.zCoord,
                end.xCoord, end.yCoord, end.zCoord,
                self.minX, self.minY, self.minZ,
                self.maxX, self.maxY, self.maxZ,
                0, 0, 0));
    }
}
