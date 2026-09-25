package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.chromaticraft.ChromaPylonOverlayReset;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft_ClearChromaPylonOverlayOnWorldChange {

    @Inject(
            method = "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V",
            at = @At("HEAD")
    )
    private void riftflux$clearChromaPylonOverlay(
            WorldClient world,
            String loadingMessage,
            CallbackInfo ci) {
        ChromaPylonOverlayReset.reset();
    }
}
