package com.voidsrift.riftflux.mixin.early.minecart;

import com.voidsrift.riftflux.mixinhooks.ICartChunkLoader;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraftforge.common.ForgeChunkManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Per-cart chunk loading state; the logic lives in CartChunkLoading. */
@Mixin(EntityMinecart.class)
public abstract class MixinEntityMinecart_ChunkLoading implements ICartChunkLoader {
    @Unique
    private ForgeChunkManager.Ticket riftflux$chunkTicket;

    @Unique
    private long riftflux$idleDeadline;

    @Unique
    private long riftflux$forcedChunk = Long.MIN_VALUE;

    @Unique
    private long riftflux$forcedAheadChunk = Long.MIN_VALUE;

    @Override
    public ForgeChunkManager.Ticket riftflux$getChunkTicket() {
        return riftflux$chunkTicket;
    }

    @Override
    public void riftflux$setChunkTicket(ForgeChunkManager.Ticket ticket) {
        riftflux$chunkTicket = ticket;
    }

    @Override
    public long riftflux$getIdleDeadline() {
        return riftflux$idleDeadline;
    }

    @Override
    public void riftflux$setIdleDeadline(long deadline) {
        riftflux$idleDeadline = deadline;
    }

    @Override
    public long riftflux$getForcedChunk() {
        return riftflux$forcedChunk;
    }

    @Override
    public long riftflux$getForcedAheadChunk() {
        return riftflux$forcedAheadChunk;
    }

    @Override
    public void riftflux$setForcedChunks(long chunk, long aheadChunk) {
        riftflux$forcedChunk = chunk;
        riftflux$forcedAheadChunk = aheadChunk;
    }
}
