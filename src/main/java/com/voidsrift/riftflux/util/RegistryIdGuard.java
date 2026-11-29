package com.voidsrift.riftflux.util;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.ICrashCallable;
import net.minecraft.potion.Potion;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * Reports configured registry-ID failures in the Forge crash report and
 * provides strict checks for registries that use numeric IDs. Checks use the
 * live Minecraft tables only; no specific ID-extension mod is detected or
 * required, so any extender that expands those tables before registration is
 * supported automatically.
 */
public final class RegistryIdGuard {
    private static volatile String lastConflict;
    private static volatile boolean crashReportCallableInstalled;

    private RegistryIdGuard() {
    }

    public static void installCrashReportCallable() {
        if (crashReportCallableInstalled) {
            return;
        }

        FMLCommonHandler.instance().registerCrashCallable(new ICrashCallable() {
            @Override
            public String call() {
                String conflict = lastConflict;
                return conflict == null
                        ? "No RiftFlux configured registry-ID conflict was detected before the failure."
                        : conflict;
            }

            @Override
            public String getLabel() {
                return "RiftFlux registry ID check";
            }
        });
        crashReportCallableInstalled = true;
    }

    public static IllegalStateException conflict(String message) {
        lastConflict = message;
        installCrashReportCallable();
        return new IllegalStateException(message);
    }

    /** Keeps the original failure visible when FML's throwable logger fails itself. */
    public static String prependConflict(String causeStackTrace) {
        String conflict = lastConflict;
        if (conflict == null) {
            return causeStackTrace;
        }
        return "RiftFlux registry ID failure: " + conflict
                + "\n\nReported exception (may be secondary to the registry failure):\n"
                + causeStackTrace;
    }

    public static void requireFreePotionId(int id, String displayName, String configKey) {
        if (id < 0 || id >= Potion.potionTypes.length) {
            throw conflict("Invalid potion ID for " + displayName + ": " + id
                    + " (config: " + configKey + "). Valid range is 0-"
                    + (Potion.potionTypes.length - 1) + ". Set the configured ID to a valid value.");
        }

        Potion existing = Potion.potionTypes[id];
        if (existing != null) {
            throw conflict("Potion ID conflict for " + displayName + ": id " + id
                    + " (config: " + configKey + ") is already used by "
                    + existing.getClass().getName() + ". Potion table size: "
                    + Potion.potionTypes.length + ". Set the configured ID to a free value.");
        }
    }

    public static void requireFreeBiomeId(int id, String displayName, String configKey) {
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        if (biomes == null || biomes.length == 0) {
            throw conflict("Unable to register " + displayName + ": the biome registry is unavailable."
                    + " Configured ID: " + id + " (config: " + configKey + ").");
        }
        if (id < 0 || id >= biomes.length) {
            throw conflict("Invalid biome ID for " + displayName + ": " + id
                    + " (config: " + configKey + "). Valid range is 0-"
                    + (biomes.length - 1) + ". Set the configured ID to a valid value.");
        }

        BiomeGenBase existing = biomes[id];
        if (existing != null) {
            String biomeName = existing.biomeName == null ? "unknown biome" : existing.biomeName;
            throw conflict("Biome ID conflict for " + displayName + ": id " + id
                    + " (config: " + configKey + ") is already used by "
                    + existing.getClass().getName() + " (name: " + biomeName + "). Biome table size: "
                    + biomes.length + ". Set the configured ID to a free value.");
        }
    }
}
