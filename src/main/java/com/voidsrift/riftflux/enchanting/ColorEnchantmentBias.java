package com.voidsrift.riftflux.enchanting;

import com.voidsrift.riftflux.amethyst.AmethystColor;
import com.voidsrift.riftflux.amethyst.AmethystConfig;
import com.voidsrift.riftflux.amethyst.AmethystContent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Amethyst EnchantingColorWeights: RiftFlux amethyst shards in the enchanting table's fuel slot multiply the weights of
 * configured enchantments. Biased colours use a copy of vanilla's buildEnchantmentList that differs only in the weights
 * fed to the weighted picks; it keeps vanilla's random calls, so a colour without entries is not routed here and
 * produces exactly vanilla's options. Resolved at the first table use, after every mod registered its enchantments.
 */
public final class ColorEnchantmentBias {
    private static final Logger LOG = LogManager.getLogger("RiftFluxEnchanting");

    private static String[] resolvedFrom;
    /** [colour][enchantment id] multiplier, or null for a colour without entries. */
    private static float[][] multipliers;

    private ColorEnchantmentBias() {
    }

    /** The colour whose bias applies to this fuel, or -1 for normal chances. */
    public static int biasColor(ItemStack fuel) {
        if (fuel == null || AmethystContent.shard == null || fuel.getItem() != AmethystContent.shard) {
            return -1;
        }
        ensureResolved();
        int color = AmethystColor.clamp(fuel.getItemDamage());
        return multipliers[color] == null ? -1 : color;
    }

    /** Vanilla EnchantmentHelper.buildEnchantmentList with the colour's weight multipliers. */
    public static List<EnchantmentData> buildEnchantmentList(Random rand, ItemStack stack, int level, int color) {
        float[] weights = multipliers[color];
        int enchantability = stack.getItem().getItemEnchantability();
        if (enchantability <= 0) {
            return null;
        }
        enchantability /= 2;
        enchantability = 1 + rand.nextInt((enchantability >> 1) + 1) + rand.nextInt((enchantability >> 1) + 1);
        int modified = enchantability + level;
        float spread = (rand.nextFloat() + rand.nextFloat() - 1.0F) * 0.15F;
        int finalLevel = (int) (modified * (1.0F + spread) + 0.5F);
        if (finalLevel < 1) {
            finalLevel = 1;
        }
        @SuppressWarnings("unchecked")
        Map<Integer, EnchantmentData> map = EnchantmentHelper.mapEnchantmentData(finalLevel, stack);
        if (map == null || map.isEmpty()) {
            return null;
        }
        Collection<EnchantmentData> candidates = map.values();
        EnchantmentData first = pick(rand, candidates, weights);
        if (first == null) {
            return null;
        }
        List<EnchantmentData> result = new ArrayList<EnchantmentData>();
        result.add(first);
        for (int chance = finalLevel; rand.nextInt(50) <= chance; chance >>= 1) {
            Iterator<EnchantmentData> it = candidates.iterator();
            while (it.hasNext()) {
                Enchantment candidate = it.next().enchantmentobj;
                for (EnchantmentData chosen : result) {
                    if (!chosen.enchantmentobj.canApplyTogether(candidate)) {
                        it.remove();
                        break;
                    }
                }
            }
            if (!candidates.isEmpty()) {
                EnchantmentData next = pick(rand, candidates, weights);
                if (next != null) {
                    result.add(next);
                }
            }
        }
        return result;
    }

    /** WeightedRandom.getRandomItem with multiplied weights; the same single nextInt as vanilla. */
    private static EnchantmentData pick(Random rand, Collection<EnchantmentData> candidates, float[] weights) {
        int total = 0;
        for (EnchantmentData data : candidates) {
            total += weightOf(data, weights);
        }
        if (total <= 0) {
            return null;
        }
        int roll = rand.nextInt(total);
        for (EnchantmentData data : candidates) {
            roll -= weightOf(data, weights);
            if (roll < 0) {
                return data;
            }
        }
        return null;
    }

    private static int weightOf(EnchantmentData data, float[] weights) {
        int base = data.itemWeight;
        int id = data.enchantmentobj.effectId;
        if (id < 0 || id >= weights.length) {
            return base;
        }
        float multiplier = weights[id];
        if (multiplier == 1.0F) {
            return base;
        }
        return multiplier <= 0.0F ? 0 : Math.max(1, Math.round(base * multiplier));
    }

    private static void ensureResolved() {
        String[] entries = AmethystConfig.enchantingColorWeights;
        if (entries == resolvedFrom) {
            return;
        }
        resolvedFrom = entries;
        float[][] resolved = new float[AmethystColor.COUNT][];
        Enchantment[] all = Enchantment.enchantmentsList;
        for (String entry : entries) {
            String text = entry.trim();
            if (text.isEmpty()) {
                continue;
            }
            String[] parts = text.split("\\|");
            if (parts.length != 3) {
                LOG.warn("EnchantingColorWeights: '{}' is not colour|enchantment|multiplier; entry ignored", entry);
                continue;
            }
            int color = AmethystColor.byName(parts[0].trim());
            if (color < 0) {
                LOG.warn("EnchantingColorWeights: unknown colour '{}'; entry ignored", parts[0].trim());
                continue;
            }
            int id = findEnchantment(all, parts[1].trim());
            if (id < 0) {
                LOG.warn("EnchantingColorWeights: unknown enchantment '{}'; entry ignored", parts[1].trim());
                continue;
            }
            float multiplier;
            try {
                multiplier = Float.parseFloat(parts[2].trim());
            } catch (NumberFormatException e) {
                LOG.warn("EnchantingColorWeights: invalid multiplier in '{}'; entry ignored", entry);
                continue;
            }
            if (multiplier < 0.0F || Float.isNaN(multiplier)) {
                LOG.warn("EnchantingColorWeights: negative multiplier in '{}'; entry ignored", entry);
                continue;
            }
            if (resolved[color] == null) {
                resolved[color] = new float[all.length];
                java.util.Arrays.fill(resolved[color], 1.0F);
            }
            resolved[color][id] *= multiplier;
        }
        multipliers = resolved;
    }

    /** Numeric ID, internal name with or without "enchantment.", or English name with spaces or underscores. */
    private static int findEnchantment(Enchantment[] all, String name) {
        try {
            int id = Integer.parseInt(name);
            return id >= 0 && id < all.length && all[id] != null ? id : -1;
        } catch (NumberFormatException ignored) {
            // Not an ID: match by name below.
        }
        String wanted = normalize(name);
        for (int id = 0; id < all.length; id++) {
            Enchantment enchantment = all[id];
            if (enchantment == null) {
                continue;
            }
            String key = enchantment.getName();
            if (wanted.equals(normalize(key)) || key.startsWith("enchantment.")
                    && wanted.equals(normalize(key.substring("enchantment.".length())))
                    || wanted.equals(normalize(StatCollector.translateToFallback(key)))) {
                return id;
            }
        }
        return -1;
    }

    /** Init-time only: lower case with spaces and underscores removed. */
    private static String normalize(String name) {
        return name.toLowerCase(Locale.ROOT).replace(" ", "").replace("_", "");
    }
}
