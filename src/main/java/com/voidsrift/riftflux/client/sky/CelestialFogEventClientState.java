package com.voidsrift.riftflux.client.sky;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import com.voidsrift.riftflux.mist.CelestialSpawnEvents;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;

public final class CelestialFogEventClientState {
    private static volatile Int2ObjectOpenHashMap<State> states = new Int2ObjectOpenHashMap<State>();
    private static volatile int syncRevision;
    private static int cachedDimId = Integer.MIN_VALUE;
    private static int cachedRevision = -1;
    private static State cachedState;
    private static boolean registered;

    private CelestialFogEventClientState() {
    }

    /** Global invalidation token for render caches; also changes on clear/unload. */
    public static int getRevision() {
        return syncRevision;
    }

    public static void bootstrap() {
        if (registered) {
            return;
        }
        registered = true;
        ClientEvents events = new ClientEvents();
        FMLCommonHandler.instance().bus().register(events);
        MinecraftForge.EVENT_BUS.register(events);
    }

    public static synchronized void applySync(
            int dimensionId, boolean dayFog, boolean nightFog, boolean weatherFog, boolean dayMist, boolean nightMist,
            int mistHeight, long eventSeed, byte sunEventOverride, byte moonEventOverride,
            String sunEventTextureOverride, String moonEventTextureOverride
    ) {
        Int2ObjectOpenHashMap<State> replacement = new Int2ObjectOpenHashMap<State>(states);
        replacement.put(dimensionId, new State(
                dayFog, nightFog, weatherFog, dayMist, nightMist,
                mistHeight, eventSeed, syncRevision + 1
        ));
        states = replacement;
        syncRevision++;
        CelestialSpawnEvents.setSunEventOverride(dimensionId, sunEventOverride);
        CelestialSpawnEvents.setMoonEventOverride(dimensionId, moonEventOverride);
        CelestialSpawnEvents.setSunEventTextureOverride(dimensionId, sunEventTextureOverride);
        CelestialSpawnEvents.setMoonEventTextureOverride(dimensionId, moonEventTextureOverride);
    }

    public static long getEventSeed(WorldClient world) {
        State state = getState(world);
        return state == null ? 0 : state.eventSeed;
    }

    /** Changes whenever a server sync changes a dimension's manual event state. */
    public static int getSyncRevision(WorldClient world) {
        State state = getState(world);
        return state == null ? 0 : state.syncRevision;
    }

    public static boolean isMistActive(WorldClient world) {
        State state = getState(world);
        return state != null && (state.dayMist || state.nightMist);
    }

    public static int getMistHeight(WorldClient world) {
        State state = getState(world);
        return state == null ? 0 : state.mistHeight;
    }

    public static boolean hasSync(WorldClient world) {
        return getState(world) != null;
    }

    public static boolean isDayFogActive(WorldClient world) {
        State state = getState(world);
        return state != null && state.dayFog;
    }

    public static boolean isNightFogActive(WorldClient world) {
        State state = getState(world);
        return state != null && state.nightFog;
    }

    public static boolean isWeatherFogActive(WorldClient world) {
        State state = getState(world);
        return state != null && state.weatherFog;
    }

    public static synchronized void clearAll() {
        states = new Int2ObjectOpenHashMap<State>();
        syncRevision++;
        CelestialSpawnEvents.clearAllEventOverrides();
    }

    private static synchronized void clearDimension(int dimensionId) {
        if (states.containsKey(dimensionId)) {
            Int2ObjectOpenHashMap<State> replacement = new Int2ObjectOpenHashMap<State>(states);
            replacement.remove(dimensionId);
            states = replacement;
            syncRevision++;
        }
        CelestialSpawnEvents.clearEventOverrides(dimensionId);
    }

    private static State getState(WorldClient world) {
        if (world == null || world.provider == null) {
            return null;
        }
        int dimId = world.provider.dimensionId;
        int rev = syncRevision;
        if (dimId == cachedDimId && rev == cachedRevision) {
            return cachedState;
        }
        State state = states.get(dimId);
        cachedDimId = dimId;
        cachedRevision = rev;
        cachedState = state;
        return state;
    }

    public static final class ClientEvents {
        @SubscribeEvent
        public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
            clearAll();
        }

        @SubscribeEvent
        public void onWorldUnload(WorldEvent.Unload event) {
            if (event == null || event.world == null || !event.world.isRemote || event.world.provider == null) {
                return;
            }
            clearDimension(event.world.provider.dimensionId);
            if (event.world instanceof WorldClient) {
                StarColorEventHelper.clearForWorld((WorldClient) event.world);
                FogDistanceGradientState.invalidate((WorldClient) event.world);
            }
        }
    }

    private static final class State {
        private final boolean dayMist;
        private final boolean nightMist;
        private final int mistHeight;
        private final long eventSeed;
        private final boolean dayFog;
        private final boolean nightFog;
        private final boolean weatherFog;
        private final int syncRevision;

        private State(boolean dayFog, boolean nightFog, boolean weatherFog, boolean dayMist, boolean nightMist, int mistHeight, long eventSeed, int syncRevision) {
            this.dayMist = dayMist;
            this.nightMist = nightMist;
            this.mistHeight = mistHeight;
            this.eventSeed = eventSeed;
            this.dayFog = dayFog;
            this.nightFog = nightFog;
            this.weatherFog = weatherFog;
            this.syncRevision = syncRevision;
        }
    }
}
