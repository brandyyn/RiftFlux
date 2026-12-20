package com.voidsrift.riftflux.mixin.late.gadomancy;

import java.util.Collections;
import java.util.Iterator;
import java.util.Set;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tracks pending mutations on Gadomancy's CheckpointingSet so per-frame update() skips dual
 * synchronized-set locks and collection clears when nothing has been added or removed, and
 * iterator() returns Collections.emptyIterator() without allocating when empty.
 */
@Pseudo
@Mixin(targets = "makeo.gadomancy.client.effect.CheckpointingSet", remap = false)
public abstract class MixinGadomancyCheckpointingSet_SkipEmpty {

    @Shadow(remap = false)
    private Set<?> main;

    @Unique
    private volatile boolean riftflux$dirty;

    @Inject(method = "add(Ljava/lang/Object;)V", at = @At("RETURN"), remap = false)
    private void riftflux$markDirtyOnAdd(Object element, CallbackInfo ci) {
        this.riftflux$dirty = true;
    }

    @Inject(method = "remove(Ljava/lang/Object;)V", at = @At("RETURN"), remap = false)
    private void riftflux$markDirtyOnRemove(Object element, CallbackInfo ci) {
        this.riftflux$dirty = true;
    }

    @Inject(method = "update()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void riftflux$skipCleanUpdate(CallbackInfo ci) {
        if (!this.riftflux$dirty) {
            ci.cancel();
            return;
        }
        this.riftflux$dirty = false;
    }

    @Inject(method = "iterator()Ljava/util/Iterator;", at = @At("HEAD"), cancellable = true, remap = false)
    private void riftflux$fastEmptyIterator(CallbackInfoReturnable<Iterator<?>> cir) {
        if (this.main == null || this.main.isEmpty()) {
            cir.setReturnValue(Collections.emptyIterator());
        }
    }
}
