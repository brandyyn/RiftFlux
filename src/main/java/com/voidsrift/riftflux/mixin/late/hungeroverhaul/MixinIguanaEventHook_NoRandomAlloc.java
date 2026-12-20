package com.voidsrift.riftflux.mixin.late.hungeroverhaul;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Replaces HungerOverhaul IguanaEventHook.onLivingUpdate's per-living-entity-tick new Random()
 * allocation (which runs before even checking EntityAnimal) with ThreadLocalRandom.current().
 */
@Pseudo
@Mixin(targets = "iguanaman.hungeroverhaul.util.IguanaEventHook", remap = false)
public abstract class MixinIguanaEventHook_NoRandomAlloc {

    @Redirect(
            method = "onLivingUpdate(Lnet/minecraftforge/event/entity/living/LivingEvent$LivingUpdateEvent;)V",
            at = @At(
                    value = "NEW",
                    target = "()Ljava/util/Random;",
                    remap = false
            ),
            require = 1
    )
    private Random riftflux$reuseThreadLocalRandom() {
        return ThreadLocalRandom.current();
    }
}
