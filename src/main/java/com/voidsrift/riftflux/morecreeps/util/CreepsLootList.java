package com.voidsrift.riftflux.morecreeps.util;

import cpw.mods.fml.common.registry.GameRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * A loot or drop list option in the RiftFlux form {@code modid:item[@meta]|value|min-max}: {@code value} is a weight for
 * chest loot and a chance (0-1, or a percentage above 1) for mob drops; {@code min-max} is the stack size (a single
 * number for a fixed size, 1 when left out). Entries are resolved on first use, after every mod registered its items;
 * unknown items and malformed entries are logged and skipped.
 */
public final class CreepsLootList {
    private static final Logger LOG = LogManager.getLogger("RiftFlux/MoCreeps");

    private final String option;
    private final String[] entries;
    private List<Entry> resolved;
    private double totalWeight;

    public CreepsLootList(String option, String[] entries) {
        this.option = option;
        this.entries = entries;
    }

    public static final class Entry {
        public final Item item;
        public final int meta;
        public final double value;
        public final int min;
        public final int max;

        Entry(Item item, int meta, double value, int min, int max) {
            this.item = item;
            this.meta = meta;
            this.value = value;
            this.min = min;
            this.max = max;
        }

        /** A stack of min..max items, capped at the item's stack limit. */
        public ItemStack roll(Random rand) {
            int count = min >= max ? min : min + rand.nextInt(max - min + 1);
            return new ItemStack(item, Math.min(count, item.getItemStackLimit()), meta);
        }
    }

    public boolean isEmpty() {
        return get().isEmpty();
    }

    public List<Entry> entries() {
        return get();
    }

    public double getTotalWeight() {
        get();
        return totalWeight;
    }

    /** An entry picked by weight out of {@code getTotalWeight() + extraWeight}; null when the extra weight wins. */
    public Entry pickWeighted(Random rand, double extraWeight) {
        List<Entry> list = get();
        double roll = rand.nextDouble() * (totalWeight + extraWeight);
        for (int i = 0; i < list.size(); i++) {
            roll -= list.get(i).value;
            if (roll < 0.0D) {
                return list.get(i);
            }
        }
        return null;
    }

    private List<Entry> get() {
        if (resolved == null) {
            resolved = new ArrayList<Entry>(entries.length);
            totalWeight = 0.0D;
            for (String raw : entries) {
                Entry entry = parse(raw);
                if (entry != null) {
                    resolved.add(entry);
                    totalWeight += entry.value;
                }
            }
        }
        return resolved;
    }

    private Entry parse(String raw) {
        String text = raw == null ? "" : raw.trim();
        if (text.isEmpty()) {
            return null;
        }
        String[] parts = text.split("\\|");
        double value = 1.0D;
        int min = 1;
        int max = 1;
        try {
            if (parts.length > 1 && !parts[1].trim().isEmpty()) {
                value = Double.parseDouble(parts[1].trim());
            }
            if (parts.length > 2 && !parts[2].trim().isEmpty()) {
                String range = parts[2].trim();
                int dash = range.indexOf('-');
                if (dash > 0) {
                    min = Integer.parseInt(range.substring(0, dash).trim());
                    max = Integer.parseInt(range.substring(dash + 1).trim());
                } else {
                    min = max = Integer.parseInt(range);
                }
            }
        } catch (NumberFormatException e) {
            LOG.warn("{}: invalid number in \"{}\"", option, raw);
            return null;
        }
        if (value <= 0.0D || min < 1 || max < min) {
            LOG.warn("{}: value must be above 0 and min-max at least 1-1 in \"{}\"", option, raw);
            return null;
        }

        String id = parts[0].trim();
        int meta = 0;
        int at = id.indexOf('@');
        if (at >= 0) {
            try {
                meta = Integer.parseInt(id.substring(at + 1).trim());
            } catch (NumberFormatException e) {
                LOG.warn("{}: invalid meta in \"{}\"", option, raw);
                return null;
            }
            id = id.substring(0, at).trim();
        }
        int colon = id.indexOf(':');
        if (colon <= 0 || colon >= id.length() - 1) {
            LOG.warn("{}: expected modid:item[@meta]|value|min-max, got \"{}\"", option, raw);
            return null;
        }
        Item item = GameRegistry.findItem(id.substring(0, colon), id.substring(colon + 1));
        if (item == null) {
            Block block = GameRegistry.findBlock(id.substring(0, colon), id.substring(colon + 1));
            item = block == null ? null : Item.getItemFromBlock(block);
        }
        if (item == null) {
            LOG.warn("{}: unknown item \"{}\"", option, raw);
            return null;
        }
        return new Entry(item, meta, value, min, max);
    }
}
