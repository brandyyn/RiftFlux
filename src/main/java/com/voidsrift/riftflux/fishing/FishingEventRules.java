package com.voidsrift.riftflux.fishing;

import com.voidsrift.riftflux.server.CelestialFogEventServerEvents;
import cpw.mods.fml.common.FMLLog;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Random;
import net.minecraft.world.World;

/**
 * Server-side fishing modifiers for time, weather, fog, mist, and celestial events.
 * Rules are parsed once from config and are allocation-free during fishing ticks.
 */
public final class FishingEventRules {
    private static final int DAY = 1;
    private static final int NIGHT = 1 << 1;
    private static final int RAIN = 1 << 2;
    private static final int THUNDER = 1 << 3;
    private static final int WEATHER = 1 << 4;
    private static final int DAY_FOG = 1 << 5;
    private static final int NIGHT_FOG = 1 << 6;
    private static final int WEATHER_FOG = 1 << 7;
    private static final int FOG = 1 << 8;
    private static final int DAY_MIST = 1 << 9;
    private static final int NIGHT_MIST = 1 << 10;
    private static final int MIST = 1 << 11;
    private static final int SUN_EVENT = 1 << 12;
    private static final int MOON_EVENT = 1 << 13;
    private static final int SPECIAL_EVENTS = RAIN | THUNDER | WEATHER | DAY_FOG | NIGHT_FOG
            | WEATHER_FOG | FOG | DAY_MIST | NIGHT_MIST | MIST | SUN_EVENT | MOON_EVENT;

    private static Rule[] rules = new Rule[0];

    private FishingEventRules() {
    }

    public static void configure(String[] definitions) {
        ArrayList<Rule> parsed = new ArrayList<Rule>();
        if (definitions != null) {
            for (String definition : definitions) {
                Rule rule = Rule.parse(definition);
                if (rule != null) {
                    parsed.add(rule);
                }
            }
        }
        rules = parsed.toArray(new Rule[parsed.size()]);
    }

    /** Returns the current server-authoritative condition mask for a world. */
    public static int getActiveEventMask(World world) {
        if (world == null) {
            return 0;
        }

        int mask = Math.floorMod(world.getWorldTime(), 24000L) < 12000L ? DAY : NIGHT;
        if (world.isRaining()) {
            mask |= RAIN | WEATHER;
        }
        if (world.isThundering()) {
            mask |= THUNDER | WEATHER;
        }

        int celestialFlags = CelestialFogEventServerEvents.getActiveEventFlags(world);
        if ((celestialFlags & 1) != 0) {
            mask |= DAY_FOG | FOG;
        }
        if ((celestialFlags & 2) != 0) {
            mask |= NIGHT_FOG | FOG;
        }
        if ((celestialFlags & 4) != 0) {
            mask |= WEATHER_FOG | FOG | WEATHER;
        }
        if ((celestialFlags & 8) != 0) {
            mask |= DAY_MIST | MIST;
        }
        if ((celestialFlags & 16) != 0) {
            mask |= NIGHT_MIST | MIST;
        }
        if ((celestialFlags & 32) != 0) {
            mask |= SUN_EVENT;
        }
        if ((celestialFlags & 64) != 0) {
            mask |= MOON_EVENT;
        }
        return mask;
    }

    public static int getShadowCount(int activeMask, int baseCount) {
        int configuredShadowCount = 0;
        for (Rule rule : rules) {
            if (rule.matches(activeMask)) {
                configuredShadowCount = Math.max(configuredShadowCount, rule.shadowCount);
            }
        }
        return configuredShadowCount > 0
                ? configuredShadowCount
                : Math.max(1, Math.min(64, baseCount));
    }

    /** Rolls the number of rewards produced by one caught shadow. */
    public static int getLootRollCount(int activeMask, Random random) {
        float multiplier = 1.0F;
        for (Rule rule : rules) {
            if (rule.matches(activeMask)) {
                multiplier *= rule.lootMultiplier;
                if (multiplier >= 64.0F) {
                    multiplier = 64.0F;
                    break;
                }
            }
        }
        if (multiplier <= 0.0F) {
            return 0;
        }
        int wholeRolls = (int) Math.floor(multiplier);
        if (random != null && multiplier - wholeRolls > 0.0F
                && random.nextFloat() < multiplier - wholeRolls) {
            wholeRolls++;
        }
        return Math.max(1, Math.min(64, wholeRolls));
    }

    private static final class Rule {
        private final int event;
        private final float lootMultiplier;
        private final int shadowCount;

        private Rule(int event, float lootMultiplier, int shadowCount) {
            this.event = event;
            this.lootMultiplier = lootMultiplier;
            this.shadowCount = shadowCount;
        }

        private static Rule parse(String definition) {
            if (definition == null || definition.trim().isEmpty()) {
                return null;
            }
            String[] fields = definition.split("\\|", -1);
            if (fields.length < 3) {
                FMLLog.warning("[RiftFlux] Ignoring invalid fishing event rule: %s", definition);
                return null;
            }

            int event = parseEvent(fields[0]);
            if (event == 0) {
                FMLLog.warning("[RiftFlux] Unknown fishing event in rule: %s", definition);
                return null;
            }

            float multiplier;
            int shadowCount;
            try {
                multiplier = Float.parseFloat(fields[1].trim());
                shadowCount = Integer.parseInt(fields[2].trim());
            } catch (NumberFormatException exception) {
                FMLLog.warning("[RiftFlux] Ignoring invalid fishing event rule: %s", definition);
                return null;
            }
            if (Float.isNaN(multiplier) || Float.isInfinite(multiplier)
                    || multiplier < 0.0F || multiplier > 64.0F) {
                FMLLog.warning("[RiftFlux] Fishing event loot multiplier must be between 0 and 64: %s", definition);
                return null;
            }
            if (shadowCount < -1 || shadowCount > 64) {
                FMLLog.warning("[RiftFlux] Fishing event shadow count must be -1 or between 1 and 64: %s", definition);
                return null;
            }
            return new Rule(event, multiplier, shadowCount);
        }

        private static int parseEvent(String value) {
            String event = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
            if (event.equals("normal")) return 1 << 30;
            if (event.equals("day")) return DAY;
            if (event.equals("night")) return NIGHT;
            if (event.equals("rain")) return RAIN;
            if (event.equals("thunder")) return THUNDER;
            if (event.equals("weather")) return WEATHER;
            if (event.equals("day_fog") || event.equals("dayfog")) return DAY_FOG;
            if (event.equals("night_fog") || event.equals("nightfog")) return NIGHT_FOG;
            if (event.equals("weather_fog") || event.equals("weatherfog")) return WEATHER_FOG;
            if (event.equals("fog")) return FOG;
            if (event.equals("day_mist") || event.equals("daymist")) return DAY_MIST;
            if (event.equals("night_mist") || event.equals("nightmist")) return NIGHT_MIST;
            if (event.equals("mist")) return MIST;
            if (event.equals("sun_event") || event.equals("sunevent") || event.equals("sun")) return SUN_EVENT;
            if (event.equals("moon_event") || event.equals("moonevent") || event.equals("moon")) return MOON_EVENT;
            return 0;
        }

        private boolean matches(int activeMask) {
            if (this.event == (1 << 30)) {
                return (activeMask & SPECIAL_EVENTS) == 0;
            }
            return (activeMask & this.event) != 0;
        }
    }
}
