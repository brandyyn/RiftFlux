package com.voidsrift.riftflux.compat.chromaticraft;

import cpw.mods.fml.common.registry.GameRegistry;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.item.Item;

import java.util.Set;

/** Caches ChromatiCraft item ownership after every mod finishes item registration. */
public final class ChromatiCraftItemNameCache {
    private static final String MOD_ID = "ChromatiCraft";
    private static final Set<Item> ITEMS = new ObjectOpenHashSet<Item>();

    private ChromatiCraftItemNameCache() {
    }

    public static void initialize() {
        ITEMS.clear();
        for (Object value : Item.itemRegistry) {
            if (!(value instanceof Item)) {
                continue;
            }

            Item item = (Item) value;
            GameRegistry.UniqueIdentifier identifier = GameRegistry.findUniqueIdentifierFor(item);
            if (identifier != null && MOD_ID.equalsIgnoreCase(identifier.modId)) {
                ITEMS.add(item);
            }
        }
    }

    public static boolean contains(Item item) {
        return ITEMS.contains(item);
    }
}
