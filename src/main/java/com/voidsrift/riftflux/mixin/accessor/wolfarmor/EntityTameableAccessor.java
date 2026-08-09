package com.voidsrift.riftflux.mixin.accessor.wolfarmor;

import net.minecraft.entity.ai.EntityAISit;
import net.minecraft.entity.passive.EntityTameable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityTameable.class)
public interface EntityTameableAccessor {
    @Accessor("aiSit")
    EntityAISit riftflux$getAiSit();
}
