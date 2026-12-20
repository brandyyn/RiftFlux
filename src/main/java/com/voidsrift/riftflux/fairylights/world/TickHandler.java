package com.voidsrift.riftflux.fairylights.world;

import com.voidsrift.riftflux.fairylights.FairyLights;
import com.voidsrift.riftflux.fairylights.config.Configurator;
import com.voidsrift.riftflux.fairylights.connection.ConnectionLogicFairyLights;
import com.voidsrift.riftflux.fairylights.connection.Light;
import com.voidsrift.riftflux.fairylights.eggs.Jingle;
import com.voidsrift.riftflux.fairylights.network.play.server.S00FLPacketJingle;
import com.voidsrift.riftflux.fairylights.player.PlayerData;
import com.voidsrift.riftflux.fairylights.tileentity.TileEntityConnectionFastener;
import com.voidsrift.riftflux.fairylights.tileentity.connection.Connection;
import com.voidsrift.riftflux.fairylights.tileentity.connection.ConnectionPlayer;
import com.voidsrift.riftflux.fairylights.util.vectormath.Point3f;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.event.world.WorldEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.UUID;

public class TickHandler {
    private static final float JINGLE_PROBABILITY = 1F / (5 * 60 * 20);

    private final Random random = new Random();

    private void collectPlayingLightSources(
            Map<TileEntityConnectionFastener, List<Entry<UUID, Connection>>> feasibleConnections,
            TileEntityConnectionFastener fastener,
            List<Point3f> playingSources) {
        double expandAmount = Configurator.jingleAmplitude;
        AxisAlignedBB listenerRegion = fastener.getBoundingBox().expand(expandAmount, expandAmount, expandAmount);
        @SuppressWarnings("unchecked")
        List<EntityPlayer> nearPlayers = fastener.getWorldObj().getEntitiesWithinAABB(EntityPlayer.class, listenerRegion);
        boolean arePlayersNear = !nearPlayers.isEmpty();
        for (Entry<UUID, Connection> connectionEntry : fastener.getConnectionEntrySet()) {
            Connection connection = connectionEntry.getValue();
            if (connection.isOrigin() && !(connection instanceof ConnectionPlayer) && connection.getLogic() instanceof ConnectionLogicFairyLights) {
                ConnectionLogicFairyLights connectionLogic = (ConnectionLogicFairyLights) connection.getLogic();
                Light[] lightPoints = connectionLogic.getLightPoints();
                int range = lightPoints == null ? 0 : lightPoints.length;
                if (range >= Jingle.getMinRange()) {
                    if (connectionLogic.canCurrentlyPlayAJingle()) {
                        if (arePlayersNear) {
                            List<Entry<UUID, Connection>> list = feasibleConnections.get(fastener);
                            if (list == null) {
                                list = new ArrayList<Entry<UUID, Connection>>();
                                feasibleConnections.put(fastener, list);
                            }
                            list.add(connectionEntry);
                        }
                    } else {
                        for (int i = 0; i < lightPoints.length; i++) {
                            playingSources.add(lightPoints[i].getAbsolutePoint(fastener));
                        }
                    }
                }
            }
        }
    }

    public boolean isTooCloseTo(TileEntityConnectionFastener fastener, Light[] lights, List<Point3f> playingSources) {
        if (playingSources.isEmpty() || lights == null) {
            return false;
        }
        float maxDist = Configurator.jingleAmplitude;
        for (int i = 0; i < lights.length; i++) {
            Point3f abs = lights[i].getAbsolutePoint(fastener);
            for (int j = 0; j < playingSources.size(); j++) {
                if (abs.distance(playingSources.get(j)) <= maxDist) {
                    return true;
                }
            }
        }
        return false;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            return;
        }
        PlayerData.update();
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase == TickEvent.Phase.START || event.world == null || !Configurator.jingleEnabled) {
            return;
        }
        ObjectOpenHashSet<TileEntityConnectionFastener> fasteners = FastenerWorldIndex.getFasteners(event.world);
        if (fasteners == null || fasteners.isEmpty()) {
            return;
        }
        if (FairyLights.christmas == null || !FairyLights.christmas.isOcurringNow() || random.nextFloat() >= JINGLE_PROBABILITY) {
            return;
        }
        List<Point3f> playingSources = new ArrayList<Point3f>();
        Object2ObjectOpenHashMap<TileEntityConnectionFastener, List<Entry<UUID, Connection>>> feasibleConnections =
                new Object2ObjectOpenHashMap<TileEntityConnectionFastener, List<Entry<UUID, Connection>>>();
        for (TileEntityConnectionFastener fastener : fasteners) {
            if (!fastener.isInvalid()) {
                collectPlayingLightSources(feasibleConnections, fastener, playingSources);
            }
        }
        if (feasibleConnections.isEmpty()) {
            return;
        }
        if (!playingSources.isEmpty()) {
            Iterator<Map.Entry<TileEntityConnectionFastener, List<Entry<UUID, Connection>>>> mapIter =
                    feasibleConnections.entrySet().iterator();
            while (mapIter.hasNext()) {
                Map.Entry<TileEntityConnectionFastener, List<Entry<UUID, Connection>>> entry = mapIter.next();
                TileEntityConnectionFastener fastener = entry.getKey();
                List<Entry<UUID, Connection>> connections = entry.getValue();
                Iterator<Entry<UUID, Connection>> connectionIterator = connections.iterator();
                while (connectionIterator.hasNext()) {
                    Connection connection = connectionIterator.next().getValue();
                    if (isTooCloseTo(fastener, ((ConnectionLogicFairyLights) connection.getLogic()).getLightPoints(), playingSources)) {
                        connectionIterator.remove();
                    }
                }
                if (connections.isEmpty()) {
                    mapIter.remove();
                }
            }
            if (feasibleConnections.isEmpty()) {
                return;
            }
        }
        int targetIndex = random.nextInt(feasibleConnections.size());
        TileEntityConnectionFastener fastener = null;
        List<Entry<UUID, Connection>> connections = null;
        int idx = 0;
        for (Map.Entry<TileEntityConnectionFastener, List<Entry<UUID, Connection>>> entry : feasibleConnections.entrySet()) {
            if (idx++ == targetIndex) {
                fastener = entry.getKey();
                connections = entry.getValue();
                break;
            }
        }
        if (fastener == null || connections == null || connections.isEmpty()) {
            return;
        }
        Entry<UUID, Connection> connectionEntry = connections.get(random.nextInt(connections.size()));
        UUID uuid = connectionEntry.getKey();
        Connection connection = connectionEntry.getValue();
        ConnectionLogicFairyLights logic = (ConnectionLogicFairyLights) connection.getLogic();
        Light[] lightPoints = logic.getLightPoints();
        if (lightPoints != null) {
            int lightOffset = lightPoints.length;
            Jingle jingle = Jingle.getRandomJingle(lightOffset);
            if (jingle != null) {
                lightOffset = lightOffset / 2 - jingle.getRange() / 2;
                logic.play(jingle, lightOffset);
                FairyLights.networkManager.sendPacketToClientsWatchingChunk(
                        fastener.xCoord, fastener.zCoord, event.world,
                        new S00FLPacketJingle(fastener, uuid, lightOffset, jingle));
            }
        }
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        FastenerWorldIndex.onWorldUnload(event.world);
    }
}
