package com.voidsrift.riftflux.mixin.early.particles;

import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ExtendedBlockStorage.class)
public interface ParticleSectionAccessor {
    @Accessor("blockRefCount")
    int riftflux$occupiedBlocks();
}
