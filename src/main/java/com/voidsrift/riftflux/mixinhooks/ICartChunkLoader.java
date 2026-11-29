package com.voidsrift.riftflux.mixinhooks;

import net.minecraftforge.common.ForgeChunkManager;

/**
 * Added to {@code EntityMinecart} by the Minecart module's chunk loading: the cart's own ticket and the state that
 * lets an unchanged cart skip all ticket work.
 */
public interface ICartChunkLoader {
    ForgeChunkManager.Ticket riftflux$getChunkTicket();

    void riftflux$setChunkTicket(ForgeChunkManager.Ticket ticket);

    /** World tick at which a cart standing still releases its chunks, or 0 while it moves. */
    long riftflux$getIdleDeadline();

    void riftflux$setIdleDeadline(long deadline);

    /** Packed chunk the cart was in when its chunks were last forced. */
    long riftflux$getForcedChunk();

    /** Packed chunk ahead of the cart when its chunks were last forced. */
    long riftflux$getForcedAheadChunk();

    void riftflux$setForcedChunks(long chunk, long aheadChunk);
}
