package com.voidsrift.riftflux.baubles;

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

import java.util.HashMap;
import java.util.HashSet;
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
    private static Map<String, Set<String>> compatibleTypes = new HashMap<String, Set<String>>();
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
        // RPGInventory's gem_* family and ordinary Baubles slots are
        // separate families.  Never let a mapping (including an old user
        // config entry) merge them back together.
        if (isGemFamily(target) != isGemFamily(declared)) {
            return false;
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
        if ("quiver".equals(normalize(slotType)) && item instanceof Quiver) {
            return LegendGear.quiverAllowed;
        }
        if (!(item instanceof IBauble)) {
            return false;
        }
        if (player != null && !((IBauble) item).canEquip(stack, player)) {
            return false;
        }

        // RPGInventory accessories belong only to their dedicated gem_* slot
        // family. Do not let generic Baubles compatibility mappings move them
        // into the normal amulet/ring/shield/cape/etc. slots.
        if (item instanceof rpgInventory.item.armor.ItemRpgInvArmor) {
            String[] declaredTypes = getDeclaredTypes(stack);
            for (String declaredType : declaredTypes) {
                if (slotType.equals(declaredType)) {
                    return true;
                }
            }
            return false;
        }

        String[] configuredTypes = getConfiguredItemTypes(stack);
        String[] declaredTypes = configuredTypes == null
                ? getDeclaredTypes(stack) : configuredTypes;
        for (String declaredType : declaredTypes) {
            if (areCompatible(slotType, declaredType)) {
                return true;
            }
        }
        if (configuredTypes != null) {
            for (String configuredType : configuredTypes) {
                if (areCompatible(slotType, configuredType)) {
                    return true;
                }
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
        addTypes(types, declaredTypes);
        addTypes(types, getConfiguredItemTypes(stack));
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
        String itemId = String.valueOf(Item.itemRegistry.getNameForObject(stack.getItem()));
        return BaublesCompat.getConfiguredTypes(itemId);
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
                    if (isGemFamily(type) != isGemFamily(alias)) {
                        continue;
                    }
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

    private static boolean isGemFamily(String type) {
        return type != null && type.startsWith("gem_");
    }

    private static synchronized void ensureMappingsLoaded() {
        String[] config = ModConfig.baubleSlotTypeMappings;
        if (mappingsLoaded && loadedConfig == config) {
            return;
        }

        Map<String, Set<String>> parsed = new HashMap<String, Set<String>>();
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
            aliases = new HashSet<String>();
            mappings.put(from, aliases);
        }
        aliases.add(to);
    }
}
