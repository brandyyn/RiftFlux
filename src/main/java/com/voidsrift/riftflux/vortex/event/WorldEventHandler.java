package com.voidsrift.riftflux.vortex.event;

import it.unimi.dsi.fastutil.ints.IntLinkedOpenHashSet;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import com.google.common.collect.ImmutableSetMultimap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.ThreadedFileIOBase;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.ForgeChunkManager.ForceChunkEvent;
import net.minecraftforge.common.ForgeChunkManager.UnforceChunkEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.lib.helper.LogHelper;

public class WorldEventHandler {
    private static final IntLinkedOpenHashSet queuedDimensions = new IntLinkedOpenHashSet();

    private static int deferredPasses;

    public WorldEventHandler() {
        if (isEnabled()) {
            LogHelper.info("[Unloader] WorldEventHandler registered.");
        }
    }

    private static boolean isEnabled() {
        return ModConfig.enableUnloader;
    }

    private static boolean isBlacklisted(int dimension) {
        if (ModConfig.unloaderBlacklistedDimensions == null) {
            return false;
        }
        for (int blacklisted : ModConfig.unloaderBlacklistedDimensions) {
            if (dimension == blacklisted) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (!isEnabled()) {
            return;
        }
        if (!event.world.isRemote && event.world.provider != null) {
            queuedDimensions.remove(event.world.provider.dimensionId);
        }
    }

    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        // A replacement world may reuse an ID before a previous request is serviced.
        if (!event.world.isRemote && event.world.provider != null) {
            queuedDimensions.remove(event.world.provider.dimensionId);
        }
    }

    @SubscribeEvent
    public void onWorldSave(WorldEvent.Save event) {
        if (!isEnabled()) {
            return;
        }
        if (!event.world.isRemote && event.world instanceof WorldServer) {
            tryQueueUnload((WorldServer) event.world);
        }
    }

    @SubscribeEvent
    public void onChunkUnload(ChunkEvent.Unload event) {
        if (!isEnabled()) {
            return;
        }
        if (!event.world.isRemote && event.world instanceof WorldServer) {
            tryQueueUnload((WorldServer) event.world);
        }
    }

    @SubscribeEvent
    public void onChunkForce(ForceChunkEvent event) {
        if (!isEnabled()) {
            return;
        }
        if (event.ticket != null && event.ticket.world instanceof WorldServer
                && event.ticket.world.provider != null) {
            queuedDimensions.remove(event.ticket.world.provider.dimensionId);
        }
    }

    @SubscribeEvent
    public void onChunkUnforce(UnforceChunkEvent event) {
        if (!isEnabled()) {
            return;
        }
        if (event.ticket != null && event.ticket.world != null && !event.ticket.world.isRemote) {
            tryQueueUnload((WorldServer) event.ticket.world);
        }
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!isEnabled()) {
            return;
        }
        queuedDimensions.remove(event.toDim);
        queueDeparture(event.fromDim);
    }

    // Forge can fire logout before playerEntities has been updated. Defer the
    // occupancy check until dispatch, including a possible return in the same tick.
    private static void queueDeparture(int dimension) {
        if (!isBlacklisted(dimension)) queuedDimensions.add(dimension);
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!isEnabled()) {
            return;
        }
        int activeDimension = Integer.MIN_VALUE;
        if (event.player != null && event.player.worldObj != null && event.player.worldObj.provider != null) {
            activeDimension = event.player.worldObj.provider.dimensionId;
        }
        queuedDimensions.remove(activeDimension);
        unloadIdleLoadedDimensions(activeDimension);
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!isEnabled()) {
            return;
        }
        if (event.player != null && event.player.worldObj instanceof WorldServer
                && event.player.worldObj.provider != null) {
            queueDeparture(event.player.worldObj.provider.dimensionId);
        }
    }

    private void unloadIdleLoadedDimensions(int activeDimension) {
        if (ModConfig.fastDimensionManagerLookupsEnabled) {
            int[] ids = DimensionManagerFastLookupCache.getLoadedDimensionIds();
            for (int dim : ids) {
                if (dim != activeDimension && !isBlacklisted(dim)) queuedDimensions.add(dim);
            }
            return;
        }

        Integer[] ids = DimensionManager.getIDs();
        if (ids == null) {
            return;
        }
        for (Integer boxedDimension : ids) {
            if (boxedDimension == null) {
                continue;
            }
            int dim = boxedDimension.intValue();
            if (dim != activeDimension && !isBlacklisted(dim)) queuedDimensions.add(dim);
        }
    }

    private void tryQueueUnload(WorldServer world) {
        if (!isEnabled() || world == null || world.provider == null) {
            return;
        }

        // Events can fire inside Forge's unload loop. Only update our own ID queue here.
        int dimension = world.provider.dimensionId;
        if (!isBlacklisted(dimension) && world.playerEntities.isEmpty()) {
            queuedDimensions.add(dimension);
        }
    }

    public static void dispatchIdleDimension() {
        if (queuedDimensions.isEmpty()) {
            deferredPasses = 0;
            return;
        }
        if (!isEnabled()) {
            queuedDimensions.clear();
            return;
        }
        // Forge flushes the global writer on each unload. Let an existing burst
        // drain first, but never starve cleanup under sustained background writes.
        if (ModConfig.boostFileIOOnFlush && deferredPasses < 2) {
            ThreadedFileIOBase writer = ThreadedFileIOBase.threadedIOInstance;
            if (writer instanceof PendingWorldWrites && ((PendingWorldWrites) writer).riftflux$hasPendingWrites()) {
                ++deferredPasses;
                return;
            }
        }
        deferredPasses = 0;
        // Discard up to four stale/protected IDs, but only submit one save.
        // Bound work even if every dimension has a permanent chunk ticket.
        for (int remaining = 4; remaining > 0 && !queuedDimensions.isEmpty(); --remaining) {
            int dimension = queuedDimensions.removeFirstInt();
            if (isBlacklisted(dimension)) continue;
            WorldServer world = DimensionManager.getWorld(dimension);
            if (world == null || world.provider == null || world.provider.dimensionId != dimension
                    || !canUnload(world)) continue;
            DimensionManager.unloadWorld(dimension);
            return;
        }
    }

    private static boolean canUnload(WorldServer world) {
        if (!world.playerEntities.isEmpty()) return false;
        ImmutableSetMultimap<?, ?> persistentChunks = world.getPersistentChunks();
        return (persistentChunks == null || persistentChunks.isEmpty()) && !hasOnlinePlayerInDimension(world);
    }

    private static boolean hasOnlinePlayerInDimension(WorldServer world) {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null || server.getConfigurationManager() == null || world.provider == null) {
            return false;
        }

        int dimension = world.provider.dimensionId;
        java.util.List<?> players = server.getConfigurationManager().playerEntityList;
        for (int i = 0, size = players.size(); i < size; ++i) {
            Object object = players.get(i);
            if (!(object instanceof EntityPlayerMP)) {
                continue;
            }

            EntityPlayerMP player = (EntityPlayerMP) object;
            if (player.dimension == dimension) {
                return true;
            }

            if (player.worldObj != null && player.worldObj.provider != null
                    && player.worldObj.provider.dimensionId == dimension) {
                return true;
            }
        }

        return false;
    }
}
