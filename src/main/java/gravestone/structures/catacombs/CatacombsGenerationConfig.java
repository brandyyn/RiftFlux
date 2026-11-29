package gravestone.structures.catacombs;

import com.voidsrift.riftflux.util.ConfigResolver;
import gravestone.core.logger.GSLogger;
import it.unimi.dsi.fastutil.ints.Int2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.Arrays;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * Catacombs placement filters in the format of the other RiftFlux world generation lists:
 * blacklists take precedence and an empty whitelist allows everything. Invalid entries are
 * logged and ignored, but a whitelist that had any entry stays restrictive, so a typo never
 * widens generation.
 */
public final class CatacombsGenerationConfig {
   private static final byte UNRESOLVED = 0;
   private static final byte ALLOWED = 1;
   private static final byte DENIED = 2;

   private static double chance;
   // Whitelisted dimension ID to its chance fraction; entries without a percent use the global chance.
   private static final Int2DoubleOpenHashMap dimensionWhitelist = new Int2DoubleOpenHashMap();
   private static final IntOpenHashSet dimensionBlacklist = new IntOpenHashSet();
   private static boolean dimensionWhitelistConfigured;
   private static String[] biomeWhitelist = new String[0];
   private static boolean biomeWhitelistConfigured;
   private static String[] biomeBlacklist = new String[0];
   /**
    * Per biome ID verdict, resolved on first use: matching entries compares normalized strings,
    * and resolving lazily still covers biomes that register when a world is created.
    */
   private static byte[] biomeVerdicts = new byte[256];

   private CatacombsGenerationConfig() {
   }

   public static void configure(double chancePercent, String[] dimensionWhitelistEntries, String[] dimensionBlacklistEntries,
                                String[] biomeWhitelistEntries, String[] biomeBlacklistEntries) {
      chance = Math.max(0.0D, Math.min(100.0D, chancePercent)) / 100.0D;
      dimensionWhitelistConfigured = parseDimensionWhitelist(dimensionWhitelistEntries);
      parseDimensions(dimensionBlacklistEntries, dimensionBlacklist, "CatacombsDimensionBlacklist");
      biomeWhitelist = nonBlank(biomeWhitelistEntries);
      biomeWhitelistConfigured = biomeWhitelist.length > 0;
      biomeBlacklist = nonBlank(biomeBlacklistEntries);
      biomeVerdicts = new byte[256];
   }

   /** Per-chunk chance for a dimension as a fraction (0..1): its whitelist percent, else the global chance. */
   public static double getChance(int dimensionId) {
      return dimensionWhitelist.containsKey(dimensionId) ? dimensionWhitelist.get(dimensionId) : chance;
   }

   /** Cheap per-chunk gate, checked before the chance roll. */
   public static boolean isDimensionAllowed(int dimensionId) {
      return !dimensionBlacklist.contains(dimensionId)
            && (!dimensionWhitelistConfigured || dimensionWhitelist.containsKey(dimensionId));
   }

   public static boolean isBiomeAllowed(World world, int x, int z) {
      BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
      if (biome == null) {
         return false;
      }
      int id = biome.biomeID;
      if (id < 0) {
         return resolve(biome);
      }
      if (id >= biomeVerdicts.length) {
         biomeVerdicts = Arrays.copyOf(biomeVerdicts, Math.max(id + 1, biomeVerdicts.length * 2));
      }
      byte verdict = biomeVerdicts[id];
      if (verdict == UNRESOLVED) {
         verdict = resolve(biome) ? ALLOWED : DENIED;
         biomeVerdicts[id] = verdict;
      }
      return verdict == ALLOWED;
   }

   private static boolean resolve(BiomeGenBase biome) {
      if (matchesAny(biome, biomeBlacklist)) {
         return false;
      }
      return !biomeWhitelistConfigured || matchesAny(biome, biomeWhitelist);
   }

   private static boolean matchesAny(BiomeGenBase biome, String[] entries) {
      for (String entry : entries) {
         if (ConfigResolver.matchesBiomeEntry(biome, entry)) {
            return true;
         }
      }
      return false;
   }

   private static String[] nonBlank(String[] entries) {
      if (entries == null) {
         return new String[0];
      }
      int count = 0;
      String[] out = new String[entries.length];
      for (String entry : entries) {
         if (entry != null && !entry.trim().isEmpty()) {
            out[count++] = entry.trim();
         }
      }
      return Arrays.copyOf(out, count);
   }

   /**
    * Entries are {@code dimensionId} or {@code dimensionId|percent}. Returns whether any non-blank
    * entry was present, valid or not, so an invalid entry keeps the whitelist restrictive.
    */
   private static boolean parseDimensionWhitelist(String[] entries) {
      dimensionWhitelist.clear();
      boolean configured = false;
      if (entries == null) {
         return false;
      }
      for (String entry : entries) {
         String text = entry == null ? "" : entry.trim();
         if (text.isEmpty()) {
            continue;
         }
         configured = true;
         int separator = text.indexOf('|');
         try {
            int dimensionId = Integer.parseInt((separator < 0 ? text : text.substring(0, separator)).trim());
            double dimensionChance = chance;
            if (separator >= 0) {
               double percent = Double.parseDouble(text.substring(separator + 1).trim());
               if (!(percent >= 0.0D && percent <= 100.0D)) {
                  throw new NumberFormatException();
               }
               dimensionChance = percent / 100.0D;
            }
            if (dimensionWhitelist.containsKey(dimensionId)) {
               GSLogger.logError("CatacombsDimensionWhitelist: dimension " + dimensionId + " is listed twice; '" + text + "' ignored.");
            } else {
               dimensionWhitelist.put(dimensionId, dimensionChance);
            }
         } catch (NumberFormatException ignored) {
            GSLogger.logError("CatacombsDimensionWhitelist: '" + text + "' is not dimensionId or dimensionId|percent (0 to 100); entry ignored.");
         }
      }
      return configured;
   }

   /** Returns whether any non-blank entry was present, valid or not. */
   private static boolean parseDimensions(String[] entries, IntOpenHashSet out, String key) {
      out.clear();
      boolean configured = false;
      if (entries == null) {
         return false;
      }
      for (String entry : entries) {
         String text = entry == null ? "" : entry.trim();
         if (text.isEmpty()) {
            continue;
         }
         configured = true;
         try {
            out.add(Integer.parseInt(text));
         } catch (NumberFormatException ignored) {
            GSLogger.logError(key + ": '" + text + "' is not a dimension ID; entry ignored.");
         }
      }
      return configured;
   }
}
