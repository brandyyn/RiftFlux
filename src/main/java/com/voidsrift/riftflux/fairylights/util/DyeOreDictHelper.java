package com.voidsrift.riftflux.fairylights.util;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.List;

/**
 * Fast O(1) dye metadata resolver using item-keyed FastUtil primitive metadata maps.
 */
public final class DyeOreDictHelper {
    public static final String[] DYE_NAMES = {
            "dyeBlack", "dyeRed", "dyeGreen", "dyeBrown", "dyeBlue", "dyePurple", "dyeCyan", "dyeLightGray",
            "dyeGray", "dyePink", "dyeLime", "dyeYellow", "dyeLightBlue", "dyeMagenta", "dyeOrange", "dyeWhite"
    };

    private static List<ItemStack>[] dyeItemStacks;
    private static int cachedTotalOreCount = -1;
    private static Reference2ObjectOpenHashMap<Item, Int2IntOpenHashMap> itemMetaToDye;

    private DyeOreDictHelper() {
    }

    public static boolean isDye(ItemStack itemStack) {
        return getDyeMetadata(itemStack) >= 0;
    }

    public static int getDyeMetadata(ItemStack itemStack) {
        if (itemStack == null) {
            return -1;
        }
        Item item = itemStack.getItem();
        if (item == Items.dye) {
            int dmg = itemStack.getItemDamage();
            return (dmg >= 0 && dmg < 16) ? dmg : -1;
        }
        ensureIndex();
        Int2IntOpenHashMap metaMap = itemMetaToDye.get(item);
        if (metaMap == null) {
            return -1;
        }
        int dye = metaMap.get(itemStack.getItemDamage());
        if (dye >= 0) {
            return dye;
        }
        return metaMap.get(OreDictionary.WILDCARD_VALUE);
    }

    public static List<ItemStack> getOresForDye(int dyeDamage) {
        ensureIndex();
        if (dyeDamage < 0 || dyeDamage >= DYE_NAMES.length) {
            return dyeItemStacks[0];
        }
        return dyeItemStacks[dyeDamage];
    }

    @SuppressWarnings("unchecked")
    private static void ensureIndex() {
        if (dyeItemStacks == null) {
            dyeItemStacks = new List[DYE_NAMES.length];
            for (int i = 0; i < DYE_NAMES.length; i++) {
                dyeItemStacks[i] = OreDictionary.getOres(DYE_NAMES[i]);
            }
        }
        int totalCount = 0;
        for (int i = 0; i < dyeItemStacks.length; i++) {
            totalCount += dyeItemStacks[i].size();
        }
        if (totalCount == cachedTotalOreCount && itemMetaToDye != null) {
            return;
        }
        Reference2ObjectOpenHashMap<Item, Int2IntOpenHashMap> map =
                new Reference2ObjectOpenHashMap<Item, Int2IntOpenHashMap>();
        for (int dyeIndex = 0; dyeIndex < dyeItemStacks.length; dyeIndex++) {
            List<ItemStack> ores = dyeItemStacks[dyeIndex];
            for (int j = 0; j < ores.size(); j++) {
                ItemStack ore = ores.get(j);
                if (ore == null || ore.getItem() == null) {
                    continue;
                }
                Item item = ore.getItem();
                Int2IntOpenHashMap metaMap = map.get(item);
                if (metaMap == null) {
                    metaMap = new Int2IntOpenHashMap();
                    metaMap.defaultReturnValue(-1);
                    map.put(item, metaMap);
                }
                int dmg = ore.getItemDamage();
                if (!metaMap.containsKey(dmg)) {
                    metaMap.put(dmg, dyeIndex);
                }
            }
        }
        itemMetaToDye = map;
        cachedTotalOreCount = totalCount;
    }
}
