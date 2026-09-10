package com.voidsrift.riftflux.offlawn;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfiguredPotionEffectHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class OffLawnSunflowerAuraHandler {
    private static final int MIN_REFRESH_TICKS = 10;
    private static final int MAX_REFRESH_TICKS = 40;
    private static final AuraConfig BRIGHT_CONFIG = new AuraConfig();
    private static final AuraConfig DIM_CONFIG = new AuraConfig();

    public static int getRefreshIntervalTicks(boolean bright) {
        AuraConfig config = getConfig(bright);
        int shortestDuration = config.shortestEffectDuration;
        if (bright && ModConfig.offLawnBrightSunflowerSpeedBoostEnabled
                && ModConfig.offLawnBrightSunflowerSpeedBoostPercent > 0.0F) {
            shortestDuration = Math.min(shortestDuration,
                    ModConfig.offLawnBrightSunflowerSpeedBoostDurationSeconds * 20);
        }
        if (shortestDuration == Integer.MAX_VALUE) {
            return 0;
        }
        return Math.max(MIN_REFRESH_TICKS, Math.min(MAX_REFRESH_TICKS, shortestDuration / 2));
    }

    public static void refreshAura(World world, int x, int y, int z, boolean bright) {
        if (world == null || world.isRemote) {
            return;
        }

        boolean auraEnabled = bright
                ? ModConfig.offLawnBrightSunflowerAuraEnabled
                : ModConfig.offLawnSunflowerAuraEnabled;
        float auraRadius = bright
                ? ModConfig.offLawnBrightSunflowerAuraRadius
                : ModConfig.offLawnSunflowerAuraRadius;
        List<EffectSpec> effects = getConfig(bright).effects;

        boolean speedEnabled = bright
                && ModConfig.offLawnBrightSunflowerSpeedBoostEnabled
                && ModConfig.offLawnBrightSunflowerSpeedBoostPercent > 0.0F;
        float speedRadius = speedEnabled ? ModConfig.offLawnBrightSunflowerSpeedBoostRadius : 0.0F;
        float maxRadius = Math.max(effects.isEmpty() ? 0.0F : auraRadius, speedRadius);
        if (maxRadius <= 0.0F) {
            return;
        }

        double centerX = x + 0.5D;
        double centerY = y + 1.0D;
        double centerZ = z + 0.5D;
        AxisAlignedBB bounds = AxisAlignedBB.getBoundingBox(
                centerX - maxRadius, centerY - maxRadius, centerZ - maxRadius,
                centerX + maxRadius, centerY + maxRadius, centerZ + maxRadius);
        List<EntityPlayer> players = world.getEntitiesWithinAABB(EntityPlayer.class, bounds);
        double auraRadiusSq = (double) auraRadius * auraRadius;
        double speedRadiusSq = (double) speedRadius * speedRadius;

        for (EntityPlayer player : players) {
            if (player == null || !player.isEntityAlive()) {
                continue;
            }
            double dx = player.posX - centerX;
            double dy = player.posY + player.height * 0.5D - centerY;
            double dz = player.posZ - centerZ;
            double distanceSq = dx * dx + dy * dy + dz * dz;
            if (!effects.isEmpty() && distanceSq <= auraRadiusSq) {
                applyPotionEffects(player, effects);
            }
            if (speedEnabled && distanceSq <= speedRadiusSq) {
                refreshHappyEffect(player, ModConfig.offLawnBrightSunflowerSpeedBoostDurationSeconds * 20);
            }
        }
    }

    private static void refreshHappyEffect(EntityPlayer player, int durationTicks) {
        Potion happy = OffLawnPotions.happy;
        if (happy == null) {
            return;
        }
        int safeDuration = Math.max(20, durationTicks);
        PotionEffect active = player.getActivePotionEffect(happy);
        if (active != null && active.getDuration() > Math.min(safeDuration - 1, MAX_REFRESH_TICKS)) {
            return;
        }
        player.addPotionEffect(new PotionEffect(happy.id, safeDuration, 0, true));
    }

    private static void applyPotionEffects(EntityPlayer player, List<EffectSpec> effects) {
        for (EffectSpec effect : effects) {
            int safeDuration = Math.max(1, effect.duration);
            Potion potion = Potion.potionTypes[effect.potionId];
            PotionEffect active = player.getActivePotionEffect(potion);
            if (active != null && active.getAmplifier() == effect.amplifier
                    && active.getDuration() > Math.min(safeDuration - 1, MAX_REFRESH_TICKS)) {
                continue;
            }
            player.addPotionEffect(new PotionEffect(
                    effect.potionId,
                    safeDuration,
                    effect.amplifier,
                    true
            ));
        }
    }

    private static AuraConfig getConfig(boolean bright) {
        AuraConfig config = bright ? BRIGHT_CONFIG : DIM_CONFIG;
        String[] entries = bright
                ? ModConfig.offLawnBrightSunflowerAuraEffects
                : ModConfig.offLawnSunflowerAuraEffects;
        boolean enabled = bright
                ? ModConfig.offLawnBrightSunflowerAuraEnabled
                : ModConfig.offLawnSunflowerAuraEnabled;
        int hash = entriesHash(entries);
        if (config.entries != entries || config.entriesHash != hash || config.enabled != enabled) {
            config.entries = entries;
            config.entriesHash = hash;
            config.enabled = enabled;
            if (!enabled || entries == null || entries.length == 0) {
                config.effects = Collections.emptyList();
                config.shortestEffectDuration = Integer.MAX_VALUE;
                return config;
            }

            List<PotionEffect> parsed = ConfiguredPotionEffectHelper.parseEffects(entries);
            if (parsed.isEmpty()) {
                config.effects = Collections.emptyList();
                config.shortestEffectDuration = Integer.MAX_VALUE;
                return config;
            }

            ArrayList<EffectSpec> specs = new ArrayList<EffectSpec>(parsed.size());
            int shortest = Integer.MAX_VALUE;
            for (PotionEffect effect : parsed) {
                EffectSpec spec = new EffectSpec(
                        effect.getPotionID(),
                        effect.getDuration(),
                        effect.getAmplifier()
                );
                specs.add(spec);
                shortest = Math.min(shortest, spec.duration);
            }
            config.effects = Collections.unmodifiableList(specs);
            config.shortestEffectDuration = shortest;
        }
        return config;
    }

    private static int entriesHash(String[] entries) {
        int hash = 1;
        if (entries != null) {
            for (String entry : entries) {
                hash = 31 * hash + (entry == null ? 0 : entry.hashCode());
            }
        }
        return hash;
    }

    private static final class AuraConfig {
        private String[] entries;
        private int entriesHash;
        private boolean enabled;
        private List<EffectSpec> effects = Collections.emptyList();
        private int shortestEffectDuration = Integer.MAX_VALUE;
    }

    private static final class EffectSpec {
        private final int potionId;
        private final int duration;
        private final int amplifier;

        private EffectSpec(int potionId, int duration, int amplifier) {
            this.potionId = potionId;
            this.duration = duration;
            this.amplifier = amplifier;
        }
    }
}
