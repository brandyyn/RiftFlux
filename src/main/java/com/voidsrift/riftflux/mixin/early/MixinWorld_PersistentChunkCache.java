package com.voidsrift.riftflux.mixin.early;

import com.google.common.collect.ImmutableSetMultimap;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.PersistentChunkCacheAccess;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.ForgeChunkManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class MixinWorld_PersistentChunkCache implements PersistentChunkCacheAccess {
    @Unique
    private ImmutableSetMultimap<ChunkCoordIntPair, ForgeChunkManager.Ticket> riftflux$persistentChunks;

    @Unique
    private boolean riftflux$persistentChunksDirty = true;

    @Inject(method = "getPersistentChunks", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void riftflux$usePersistentChunkCache(
            CallbackInfoReturnable<ImmutableSetMultimap<ChunkCoordIntPair, ForgeChunkManager.Ticket>> cir) {
        if (!ModConfig.persistentChunkCacheEnabled || !((Object) this instanceof WorldServer)) {
            return;
        }
        if (!this.riftflux$persistentChunksDirty && this.riftflux$persistentChunks != null) {
            cir.setReturnValue(this.riftflux$persistentChunks);
        }
    }

    @Override
    public void riftflux$invalidatePersistentChunkCache() {
        this.riftflux$persistentChunksDirty = true;
    }

    @Override
    public void riftflux$refreshPersistentChunkCache() {
        if (!ModConfig.persistentChunkCacheEnabled || !((Object) this instanceof WorldServer)) {
            return;
        }
        if (this.riftflux$persistentChunksDirty || this.riftflux$persistentChunks == null) {
            this.riftflux$persistentChunks = ForgeChunkManager.getPersistentChunksFor((World) (Object) this);
            this.riftflux$persistentChunksDirty = false;
        }
    }

    @Override
    public void riftflux$clearPersistentChunkCache() {
        this.riftflux$persistentChunks = null;
        this.riftflux$persistentChunksDirty = true;
    }
}
