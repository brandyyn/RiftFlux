package com.voidsrift.riftflux.mixin.early;

import java.util.Random;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.village.Village;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * {@code VillageDoorCheckInterval}: each village rechecks all its doors every tick. Check every N ticks instead,
 * staggered per village. A broken or expired door leaves the village up to N - 1 ticks later. The 1-in-50 per-check
 * reset of door-opening counters becomes N-in-50 so its average rate per tick is unchanged. Registered only for
 * intervals above 1.
 */
@Mixin(Village.class)
public abstract class MixinVillage_DoorCheckInterval {
    @Unique private static int riftflux$nextStagger;
    /** Spreads villages across the interval; server thread only. */
    @Unique private final int riftflux$stagger = riftflux$nextStagger++;

    @Shadow
    private void removeDeadAndOutOfRangeDoors() {
        throw new AssertionError();
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/village/Village;removeDeadAndOutOfRangeDoors()V"), require = 1, allow = 1)
    private void riftflux$checkDoorsEveryInterval(Village self, int tick) {
        if ((tick + this.riftflux$stagger) % ModConfig.villageDoorCheckInterval == 0) {
            this.removeDeadAndOutOfRangeDoors();
        }
    }

    @Redirect(method = "removeDeadAndOutOfRangeDoors", at = @At(value = "INVOKE",
            target = "Ljava/util/Random;nextInt(I)I"), require = 1, allow = 1)
    private int riftflux$keepResetRate(Random random, int bound) {
        // Vanilla tests nextInt(50) == 0 once per tick; once per N ticks needs probability N/50.
        return random.nextInt(bound) < ModConfig.villageDoorCheckInterval ? 0 : 1;
    }
}
