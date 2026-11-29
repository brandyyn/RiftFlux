package com.voidsrift.riftflux.mixin.accessor;

import net.minecraft.potion.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Potion.class)
public interface PotionEffectKindAccessor {
    // Forge strips Potion.isBadEffect() on dedicated servers; the backing field is present on both sides.
    @Accessor("isBadEffect")
    boolean riftflux$isHarmful();
}
