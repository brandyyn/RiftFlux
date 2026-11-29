package com.voidsrift.riftflux.fuel;

import cpw.mods.fml.common.FMLLog;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;

/**
 * Applies {@link FuelConfig} to burn times. Entries resolve to item/metadata tables on first use (after the ore
 * dictionary is filled), so each lookup is a couple of map reads.
 */
public final class FuelBurnTimes {
    private static final int ANY_META = OreDictionary.WILDCARD_VALUE;
    private static final int NO_VALUE = Integer.MIN_VALUE;

    private static volatile Reference2ObjectOpenHashMap<Item, Int2IntOpenHashMap> custom;
    private static Reference2ObjectOpenHashMap<Item, IntOpenHashSet> blacklisted;

    private FuelBurnTimes() {
    }

    public static int apply(ItemStack stack, int vanillaTicks) {
        if (stack == null || stack.getItem() == null) {
            return vanillaTicks;
        }
        if (custom == null) {
            resolve();
        }
        Item item = stack.getItem();
        int meta = stack.getItemDamage();
        IntOpenHashSet blockedMetas = blacklisted.get(item);
        if (blockedMetas != null && (blockedMetas.contains(meta) || blockedMetas.contains(ANY_META))) {
            return vanillaTicks;
        }
        Int2IntOpenHashMap ticks = custom.get(item);
        if (ticks != null) {
            int exact = ticks.get(meta);
            if (exact != NO_VALUE) {
                return exact;
            }
            int any = ticks.get(ANY_META);
            if (any != NO_VALUE) {
                return any;
            }
        }
        if (vanillaTicks <= 0) {
            return vanillaTicks;
        }
        return Math.max(1, (int) Math.round(vanillaTicks * FuelConfig.burnTimeMultiplier));
    }

    private static synchronized void resolve() {
        if (custom != null) {
            return;
        }
        Reference2ObjectOpenHashMap<Item, Int2IntOpenHashMap> customMap = new Reference2ObjectOpenHashMap<Item, Int2IntOpenHashMap>();
        Reference2ObjectOpenHashMap<Item, IntOpenHashSet> blacklistMap = new Reference2ObjectOpenHashMap<Item, IntOpenHashSet>();
        for (String raw : FuelConfig.customBurnTimes) {
            String entry = raw == null ? "" : raw.trim();
            if (entry.isEmpty() || entry.startsWith("#")) {
                continue;
            }
            int bar = entry.lastIndexOf('|');
            int ticks = bar < 0 ? -1 : parseNonNegative(entry.substring(bar + 1).trim());
            if (ticks < 0) {
                FMLLog.warning("[RiftFlux] Ignoring fuel CustomBurnTimes entry without valid ticks: %s", entry);
                continue;
            }
            for (ItemStack stack : resolveMatch(entry.substring(0, bar).trim(), "CustomBurnTimes")) {
                Int2IntOpenHashMap metas = customMap.get(stack.getItem());
                if (metas == null) {
                    metas = new Int2IntOpenHashMap();
                    metas.defaultReturnValue(NO_VALUE);
                    customMap.put(stack.getItem(), metas);
                }
                metas.put(stack.getItemDamage(), ticks);
            }
        }
        for (String raw : FuelConfig.blacklist) {
            String entry = raw == null ? "" : raw.trim();
            if (entry.isEmpty() || entry.startsWith("#")) {
                continue;
            }
            for (ItemStack stack : resolveMatch(entry, "Blacklist")) {
                IntOpenHashSet metas = blacklistMap.get(stack.getItem());
                if (metas == null) {
                    metas = new IntOpenHashSet();
                    blacklistMap.put(stack.getItem(), metas);
                }
                metas.add(stack.getItemDamage());
            }
        }
        blacklisted = blacklistMap;
        custom = customMap;
    }

    /** Stacks named by modid:item, modid:item:meta or ore:name; unresolved names match nothing. */
    private static List<ItemStack> resolveMatch(String match, String key) {
        List<ItemStack> stacks = new ArrayList<ItemStack>();
        if (match.startsWith("ore:")) {
            for (ItemStack ore : OreDictionary.getOres(match.substring(4).trim())) {
                if (ore != null && ore.getItem() != null) {
                    stacks.add(ore);
                }
            }
        } else {
            int meta = ANY_META;
            String name = match;
            int lastColon = match.lastIndexOf(':');
            if (lastColon > 0 && match.indexOf(':') != lastColon) {
                meta = parseNonNegative(match.substring(lastColon + 1));
                name = match.substring(0, lastColon);
            }
            Object item = Item.itemRegistry.getObject(name);
            if (item instanceof Item && meta >= 0) {
                stacks.add(new ItemStack((Item) item, 1, meta));
            }
        }
        if (stacks.isEmpty()) {
            FMLLog.warning("[RiftFlux] Fuel %s entry matched no items: %s", key, match);
        }
        return stacks;
    }

    private static int parseNonNegative(String value) {
        try {
            int parsed = Integer.parseInt(value);
            return parsed < 0 ? -1 : parsed;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
