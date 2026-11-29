package com.voidsrift.riftflux.cardinal.climatecontrol;

import climateControl.api.BiomeRandomizer;
import climateControl.api.BiomeSettings;
import climateControl.api.IncidenceModifier;
import climateControl.utils.IntRandomizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

/**
 * A sector's view of one Climate Control distribution. Land climates (codes 1-4: hot, warm, cool, snowy) choose from
 * the type-filtered lists; when the sector's type has no biome in the requested climate, the nearest climate that has
 * one is used, so the sector stays pure. Oceans, deep oceans and mushroom islands (every other code) always use
 * Climate Control's unfiltered distribution, so coastlines and seas are unchanged.
 */
final class CardinalPick extends BiomeRandomizer.PickByClimate {
    private static final int FIRST_LAND_CLIMATE = 1;
    private static final int LAST_LAND_CLIMATE = 4;
    /** PickByClimate is an inner class; this empty randomizer is only its required outer instance, never read. */
    private static final BiomeRandomizer OUTER = new BiomeRandomizer(Collections.<BiomeSettings>emptyList());

    private final BiomeRandomizer.PickByClimate filtered;
    private final BiomeRandomizer.PickByClimate base;
    /** Land climate code to the filtered climate used for it; 0 when the type has no land biome at all. */
    private final int[] climateFor = new int[LAST_LAND_CLIMATE + 1];

    CardinalPick(BiomeRandomizer.PickByClimate filtered, BiomeRandomizer.PickByClimate base) {
        OUTER.super();
        this.filtered = filtered;
        this.base = base;
        for (int climate = FIRST_LAND_CLIMATE; climate <= LAST_LAND_CLIMATE; climate++) {
            climateFor[climate] = nearestFilledClimate(filtered, climate);
        }
    }

    private static int nearestFilledClimate(BiomeRandomizer.PickByClimate filtered, int climate) {
        for (int distance = 0; distance < LAST_LAND_CLIMATE; distance++) {
            int warmer = climate - distance;
            if (warmer >= FIRST_LAND_CLIMATE && filtered.hasBiomes(warmer)) {
                return warmer;
            }
            int cooler = climate + distance;
            if (cooler <= LAST_LAND_CLIMATE && filtered.hasBiomes(cooler)) {
                return cooler;
            }
        }
        return 0;
    }

    @Override
    public int biome(int climate, IntRandomizer random) {
        if (climate >= FIRST_LAND_CLIMATE && climate <= LAST_LAND_CLIMATE) {
            int resolved = climateFor[climate];
            if (resolved != 0) {
                return filtered.biome(resolved, random);
            }
            // Only reachable when a mountain-chain distribution leaves the sector's type no land biome at all.
        }
        return base.biome(climate, random);
    }

    @Override
    public boolean hasBiomes(int climate) {
        if (climate >= FIRST_LAND_CLIMATE && climate <= LAST_LAND_CLIMATE && climateFor[climate] != 0) {
            return true;
        }
        return base.hasBiomes(climate);
    }

    /** Further partitioners after this one modify both sides, keeping the sector filter. */
    @Override
    public HashMap<IncidenceModifier, BiomeRandomizer.PickByClimate> modifiedDistributions(
            ArrayList<IncidenceModifier> modifiers) {
        HashMap<IncidenceModifier, BiomeRandomizer.PickByClimate> filteredModified = filtered.modifiedDistributions(modifiers);
        HashMap<IncidenceModifier, BiomeRandomizer.PickByClimate> baseModified = base.modifiedDistributions(modifiers);
        HashMap<IncidenceModifier, BiomeRandomizer.PickByClimate> result =
                new HashMap<IncidenceModifier, BiomeRandomizer.PickByClimate>();
        for (IncidenceModifier modifier : modifiers) {
            result.put(modifier, new CardinalPick(filteredModified.get(modifier), baseModified.get(modifier)));
        }
        return result;
    }
}
