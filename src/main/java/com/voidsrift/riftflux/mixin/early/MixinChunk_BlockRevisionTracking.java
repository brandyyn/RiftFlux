package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.BlockRevisionTracker;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Covers direct Chunk writes used by generators and Forge/mod integrations. */
@Mixin(Chunk.class)
public abstract class MixinChunk_BlockRevisionTracking {
    @Shadow public int xPosition;
    @Shadow public int zPosition;
    @Shadow public World worldObj;

    @Inject(method = "func_150807_a", at = @At("HEAD"), require = 0)
    private void riftflux$markBlockWrite(
            int localX, int y, int localZ, Block block, int metadata,
            CallbackInfoReturnable<Boolean> cir) {
        if (ModConfig.asyncOptimizationPathRevisionTrackingEnabled) {
            BlockRevisionTracker.mark(worldObj, (xPosition << 4) + localX, (zPosition << 4) + localZ);
        }
    }

    @Inject(method = "setBlockMetadata", at = @At("HEAD"), require = 0)
    private void riftflux$markMetadataWrite(
            int localX, int y, int localZ, int metadata,
            CallbackInfoReturnable<Boolean> cir) {
        if (ModConfig.asyncOptimizationPathRevisionTrackingEnabled) {
            BlockRevisionTracker.mark(worldObj, (xPosition << 4) + localX, (zPosition << 4) + localZ);
        }
    }

    @Inject(method = "fillChunk", at = @At("HEAD"), require = 0)
    private void riftflux$markFilledChunk(
            byte[] data, int primaryBitMask, int addBitMask, boolean groundUp,
            CallbackInfo ci) {
        riftflux$markChunk();
    }

    @Inject(method = "setStorageArrays", at = @At("HEAD"), require = 0)
    private void riftflux$markStorageReplacement(ExtendedBlockStorage[] storageArrays, CallbackInfo ci) {
        riftflux$markChunk();
    }

    @Inject(method = "onChunkLoad", at = @At("HEAD"), require = 0)
    private void riftflux$markChunkLoad(CallbackInfo ci) {
        riftflux$markChunk();
    }

    private void riftflux$markChunk() {
        if (ModConfig.asyncOptimizationPathRevisionTrackingEnabled) {
            BlockRevisionTracker.mark(worldObj, xPosition << 4, zPosition << 4);
        }
    }
}
