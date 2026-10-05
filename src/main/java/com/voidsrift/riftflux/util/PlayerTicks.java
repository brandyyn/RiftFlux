package com.voidsrift.riftflux.util;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;

import java.util.ArrayList;
import java.util.List;

/**
 * Per-player tick for both logical sides, replacing player-only {@code LivingUpdateEvent} handlers. That event fires
 * for every living entity every tick, so each player-only listener was called for every mob in the world.
 * <p>
 * Server: dispatched from {@code PlayerTickEvent}, which fires for every online player. Client: {@code PlayerTickEvent}
 * fires only for the local player, so {@link com.voidsrift.riftflux.client.PlayerTicksClient} dispatches for every
 * player in the client world instead (the local player and every other player in view), keeping effects on other
 * players visible exactly as with {@code LivingUpdateEvent}.
 */
public final class PlayerTicks {
    /** One player's tick, on either side; check {@code player.worldObj.isRemote} for side-specific work. */
    public interface Ticker {
        void tickPlayer(EntityPlayer player);
    }

    private static final List<Ticker> TICKERS = new ArrayList<Ticker>();
    private static boolean registered;

    private PlayerTicks() {
    }

    public static synchronized void register(Ticker ticker) {
        if (!registered) {
            registered = true;
            FMLCommonHandler.instance().bus().register(new ServerHandler());
        }
        TICKERS.add(ticker);
    }

    /** Runs every registered ticker for one player. */
    public static void dispatch(EntityPlayer player) {
        for (int i = 0; i < TICKERS.size(); i++) {
            TICKERS.get(i).tickPlayer(player);
        }
    }

    public static final class ServerHandler {
        @SubscribeEvent
        public void onPlayerTick(TickEvent.PlayerTickEvent event) {
            // START matches LivingUpdateEvent, which fires at the start of the player's living update.
            if (event.phase == TickEvent.Phase.START && event.side == Side.SERVER) {
                dispatch(event.player);
            }
        }
    }
}
