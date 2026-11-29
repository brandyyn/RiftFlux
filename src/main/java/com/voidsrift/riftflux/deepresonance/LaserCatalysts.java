package com.voidsrift.riftflux.deepresonance;

import cpw.mods.fml.common.registry.GameData;
import java.util.IdentityHashMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Infusing laser catalysts from config, resolved once at init into an item-identity map. */
public final class LaserCatalysts {
    private static final Logger LOG = LogManager.getLogger("RiftFlux/DeepResonance");
    public static final int BLUE = 1;
    public static final int RED = 2;
    public static final int GREEN = 3;
    public static final int YELLOW = 4;

    private static final IdentityHashMap<Item, Bonus> BONUSES = new IdentityHashMap<Item, Bonus>();

    private LaserCatalysts() {
    }

    public static Bonus get(ItemStack stack) {
        return stack == null ? null : BONUSES.get(stack.getItem());
    }

    static void load() {
        BONUSES.clear();
        for (String entry : DeepResonanceConfig.laserBonuses) {
            String[] parts = entry.trim().split("\\|");
            if (parts.length != 5) {
                LOG.warn("Ignoring malformed laser catalyst entry '{}'", entry);
                continue;
            }
            Item item = GameData.getItemRegistry().getObject(parts[0].trim());
            int color = color(parts[1].trim());
            Modifier purity = Modifier.parse(parts[2]);
            Modifier strength = Modifier.parse(parts[3]);
            Modifier efficiency = Modifier.parse(parts[4]);
            if (item == null || color == 0 || purity == null || strength == null || efficiency == null) {
                LOG.warn("Ignoring laser catalyst entry '{}': unknown item, beam or bonus", entry);
                continue;
            }
            BONUSES.put(item, new Bonus(color, purity, strength, efficiency));
        }
    }

    private static int color(String name) {
        if ("blue".equalsIgnoreCase(name)) {
            return BLUE;
        }
        if ("red".equalsIgnoreCase(name)) {
            return RED;
        }
        if ("green".equalsIgnoreCase(name)) {
            return GREEN;
        }
        return "yellow".equalsIgnoreCase(name) ? YELLOW : 0;
    }

    public static final class Bonus {
        public final int color;
        public final Modifier purity;
        public final Modifier strength;
        public final Modifier efficiency;

        Bonus(int color, Modifier purity, Modifier strength, Modifier efficiency) {
            this.color = color;
            this.purity = purity;
            this.strength = strength;
            this.efficiency = efficiency;
        }
    }

    public static final class Modifier {
        public final float bonus;
        public final float limit;

        Modifier(float bonus, float limit) {
            this.bonus = bonus;
            this.limit = limit;
        }

        static Modifier parse(String text) {
            String[] split = text.trim().split(":");
            if (split.length != 2) {
                return null;
            }
            try {
                return new Modifier(Float.parseFloat(split[0].trim()), Float.parseFloat(split[1].trim()));
            } catch (NumberFormatException e) {
                return null;
            }
        }

        /** Adds the bonus, capped at (or floored to) the quality-scaled limit, never moving past it. */
        public float modify(float value, float quality) {
            if (bonus == 0.0F) {
                return value;
            }
            float add = bonus / 100.0F;
            float cap = limit / 100.0F * quality;
            if (bonus > 0.0F) {
                if (value + add > cap) {
                    add = Math.max(0.0F, cap - value);
                }
            } else if (value + add < cap) {
                add = Math.min(0.0F, cap - value);
            }
            return value + add;
        }
    }
}
