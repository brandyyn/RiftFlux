package com.voidsrift.riftflux.util;

import net.minecraft.enchantment.Enchantment;

public final class EnchantmentIdGuard {
    private EnchantmentIdGuard() {
    }

    /**
     * Registers a Forge crash-report field before any RiftFlux content is
     * initialized. The normal FML logger can fail while reporting the
     * original throwable, so the conflict text must be available directly to
     * CrashReport as well.
     */
    public static void installCrashReportCallable() {
        RegistryIdGuard.installCrashReportCallable();
    }

    public static void requireFree(int id, String displayName, String configKey) {
        String conflict = describeConflict(id, displayName, configKey);
        if (conflict != null) {
            throw RegistryIdGuard.conflict(conflict);
        }
    }

    public static String describeConflict(int id, String displayName, String configKey) {
        if (id < 0 || id >= Enchantment.enchantmentsList.length) {
            return "Invalid enchantment ID for " + displayName + ": " + id
                    + " (config: " + configKey + "). Valid range is 0-"
                    + (Enchantment.enchantmentsList.length - 1) + ".";
        }

        Enchantment existing = Enchantment.enchantmentsList[id];
        if (existing == null) {
            return null;
        }

        return "Enchantment ID conflict for " + displayName + ": id " + id
                + " (config: " + configKey + ") is already used by "
                + describeEnchantment(existing) + ". Enchantment table size: "
                + Enchantment.enchantmentsList.length + ". Set the configured ID to a free value.";
    }

    private static String describeEnchantment(Enchantment enchantment) {
        StringBuilder result = new StringBuilder(enchantment.getClass().getName());
        String name = getEnchantmentName(enchantment);
        if (name != null && name.length() > 0) {
            result.append(" (name: ").append(name).append(")");
        }
        return result.toString();
    }

    private static String getEnchantmentName(Enchantment enchantment) {
        try {
            return enchantment.getName();
        } catch (Throwable ignored) {
            return null;
        }
    }

}
