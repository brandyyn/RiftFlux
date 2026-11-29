package com.voidsrift.riftflux.axolotl;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfigItemRules;
import net.minecraft.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** The axolotl taming items (axolotl.TameItems), resolved on first use. Only read when a player feeds an axolotl. */
public final class AxolotlTaming {
    private static final Logger LOG = LogManager.getLogger("RiftFlux/Axolotl");

    private static ConfigItemRules rules;

    private AxolotlTaming() {
    }

    /** Chance (0-1) that feeding {@code stack} tames an axolotl, or a negative value when it is not a taming item. */
    public static double getTameChance(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return -1.0D;
        }
        if (rules == null) {
            rules = ConfigItemRules.parse(ModConfig.axolotlTameItems, 1.0D, true, LOG, "axolotl.TameItems");
        }
        return rules.valueOf(stack);
    }
}
