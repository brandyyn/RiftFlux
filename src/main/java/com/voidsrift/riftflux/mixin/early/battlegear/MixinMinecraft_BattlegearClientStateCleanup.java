package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.battlegear.client.BattlegearClientStateCleanup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft_BattlegearClientStateCleanup {

    @Inject(method = "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V", at = @At("HEAD"))
    private void riftflux$clearBattlegearWorldReferences(WorldClient world, String loadingMessage, CallbackInfo ci) {
        BattlegearClientStateCleanup.clearWorldReferences();
    }

    @Inject(method = "shutdown", at = @At("HEAD"))
    private void riftflux$releaseBattlegearClientState(CallbackInfo ci) {
        BattlegearClientStateCleanup.shutdown();
    }
}
