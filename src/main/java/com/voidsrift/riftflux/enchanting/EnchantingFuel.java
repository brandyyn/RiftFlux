package com.voidsrift.riftflux.enchanting;

import com.voidsrift.riftflux.amethyst.AmethystColor;
import com.voidsrift.riftflux.amethyst.AmethystContent;
import com.voidsrift.riftflux.util.ConfigItemRules;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Fuel accepted by the RiftFlux enchanting table ({@link EnchantingPowerConfig#fuelItems}). Resolved after item
 * registration, at the first table opened after the list changes.
 */
public final class EnchantingFuel {
    private static final Logger LOG = LogManager.getLogger("RiftFluxEnchanting");
    private static final String[] LAPIS = {"minecraft:dye@4"};

    private static String[] resolvedFrom;
    private static ConfigItemRules rules;
    private static ItemStack displayStack;
    private static boolean amethyst;
    private static boolean anyAmethystColor;

    private EnchantingFuel() {
    }

    /** True when the table has no fuel slot (empty fuel list). */
    public static boolean none() {
        ensureResolved();
        return rules == null;
    }

    public static boolean isFuel(ItemStack stack) {
        ensureResolved();
        return rules != null && stack != null && rules.matches(stack);
    }

    /** The fuel shown in the menu tooltip and empty slot, or null without fuel. */
    public static ItemStack displayStack() {
        ensureResolved();
        return displayStack;
    }

    /** The menu texture already draws an amethyst shard in the empty fuel slot. */
    public static boolean texturedFuelIcon() {
        ensureResolved();
        return amethyst;
    }

    public static boolean acceptsAnyAmethystColor() {
        ensureResolved();
        return anyAmethystColor;
    }

    private static void ensureResolved() {
        String[] entries = EnchantingPowerConfig.fuelItems;
        if (entries == resolvedFrom) {
            return;
        }
        resolvedFrom = entries;
        rules = null;
        displayStack = null;
        amethyst = false;
        anyAmethystColor = false;
        if (entries.length == 0) {
            return;
        }
        ConfigItemRules parsed = ConfigItemRules.parse(entries, 1.0D, false, LOG, "FuelItems");
        if (parsed.isEmpty()) {
            LOG.warn("FuelItems: no entry resolved; using lapis lazuli");
            parsed = ConfigItemRules.parse(LAPIS, 1.0D, false, LOG, "FuelItems");
        }
        rules = parsed;
        for (int i = 0; i < parsed.size(); i++) {
            Item item = parsed.item(i);
            if (item != null) {
                int meta = parsed.meta(i);
                boolean riftShard = item == AmethystContent.shard;
                anyAmethystColor = riftShard && meta == ConfigItemRules.ANY_META;
                if (meta == ConfigItemRules.ANY_META) {
                    // Any-colour RiftFlux shards show as natural purple, matching the menu's amethyst icon.
                    meta = riftShard ? AmethystColor.NATURAL : 0;
                }
                displayStack = new ItemStack(item, 1, meta);
                GameRegistry.UniqueIdentifier id = GameRegistry.findUniqueIdentifierFor(item);
                amethyst = riftShard ? AmethystColor.isNatural(meta)
                        : id != null && "etfuturum".equals(id.modId) && "amethyst_shard".equals(id.name);
                break;
            }
        }
        if (displayStack == null) {
            // Only ore entries: show lapis as the representative fuel icon.
            displayStack = new ItemStack(Items.dye, 1, 4);
        }
    }
}
