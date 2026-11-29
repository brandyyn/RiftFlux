package com.voidsrift.riftflux.mixin.accessor;

import net.minecraft.village.VillageCollection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Typed access to the village tick counter, read by NotEnoughPets every world tick. */
@Mixin(VillageCollection.class)
public interface VillageCollectionAccessor {
    @Accessor("tickCounter")
    int riftflux$getTickCounter();
}
