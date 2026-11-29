package com.voidsrift.riftflux.mixin.early;

import com.google.common.collect.ImmutableSetMultimap;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeChunkManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(value = ForgeChunkManager.class, remap = false)
public abstract class MixinForgeChunkManager_PersistentChunks {
    // Exact Forge field type. Retain its weak-key, concurrent map and immutable values.
    @Shadow
    private static Map<World, ImmutableSetMultimap<ChunkCoordIntPair, ForgeChunkManager.Ticket>> forcedChunks;

    @Inject(method = "getPersistentChunksFor", at = @At("HEAD"), cancellable = true, require = 1)
    private static void riftflux$lookupPersistentChunks(World world,
            CallbackInfoReturnable<ImmutableSetMultimap<ChunkCoordIntPair, ForgeChunkManager.Ticket>> cir) {
        ImmutableSetMultimap<ChunkCoordIntPair, ForgeChunkManager.Ticket> chunks = forcedChunks.get(world);
        cir.setReturnValue(chunks == null ? ImmutableSetMultimap.of() : chunks);
    }
}
