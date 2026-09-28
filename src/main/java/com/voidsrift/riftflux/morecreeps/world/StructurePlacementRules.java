package com.voidsrift.riftflux.morecreeps.world;

import com.voidsrift.riftflux.util.ConfigResolver;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * Biome and dimension whitelist/blacklist for one More Creeps structure. Blacklists take precedence and an empty
 * whitelist allows everything. Biome entries are resolved to biome ids on first use, once every mod has registered
 * its biomes, so generation checks never match strings.
 */
final class StructurePlacementRules {
    private final String[] biomeWhitelistEntries;
    private final String[] biomeBlacklistEntries;
    private final IntSet dimensionWhitelist;
    private final IntSet dimensionBlacklist;

    private IntSet biomeWhitelist;
    private IntSet biomeBlacklist;
    private boolean hasBiomeWhitelist;

    StructurePlacementRules(String[] biomeWhitelist, String[] biomeBlacklist, int[] dimensionWhitelist, int[] dimensionBlacklist) {
        this.biomeWhitelistEntries = biomeWhitelist == null ? new String[0] : biomeWhitelist;
        this.biomeBlacklistEntries = biomeBlacklist == null ? new String[0] : biomeBlacklist;
        this.dimensionWhitelist = new IntOpenHashSet(dimensionWhitelist == null ? new int[0] : dimensionWhitelist);
        this.dimensionBlacklist = new IntOpenHashSet(dimensionBlacklist == null ? new int[0] : dimensionBlacklist);
    }

    boolean isDimensionAllowed(int dimensionId) {
        return !dimensionBlacklist.contains(dimensionId)
                && (dimensionWhitelist.isEmpty() || dimensionWhitelist.contains(dimensionId));
    }

    boolean isBiomeAllowed(BiomeGenBase biome) {
        if (biome == null) {
            return false;
        }
        if (biomeWhitelist == null) {
            biomeWhitelist = resolveBiomeIds(biomeWhitelistEntries);
            biomeBlacklist = resolveBiomeIds(biomeBlacklistEntries);
            hasBiomeWhitelist = hasEntries(biomeWhitelistEntries);
        }
        return !biomeBlacklist.contains(biome.biomeID)
                && (!hasBiomeWhitelist || biomeWhitelist.contains(biome.biomeID));
    }

    private static IntSet resolveBiomeIds(String[] entries) {
        IntSet ids = new IntOpenHashSet();
        if (!hasEntries(entries)) {
            return ids;
        }
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null) {
                continue;
            }
            for (String entry : entries) {
                if (ConfigResolver.matchesBiomeEntry(biome, entry)) {
                    ids.add(biome.biomeID);
                    break;
                }
            }
        }
        return ids;
    }

    private static boolean hasEntries(String[] entries) {
        for (String entry : entries) {
            if (entry != null && !entry.trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
