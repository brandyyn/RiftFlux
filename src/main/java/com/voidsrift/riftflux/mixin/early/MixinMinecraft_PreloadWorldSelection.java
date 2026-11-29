package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.WorldSelectionCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft_PreloadWorldSelection {
    @Inject(method = "startGame", at = @At("RETURN"))
    private void riftflux$preloadWorldSelection(CallbackInfo ci) {
        // Wait for mod initialization to finish before reading save metadata on the worker.
        WorldSelectionCache.preload(((Minecraft)(Object)this).getSaveLoader());
    }

    @Inject(method = "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V", at = @At("HEAD"))
    private void riftflux$clearWorldSelectionOnJoin(WorldClient world, String message, CallbackInfo ci) {
        if (world != null) {
            WorldSelectionCache.cancelRefreshAndWait();
        }
    }
}
