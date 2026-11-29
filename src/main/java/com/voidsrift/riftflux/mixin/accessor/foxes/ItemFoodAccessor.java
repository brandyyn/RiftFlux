package com.voidsrift.riftflux.mixin.accessor.foxes;

import net.minecraft.item.ItemFood;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Food potion effects, applied when a fox eats the food it carries. */
@Mixin(ItemFood.class)
public interface ItemFoodAccessor {
    @Accessor("potionId")
    int riftflux$getPotionId();

    @Accessor("potionDuration")
    int riftflux$getPotionDuration();

    @Accessor("potionAmplifier")
    int riftflux$getPotionAmplifier();

    @Accessor("potionEffectProbability")
    float riftflux$getPotionEffectProbability();
}
