package com.voidsrift.riftflux.starsofdeath.client;

import com.voidsrift.riftflux.net.ClientPacketScheduler;
import com.voidsrift.riftflux.starsofdeath.DeathStar;
import com.voidsrift.riftflux.starsofdeath.StarsOfDeathConfig;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;

/**
 * The local player's death histories per dimension as last sent by the server, newest first, plus the short-lived
 * fades between syncs. Client thread only. The renderer reads one dimension, resolved once per dimension change or
 * sync instead of per frame.
 */
public final class StarsOfDeathClientState {
    /** Fades pile up only from rapid repeated changes; the oldest are dropped past this. */
    private static final int MAX_FADING = 64;
    private static final DeathStar[] NO_STARS = new DeathStar[0];

    private static Int2ObjectOpenHashMap<DeathStar[]> starsByDimension = new Int2ObjectOpenHashMap<DeathStar[]>();
    /** False until the first sync after joining, which shows the stars as they are without animating. */
    private static boolean synced;
    private static boolean resolved;
    private static int resolvedDimension;
    private static DeathStar[] resolvedStars = NO_STARS;

    /** Stars removed by the last syncs, drawn in their last role while fading out. */
    static final ArrayList<FadingStar> fading = new ArrayList<FadingStar>();
    /** A new latest star fading in: dimension, deadline and duration in milliseconds. */
    private static boolean latestFadeIn;
    private static int latestFadeInDimension;
    private static long latestFadeInEnd;
    private static long latestFadeInDuration;

    private StarsOfDeathClientState() {
    }

    public static void registerEvents() {
        FMLCommonHandler.instance().bus().register(new Events());
    }

    public static void set(Int2ObjectOpenHashMap<DeathStar[]> stars) {
        long duration = (long) (StarsOfDeathConfig.fadeSeconds * 1000.0F);
        if (synced && duration > 0L) {
            startFades(starsByDimension, stars, Minecraft.getSystemTime(), duration);
        }
        starsByDimension = stars;
        synced = true;
        resolved = false;
    }

    static DeathStar[] starsFor(int dimension) {
        if (!resolved || resolvedDimension != dimension) {
            DeathStar[] stars = starsByDimension.get(dimension);
            resolvedStars = stars == null ? NO_STARS : stars;
            resolvedDimension = dimension;
            resolved = true;
        }
        return resolvedStars;
    }

    /** Drops finished fades; called by the renderer before it reads them. */
    static void expireFades(long now) {
        for (int i = fading.size() - 1; i >= 0; i--) {
            if (now >= fading.get(i).end) {
                fading.remove(i);
            }
        }
        if (latestFadeIn && now >= latestFadeInEnd) {
            latestFadeIn = false;
        }
    }

    /** 0 to 1 opacity of the latest star in the dimension; below 1 only while it fades in. */
    static float latestFadeInFactor(int dimension, long now) {
        if (!latestFadeIn || latestFadeInDimension != dimension) {
            return 1.0F;
        }
        return 1.0F - (float) (latestFadeInEnd - now) / latestFadeInDuration;
    }

    private static void startFades(Int2ObjectOpenHashMap<DeathStar[]> previous, Int2ObjectOpenHashMap<DeathStar[]> next,
            long now, long duration) {
        ObjectIterator<Int2ObjectMap.Entry<DeathStar[]>> iterator = previous.int2ObjectEntrySet().fastIterator();
        while (iterator.hasNext()) {
            Int2ObjectMap.Entry<DeathStar[]> entry = iterator.next();
            int dimension = entry.getIntKey();
            DeathStar[] before = entry.getValue();
            DeathStar[] after = next.get(dimension);
            for (int index = 0; index < before.length; index++) {
                if (!contains(after, before[index])) {
                    addFading(new FadingStar(dimension, before[index], index - 1, now + duration, duration));
                }
            }
            if (after != null && after.length != 0 && before.length != 0 && !after[0].sameDeath(before[0])) {
                startLatestFadeIn(dimension, now, duration);
            }
        }
        // A first death in a dimension also fades its star in.
        iterator = next.int2ObjectEntrySet().fastIterator();
        while (iterator.hasNext()) {
            Int2ObjectMap.Entry<DeathStar[]> entry = iterator.next();
            if (!previous.containsKey(entry.getIntKey()) && entry.getValue().length != 0) {
                startLatestFadeIn(entry.getIntKey(), now, duration);
            }
        }
    }

    private static void startLatestFadeIn(int dimension, long now, long duration) {
        latestFadeIn = true;
        latestFadeInDimension = dimension;
        latestFadeInEnd = now + duration;
        latestFadeInDuration = duration;
    }

    private static void addFading(FadingStar star) {
        if (fading.size() >= MAX_FADING) {
            fading.remove(0);
        }
        fading.add(star);
    }

    private static boolean contains(DeathStar[] stars, DeathStar star) {
        if (stars == null) {
            return false;
        }
        for (DeathStar candidate : stars) {
            if (candidate.sameDeath(star)) {
                return true;
            }
        }
        return false;
    }

    /** A star that left the history, drawn as it last looked until its deadline. */
    static final class FadingStar {
        final int dimension;
        final DeathStar star;
        /** -1 when it was the latest star, otherwise its index among the old stars. */
        final int oldIndex;
        final long end;
        final long duration;

        FadingStar(int dimension, DeathStar star, int oldIndex, long end, long duration) {
            this.dimension = dimension;
            this.star = star;
            this.oldIndex = oldIndex;
            this.end = end;
            this.duration = duration;
        }

        float factor(long now) {
            return (float) (end - now) / duration;
        }
    }

    public static final class Events {
        /**
         * A server without the module never sends a history, so the previous server's stars must not linger, and the
         * next server's first sync must not animate. The event arrives on the network thread; the state belongs to
         * the client thread.
         */
        @SubscribeEvent
        public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    starsByDimension = new Int2ObjectOpenHashMap<DeathStar[]>();
                    synced = false;
                    resolved = false;
                    fading.clear();
                    latestFadeIn = false;
                }
            });
        }
    }
}
