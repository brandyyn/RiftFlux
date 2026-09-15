package com.voidsrift.riftflux.mixin.accessor;

import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PotionEffect.class)
public interface PotionEffectAccessor {
    @Invoker("deincrementDuration")
    int riftflux$decrementDuration();
}
