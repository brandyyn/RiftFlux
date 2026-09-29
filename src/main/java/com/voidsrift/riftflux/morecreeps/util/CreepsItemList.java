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
 * An item list option in the RiftFlux form {@code modid:item[@meta]|value}: meta defaults to 0 (or any meta when
 * matching), value to 1. Entries are resolved on first use, after every mod has registered its items; unknown items
 * and malformed entries are logged once and skipped.
 */
public final class CreepsItemList {
    private static final Logger LOG = LogManager.getLogger("RiftFlux/MoCreeps");

    private final String option;
    private final String[] entries;
    private List<Entry> resolved;
    private int totalWeight;

    public CreepsItemList(String option, String[] entries) {
        this.option = option;
        this.entries = entries;
    }

    /** One resolved entry; {@code meta} is -1 when none was given. */
    public static final class Entry {
        public final Item item;
        public final int meta;
        public final int value;

        Entry(Item item, int meta, int value) {
            this.item = item;
            this.meta = meta;
            this.value = value;
        }

        public ItemStack createStack(int count) {
            return new ItemStack(item, count, Math.max(0, meta));
        }
    }

    public boolean isEmpty() {
        return get().isEmpty();
    }

    /** The first entry matching {@code stack}, or null. */
    public Entry find(ItemStack stack) {
        if (stack == null) {
            return null;
        }
        List<Entry> list = get();
        for (int i = 0; i < list.size(); i++) {
            Entry entry = list.get(i);
            if (entry.item == stack.getItem() && (entry.meta < 0 || entry.meta == stack.getItemDamage())) {
                return entry;
            }
        }
        return null;
    }

    /** An entry picked with the values as weights, or null when the list is empty. */
    public Entry pickWeighted(Random rand) {
        List<Entry> list = get();
        if (totalWeight <= 0) {
            return null;
        }
        int roll = rand.nextInt(totalWeight);
        for (int i = 0; i < list.size(); i++) {
            roll -= list.get(i).value;
            if (roll < 0) {
                return list.get(i);
            }
        }
        return null;
    }

    private List<Entry> get() {
        if (resolved == null) {
            resolved = new ArrayList<Entry>(entries.length);
            totalWeight = 0;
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
        int value = 1;
        int bar = text.indexOf('|');
        if (bar >= 0) {
            try {
                value = Integer.parseInt(text.substring(bar + 1).trim());
            } catch (NumberFormatException e) {
                LOG.warn("{}: invalid number in \"{}\"", option, raw);
                return null;
            }
            text = text.substring(0, bar).trim();
        }
        int meta = -1;
        int at = text.indexOf('@');
        if (at >= 0) {
            try {
                meta = Integer.parseInt(text.substring(at + 1).trim());
            } catch (NumberFormatException e) {
                LOG.warn("{}: invalid meta in \"{}\"", option, raw);
                return null;
            }
            text = text.substring(0, at).trim();
        }
        int colon = text.indexOf(':');
        if (colon <= 0 || colon >= text.length() - 1 || value < 1) {
            LOG.warn("{}: expected modid:item[@meta]|value, got \"{}\"", option, raw);
            return null;
        }
        String modid = text.substring(0, colon);
        String name = text.substring(colon + 1);
        Item item = GameRegistry.findItem(modid, name);
        if (item == null) {
            Block block = GameRegistry.findBlock(modid, name);
            item = block == null ? null : Item.getItemFromBlock(block);
        }
        if (item == null) {
            LOG.warn("{}: unknown item \"{}\"", option, raw);
            return null;
        }
        return new Entry(item, meta, value);
    }
}
