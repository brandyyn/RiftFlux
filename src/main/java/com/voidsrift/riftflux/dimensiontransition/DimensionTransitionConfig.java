package com.voidsrift.riftflux.dimensiontransition;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLLog;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class DimensionTransitionConfig {
    private static final DimensionTransitionAccessRule[] EMPTY_ACCESS_RULES =
            new DimensionTransitionAccessRule[0];
    private static final RouteSet EMPTY_ROUTES = new RouteSet(
            new DimensionTransitionRoute[0],
            new DimensionTransitionRoute[0]
    );

    private static volatile Int2ObjectOpenHashMap<RouteSet> routesByDimension =
            new Int2ObjectOpenHashMap<RouteSet>();
    private static volatile Int2ObjectOpenHashMap<DimensionTransitionAccessRule[]> accessRulesByDimension =
            new Int2ObjectOpenHashMap<DimensionTransitionAccessRule[]>();
    private static volatile DimensionTransitionAccessRule[] acquisitionRules = EMPTY_ACCESS_RULES;

    private DimensionTransitionConfig() {
    }

    public static void rebuild() {
        routesByDimension = ModConfig.dimensionTransitionsEnabled
                ? parseRoutes(ModConfig.dimensionTransitionRoutes)
                : new Int2ObjectOpenHashMap<RouteSet>();
        ParsedAccessRules parsedAccessRules = ModConfig.dimensionTransitionsEnabled
                ? parseAccessRules(
                        ModConfig.dimensionTransitionRequiredInventoryItems,
                        ModConfig.dimensionTransitionRequiredAcquiredItems
                )
                : ParsedAccessRules.EMPTY;
        accessRulesByDimension = parsedAccessRules.byDimension;
        acquisitionRules = parsedAccessRules.acquisitionRules;
        SafeDestinationCache.clear();
    }

    static RouteSet getRoutes(int dimension) {
        Int2ObjectOpenHashMap<RouteSet> publishedRoutes = routesByDimension;
        RouteSet routes = publishedRoutes.get(dimension);
        return routes == null ? EMPTY_ROUTES : routes;
    }

    static DimensionTransitionAccessRule[] getAccessRules(int dimension) {
        DimensionTransitionAccessRule[] rules = accessRulesByDimension.get(dimension);
        return rules == null ? EMPTY_ACCESS_RULES : rules;
    }

    static DimensionTransitionAccessRule[] getAcquisitionRules() {
        return acquisitionRules;
    }

    static boolean hasAcquisitionRules() {
        return acquisitionRules.length != 0;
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

    private static ParsedAccessRules parseAccessRules(String[] inventoryEntries, String[] acquiredEntries) {
        Int2ObjectOpenHashMap<List<DimensionTransitionAccessRule>> mutable =
                new Int2ObjectOpenHashMap<List<DimensionTransitionAccessRule>>();
        List<DimensionTransitionAccessRule> acquired = new ArrayList<DimensionTransitionAccessRule>();
        int fallbackRouteId = -1;
        fallbackRouteId = parseAccessRuleList(
                inventoryEntries,
                DimensionTransitionAccessRule.RequirementMode.INVENTORY,
                mutable,
                acquired,
                fallbackRouteId
        );
        parseAccessRuleList(
                acquiredEntries,
                DimensionTransitionAccessRule.RequirementMode.ACQUIRED_ONCE,
                mutable,
                acquired,
                fallbackRouteId
        );

        Int2ObjectOpenHashMap<DimensionTransitionAccessRule[]> frozen =
                new Int2ObjectOpenHashMap<DimensionTransitionAccessRule[]>(mutable.size());
        for (Int2ObjectOpenHashMap.Entry<List<DimensionTransitionAccessRule>> entry : mutable.int2ObjectEntrySet()) {
            List<DimensionTransitionAccessRule> rules = entry.getValue();
            frozen.put(entry.getIntKey(), rules.toArray(new DimensionTransitionAccessRule[rules.size()]));
        }
        return new ParsedAccessRules(
                frozen,
                acquired.toArray(new DimensionTransitionAccessRule[acquired.size()])
        );
    }

    private static int parseAccessRuleList(
            String[] entries,
            DimensionTransitionAccessRule.RequirementMode mode,
            Int2ObjectOpenHashMap<List<DimensionTransitionAccessRule>> mutable,
            List<DimensionTransitionAccessRule> acquired,
            int fallbackRouteId
    ) {
        if (entries == null) {
            return fallbackRouteId;
        }
        for (int line = 0; line < entries.length; line++) {
            String entry = entries[line];
            if (entry == null || entry.trim().isEmpty()) {
                continue;
            }
            try {
                String[] fields = entry.split("\\|", -1);
                if (fields.length != 5) {
                    throw new IllegalArgumentException("expected 5 fields");
                }
                int sourceDimension = Integer.parseInt(fields[0].trim());
                ParsedItemId item = parseItemId(fields[1]);
                String action = fields[2].trim().toUpperCase(Locale.ROOT);
                DimensionTransitionRoute fallback = null;
                if (!"NO_TELEPORT".equals(action) && !"CANCEL".equals(action) && !"NONE".equals(action)) {
                    DimensionTransitionRoute.CoordinateMode coordinateMode =
                            DimensionTransitionRoute.CoordinateMode.valueOf(action);
                    int fallbackDimension = Integer.parseInt(fields[3].trim());
                    int arrivalY = Integer.parseInt(fields[4].trim());
                    fallback = new DimensionTransitionRoute(
                            fallbackRouteId--,
                            sourceDimension,
                            DimensionTransitionRoute.Direction.DOWN,
                            Integer.MIN_VALUE,
                            fallbackDimension,
                            arrivalY,
                            coordinateMode
                    );
                }
                DimensionTransitionAccessRule rule = new DimensionTransitionAccessRule(
                        mode,
                        sourceDimension,
                        item.modId,
                        item.itemName,
                        item.metadata,
                        fallback
                );
                List<DimensionTransitionAccessRule> rules = mutable.get(sourceDimension);
                if (rules == null) {
                    rules = new ArrayList<DimensionTransitionAccessRule>();
                    mutable.put(sourceDimension, rules);
                }
                rules.add(rule);
                if (mode == DimensionTransitionAccessRule.RequirementMode.ACQUIRED_ONCE) {
                    acquired.add(rule);
                }
            } catch (RuntimeException exception) {
                FMLLog.warning(
                        "[RiftFlux] Ignoring invalid %s item requirement %d ('%s'): %s",
                        mode,
                        line,
                        entry,
                        exception.getMessage()
                );
            }
        }
        return fallbackRouteId;
    }

    private static ParsedItemId parseItemId(String raw) {
        String value = raw == null ? "" : raw.trim();
        int at = value.lastIndexOf('@');
        int metadata = -1;
        if (at >= 0) {
            metadata = Integer.parseInt(value.substring(at + 1).trim());
            value = value.substring(0, at).trim();
        }
        int colon = value.indexOf(':');
        if (colon <= 0 || colon >= value.length() - 1) {
            throw new IllegalArgumentException("item must be modid:item[@metadata]");
        }
        return new ParsedItemId(value.substring(0, colon), value.substring(colon + 1), metadata);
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

    private static final class ParsedItemId {
        final String modId;
        final String itemName;
        final int metadata;

        ParsedItemId(String modId, String itemName, int metadata) {
            this.modId = modId;
            this.itemName = itemName;
            this.metadata = metadata;
        }
    }

    private static final class ParsedAccessRules {
        static final ParsedAccessRules EMPTY = new ParsedAccessRules(
                new Int2ObjectOpenHashMap<DimensionTransitionAccessRule[]>(),
                EMPTY_ACCESS_RULES
        );

        final Int2ObjectOpenHashMap<DimensionTransitionAccessRule[]> byDimension;
        final DimensionTransitionAccessRule[] acquisitionRules;

        ParsedAccessRules(
                Int2ObjectOpenHashMap<DimensionTransitionAccessRule[]> byDimension,
                DimensionTransitionAccessRule[] acquisitionRules
        ) {
            this.byDimension = byDimension;
            this.acquisitionRules = acquisitionRules;
        }
    }
}
