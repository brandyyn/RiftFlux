package com.voidsrift.riftflux.baubles;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import com.voidsrift.riftflux.ModConfig;
import makamys.satchels.compat.BaublesCompat;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.items.Quiver;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Resolves explicit compatibility between otherwise distinct Baubles slot
 * types.  Slot identity remains separate; this only changes which item types
 * a slot accepts.
 */
public final class BaubleSlotCompatibility {
    private static final String[] NO_TYPES = new String[0];
    private static Map<String, Set<String>> compatibleTypes = new Object2ObjectOpenHashMap<String, Set<String>>();
    private static String[] loadedConfig;
    private static boolean mappingsLoaded;

    private BaubleSlotCompatibility() {
    }

    /** Returns true when an item declared for {@code declaredType} may enter {@code slotType}. */
    public static boolean areCompatible(String slotType, String declaredType) {
        String target = normalize(slotType);
        String declared = normalize(declaredType);
        if (target.isEmpty() || declared.isEmpty()) {
            return false;
        }
        if (target.equals(declared)) {
            return true;
        }
        // Baubles' legacy UNIVERSAL type remains native behavior only when no
        // explicit item mapping replaces it.
        if ("universal".equals(declared)) {
            return true;
        }
        ensureMappingsLoaded();
        return expandTypes(new String[]{target}).contains(declared);
    }

    /**
     * Validates a stack against a slot while honoring both native Baubles
     * types and the configured cross-type mappings.
     */
    public static boolean isItemValidForSlot(ItemStack stack, EntityLivingBase player, String slotType) {
        if (stack == null || stack.getItem() == null || normalize(slotType).isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        if (!(item instanceof IBauble)) {
            return false;
        }
        if (player != null && !((IBauble) item).canEquip(stack, player)) {
            return false;
        }

        String normalizedSlotType = normalize(slotType);
        String[] configuredTypes = getConfiguredItemTypes(stack);
        // An item-specific mapping is authoritative. Do this before native
        // Baubles restrictions so a mapped external item can deliberately
        // move from (for example) amulet to gem_ring/quiver. An empty
        // mapping therefore intentionally disables the item everywhere.
        if (configuredTypes != null) {
            for (String configuredType : configuredTypes) {
                if (areCompatible(normalizedSlotType, configuredType)) {
                    return true;
                }
            }
            return false;
        }

        // Preserve the native LegendGear quiver gate only when no explicit
        // item mapping replaces it.
        if ("quiver".equals(normalizedSlotType) && item instanceof Quiver) {
            return LegendGear.quiverAllowed;
        }

        String[] declaredTypes = getDeclaredTypes(stack);
        for (String declaredType : declaredTypes) {
            if (areCompatible(normalizedSlotType, declaredType)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adds configured item-specific types and cross-compatible aliases to an
     * item's declared type list for tooltips and Baubles Expanded callers.
     */
    public static String[] getCompatibleTypes(ItemStack stack, String[] declaredTypes) {
        LinkedHashSet<String> types = new LinkedHashSet<String>();
        String[] configuredTypes = getConfiguredItemTypes(stack);
        addTypes(types, configuredTypes == null ? declaredTypes : configuredTypes);
        return expandTypes(types.toArray(new String[types.size()])).toArray(
                new String[types.size()]
        );
    }

    /** Expands a declared type list using only slot-type compatibility rules. */
    public static String[] expandCompatibleTypes(String[] declaredTypes) {
        return expandTypes(declaredTypes).toArray(new String[declaredTypes == null ? 0 : declaredTypes.length]);
    }

    private static String[] getDeclaredTypes(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof IBaubleExpanded) {
            String[] types = ((IBaubleExpanded) item).getBaubleTypes(stack);
            return types == null ? NO_TYPES : types;
        }
        if (item instanceof IBauble) {
            BaubleType legacyType = ((IBauble) item).getBaubleType(stack);
            String type = BaubleExpandedSlots.getTypeFromBaubleType(legacyType);
            return type == null || type.isEmpty() ? NO_TYPES : new String[]{type};
        }
        return NO_TYPES;
    }

    private static String[] getConfiguredItemTypes(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return null;
        }
        return BaublesCompat.getConfiguredTypes(stack);
    }

    private static Set<String> expandTypes(String[] types) {
        ensureMappingsLoaded();
        LinkedHashSet<String> expanded = new LinkedHashSet<String>();
        addTypes(expanded, types);
        boolean changed = true;
        while (changed) {
            changed = false;
            String[] snapshot = expanded.toArray(new String[expanded.size()]);
            for (String type : snapshot) {
                Set<String> aliases = compatibleTypes.get(type);
                if (aliases == null) {
                    continue;
                }
                for (String alias : aliases) {
                    if (expanded.add(alias)) {
                        changed = true;
                    }
                }
            }
        }
        return expanded;
    }

    private static void addTypes(Set<String> target, String[] types) {
        if (types == null) {
            return;
        }
        for (String type : types) {
            String normalized = normalize(type);
            if (!normalized.isEmpty()) {
                target.add(normalized);
            }
        }
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private static synchronized void ensureMappingsLoaded() {
        String[] config = ModConfig.baubleSlotTypeMappings;
        if (mappingsLoaded && loadedConfig == config) {
            return;
        }

        Map<String, Set<String>> parsed = new Object2ObjectOpenHashMap<String, Set<String>>();
        if (config != null) {
            for (String entry : config) {
                if (entry == null) {
                    continue;
                }
                int equals = entry.indexOf('=');
                if (equals <= 0) {
                    continue;
                }
                String anchor = normalize(entry.substring(0, equals));
                if (anchor.isEmpty()) {
                    continue;
                }
                String[] aliases = entry.substring(equals + 1).split(",");
                for (String rawAlias : aliases) {
                    String alias = normalize(rawAlias);
                    if (alias.isEmpty() || anchor.equals(alias)) {
                        continue;
                    }
                    addMapping(parsed, anchor, alias);
                    addMapping(parsed, alias, anchor);
                }
            }
        }
        compatibleTypes = parsed;
        loadedConfig = config;
        mappingsLoaded = true;
    }

    private static void addMapping(Map<String, Set<String>> mappings, String from, String to) {
        Set<String> aliases = mappings.get(from);
        if (aliases == null) {
            aliases = new ObjectOpenHashSet<String>();
            mappings.put(from, aliases);
        }
        aliases.add(to);
    }
}
