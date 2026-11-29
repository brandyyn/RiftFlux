package com.voidsrift.riftflux.mixin.early.minecart;

import com.voidsrift.riftflux.minecart.CartChunkLoading;
import com.voidsrift.riftflux.mixinhooks.ICartChunkLoader;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Releases a cart's chunk ticket however it leaves the world: broken, killed, unloaded, or moved to another
 * dimension (which marks the old entity dead without calling setDead).
 */
@Mixin(World.class)
public abstract class MixinWorld_CartChunkRelease {
    @Inject(method = "onEntityRemoved", at = @At("HEAD"))
    private void riftflux$releaseCartTicket(Entity entity, CallbackInfo ci) {
        if (entity instanceof ICartChunkLoader && ((ICartChunkLoader) entity).riftflux$getChunkTicket() != null) {
            CartChunkLoading.release((ICartChunkLoader) entity);
        }
    }
}
