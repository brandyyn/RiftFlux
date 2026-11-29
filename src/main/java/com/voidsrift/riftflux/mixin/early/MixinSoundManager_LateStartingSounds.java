package com.voidsrift.riftflux.mixin.early;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Map;
import net.minecraft.client.audio.SoundManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulscode.sound.SoundSystem;

/**
 * Vanilla removes a sound's source once it reports "not playing" 20 ticks after it was queued. Paulscode runs
 * newSource (which loads and decodes the file the first time) and play on its command thread; when that thread is
 * behind (world load, a burst of sounds), the source does not exist yet at that check. The removal is queued after the
 * play, so the sound starts and is cut off a moment later. A source that has never been seen playing is given up to
 * {@link #START_GRACE_TICKS} more ticks to start before it is treated as finished.
 */
@Mixin(SoundManager.class)
public abstract class MixinSoundManager_LateStartingSounds {
    @Unique
    private static final int START_GRACE_TICKS = 200;

    @Shadow
    private int playTime;

    /** Vanilla raw map: source name to the tick (play tick + 20) from which a non-playing source is removed. */
    @Shadow
    @Final
    private Map playingSoundsStopTime;

    /** Source names that have been seen playing; only these may be removed as soon as they stop. */
    @Unique
    private final ObjectOpenHashSet<String> riftflux$startedSources = new ObjectOpenHashSet<String>();

    @Redirect(method = "updateAllSounds", at = @At(value = "INVOKE", target = "Lpaulscode/sound/SoundSystem;playing(Ljava/lang/String;)Z", remap = false))
    private boolean riftflux$keepLateStartingSounds(@Coerce SoundSystem soundSystem, String source) {
        if (soundSystem.playing(source)) {
            riftflux$startedSources.add(source);
            return true;
        }
        if (riftflux$startedSources.remove(source)) {
            return false;
        }
        Object stopTime = playingSoundsStopTime.get(source);
        return stopTime instanceof Integer && playTime < (Integer) stopTime + START_GRACE_TICKS;
    }

    @Inject(method = "stopAllSounds", at = @At("HEAD"))
    private void riftflux$clearStartedSources(CallbackInfo ci) {
        riftflux$startedSources.clear();
    }
}
