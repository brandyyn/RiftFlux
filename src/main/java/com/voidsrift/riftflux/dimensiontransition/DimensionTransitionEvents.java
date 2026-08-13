package com.voidsrift.riftflux.dimensiontransition;

import com.voidsrift.riftflux.ModConfig;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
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

    static {
        COOLDOWN_UNTIL_TICK.defaultReturnValue(NO_COOLDOWN);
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
        if (player.motionY == 0.0D) {
            return;
        }
        DimensionTransitionRoute[] candidates = player.motionY < 0.0D ? routes.down : routes.up;
        if (candidates.length == 0) {
            return;
        }

        DimensionTransitionRoute matchedRoute = null;
        for (DimensionTransitionRoute route : candidates) {
            if (route.isTriggered(player.posY, player.motionY)) {
                matchedRoute = route;
                break;
            }
        }
        if (matchedRoute == null) {
            return;
        }

        UUID playerId = player.getUniqueID();
        int cooldown = COOLDOWN_UNTIL_TICK.getInt(playerId);
        if (cooldown != NO_COOLDOWN) {
            if (tick - cooldown < 0) {
                return;
            }
            COOLDOWN_UNTIL_TICK.removeInt(playerId);
        }

        attemptTransition(player, matchedRoute, tick, playerId);
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        COOLDOWN_UNTIL_TICK.removeInt(event.player.getUniqueID());
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (DimensionTransitionConfig.hasAcquisitionRules()) {
            DimensionTransitionAccess.observeAcquiredItem(event.player, event.crafting);
        }
    }

    static void clear() {
        COOLDOWN_UNTIL_TICK.clear();
        SafeDestinationCache.clear();
    }

    private static void attemptTransition(
            EntityPlayerMP player,
            DimensionTransitionRoute route,
            int tick,
            UUID playerId
    ) {
        DimensionTransitionAccessRule missingRule =
                DimensionTransitionAccess.findMissingRule(player, route.sourceDimension);
        if (missingRule != null) {
            if (missingRule.fallbackRoute == null) {
                fail(player, playerId, tick, "Required item missing: " + missingRule.configuredItemId + ".");
                return;
            }
            attemptRoute(
                    player,
                    missingRule.fallbackRoute,
                    tick,
                    playerId,
                    "Required item missing: " + missingRule.configuredItemId + "."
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
            String fallbackReason
    ) {
        if (!DimensionManager.isDimensionRegistered(route.destinationDimension)) {
            fail(player, playerId, tick, "Destination dimension " + route.destinationDimension + " is not registered.");
            return;
        }

        WorldServer destinationWorld = DimensionManager.getWorld(route.destinationDimension);
        if (destinationWorld == null) {
            DimensionManager.initDimension(route.destinationDimension);
            destinationWorld = DimensionManager.getWorld(route.destinationDimension);
        }
        if (destinationWorld == null) {
            fail(player, playerId, tick, "Destination dimension " + route.destinationDimension + " could not be loaded.");
            return;
        }

        SafeDestinationFinder.Destination destination =
                SafeDestinationFinder.find(player, route, destinationWorld);
        if (destination == null) {
            fail(player, playerId, tick, "No safe destination was found within configured search range.");
            return;
        }

        DimensionTransferService.transfer(player, destinationWorld, destination);
        COOLDOWN_UNTIL_TICK.put(playerId, tick + ModConfig.dimensionTransitionCooldownTicks);
        if (fallbackReason != null) {
            player.addChatMessage(new ChatComponentText("[RiftFlux] " + fallbackReason + " Using configured fallback."));
        }
    }

    private static void fail(EntityPlayerMP player, UUID playerId, int tick, String reason) {
        COOLDOWN_UNTIL_TICK.put(playerId, tick + ModConfig.dimensionTransitionFailedSearchRetryTicks);
        player.addChatMessage(new ChatComponentText("[RiftFlux] Dimension transition cancelled: " + reason));
    }
}
