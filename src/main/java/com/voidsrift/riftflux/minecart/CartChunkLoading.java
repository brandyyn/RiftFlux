package com.voidsrift.riftflux.minecart;

import com.voidsrift.riftflux.mixinhooks.ICartChunkLoader;
import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.world.RiftFluxChunkTickets;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.minecart.MinecartUpdateEvent;

import java.util.List;

/**
 * Moving carts keep their chunk and the chunk they are heading into loaded; carts that stand still release them.
 *
 * <p>Rewrite of CartLoad's idea. CartLoad kept carts in static maps that were only cleaned of dead carts, so unloaded
 * carts and their worlds leaked; crashed when Forge's ticket limit was reached (requestTicket returns null); and
 * truncated negative coordinates, loading the wrong chunk west and north of 0,0. Here the ticket lives on the cart,
 * is released however the cart leaves the world, and ticket work only happens when the cart enters a new chunk or
 * starts or stops.</p>
 */
public final class CartChunkLoading implements ForgeChunkManager.LoadingCallback {
    private static final String TICKET_MARKER = "RiftFluxMovingCart";
    private static final double MOVING_SPEED_SQ = 1.0E-4D * 1.0E-4D;
    private static final CartChunkLoading INSTANCE = new CartChunkLoading();
    private static boolean registered;

    private CartChunkLoading() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        RiftFluxChunkTickets.register(INSTANCE);
        MinecraftForge.EVENT_BUS.register(INSTANCE);
    }

    /** Fired by every cart on the server once per tick, after it moved. */
    @SubscribeEvent
    public void onCartUpdate(MinecartUpdateEvent event) {
        EntityMinecart cart = event.minecart;
        ICartChunkLoader state = (ICartChunkLoader) cart;
        ForgeChunkManager.Ticket ticket = state.riftflux$getChunkTicket();

        if (MinecartConfig.chunkLoadingSkipPlayerRidden && cart.riddenByEntity instanceof EntityPlayer) {
            // The rider loads the chunks already.
            if (ticket != null) {
                release(state);
            }
            return;
        }

        double speedSq = cart.motionX * cart.motionX + cart.motionY * cart.motionY + cart.motionZ * cart.motionZ;
        if (speedSq < MOVING_SPEED_SQ) {
            if (ticket == null) {
                return;
            }
            long now = cart.worldObj.getTotalWorldTime();
            long deadline = state.riftflux$getIdleDeadline();
            if (deadline == 0L) {
                state.riftflux$setIdleDeadline(now + MinecartConfig.chunkLoadingIdleTicks);
            } else if (now >= deadline) {
                release(state);
            }
            return;
        }
        state.riftflux$setIdleDeadline(0L);

        int chunkX = MathHelper.floor_double(cart.posX) >> 4;
        int chunkZ = MathHelper.floor_double(cart.posZ) >> 4;
        int lookahead = MinecartConfig.chunkLoadingLookaheadTicks;
        int aheadX = MathHelper.floor_double(cart.posX + cart.motionX * lookahead) >> 4;
        int aheadZ = MathHelper.floor_double(cart.posZ + cart.motionZ * lookahead) >> 4;
        long chunk = ChunkCoordIntPair.chunkXZ2Int(chunkX, chunkZ);
        long ahead = ChunkCoordIntPair.chunkXZ2Int(aheadX, aheadZ);
        if (ticket != null && chunk == state.riftflux$getForcedChunk() && ahead == state.riftflux$getForcedAheadChunk()) {
            return;
        }

        if (ticket == null) {
            ticket = ForgeChunkManager.requestTicket(riftflux.instance, cart.worldObj, ForgeChunkManager.Type.ENTITY);
            if (ticket == null) {
                // Forge's per-mod ticket limit is reached; this cart runs without chunk loading.
                return;
            }
            ticket.getModData().setBoolean(TICKET_MARKER, true);
            ticket.bindEntity(cart);
            // The current chunk, the chunk ahead, and the one just left while the cart crosses over.
            ticket.setChunkListDepth(3);
            state.riftflux$setChunkTicket(ticket);
        }
        force(ticket, chunkX, chunkZ);
        if (ahead != chunk) {
            force(ticket, aheadX, aheadZ);
        }
        state.riftflux$setForcedChunks(chunk, ahead);
    }

    private static void force(ForgeChunkManager.Ticket ticket, int chunkX, int chunkZ) {
        ChunkCoordIntPair pos = new ChunkCoordIntPair(chunkX, chunkZ);
        if (ticket.getChunkList().contains(pos)) {
            ForgeChunkManager.reorderChunk(ticket, pos);
        } else {
            ForgeChunkManager.forceChunk(ticket, pos);
        }
    }

    public static void release(ICartChunkLoader state) {
        ForgeChunkManager.Ticket ticket = state.riftflux$getChunkTicket();
        state.riftflux$setChunkTicket(null);
        state.riftflux$setIdleDeadline(0L);
        state.riftflux$setForcedChunks(Long.MIN_VALUE, Long.MIN_VALUE);
        if (ticket != null) {
            ForgeChunkManager.releaseTicket(ticket);
        }
    }

    /**
     * Resumes chunk loading for carts that held a ticket when the world was saved. Forge loads each bound cart before
     * this runs; its ticket goes back on the cart, and the next cart update forces the chunks it now needs, or starts
     * the idle countdown if it had stopped. Tickets whose cart is gone are released.
     */
    @Override
    public void ticketsLoaded(List<ForgeChunkManager.Ticket> tickets, World world) {
        for (ForgeChunkManager.Ticket ticket : tickets) {
            if (!ticket.getModData().getBoolean(TICKET_MARKER)) {
                continue;
            }
            Entity cart = ticket.getEntity();
            if (cart instanceof ICartChunkLoader && !cart.isDead
                    && ((ICartChunkLoader) cart).riftflux$getChunkTicket() == null) {
                ICartChunkLoader state = (ICartChunkLoader) cart;
                state.riftflux$setChunkTicket(ticket);
                state.riftflux$setForcedChunks(Long.MIN_VALUE, Long.MIN_VALUE);
                force(ticket, MathHelper.floor_double(cart.posX) >> 4, MathHelper.floor_double(cart.posZ) >> 4);
            } else {
                ForgeChunkManager.releaseTicket(ticket);
            }
        }
    }
}
