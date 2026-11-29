package com.voidsrift.riftflux.mixin.accessor.foxes;

import net.minecraft.entity.ai.EntityAIAttackOnCollide;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The fox switches its attack task between long and short target memory as its aggression escalates. */
@Mixin(EntityAIAttackOnCollide.class)
public interface EntityAIAttackOnCollideAccessor {
    @Accessor("longMemory")
    void riftflux$setLongMemory(boolean longMemory);
}
