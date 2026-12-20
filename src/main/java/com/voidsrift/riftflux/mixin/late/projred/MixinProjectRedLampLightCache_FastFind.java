package com.voidsrift.riftflux.mixin.late.projred;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.lang.ref.WeakReference;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adds a lock-free empty flag and single-world WeakReference identity cache in ProjectRed's
 * LampLightCache, eliminating per-frame synchronized WeakHashMap.get / expungeStaleEntries
 * overhead during RenderHalo$.onRenderWorldLast.
 */
@Pseudo
@Mixin(targets = "mrtjp.projectred.illumination.LampLightCache", remap = false)
public abstract class MixinProjectRedLampLightCache_FastFind {
    @Unique
    private volatile boolean riftflux$hasAnyTable;

    @Unique
    private volatile WeakReference<World> riftflux$lastWorld;

    @Unique
    private volatile Object riftflux$lastTable;

    @Inject(method = "tableFor", at = @At("RETURN"), require = 1)
    private void riftflux$recordTableFor(World world, CallbackInfoReturnable<Object> cir) {
        Object table = cir.getReturnValue();
        if (world != null && table != null) {
            this.riftflux$lastTable = table;
            this.riftflux$lastWorld = new WeakReference<World>(world);
            this.riftflux$hasAnyTable = true;
        }
    }

    @WrapMethod(method = "version")
    private long riftflux$fastVersion(World world, Operation<Long> original) {
        if (!this.riftflux$hasAnyTable || world == null) {
            return -1L;
        }
        return original.call(world);
    }

    @Inject(method = "find", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$fastFindHead(World world, CallbackInfoReturnable<Object> cir) {
        if (!this.riftflux$hasAnyTable || world == null) {
            cir.setReturnValue(null);
            return;
        }
        WeakReference<World> ref = this.riftflux$lastWorld;
        if (ref != null && ref.get() == world) {
            cir.setReturnValue(this.riftflux$lastTable);
        }
    }

    @Inject(method = "find", at = @At("RETURN"), require = 1)
    private void riftflux$fastFindReturn(World world, CallbackInfoReturnable<Object> cir) {
        Object found = cir.getReturnValue();
        if (world != null && found != null) {
            this.riftflux$lastTable = found;
            this.riftflux$lastWorld = new WeakReference<World>(world);
        }
    }
}
