package com.voidsrift.riftflux.pets;

import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.registry.GameRegistry;
import gravestone.config.GraveStoneConfig;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Set;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public final class GhostPetTransformationItems {
    private static final Set<Item> ITEMS = new ObjectOpenHashSet<Item>();

    private GhostPetTransformationItems() {
    }

    public static void init() {
        ITEMS.clear();
        String[] configured = GraveStoneConfig.ghostPetTransformationItems;
        if (configured == null) {
            return;
        }
        for (String raw : configured) {
            Item item = resolve(raw);
            if (item != null) {
                ITEMS.add(item);
            } else if (raw != null && !raw.trim().isEmpty()) {
                FMLLog.warning("[RiftFlux] Unknown ghost-pet transformation item: %s", raw);
            }
        }
    }

    public static boolean matches(ItemStack stack) {
        return stack != null && ITEMS.contains(stack.getItem());
    }

    private static Item resolve(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();
        int separator = value.indexOf(':');
        if (separator <= 0 || separator >= value.length() - 1) {
            return null;
        }
        return GameRegistry.findItem(value.substring(0, separator), value.substring(separator + 1));
    }
}
