package com.voidsrift.riftflux.dimensiontransition;

import cpw.mods.fml.common.FMLLog;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraftforge.common.config.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class DimensionTransitionConfig {
    private static final String CATEGORY = "dimension transitions";
    private static final String[] DEFAULT_ROUTES = {
            "0|DOWN|-10|-1|255|EQUIVALENT",
            "-1|UP|255|0|255|EQUIVALENT"
    };
    private static final RouteSet EMPTY_ROUTES = new RouteSet(
            new DimensionTransitionRoute[0],
            new DimensionTransitionRoute[0]
    );

    private static volatile Int2ObjectOpenHashMap<RouteSet> routesByDimension =
            new Int2ObjectOpenHashMap<RouteSet>();

    static boolean enabled;
    static int safeSearchRadius;
    static int safeSearchVerticalDepth;
    static int transitionCooldownTicks;
    static int failedSearchRetryTicks;
    static int safeLocationCacheSize;
    static boolean fallbackToWorldSpawn;

    private DimensionTransitionConfig() {
    }

    public static void sync(Configuration config) {
        enabled = config.getBoolean(
                "Enabled",
                CATEGORY,
                true,
                "Enable configurable drop/climb dimension transitions. Checks are server-only and indexed by source dimension."
        );
        safeSearchRadius = config.getInt(
                "SafeSearchRadius",
                CATEGORY,
                32,
                0,
                256,
                "Horizontal block radius searched for a safe surface. Larger values can generate more destination chunks during a transition."
        );
        safeSearchVerticalDepth = config.getInt(
                "SafeSearchVerticalDepth",
                CATEGORY,
                32,
                1,
                256,
                "Maximum distance searched downward from each column's surface or configured arrival height."
        );
        transitionCooldownTicks = config.getInt(
                "TransitionCooldownTicks",
                CATEGORY,
                20,
                1,
                1200,
                "Cooldown after a successful transition. Prevents linked boundaries from immediately retriggering."
        );
        failedSearchRetryTicks = config.getInt(
                "FailedSearchRetryTicks",
                CATEGORY,
                100,
                20,
                6000,
                "Delay before retrying a route when no safe destination was found. Prevents repeated expensive searches."
        );
        safeLocationCacheSize = config.getInt(
                "SafeLocationCacheSizePerRoute",
                CATEGORY,
                512,
                0,
                8192,
                "Maximum cached destination anchors per route. Cached positions are revalidated before use. Set to 0 to disable."
        );
        fallbackToWorldSpawn = config.getBoolean(
                "FallbackToWorldSpawn",
                CATEGORY,
                true,
                "If an equivalent/exact destination has no safe surface in range, search around destination world spawn. This handles empty or void terrain without creating blocks."
        );

        String[] entries = config.getStringList(
                "Routes",
                CATEGORY,
                DEFAULT_ROUTES,
                "Dimension transition routes. Format: sourceDimension|UP/DOWN|triggerY|destinationDimension|arrivalY|coordinateMode. "
                        + "UP only triggers while ascending; DOWN only while descending. coordinateMode: EQUIVALENT (portal movement-factor scaling), "
                        + "EXACT, BED_THEN_WORLD_SPAWN, or WORLD_SPAWN. Spawn modes use their safe bed/spawn Y and ignore arrivalY. "
                        + "First matching route wins. Defaults: Overworld void -> Nether roof, Nether ceiling -> Overworld surface."
        );

        routesByDimension = enabled
                ? parseRoutes(entries)
                : new Int2ObjectOpenHashMap<RouteSet>();
        SafeDestinationCache.clear();
    }

    static RouteSet getRoutes(int dimension) {
        Int2ObjectOpenHashMap<RouteSet> publishedRoutes = routesByDimension;
        RouteSet routes = publishedRoutes.get(dimension);
        return routes == null ? EMPTY_ROUTES : routes;
    }

    private static Int2ObjectOpenHashMap<RouteSet> parseRoutes(String[] entries) {
        Int2ObjectOpenHashMap<MutableRouteSet> mutable = new Int2ObjectOpenHashMap<MutableRouteSet>();
        if (entries == null) {
            return new Int2ObjectOpenHashMap<RouteSet>();
        }

        int routeId = 0;
        for (int line = 0; line < entries.length; line++) {
            String entry = entries[line];
            if (entry == null || entry.trim().isEmpty()) {
                continue;
            }
            try {
                String[] fields = entry.split("\\|", -1);
                if (fields.length != 6) {
                    throw new IllegalArgumentException("expected 6 fields");
                }
                int sourceDimension = Integer.parseInt(fields[0].trim());
                DimensionTransitionRoute.Direction direction = DimensionTransitionRoute.Direction.valueOf(
                        fields[1].trim().toUpperCase(Locale.ROOT)
                );
                int triggerY = Integer.parseInt(fields[2].trim());
                int destinationDimension = Integer.parseInt(fields[3].trim());
                int arrivalY = Integer.parseInt(fields[4].trim());
                DimensionTransitionRoute.CoordinateMode coordinateMode =
                        DimensionTransitionRoute.CoordinateMode.valueOf(fields[5].trim().toUpperCase(Locale.ROOT));

                DimensionTransitionRoute route = new DimensionTransitionRoute(
                        routeId++,
                        sourceDimension,
                        direction,
                        triggerY,
                        destinationDimension,
                        arrivalY,
                        coordinateMode
                );
                MutableRouteSet routeSet = mutable.get(sourceDimension);
                if (routeSet == null) {
                    routeSet = new MutableRouteSet();
                    mutable.put(sourceDimension, routeSet);
                }
                routeSet.add(route);
            } catch (RuntimeException exception) {
                FMLLog.warning(
                        "[RiftFlux] Ignoring invalid dimension transition route %d ('%s'): %s",
                        line,
                        entry,
                        exception.getMessage()
                );
            }
        }

        Int2ObjectOpenHashMap<RouteSet> parsed = new Int2ObjectOpenHashMap<RouteSet>(mutable.size());
        for (Int2ObjectOpenHashMap.Entry<MutableRouteSet> entry : mutable.int2ObjectEntrySet()) {
            parsed.put(entry.getIntKey(), entry.getValue().freeze());
        }
        return parsed;
    }

    static final class RouteSet {
        final DimensionTransitionRoute[] down;
        final DimensionTransitionRoute[] up;

        RouteSet(DimensionTransitionRoute[] down, DimensionTransitionRoute[] up) {
            this.down = down;
            this.up = up;
        }
    }

    private static final class MutableRouteSet {
        private final List<DimensionTransitionRoute> down = new ArrayList<DimensionTransitionRoute>();
        private final List<DimensionTransitionRoute> up = new ArrayList<DimensionTransitionRoute>();

        void add(DimensionTransitionRoute route) {
            (route.direction == DimensionTransitionRoute.Direction.DOWN ? down : up).add(route);
        }

        RouteSet freeze() {
            return new RouteSet(
                    down.toArray(new DimensionTransitionRoute[down.size()]),
                    up.toArray(new DimensionTransitionRoute[up.size()])
            );
        }
    }
}
