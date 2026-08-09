package com.attributestudios.wolfarmor;

import com.voidsrift.riftflux.ModConfig;

/**
 * Compatibility facade retained for Wolf Armor's original item/resource namespace.
 * Configuration is owned by RiftFlux; this is not a standalone FML mod.
 */
public final class WolfArmorMod {
    public static final String MOD_ID = "wolfarmor";

    private static final ConfigurationView CONFIGURATION = new ConfigurationView();

    private WolfArmorMod() {
    }

    public static ConfigurationView getConfiguration() {
        return CONFIGURATION;
    }

    public static final class ConfigurationView {
        public boolean getIsWolfArmorRenderEnabled() {
            return ModConfig.wolfArmourStorageRenderArmor;
        }

        public boolean getIsWolfChestRenderEnabled() {
            return ModConfig.wolfArmourStorageRenderChest;
        }

        public boolean getIsWolfArmorDisplayEnabled() {
            return ModConfig.wolfArmourStorageDisplayArmor;
        }

        public boolean getIsWolfHealthDisplayEnabled() {
            return ModConfig.wolfArmourStorageDisplayHealth;
        }
    }
}
