package com.voidsrift.riftflux.drawncarts.entity;

import com.voidsrift.riftflux.drawncarts.DrawnCartsConfig;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Which entities may pull one cart type. Built from {@link DrawnCartsConfig.CartSettings#pullAnimals} in postInit,
 * after every mod registered its entities; the names are bounded config, so they are matched once here and never at
 * attach time.
 */
public final class PullRules {
    public static final PullRules SUPPLY_CART = new PullRules(DrawnCartsConfig.supplyCart);
    public static final PullRules ANIMAL_CART = new PullRules(DrawnCartsConfig.animalCart);
    public static final PullRules PLOW = new PullRules(DrawnCartsConfig.plow);

    public final DrawnCartsConfig.CartSettings settings;
    private final ReferenceOpenHashSet<Class<?>> classes = new ReferenceOpenHashSet<Class<?>>();
    private boolean defaults = true;
    private boolean players;

    private PullRules(DrawnCartsConfig.CartSettings settings) {
        this.settings = settings;
    }

    public static void resolveAll() {
        SUPPLY_CART.resolve();
        ANIMAL_CART.resolve();
        PLOW.resolve();
    }

    @SuppressWarnings("unchecked")
    private void resolve() {
        classes.clear();
        players = false;
        defaults = settings.pullAnimals.length == 0;
        Map<String, Class<?>> byName = (Map<String, Class<?>>) EntityList.stringToClassMapping;
        for (String raw : settings.pullAnimals) {
            String name = raw == null ? "" : raw.trim();
            if (name.isEmpty()) {
                continue;
            }
            if ("player".equalsIgnoreCase(name)) {
                players = true;
                continue;
            }
            Class<?> exact = byName.get(name);
            if (exact != null) {
                classes.add(exact);
                continue;
            }
            for (Map.Entry<String, Class<?>> entry : byName.entrySet()) {
                if (entry.getKey().equalsIgnoreCase(name)) {
                    classes.add(entry.getValue());
                }
            }
        }
    }

    /**
     * The configured list, or by default players and every mob. Unlike the original, no saddle or taming is required
     * (a saddle is still what lets a rider steer a horse).
     */
    public boolean canPull(Entity entity) {
        if (defaults) {
            return entity instanceof EntityPlayer || entity instanceof EntityLiving;
        }
        return entity instanceof EntityPlayer ? players : classes.contains(entity.getClass());
    }
}
