/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.Loader
 *  net.minecraft.world.biome.BiomeGenBase
 *  net.minecraftforge.common.DimensionManager
 */
package diversity.configurations;

import com.voidsrift.riftflux.diversity.DiversityConfig;
import diversity.configurations.AConfigTool;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.biome.BiomeGenBase;

public enum ConfigBiomeGroup {
    EGYPTIAN_PYRAMID(BiomeGenBase.desert, BiomeGenBase.desertHills),
    AZTEC_PYRAMID(BiomeGenBase.jungle, BiomeGenBase.jungleHills),
    CATACOMB(BiomeGenBase.forest),
    WITCH_HUTT(BiomeGenBase.swampland),
    INN(BiomeGenBase.plains),
    JUNGLE_VALLEY(BiomeGenBase.jungle, BiomeGenBase.jungleHills),
    SHROOM_CAVE(BiomeGenBase.swampland),
    // Vanilla creates the Ice Plains mutation during BiomeGenBase initialization;
    // resolve its existing ID instead of constructing a second biome at that ID.
    YETI_DEN(BiomeGenBase.iceMountains, BiomeGenBase.getBiome(BiomeGenBase.icePlains.biomeID + 128)),
    SPIDER_DEN(BiomeGenBase.roofedForest),
    DWARVEN_CAVE(BiomeGenBase.extremeHills, BiomeGenBase.extremeHillsPlus),
    APACHE_VILLAGE(BiomeGenBase.mesaPlateau, BiomeGenBase.mesaPlateau_F),
    AZTEC_VILLAGE(BiomeGenBase.jungle),
    INUIT_VILLAGE(BiomeGenBase.icePlains),
    SETTLED_VILLAGE(BiomeGenBase.plains),
    ZULU_VILLAGE(BiomeGenBase.savanna),
    TIBETAN_VILLAGE(BiomeGenBase.extremeHills),
    EGYPTIAN_VILLAGE(BiomeGenBase.desert),
    LAKESIDE_VILLAGE(BiomeGenBase.swampland);

    private BiomeGenBase[] biomes;
    private BiomeGenBase[] blacklistedBiomes = new BiomeGenBase[0];
    private int defaultWeight = 10;
    private List<WeightRule> weightRules = new ArrayList<WeightRule>();
    private final Int2IntOpenHashMap biomeWeights = new Int2IntOpenHashMap();
    private List<BiomeGenBase> viableBiomes = Collections.emptyList();

    private ConfigBiomeGroup(BiomeGenBase ... biomes) {
        this.biomes = biomes;
    }

    public static void saveConfig(boolean isWorld) {
    }

    public static void loadConfig(boolean isWorld) {
        for (ConfigBiomeGroup config : ConfigBiomeGroup.values()) {
            BiomeGenBase[] biomes = AConfigTool.split(DiversityConfig.getBiomeGroup(config.name()));
            if (biomes == null) {
                biomes = new BiomeGenBase[0];
            }
            config.biomes = biomes;
            BiomeGenBase[] blacklistedBiomes = AConfigTool.split(DiversityConfig.getBiomeBlacklist(config.name()));
            config.blacklistedBiomes = blacklistedBiomes == null
                    ? new BiomeGenBase[0]
                    : blacklistedBiomes;
            config.defaultWeight = DiversityConfig.getBiomeDefaultWeight(config.name());
            config.weightRules = parseWeightRules(DiversityConfig.getBiomeWeightRules(config.name()));
            config.rebuildBiomeCache();
        }
    }

    public BiomeGenBase[] getBiomes() {
        return this.biomes;
    }

    public int getWeight(BiomeGenBase biome) {
        return biome == null ? 0 : this.biomeWeights.get(biome.biomeID);
    }

    public List<BiomeGenBase> getViableBiomes() {
        return this.viableBiomes;
    }

    private void rebuildBiomeCache() {
        this.biomeWeights.clear();
        this.biomeWeights.defaultReturnValue(0);
        List<BiomeGenBase> viable = new ArrayList<BiomeGenBase>();
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            int weight = this.calculateWeight(biome);
            if (weight <= 0) {
                continue;
            }
            this.biomeWeights.put(biome.biomeID, weight);
            viable.add(biome);
        }
        this.viableBiomes = Collections.unmodifiableList(viable);
    }

    private int calculateWeight(BiomeGenBase biome) {
        if (!contains(this.biomes, biome) || contains(this.blacklistedBiomes, biome)) {
            return 0;
        }
        int matchedWeight = -1;
        for (WeightRule rule : this.weightRules) {
            if (AConfigTool.matchesBiomeSelector(biome, rule.selector)) {
                matchedWeight = Math.max(matchedWeight, rule.weight);
            }
        }
        return matchedWeight >= 0 ? matchedWeight : this.defaultWeight;
    }

    private static boolean contains(BiomeGenBase[] biomes, BiomeGenBase target) {
        if (target == null) {
            return false;
        }
        for (BiomeGenBase biome : biomes) {
            if (biome == target || biome != null && biome.biomeID == target.biomeID) {
                return true;
            }
        }
        return false;
    }

    private static List<WeightRule> parseWeightRules(String value) {
        List<WeightRule> rules = new ArrayList<WeightRule>();
        if (value == null) {
            return rules;
        }
        for (String entry : value.split(",")) {
            int separator = entry.lastIndexOf('=');
            if (separator <= 0 || separator >= entry.length() - 1) {
                continue;
            }
            String selector = entry.substring(0, separator).trim();
            try {
                int weight = Integer.parseInt(entry.substring(separator + 1).trim());
                rules.add(new WeightRule(selector, Math.max(0, Math.min(1000000, weight))));
            } catch (NumberFormatException ignored) {
            }
        }
        return rules;
    }

    private static final class WeightRule {
        private final String selector;
        private final int weight;

        private WeightRule(String selector, int weight) {
            this.selector = selector;
            this.weight = weight;
        }
    }
}
