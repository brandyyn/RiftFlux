package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.vortex.event.WorldEventHandler;
import java.util.ArrayList;
import net.minecraftforge.common.DimensionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DimensionManager.class, remap = false)
public abstract class MixinDimensionManager_PacedUnloader {
    // Exact Forge field type. Never mutate or reorder another mod's requests.
    @Shadow private static ArrayList<Integer> unloadQueue;

    @Inject(method = "unloadWorlds", at = @At("HEAD"), require = 1)
    private static void riftflux$beforeUnloadIteration(CallbackInfo ci) {
        if (unloadQueue.isEmpty()) WorldEventHandler.dispatchIdleDimension();
    }
}
