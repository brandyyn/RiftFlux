package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.BlockRevisionAccess;
import com.voidsrift.riftflux.optimization.BlockRevisionTracker;
import com.voidsrift.riftflux.ModConfig;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Records every normal World-level block and metadata mutation by chunk. */
@Mixin(World.class)
public abstract class MixinWorld_BlockRevisionTracking implements BlockRevisionAccess {
    @Unique
    private final Long2IntOpenHashMap riftflux$blockRevisions = new Long2IntOpenHashMap();

    @Unique
    private final Long2IntOpenHashMap riftflux$blockRevisionInterest = new Long2IntOpenHashMap();

    @Inject(method = "setBlock", at = @At("HEAD"), require = 0)
    private void riftflux$markSetBlock(
            int x, int y, int z, Block block, int metadata, int flags,
            CallbackInfoReturnable<Boolean> cir) {
        if (ModConfig.asyncOptimizationPathRevisionTrackingEnabled) {
            BlockRevisionTracker.mark((World) (Object) this, x, z);
        }
    }

    @Inject(method = "setBlockMetadataWithNotify", at = @At("HEAD"), require = 0)
    private void riftflux$markSetMetadata(
            int x, int y, int z, int metadata, int flags,
            CallbackInfoReturnable<Boolean> cir) {
        if (ModConfig.asyncOptimizationPathRevisionTrackingEnabled) {
            BlockRevisionTracker.mark((World) (Object) this, x, z);
        }
    }

    @Inject(method = "setBlockToAir", at = @At("HEAD"), require = 0)
    private void riftflux$markSetAir(
            int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (ModConfig.asyncOptimizationPathRevisionTrackingEnabled) {
            BlockRevisionTracker.mark((World) (Object) this, x, z);
        }
    }

    @Override
    public void riftflux$incrementBlockRevision(long key) {
        // Most block changes (world generation, farms, liquids) happen while no path request watches any chunk.
        if (riftflux$blockRevisionInterest.isEmpty()) {
            return;
        }
        int interest = riftflux$blockRevisionInterest.get(key);
        if (interest <= 0) {
            return;
        }
        int current = riftflux$blockRevisions.get(key);
        riftflux$blockRevisions.put(key, current == Integer.MAX_VALUE ? 1 : current + 1);
    }

    @Override
    public int riftflux$registerBlockRevision(long key) {
        int interest = riftflux$blockRevisionInterest.get(key);
        riftflux$blockRevisionInterest.put(key, interest + 1);
        return riftflux$blockRevisions.get(key);
    }

    @Override
    public int riftflux$getBlockRevision(long key) {
        return riftflux$blockRevisions.get(key);
    }

    @Override
    public void riftflux$unregisterBlockRevision(long key) {
        int interest = riftflux$blockRevisionInterest.get(key);
        if (interest <= 1) {
            riftflux$blockRevisionInterest.remove(key);
            riftflux$blockRevisions.remove(key);
        } else {
            riftflux$blockRevisionInterest.put(key, interest - 1);
        }
    }

    @Override
    public void riftflux$clearBlockRevisions() {
        riftflux$blockRevisions.clear();
        riftflux$blockRevisionInterest.clear();
    }
}
