package com.voidsrift.riftflux.cardinal.climatecontrol;

import climateControl.api.BiomeRandomizer;
import climateControl.api.ClimateControlSettings;
import climateControl.api.DistributionPartitioner;
import climateControl.api.IncidenceModifier;
import climateControl.utils.Numbered;
import com.voidsrift.riftflux.cardinal.CardinalBiomeLayout;
import com.voidsrift.riftflux.cardinal.CardinalBiomes;
import com.voidsrift.riftflux.cardinal.CardinalBiomesConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.WeakHashMap;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * Climate Control distribution partitioner. Climate Control's biome layer asks every partitioner which distribution to
 * pick from at each biome-layer cell; inside a type sector this returns Climate Control's own distribution with every
 * biome lacking that type given zero incidence. Climate Control still makes the choice with its own random source, and
 * every later layer (sub-biomes, hills, edges, shores, rivers, mod placement events) runs on the chosen biome unchanged.
 */
final class CardinalPartitioner extends DistributionPartitioner {
    private final ClimateControlSettings settings;
    /** Biome-layer cell to block coordinates. */
    private final int blockShift;
    private volatile State state;

    CardinalPartitioner(ClimateControlSettings settings, int blockShift) {
        // The modifier list is only used by the base class's partitioned(), which this class replaces.
        super(new ArrayList<IncidenceModifier>());
        this.settings = settings;
        this.blockShift = blockShift;
    }

    /** Called by Climate Control's biome layer with the world seed when the generator chain is built. */
    @Override
    public void initWorldGenSeed(long seed) {
        State current = state;
        if (current != null && current.layout != null && current.layout.seed() == seed) {
            return;
        }
        // The generator's biome lists are final once its chain exists, including biomes registered at world creation.
        CardinalBiomeLayout layout = CardinalBiomeLayout.build(seed, generatedBiomes(settings));
        if (layout == null) {
            CardinalBiomes.LOG.warn("Cardinal biomes inactive: no group has {} or more biomes in Climate Control's "
                    + "biome lists", CardinalBiomesConfig.minBiomesPerGroup);
        } else {
            CardinalBiomes.LOG.info("Cardinal biome layout built: {} sectors, biome-layer cell = {} blocks",
                    layout.sectorCount(), 1 << blockShift);
        }
        state = new State(layout);
        CardinalBiomes.setActiveLayout(layout);
    }

    @Override
    public BiomeRandomizer.PickByClimate partitioned(BiomeRandomizer.PickByClimate base, int cellX, int cellZ) {
        State current = state;
        if (current == null || current.layout == null) {
            return base;
        }
        int sector = current.layout.blendedSectorAt(cellX << blockShift, cellZ << blockShift);
        if (sector < 0) {
            return base;
        }
        return current.picksFor(base)[sector];
    }

    @Override
    protected IncidenceModifier modifier(int cellX, int cellZ) {
        // Required by the base class; partitioned() is overridden, so Climate Control never calls this.
        throw new UnsupportedOperationException("CardinalPartitioner resolves distributions in partitioned()");
    }

    /** Every biome id Climate Control's biome layer can choose for this world, read through its own lists. */
    private static boolean[] generatedBiomes(ClimateControlSettings settings) {
        PoolRecorder recorder = new PoolRecorder();
        ArrayList<IncidenceModifier> modifiers = new ArrayList<IncidenceModifier>(1);
        modifiers.add(recorder);
        // Same construction as Climate Control's biome layers.
        new BiomeRandomizer(settings.biomeSettings()).pickByClimate().modifiedDistributions(modifiers);
        return recorder.generated;
    }

    /** Immutable per-seed sector filters plus a cache of filtered distributions per Climate Control distribution. */
    private static final class State {
        final CardinalBiomeLayout layout;
        /** Filter per sector; null for random lanes. */
        private final GroupFilter[] sectorFilters;
        private final ArrayList<IncidenceModifier> distinctFilters = new ArrayList<IncidenceModifier>();
        /** Keyed by Climate Control's distribution objects, which it creates per layer and may discard. */
        private final WeakHashMap<BiomeRandomizer.PickByClimate, BiomeRandomizer.PickByClimate[]> cache =
                new WeakHashMap<BiomeRandomizer.PickByClimate, BiomeRandomizer.PickByClimate[]>();
        /** Most layers query one distribution repeatedly; checked before the synchronized cache. */
        private volatile CacheEntry last;

        State(CardinalBiomeLayout layout) {
            this.layout = layout;
            if (layout == null) {
                sectorFilters = null;
                return;
            }
            sectorFilters = new GroupFilter[layout.sectorCount()];
            GroupFilter[] byGroup = new GroupFilter[layout.groupCount()];
            for (int sector = 0; sector < sectorFilters.length; sector++) {
                int group = layout.sectorGroup(sector);
                if (group < 0) {
                    continue;
                }
                GroupFilter filter = byGroup[group];
                if (filter == null) {
                    filter = new GroupFilter(layout, group);
                    byGroup[group] = filter;
                    distinctFilters.add(filter);
                }
                sectorFilters[sector] = filter;
            }
        }

        BiomeRandomizer.PickByClimate[] picksFor(BiomeRandomizer.PickByClimate base) {
            CacheEntry entry = last;
            if (entry != null && entry.base == base) {
                return entry.picks;
            }
            BiomeRandomizer.PickByClimate[] picks;
            synchronized (cache) {
                picks = cache.get(base);
                if (picks == null) {
                    picks = buildPicks(base);
                    cache.put(base, picks);
                }
            }
            last = new CacheEntry(base, picks);
            return picks;
        }

        private BiomeRandomizer.PickByClimate[] buildPicks(BiomeRandomizer.PickByClimate base) {
            HashMap<IncidenceModifier, BiomeRandomizer.PickByClimate> filtered = base.modifiedDistributions(distinctFilters);
            BiomeRandomizer.PickByClimate[] picks = new BiomeRandomizer.PickByClimate[sectorFilters.length];
            for (int sector = 0; sector < picks.length; sector++) {
                GroupFilter filter = sectorFilters[sector];
                picks[sector] = filter == null ? base : new CardinalPick(filtered.get(filter), base);
            }
            return picks;
        }
    }

    private static final class CacheEntry {
        final BiomeRandomizer.PickByClimate base;
        final BiomeRandomizer.PickByClimate[] picks;

        CacheEntry(BiomeRandomizer.PickByClimate base, BiomeRandomizer.PickByClimate[] picks) {
            this.base = base;
            this.picks = picks;
        }
    }

    /** Keeps a biome's Climate Control incidence only when the biome belongs to the sector's group. */
    private static final class GroupFilter implements IncidenceModifier {
        private final CardinalBiomeLayout layout;
        private final int group;

        GroupFilter(CardinalBiomeLayout layout, int group) {
            this.layout = layout;
            this.group = group;
        }

        @Override
        public int modifiedIncidence(Numbered<BiomeGenBase> biome) {
            return layout.admits(biome.item(), group) ? biome.count() : 0;
        }
    }

    /** Records every biome in Climate Control's lists without changing incidences. */
    private static final class PoolRecorder implements IncidenceModifier {
        final boolean[] generated = new boolean[BiomeGenBase.getBiomeGenArray().length];

        @Override
        public int modifiedIncidence(Numbered<BiomeGenBase> biome) {
            int id = biome.item().biomeID;
            if (id >= 0 && id < generated.length) {
                generated[id] = true;
            }
            return biome.count();
        }
    }
}
