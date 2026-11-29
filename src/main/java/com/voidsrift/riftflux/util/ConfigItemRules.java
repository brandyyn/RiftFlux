package com.voidsrift.riftflux.util;

import cpw.mods.fml.common.registry.GameRegistry;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.logging.log4j.Logger;

/**
 * Item lists with an optional value per entry: {@code modid:item[@meta]|value} or {@code ore:name|value}. {@code @*}
 * matches any metadata (an entry without metadata matches metadata 0); an ore name may use * as a wildcard at either
 * end. Unknown items are logged and skipped, so they never widen a list. Resolve after item registration, then match
 * against the current ore dictionary.
 */
public final class ConfigItemRules {
    public static final int ANY_META = -1;

    private final Rule[] rules;
    private final Reference2ObjectOpenHashMap<Item, Int2IntOpenHashMap> itemRuleIndices =
            new Reference2ObjectOpenHashMap<Item, Int2IntOpenHashMap>();
    private final int[] oreRuleIndices;

    private ConfigItemRules(Rule[] rules) {
        this.rules = rules;
        int oreCount = 0;
        for (Rule rule : rules) {
            if (rule.oreCore != null) oreCount++;
        }
        this.oreRuleIndices = new int[oreCount];
        int oreIndex = 0;
        for (int i = 0; i < rules.length; i++) {
            Rule rule = rules[i];
            if (rule.oreCore != null) {
                this.oreRuleIndices[oreIndex++] = i;
                continue;
            }
            Int2IntOpenHashMap metadata = this.itemRuleIndices.get(rule.item);
            if (metadata == null) {
                metadata = new Int2IntOpenHashMap();
                metadata.defaultReturnValue(rules.length);
                this.itemRuleIndices.put(rule.item, metadata);
            }
            // Keep the first duplicate, including wildcard metadata, exactly as the ordered list did.
            if (!metadata.containsKey(rule.meta)) metadata.put(rule.meta, i);
        }
    }

    /** Parses {@code entries}; {@code percentValues} turns values above 1 into fractions (33 means 0.33). */
    public static ConfigItemRules parse(String[] entries, double defaultValue, boolean percentValues, Logger log, String key) {
        List<Rule> out = new ArrayList<Rule>(entries == null ? 0 : entries.length);
        if (entries != null) {
            for (String raw : entries) {
                Rule rule = parseRule(raw, defaultValue, percentValues, log, key);
                if (rule != null) {
                    out.add(rule);
                }
            }
        }
        return new ConfigItemRules(out.toArray(new Rule[0]));
    }

    private static Rule parseRule(String raw, double defaultValue, boolean percentValues, Logger log, String key) {
        String text = raw == null ? "" : raw.trim();
        if (text.isEmpty()) {
            return null;
        }
        int bar = text.lastIndexOf('|');
        double value = defaultValue;
        String id = text;
        if (bar > 0) {
            try {
                value = Double.parseDouble(text.substring(bar + 1).trim());
            } catch (NumberFormatException e) {
                log.warn("{}: invalid value in \"{}\"", key, raw);
                return null;
            }
            id = text.substring(0, bar).trim();
        }
        if (percentValues && value > 1.0D) {
            value /= 100.0D;
        }
        if (id.toLowerCase(Locale.ROOT).startsWith("ore:")) {
            return new Rule(null, ANY_META, id.substring(4).trim().toLowerCase(Locale.ROOT), value);
        }
        int meta = 0;
        int at = id.indexOf('@');
        if (at >= 0) {
            String metaText = id.substring(at + 1).trim();
            id = id.substring(0, at).trim();
            if ("*".equals(metaText)) {
                meta = ANY_META;
            } else {
                try {
                    meta = Integer.parseInt(metaText);
                } catch (NumberFormatException e) {
                    log.warn("{}: invalid metadata in \"{}\"", key, raw);
                    return null;
                }
            }
        }
        Item item = resolveItem(id);
        if (item == null) {
            log.warn("{}: unknown item \"{}\"", key, raw);
            return null;
        }
        return new Rule(item, meta, null, value);
    }

    /** {@code modid:name} as an item, or as a block's item. */
    public static Item resolveItem(String id) {
        int colon = id == null ? -1 : id.indexOf(':');
        if (colon <= 0 || colon >= id.length() - 1) {
            return null;
        }
        Item item = GameRegistry.findItem(id.substring(0, colon), id.substring(colon + 1));
        if (item == null) {
            Block block = GameRegistry.findBlock(id.substring(0, colon), id.substring(colon + 1));
            item = block == null ? null : Item.getItemFromBlock(block);
        }
        return item;
    }

    public boolean isEmpty() {
        return this.rules.length == 0;
    }

    public int size() {
        return this.rules.length;
    }

    /** The value of the first matching entry, or a negative value when none matches. */
    public double valueOf(ItemStack stack) {
        Item item = stack == null ? null : stack.getItem();
        if (item == null) {
            return -1.0D;
        }
        Int2IntOpenHashMap metadata = this.itemRuleIndices.get(item);
        int directIndex = metadata == null ? this.rules.length
                : Math.min(metadata.get(stack.getItemDamage()), metadata.get(ANY_META));
        int[] oreIds = null;
        for (int index : this.oreRuleIndices) {
            // Only earlier ore rules can beat the indexed direct match; keep ore registrations live.
            if (index >= directIndex) break;
            Rule rule = this.rules[index];
            if (oreIds == null) oreIds = OreDictionary.getOreIDs(stack);
            for (int oreId : oreIds) {
                if (rule.matchesOre(OreDictionary.getOreName(oreId))) return rule.value;
            }
        }
        return directIndex < this.rules.length ? this.rules[directIndex].value : -1.0D;
    }

    public boolean matches(ItemStack stack) {
        return this.valueOf(stack) >= 0.0D;
    }

    /** The item of entry {@code index}, or null for an ore entry. */
    public Item item(int index) {
        return this.rules[index].item;
    }

    public int meta(int index) {
        return this.rules[index].meta;
    }

    public double value(int index) {
        return this.rules[index].value;
    }

    private static final class Rule {
        final Item item;
        final int meta;
        /** Lower-case ore pattern without its boundary wildcards, or null for a direct item rule. */
        final String oreCore;
        final boolean anyStart;
        final boolean anyEnd;
        final double value;

        Rule(Item item, int meta, String orePattern, double value) {
            this.item = item;
            this.meta = meta;
            this.anyStart = orePattern != null && orePattern.startsWith("*");
            this.anyEnd = orePattern != null && orePattern.length() > 1 && orePattern.endsWith("*");
            this.oreCore = orePattern == null ? null
                    : orePattern.substring(this.anyStart ? 1 : 0, orePattern.length() - (this.anyEnd ? 1 : 0));
            this.value = value;
        }

        boolean matchesOre(String name) {
            // Preserve Locale.ROOT expansion rules for non-ASCII ore names.
            if (!isAscii(name) || !isAscii(this.oreCore)) {
                String lowered = name.toLowerCase(Locale.ROOT);
                if (this.anyStart && this.anyEnd) return lowered.contains(this.oreCore);
                if (this.anyStart) return lowered.endsWith(this.oreCore);
                if (this.anyEnd) return lowered.startsWith(this.oreCore);
                return lowered.equals(this.oreCore);
            }
            if (this.anyStart && this.anyEnd) {
                return CaseInsensitiveString.contains(name, this.oreCore);
            }
            if (this.anyStart) {
                return CaseInsensitiveString.endsWith(name, this.oreCore);
            }
            if (this.anyEnd) {
                return CaseInsensitiveString.startsWith(name, this.oreCore);
            }
            return CaseInsensitiveString.equals(name, this.oreCore);
        }

        private static boolean isAscii(String value) {
            for (int i = 0; i < value.length(); i++) {
                if (value.charAt(i) > 127) return false;
            }
            return true;
        }
    }
}
