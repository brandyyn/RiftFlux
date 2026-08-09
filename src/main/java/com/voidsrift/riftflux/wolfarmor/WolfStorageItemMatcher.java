package com.voidsrift.riftflux.wolfarmor;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.registry.GameRegistry;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Set;
import makamys.satchels.SatchelsItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public final class WolfStorageItemMatcher {
    private static final Set<Item> ALLOWED_ITEMS = new ObjectOpenHashSet<Item>();

    private WolfStorageItemMatcher() {
    }

    public static void init() {
        ALLOWED_ITEMS.clear();
        String[] configured = ModConfig.wolfArmourStoragePouchSlotItems;
        if (configured == null) {
            return;
        }

        for (String entry : configured) {
            Item item = resolve(entry);
            if (item != null) {
                ALLOWED_ITEMS.add(item);
            } else if (entry != null && !entry.trim().isEmpty()) {
                FMLLog.warning("[RiftFlux] Unknown WolfArmourStorage pouch item: %s", entry);
            }
        }
    }

    public static boolean isAllowed(ItemStack stack) {
        return stack != null && ALLOWED_ITEMS.contains(stack.getItem());
    }

    private static Item resolve(String entry) {
        if (entry == null) {
            return null;
        }
        String value = entry.trim();
        if (value.equalsIgnoreCase("satchels:pouch")) {
            return SatchelsItems.pouch;
        }

        int separator = value.indexOf(':');
        if (separator <= 0 || separator >= value.length() - 1) {
            return null;
        }
        return GameRegistry.findItem(value.substring(0, separator), value.substring(separator + 1));
    }
}
