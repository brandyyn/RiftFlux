package com.voidsrift.riftflux.pigs;

import com.voidsrift.riftflux.morecreeps.util.CreepsLootList;
import net.minecraft.item.ItemStack;

import java.util.List;

/** The Pigs module's taming items ({@link PigsConfig#tameItems}), resolved on first use. */
public final class PigTaming {
    private static CreepsLootList items;

    private PigTaming() {
    }

    /** Chance (0-1) that feeding {@code stack} tames a pig, or a negative value when it is not a taming item. */
    public static double getTameChance(ItemStack stack) {
        if (stack == null) {
            return -1.0D;
        }
        if (items == null) {
            items = new CreepsLootList(PigsConfig.CATEGORY + ".TameItems", PigsConfig.tameItems);
        }
        List<CreepsLootList.Entry> entries = items.entries();
        for (int i = 0; i < entries.size(); i++) {
            CreepsLootList.Entry entry = entries.get(i);
            if (entry.item == stack.getItem() && entry.meta == stack.getItemDamage()) {
                return entry.value > 1.0D ? entry.value / 100.0D : entry.value;
            }
        }
        return -1.0D;
    }
}
