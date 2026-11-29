package com.voidsrift.riftflux.dimensiontransition;

import com.voidsrift.riftflux.ModConfig;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.unimi.dsi.fastutil.objects.Object2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;

import java.util.UUID;

@EventBusSubscriber
public final class DimensionTransitionEvents {
    private static final int NO_COOLDOWN = Integer.MIN_VALUE;
    private static final Object2IntOpenHashMap<UUID> COOLDOWN_UNTIL_TICK =
            new Object2IntOpenHashMap<UUID>();
    private static final Object2DoubleOpenHashMap<UUID> LAST_CHECKED_Y =
            new Object2DoubleOpenHashMap<UUID>();

    static {
        COOLDOWN_UNTIL_TICK.defaultReturnValue(NO_COOLDOWN);
        LAST_CHECKED_Y.defaultReturnValue(Double.NaN);
    }

    private DimensionTransitionEvents() {
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.side.isClient() || event.phase != TickEvent.Phase.END) {
            return;
        }

        int tick = MinecraftServer.getServer().getTickCounter();
        if (tick % ModConfig.dimensionTransitionCheckIntervalTicks != 0) {
            return;
        }

        DimensionTransitionConfig.RouteSet routes = DimensionTransitionConfig.getRoutes(
                event.world.provider.dimensionId
        );
        boolean trackAcquisitions = DimensionTransitionConfig.hasAcquisitionRules();
        if (!trackAcquisitions && routes.down.length == 0 && routes.up.length == 0) {
            return;
        }

        // Iterate backwards because a successful transfer removes player from this world's list.
        for (int i = event.world.playerEntities.size() - 1; i >= 0; i--) {
            Object entry = event.world.playerEntities.get(i);
            if (entry instanceof EntityPlayerMP) {
                EntityPlayerMP player = (EntityPlayerMP) entry;
                if (trackAcquisitions) {
                    DimensionTransitionAccess.observeHeldItem(player);
                }
                if (routes.down.length != 0 || routes.up.length != 0) {
                    checkPlayer(player, routes, tick);
                }
            }
        }
    }

    private static void checkPlayer(
            EntityPlayerMP player,
            DimensionTransitionConfig.RouteSet routes,
            int tick
    ) {
        UUID playerId = player.getUniqueID();
        double previousY = LAST_CHECKED_Y.getDouble(playerId);
        double currentY = player.posY;
        LAST_CHECKED_Y.put(playerId, currentY);
        // Player movement packets update position; server motionY does not
        // reliably represent the player's vertical travel direction.
        double heightChange = currentY - (Double.isNaN(previousY) ? player.prevPosY : previousY);
        if (heightChange == 0.0D) {
            return;
        }

        DimensionTransitionRoute[] candidates = heightChange < 0.0D ? routes.down : routes.up;
        if (candidates.length == 0) {
            return;
        }
        int cooldown = COOLDOWN_UNTIL_TICK.getInt(playerId);
        if (cooldown != NO_COOLDOWN) {
            if (tick - cooldown < 0) {
                return;
            }
            COOLDOWN_UNTIL_TICK.removeInt(playerId);
        }

        DimensionTransitionRoute matchedRoute = findTriggeredRoute(candidates, currentY, heightChange);
        if (matchedRoute == null) {
            return;
        }
        attemptTransition(player, matchedRoute, tick, playerId);
    }

    private static DimensionTransitionRoute findTriggeredRoute(
            DimensionTransitionRoute[] candidates,
            double currentY,
            double heightChange
    ) {
        for (DimensionTransitionRoute route : candidates) {
            if (route.isTriggered(currentY, heightChange)) {
                return route;
            }
        }
        return null;
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        COOLDOWN_UNTIL_TICK.removeInt(event.player.getUniqueID());
        LAST_CHECKED_Y.removeDouble(event.player.getUniqueID());
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        LAST_CHECKED_Y.removeDouble(event.player.getUniqueID());
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (DimensionTransitionConfig.hasAcquisitionRules()) {
            DimensionTransitionAccess.observeAcquiredItem(event.player, event.crafting);
        }
    }

    static void clear() {
        COOLDOWN_UNTIL_TICK.clear();
        LAST_CHECKED_Y.clear();
    }

    private static void attemptTransition(
            EntityPlayerMP player,
            DimensionTransitionRoute route,
            int tick,
            UUID playerId
    ) {
        DimensionTransitionAccessRule missingRule =
                DimensionTransitionAccess.findMissingRule(player, route);
        if (missingRule != null) {
            if (missingRule.fallbackRoute == null) {
                fail(player, playerId, tick, new net.minecraft.util.ChatComponentTranslation("text.riftflux.dimension_transition.required_item_missing", missingRule.configuredItemId));
                return;
            }
            attemptRoute(
                    player,
                    missingRule.fallbackRoute,
                    tick,
                    playerId,
                    new net.minecraft.util.ChatComponentTranslation("text.riftflux.dimension_transition.required_item_missing", missingRule.configuredItemId)
            );
            return;
        }

        attemptRoute(player, route, tick, playerId, null);
    }

    private static void attemptRoute(
            EntityPlayerMP player,
            DimensionTransitionRoute route,
            int tick,
            UUID playerId,
            net.minecraft.util.IChatComponent fallbackReason
    ) {
        if (!DimensionManager.isDimensionRegistered(route.destinationDimension)) {
            fail(player, playerId, tick, new net.minecraft.util.ChatComponentTranslation("text.riftflux.dimension_transition.not_registered", route.destinationDimension));
            return;
        }

        WorldServer destinationWorld = DimensionManager.getWorld(route.destinationDimension);
        if (destinationWorld == null) {
            DimensionManager.initDimension(route.destinationDimension);
            destinationWorld = DimensionManager.getWorld(route.destinationDimension);
        }
        if (destinationWorld == null) {
            fail(player, playerId, tick, new net.minecraft.util.ChatComponentTranslation("text.riftflux.dimension_transition.not_loaded", route.destinationDimension));
            return;
        }

        SafeDestinationFinder.Destination destination =
                SafeDestinationFinder.find(player, route, destinationWorld);
        if (destination == null) {
            fail(player, playerId, tick, new net.minecraft.util.ChatComponentTranslation("text.riftflux.dimension_transition.no_safe_destination"));
            return;
        }

        DimensionTransferService.transfer(player, destinationWorld, destination);
        LAST_CHECKED_Y.removeDouble(playerId);
        COOLDOWN_UNTIL_TICK.put(playerId, tick + ModConfig.dimensionTransitionCooldownTicks);
        if (fallbackReason != null) {
            player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.riftflux_s_using_configured_fallback", fallbackReason));
        }
    }

    private static void fail(EntityPlayerMP player, UUID playerId, int tick, net.minecraft.util.IChatComponent reason) {
        COOLDOWN_UNTIL_TICK.put(playerId, tick + ModConfig.dimensionTransitionFailedSearchRetryTicks);
        if (ModConfig.dimensionTransitionShowFailureMessages) {
            player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.riftflux_dimension_transition_cancelled_s", reason));
        }
    }
}
