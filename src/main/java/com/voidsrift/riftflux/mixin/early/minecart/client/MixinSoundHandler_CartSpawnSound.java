package com.voidsrift.riftflux.mixin.early.minecart.client;

import com.voidsrift.riftflux.minecart.client.CartRollingSounds;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSoundMinecart;
import net.minecraft.client.audio.SoundHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Drops the rolling sound vanilla starts for every cart as it spawns; {@link CartRollingSounds} starts it once the
 * cart moves. Hooked here rather than at the spawn call because Hodgepodge redirects that call.
 */
@Mixin(SoundHandler.class)
public abstract class MixinSoundHandler_CartSpawnSound {
    @Inject(method = "playSound", at = @At("HEAD"), cancellable = true)
    private void riftflux$deferCartSound(ISound sound, CallbackInfo ci) {
        if (sound instanceof MovingSoundMinecart && !CartRollingSounds.isStarting()) {
            ci.cancel();
        }
    }
}
