package com.voidsrift.riftflux.mixin.accessor.foxes;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.ai.EntityMoveHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets the fox install its own look and move helpers, and read a killed mob's experience value. */
@Mixin(EntityLiving.class)
public interface EntityLivingFoxAccessor {
    @Accessor("lookHelper")
    void riftflux$setLookHelper(EntityLookHelper helper);

    @Accessor("moveHelper")
    void riftflux$setMoveHelper(EntityMoveHelper helper);

    @Accessor("experienceValue")
    int riftflux$getExperienceValue();
}
