package com.voidsrift.riftflux.mixin.early.particles;

import com.voidsrift.riftflux.optimization.ParticleLightWorld;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Chunk.class)
public abstract class MixinChunk_ParticleLight {
    @Shadow public World worldObj;

    @Inject(method = {"onChunkLoad", "onChunkUnload", "setStorageArrays", "fillChunk", "setLightValue"},
            at = @At("HEAD"), require = 5)
    private void riftflux$invalidateChunk(CallbackInfo ci) {
        if (worldObj != null && worldObj.isRemote) ((ParticleLightWorld) worldObj).riftflux$invalidateParticleLight();
    }

    @Inject(method = {"func_150807_a", "setBlockMetadata"}, at = @At("HEAD"), require = 2)
    private void riftflux$invalidateBlock(CallbackInfoReturnable<Boolean> cir) {
        if (worldObj != null && worldObj.isRemote) ((ParticleLightWorld) worldObj).riftflux$invalidateParticleLight();
    }
}
