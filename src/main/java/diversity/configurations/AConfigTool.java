/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.biome.BiomeGenBase
 */
package diversity.configurations;

import com.voidsrift.riftflux.diversity.DiversityConfig;
import diversity.configurations.ConfigBiomeGroup;
import diversity.configurations.ConfigGenerationRate;
import diversity.configurations.ConfigVillager;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

public abstract class AConfigTool {
    static String join(BiomeGenBase[] biomes) {
        int biomeNumber = 0;
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null) continue;
            ++biomeNumber;
        }
        if (biomes.length == biomeNumber) {
            return "ALL";
        }
        StringBuilder sb = new StringBuilder();
        String loopDelim = "";
        for (BiomeGenBase biome : biomes) {
            if (biome == null) continue;
            sb.append(loopDelim);
            sb.append(biome.biomeID);
            loopDelim = ",";
        }
        return sb.toString();
    }

    static BiomeGenBase[] split(String config) {
        if (config == null) {
            return null;
        }
        Set<BiomeGenBase> biomes = new LinkedHashSet<BiomeGenBase>();
        String[] selectors = config.split(",");
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null) {
                continue;
            }
            for (String selector : selectors) {
                if (!matchesBiomeSelector(biome, selector)) {
                    continue;
                }
                biomes.add(biome);
                break;
            }
        }
        return biomes.toArray(new BiomeGenBase[biomes.size()]);
    }

    public static boolean matchesBiomeSelector(BiomeGenBase biome, String rawSelector) {
        if (biome == null || rawSelector == null) {
            return false;
        }
        String selector = rawSelector.trim();
        if (selector.isEmpty()) {
            return false;
        }
        if ("ALL".equalsIgnoreCase(selector)) {
            return true;
        }
        if (selector.regionMatches(true, 0, "id:", 0, 3)) {
            return matchesBiomeId(biome, selector.substring(3));
        }
        if (selector.regionMatches(true, 0, "name:", 0, 5)) {
            return normalizeName(biome.biomeName).equals(normalizeName(selector.substring(5)));
        }
        if (selector.regionMatches(true, 0, "type:", 0, 5)) {
            BiomeDictionary.Type type = findBiomeType(selector.substring(5));
            return type != null && BiomeDictionary.isBiomeOfType(biome, type);
        }
        if (matchesBiomeId(biome, selector)) {
            return true;
        }
        BiomeDictionary.Type type = findBiomeType(selector);
        return type != null && BiomeDictionary.isBiomeOfType(biome, type)
                || normalizeName(biome.biomeName).equals(normalizeName(selector));
    }

    private static boolean matchesBiomeId(BiomeGenBase biome, String value) {
        try {
            return biome.biomeID == Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    private static BiomeDictionary.Type findBiomeType(String value) {
        String name = value.trim();
        for (BiomeDictionary.Type type : BiomeDictionary.Type.values()) {
            if (type.name().equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }

    private static String normalizeName(String value) {
        return value == null ? "" : value.replaceAll("[^A-Za-z0-9]", "").toLowerCase();
    }

    public static void values() {
        // Kept for source compatibility with Diversity 1.6.1.
    }

    public static void loadAllConfig(boolean isWorld) {
        ConfigGenerationRate.loadConfig(isWorld);
        ConfigBiomeGroup.loadConfig(isWorld);
        ConfigVillager.loadConfig(isWorld);
    }

    public static void saveAllConfig(boolean isWorld) {
        // RiftFlux owns persistence in riftflux.cfg.
    }
}
