package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.ChunkBlockRevision;
import net.minecraft.block.Block;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Counts block changes per chunk at the chunk level, so writes that bypass World (chunk packets, structure code that
 * writes chunks directly) are still seen. Unloading also counts, so holders of an unloaded chunk see a change.
 */
@Mixin(Chunk.class)
public abstract class MixinChunk_BlockRevision implements ChunkBlockRevision {
    @Unique
    private int riftflux$blockRevision;

    @Inject(method = "func_150807_a", at = @At("HEAD"))
    private void riftflux$countSetBlock(int x, int y, int z, Block block, int meta, CallbackInfoReturnable<Boolean> cir) {
        this.riftflux$blockRevision++;
    }

    @Inject(method = "setBlockMetadata", at = @At("HEAD"))
    private void riftflux$countSetMetadata(int x, int y, int z, int meta, CallbackInfoReturnable<Boolean> cir) {
        this.riftflux$blockRevision++;
    }

    // Client-only method (stripped on dedicated servers), hence require = 0.
    @Inject(method = "fillChunk", at = @At("HEAD"), require = 0)
    private void riftflux$countFill(byte[] data, int primary, int add, boolean full, CallbackInfo ci) {
        this.riftflux$blockRevision++;
    }

    @Inject(method = "onChunkUnload", at = @At("HEAD"))
    private void riftflux$countUnload(CallbackInfo ci) {
        this.riftflux$blockRevision++;
    }

    @Override
    public int riftflux$getBlockRevision() {
        return this.riftflux$blockRevision;
    }
}
