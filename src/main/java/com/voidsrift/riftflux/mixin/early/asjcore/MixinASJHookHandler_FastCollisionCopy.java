package com.voidsrift.riftflux.mixin.early.asjcore;

import java.util.ArrayList;
import java.util.List;
import java.util.RandomAccess;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces ASJCore's double-copy getCollidingBoundingBoxes hook (new ArrayList(result) +
 * Kotlin CollectionsKt.filterNotNull with default-capacity growth) with a single pre-sized
 * ArrayList copy that skips null entries with zero iterator or array-growth allocations.
 */
@Pseudo
@Mixin(targets = "alexsocol.patcher.asm.hook.ASJHookHandler", remap = false)
public abstract class MixinASJHookHandler_FastCollisionCopy {
    @Inject(
            method = "getCollidingBoundingBoxes(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;Lnet/minecraft/util/AxisAlignedBB;Ljava/util/List;)Ljava/util/List;",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private static void riftflux$singlePassCollisionCopy(
            World world,
            Entity entity,
            AxisAlignedBB bb,
            List<? extends AxisAlignedBB> result,
            CallbackInfoReturnable<List<AxisAlignedBB>> cir
    ) {
        if (result == null) {
            cir.setReturnValue(new ArrayList<AxisAlignedBB>(0));
            return;
        }
        int size = result.size();
        if (size == 0) {
            cir.setReturnValue(new ArrayList<AxisAlignedBB>(0));
            return;
        }
        ArrayList<AxisAlignedBB> copy = new ArrayList<AxisAlignedBB>(size);
        if (result instanceof RandomAccess) {
            for (int i = 0; i < size; i++) {
                AxisAlignedBB box = result.get(i);
                if (box != null) {
                    copy.add(box);
                }
            }
        } else {
            for (AxisAlignedBB box : result) {
                if (box != null) {
                    copy.add(box);
                }
            }
        }
        cir.setReturnValue(copy);
    }
}
