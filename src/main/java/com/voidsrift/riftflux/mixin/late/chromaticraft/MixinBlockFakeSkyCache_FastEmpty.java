package com.voidsrift.riftflux.mixin.late.chromaticraft;

import com.voidsrift.riftflux.optimization.FakeSkyCacheState;
import java.lang.reflect.Field;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Exposes BlockFakeSky$SkyCache's backing MultiMap emptiness to FakeSkyCacheState and skips
 * per-call WorldLocation allocation in isForcedSky when the cache is empty.
 */
@Pseudo
@Mixin(targets = "Reika.ChromatiCraft.Block.BlockFakeSky$SkyCache", remap = false)
public abstract class MixinBlockFakeSkyCache_FastEmpty {
    @Inject(method = "<init>()V", at = @At("RETURN"), require = 1)
    private void riftflux$registerSkyCache(CallbackInfo ci) {
        try {
            Field dataField = this.getClass().getDeclaredField("data");
            dataField.setAccessible(true);
            FakeSkyCacheState.registerSkyCacheData(dataField.get(this));
        } catch (Throwable ignored) {
            FakeSkyCacheState.skyCacheMixinInstalled = false;
        }
    }

    @Inject(
            method = "isForcedSky(Lnet/minecraft/world/World;III)Z",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private void riftflux$skipEmptyLookup(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (FakeSkyCacheState.isSkyCacheEmpty()) {
            cir.setReturnValue(false);
        }
    }
}
