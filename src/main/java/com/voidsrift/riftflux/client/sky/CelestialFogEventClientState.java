package com.voidsrift.riftflux.client.sky;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;

public final class CelestialFogEventClientState {
    private static volatile Int2ObjectOpenHashMap<State> states = new Int2ObjectOpenHashMap<State>();
    private static boolean registered;

    private CelestialFogEventClientState() {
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
            int dimensionId, boolean dayFog, boolean nightFog, boolean weatherFog
    ) {
        Int2ObjectOpenHashMap<State> replacement = new Int2ObjectOpenHashMap<State>(states);
        replacement.put(dimensionId, new State(dayFog, nightFog, weatherFog));
        states = replacement;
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
    }

    private static synchronized void clearDimension(int dimensionId) {
        if (!states.containsKey(dimensionId)) {
            return;
        }
        Int2ObjectOpenHashMap<State> replacement = new Int2ObjectOpenHashMap<State>(states);
        replacement.remove(dimensionId);
        states = replacement;
    }

    private static State getState(WorldClient world) {
        if (world == null || world.provider == null) {
            return null;
        }
        return states.get(world.provider.dimensionId);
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
                FogDistanceGradientState.invalidate((WorldClient) event.world);
            }
        }
    }

    private static final class State {
        private final boolean dayFog;
        private final boolean nightFog;
        private final boolean weatherFog;

        private State(boolean dayFog, boolean nightFog, boolean weatherFog) {
            this.dayFog = dayFog;
            this.nightFog = nightFog;
            this.weatherFog = weatherFog;
        }
    }
}
