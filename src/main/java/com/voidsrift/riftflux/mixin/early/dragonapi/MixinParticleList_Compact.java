package com.voidsrift.riftflux.mixin.early.dragonapi;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.voidsrift.riftflux.optimization.ParticleTickCursor;
import java.util.ArrayList;
import java.util.Iterator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Rendering.ParticleEngine$ParticleList", remap = false)
public abstract class MixinParticleList_Compact {
    @Unique private ParticleTickCursor<?> riftflux$cursor;

    @Redirect(method = "tick", at = @At(value = "INVOKE",
            target = "Ljava/util/ArrayList;iterator()Ljava/util/Iterator;"), require = 1)
    private Iterator<?> riftflux$compactExpired(ArrayList<?> entries) {
        if (riftflux$cursor == null) riftflux$cursor = new ParticleTickCursor<>(entries);
        return riftflux$cursor.begin();
    }

    @WrapMethod(method = "tick")
    private void riftflux$finishCompaction(Operation<Void> original) {
        try {
            original.call();
        } finally {
            if (riftflux$cursor != null) riftflux$cursor.finish();
        }
    }
}
