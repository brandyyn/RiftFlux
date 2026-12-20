package com.voidsrift.riftflux.mixin.early.angelica;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.function.Supplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mirrors ResourceManager's existing fastRead() shortcut in getOrCreateLocked so already-created
 * VAOs and SDL GPU resources avoid ReentrantReadWriteLock traffic on the render thread.
 */
@Mixin(targets = "com.gtnewhorizons.angelica.sdlgpu.resource.ResourceManager", remap = false)
public abstract class MixinAngelicaResourceManager_FastRead {
    @Shadow
    private boolean fastRead() {
        throw new AssertionError();
    }

    @Inject(method = "getOrCreateLocked", at = @At("HEAD"), cancellable = true, require = 1)
    private <V> void riftflux$fastReadBeforeLock(
            Int2ObjectOpenHashMap<V> map,
            int id,
            Supplier<V> factory,
            CallbackInfoReturnable<V> cir
    ) {
        if (this.fastRead()) {
            V existing = map.get(id);
            if (existing != null) {
                cir.setReturnValue(existing);
            }
        }
    }
}
