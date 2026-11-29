package com.voidsrift.riftflux.minecart;

import com.voidsrift.riftflux.minecart.entity.EntityMechanicalMinecart;
import com.voidsrift.riftflux.minecart.entity.EntityRollerCart;
import com.voidsrift.riftflux.minecart.entity.EntityWoodenMinecart;
import it.unimi.dsi.fastutil.objects.Reference2FloatOpenHashMap;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraftforge.common.config.Configuration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Per-cart speed multipliers. Every registered minecart entity, modded ones included, gets its own entry in the
 * {@value #CATEGORY} config category once entities are registered, so each can be tuned. Resolved once per class;
 * carts cache the result, so the per-tick cost is a field read.
 */
public final class MinecartSpeeds {
    public static final String CATEGORY = "minecart_speeds";
    private static final float SPECTRAL_DEFAULT = 0.33F;
    private static final float MECHANICAL_DEFAULT = 0.66F;
    private static final Reference2FloatOpenHashMap<Class<?>> CONFIGURED = new Reference2FloatOpenHashMap<Class<?>>();
    private static final Reference2FloatOpenHashMap<Class<?>> RESOLVED = new Reference2FloatOpenHashMap<Class<?>>();

    static {
        CONFIGURED.defaultReturnValue(Float.NaN);
        RESOLVED.defaultReturnValue(Float.NaN);
    }

    private MinecartSpeeds() {
    }

    /** Reads (and adds any missing) per-cart entries; call after every mod registered its entities. */
    @SuppressWarnings("unchecked")
    public static synchronized void loadConfig(Configuration config) {
        CONFIGURED.clear();
        RESOLVED.clear();
        config.addCustomCategoryComment(CATEGORY, "Top speed of each kind of minecart, as a multiplier on minecart.MaxSpeed x minecart.GlobalSpeedMultiplier. "
                + "Every registered cart is listed, including modded ones; carts added by mods later appear here after the next launch. "
                + "A cart without its own entry uses the entry of the cart it is based on.");
        List<String> names = new ArrayList<String>();
        for (Map.Entry<Class<?>, String> entry : ((Map<Class<?>, String>) EntityList.classToStringMapping).entrySet()) {
            // The Rail Roller's cart never moves on its own; RailRollerSpeed sets the roller's speed.
            if (EntityMinecart.class.isAssignableFrom(entry.getKey()) && !EntityRollerCart.class.isAssignableFrom(entry.getKey())) {
                names.add(entry.getValue());
            }
        }
        Collections.sort(names);
        for (String name : names) {
            Class<?> cartClass = (Class<?>) EntityList.stringToClassMapping.get(name);
            float multiplier = config.getFloat(name, CATEGORY, defaultFor(cartClass), 0.01F, 16.0F, "");
            CONFIGURED.put(cartClass, multiplier);
        }
        if (config.hasChanged()) {
            config.save();
        }
    }

    private static float defaultFor(Class<?> cartClass) {
        if (EntityWoodenMinecart.class.isAssignableFrom(cartClass)) {
            return SPECTRAL_DEFAULT;
        }
        if (EntityMechanicalMinecart.class.isAssignableFrom(cartClass)) {
            return MECHANICAL_DEFAULT;
        }
        return 1.0F;
    }

    /** Speed multiplier of a cart class on top of MaxSpeed: GlobalSpeedMultiplier times its minecart_speeds entry. */
    public static synchronized float forClass(Class<?> cartClass) {
        float cached = RESOLVED.getFloat(cartClass);
        if (!Float.isNaN(cached)) {
            return cached;
        }
        float resolved = 1.0F;
        for (Class<?> c = cartClass; c != null && EntityMinecart.class.isAssignableFrom(c); c = c.getSuperclass()) {
            float configured = CONFIGURED.getFloat(c);
            if (!Float.isNaN(configured)) {
                resolved = configured;
                break;
            }
        }
        resolved *= MinecartConfig.globalSpeedMultiplier;
        RESOLVED.put(cartClass, resolved);
        return resolved;
    }

    /** Top speed of a cart class on rails, in blocks per second. */
    public static float blocksPerSecond(Class<?> cartClass) {
        return MinecartConfig.speedTweaks() ? MinecartConfig.maxSpeed * forClass(cartClass) : 8.0F;
    }
}
