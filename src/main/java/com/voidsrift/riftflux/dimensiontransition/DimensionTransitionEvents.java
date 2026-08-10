package com.voidsrift.riftflux.dimensiontransition;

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

public final class DimensionTransitionEvents {
    private static final int NO_COOLDOWN = Integer.MIN_VALUE;
    private final Object2IntOpenHashMap<UUID> cooldownUntilTick = new Object2IntOpenHashMap<UUID>();

    public DimensionTransitionEvents() {
        cooldownUntilTick.defaultReturnValue(NO_COOLDOWN);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.side.isClient() || event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP)) {
            return;
        }

        EntityPlayerMP player = (EntityPlayerMP) event.player;
        if (player.motionY == 0.0D) {
            return;
        }
        DimensionTransitionConfig.RouteSet routes = DimensionTransitionConfig.getRoutes(player.dimension);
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

        MinecraftServer server = MinecraftServer.getServer();
        int tick = server.getTickCounter();
        UUID playerId = player.getUniqueID();
        int cooldown = cooldownUntilTick.getInt(playerId);
        if (cooldown != NO_COOLDOWN) {
            if (tick - cooldown < 0) {
                return;
            }
            cooldownUntilTick.removeInt(playerId);
        }

        attemptTransition(player, matchedRoute, tick, playerId);
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        cooldownUntilTick.removeInt(event.player.getUniqueID());
    }

    void clear() {
        cooldownUntilTick.clear();
        SafeDestinationCache.clear();
    }

    private void attemptTransition(
            EntityPlayerMP player,
            DimensionTransitionRoute route,
            int tick,
            UUID playerId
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
        cooldownUntilTick.put(playerId, tick + DimensionTransitionConfig.transitionCooldownTicks);
    }

    private void fail(EntityPlayerMP player, UUID playerId, int tick, String reason) {
        cooldownUntilTick.put(playerId, tick + DimensionTransitionConfig.failedSearchRetryTicks);
        player.addChatMessage(new ChatComponentText("[RiftFlux] Dimension transition cancelled: " + reason));
    }
}
