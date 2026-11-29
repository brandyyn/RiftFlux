package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.PostProcessRenderer;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Run before entering the shutdown method: Angelica destroys its backend in that method's HEAD hook.
// INVOKE injection into CoreTweaks' priority-1000 run() overwrite requires a strictly higher priority.
// Both run implementations retain the shutdown call, so cleanup still precedes Angelica's teardown.
@Mixin(value = Minecraft.class, priority = 1100)
public abstract class MixinMinecraft_PostProcessLifecycle {
    @Inject(method = "run", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;shutdownMinecraftApplet()V"))
    private void riftflux$releasePostProcessBeforeGraphicsShutdown(CallbackInfo ci) {
        PostProcessRenderer.releaseBeforeGraphicsShutdown();
    }
}
