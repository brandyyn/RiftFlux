package com.voidsrift.riftflux.client.sky;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.world.StarColorEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;

/** Caches tonight's star colour on the client; the roll itself is shared with server-side spawn rules. */
public final class StarColorEventHelper {
    private static WorldClient cachedWorld;
    private static long cachedNight = Long.MIN_VALUE;
    private static long cachedSeed;
    private static int[] cachedColors;
    private static int cachedColor = StarColorEvents.WHITE;

    private StarColorEventHelper() {
    }

    static void clearForWorld(WorldClient world) {
        if (cachedWorld != world) return;
        // The existing celestial unload handler owns invalidation; no recurring validation is needed.
        cachedWorld = null;
        cachedColors = null;
    }

    public static int resolveCurrentColor(Minecraft mc) {
        if (!ModConfig.celestialStarColorEvents || mc == null || mc.theWorld == null) {
            return StarColorEvents.WHITE;
        }

        WorldClient world = mc.theWorld;
        // The client world has no real seed; use the server seed sent with the celestial event sync
        // so the sky shows the same colour that server spawn rules see.
        long seed = CelestialFogEventClientState.getEventSeed(world);
        long night = StarColorEvents.nightIndex(world.getWorldTime());
        int[] colors = ModConfig.celestialStarEventColors;
        if (cachedWorld == world && cachedNight == night && cachedSeed == seed && cachedColors == colors) {
            return cachedColor;
        }

        cachedWorld = world;
        cachedNight = night;
        cachedSeed = seed;
        cachedColors = colors;
        cachedColor = StarColorEvents.colorForNight(seed, night);
        return cachedColor;
    }
}
