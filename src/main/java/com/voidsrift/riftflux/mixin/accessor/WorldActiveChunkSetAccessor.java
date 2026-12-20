package com.voidsrift.riftflux.mixin.accessor;

import java.util.Set;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(World.class)
public interface WorldActiveChunkSetAccessor {
    @Accessor("activeChunkSet")
    Set<ChunkCoordIntPair> riftflux$getActiveChunkSet();
}
