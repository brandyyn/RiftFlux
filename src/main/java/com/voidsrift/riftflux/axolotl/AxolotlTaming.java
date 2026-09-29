package com.voidsrift.riftflux.axolotl;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The axolotl taming items (axolotl.TameItems), resolved on first use. Only read when a player feeds an axolotl. */
public final class AxolotlTaming {
    private static final Logger LOG = LogManager.getLogger("RiftFlux/Axolotl");
    private static final int ANY_META = -1;

    private static List<Rule> rules;

    private AxolotlTaming() {
    }

    /** Chance (0-1) that feeding {@code stack} tames an axolotl, or a negative value when it is not a taming item. */
    public static double getTameChance(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return -1.0D;
        }
        if (rules == null) {
            rules = parse(ModConfig.axolotlTameItems == null ? new String[0] : ModConfig.axolotlTameItems);
        }
        for (int i = 0; i < rules.size(); i++) {
            if (rules.get(i).matches(stack)) {
                return rules.get(i).chance;
            }
        }
        return -1.0D;
    }

    private static List<Rule> parse(String[] entries) {
        List<Rule> out = new ArrayList<Rule>(entries.length);
        for (String raw : entries) {
            String text = raw == null ? "" : raw.trim();
            if (text.isEmpty()) {
                continue;
            }
            int bar = text.lastIndexOf('|');
            double chance = 1.0D;
            String id = text;
            if (bar > 0) {
                try {
                    chance = Double.parseDouble(text.substring(bar + 1).trim());
                } catch (NumberFormatException e) {
                    LOG.warn("axolotl.TameItems: invalid chance in \"{}\"", raw);
                    continue;
                }
                id = text.substring(0, bar).trim();
            }
            chance = chance > 1.0D ? chance / 100.0D : chance;
            if (id.toLowerCase(Locale.ROOT).startsWith("ore:")) {
                out.add(new Rule(null, ANY_META, id.substring(4).trim().toLowerCase(Locale.ROOT), chance));
                continue;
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
                        LOG.warn("axolotl.TameItems: invalid metadata in \"{}\"", raw);
                        continue;
                    }
                }
            }
            int colon = id.indexOf(':');
            Item item = null;
            if (colon > 0 && colon < id.length() - 1) {
                item = GameRegistry.findItem(id.substring(0, colon), id.substring(colon + 1));
                if (item == null) {
                    Block block = GameRegistry.findBlock(id.substring(0, colon), id.substring(colon + 1));
                    item = block == null ? null : Item.getItemFromBlock(block);
                }
            }
            if (item == null) {
                LOG.warn("axolotl.TameItems: unknown item \"{}\"", raw);
                continue;
            }
            out.add(new Rule(item, meta, null, chance));
        }
        return out;
    }

    private static final class Rule {
        final Item item;
        final int meta;
        /** Lower-case ore name pattern, * as wildcard; null for item rules. */
        final String orePattern;
        final double chance;

        Rule(Item item, int meta, String orePattern, double chance) {
            this.item = item;
            this.meta = meta;
            this.orePattern = orePattern;
            this.chance = chance;
        }

        boolean matches(ItemStack stack) {
            if (orePattern == null) {
                return stack.getItem() == item && (meta == ANY_META || meta == stack.getItemDamage());
            }
            for (int oreId : OreDictionary.getOreIDs(stack)) {
                if (globMatches(orePattern, OreDictionary.getOreName(oreId).toLowerCase(Locale.ROOT))) {
                    return true;
                }
            }
            return false;
        }

        private static boolean globMatches(String pattern, String name) {
            boolean anyStart = pattern.startsWith("*");
            boolean anyEnd = pattern.endsWith("*") && pattern.length() > 1;
            String core = pattern.substring(anyStart ? 1 : 0, pattern.length() - (anyEnd ? 1 : 0));
            if (anyStart && anyEnd) {
                return name.contains(core);
            }
            if (anyStart) {
                return name.endsWith(core);
            }
            if (anyEnd) {
                return name.startsWith(core);
            }
            return name.equals(core);
        }
    }
}
