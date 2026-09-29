package com.voidsrift.riftflux.mobsizes;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.entity.EntityScale;
import com.voidsrift.riftflux.morecreeps.util.ICreepsScalable;
import com.voidsrift.riftflux.util.ConfigResolver;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * "mobsizes": every newly created mob gets a random size between a minimum and a maximum multiple of its normal size.
 * The size is applied through the shared entity scale ({@link EntityScale}), so it scales the hitbox and the model,
 * is saved with the mob and stays until a shrink or grow ray changes it. Mobs read from saved data (chunk loads,
 * dimension changes) keep the size they have.
 */
public final class MobSizes {
    public static final String CATEGORY = MobSizesConfig.CATEGORY;
    private static final Logger LOG = LogManager.getLogger("RiftFlux/MobSizes");

    private static boolean enabled;
    private static float defaultMin;
    private static float defaultMax;
    private static ConfigResolver.CompiledEntityFilter whitelist;
    private static ConfigResolver.CompiledEntityFilter blacklist;
    private static boolean whitelistEmpty;
    private static final List<Rule> RULES = new ArrayList<Rule>();
    /** Resolved range per class; {@link #NO_RESIZE} for excluded classes. Server thread only. */
    private static final Map<Class<?>, Rule> RESOLVED = new IdentityHashMap<Class<?>, Rule>();
    private static final Rule NO_RESIZE = new Rule(null, 1.0F, 1.0F);
    private static boolean registered;
    /** Default Sizes ranges that differ from DefaultMinSize/DefaultMaxSize. */
    private static final Map<String, String> DEFAULT_RANGE_OVERRIDES = new java.util.HashMap<String, String>();

    static {
        // Sea serpents range from slightly small to three times their base size.
        DEFAULT_RANGE_OVERRIDES.put("riftflux.aquaticabyss.serpent", "|0.85|3");
    }

    private MobSizes() {
    }

    /**
     * Compiles the filters from {@link MobSizesConfig} and reads the per-mob size list. Its default lists every RiftFlux mob, which are only known once all entities are
     * registered, so it is read here rather than with the rest of riftflux.cfg.
     */
    public static void postInit() {
        enabled = MobSizesConfig.enabled;
        defaultMin = MobSizesConfig.defaultMin;
        defaultMax = MobSizesConfig.defaultMax;
        whitelistEmpty = MobSizesConfig.whitelist.length == 0;
        whitelist = ConfigResolver.compileEntityFilter(MobSizesConfig.whitelist);
        blacklist = ConfigResolver.compileEntityFilter(MobSizesConfig.blacklist);
        RESOLVED.clear();
        Configuration config = ModConfig.config;
        String[] entries = config.getStringList("Sizes", CATEGORY, defaultSizeEntries(),
                "Per-mob size range: mob|min|max, as multiples of the normal size (mob|size for one fixed size). "
                        + "Examples: Pig|0.5 makes every new pig half size; riftflux.aquaticabyss.serpent|0.7|1.6. "
                        + "Mobs not listed use DefaultMinSize/DefaultMaxSize. Requires restart.");
        RULES.clear();
        for (String raw : entries) {
            Rule rule = Rule.parse(raw);
            if (rule != null) {
                RULES.add(rule);
            }
        }
        if (config.hasChanged()) {
            config.save();
        }
        if (!registered) {
            registered = true;
            MinecraftForge.EVENT_BUS.register(new Events());
        }
    }

    /** Every registered RiftFlux living mob at the default range, sorted by id. */
    private static String[] defaultSizeEntries() {
        TreeSet<String> ids = new TreeSet<String>();
        for (Object key : EntityList.stringToClassMapping.keySet()) {
            Object value = EntityList.stringToClassMapping.get(key);
            if (key instanceof String && ((String) key).startsWith("riftflux.") && value instanceof Class
                    && EntityLiving.class.isAssignableFrom((Class<?>) value)) {
                ids.add((String) key);
            }
        }
        String range = "|" + format(defaultMin) + "|" + format(defaultMax);
        String[] out = new String[ids.size()];
        int i = 0;
        for (String id : ids) {
            String override = DEFAULT_RANGE_OVERRIDES.get(id);
            out[i++] = id + (override != null ? override : range);
        }
        return out;
    }

    private static String format(float value) {
        return value == (int)value ? Integer.toString((int)value) : Float.toString(value);
    }

    private static Rule resolve(EntityLiving entity) {
        Class<?> entityClass = entity.getClass();
        synchronized (RESOLVED) {
            Rule rule = RESOLVED.get(entityClass);
            if (rule == null) {
                rule = compute(entity);
                RESOLVED.put(entityClass, rule);
            }
            return rule;
        }
    }

    private static Rule compute(EntityLiving entity) {
        // Multi-part mobs (the Ender Dragon) keep separate part hitboxes that would not follow the scale.
        if (entity.getParts() != null || !MobSizesConfig.affectBosses && entity instanceof IBossDisplayData
                || blacklist.matches(entity) || !whitelistEmpty && !whitelist.matches(entity)) {
            return NO_RESIZE;
        }
        for (int i = 0; i < RULES.size(); i++) {
            if (RULES.get(i).filter.matches(entity)) {
                return RULES.get(i);
            }
        }
        return new Rule(null, Math.min(defaultMin, defaultMax), Math.max(defaultMin, defaultMax));
    }

    public static final class Events {
        @SubscribeEvent
        public void onEntityJoinWorld(EntityJoinWorldEvent event) {
            Entity entity = event.entity;
            if (!enabled || event.world.isRemote || !(entity instanceof EntityLiving) || !(entity instanceof ICreepsScalable)) {
                return;
            }
            ICreepsScalable scalable = (ICreepsScalable) entity;
            // Only new mobs roll; saved mobs keep theirs, and a scale already set (ray, command) is kept.
            if (scalable.riftflux$wasLoadedFromSave() || scalable.riftflux$getCreepsScale() != 1.0F) {
                return;
            }
            Rule rule = resolve((EntityLiving) entity);
            if (rule == NO_RESIZE) {
                return;
            }
            float size = rule.min + entity.worldObj.rand.nextFloat() * (rule.max - rule.min);
            if (size != 1.0F) {
                EntityScale.set(entity, size);
            }
        }
    }

    private static final class Rule {
        final ConfigResolver.CompiledEntityFilter filter;
        final float min;
        final float max;

        Rule(ConfigResolver.CompiledEntityFilter filter, float min, float max) {
            this.filter = filter;
            this.min = min;
            this.max = max;
        }

        static Rule parse(String raw) {
            String text = raw == null ? "" : raw.trim();
            if (text.isEmpty() || text.startsWith("#")) {
                return null;
            }
            String[] parts = text.split("\\|");
            try {
                float min = Float.parseFloat(parts.length > 1 ? parts[1].trim() : "");
                float max = parts.length > 2 && !parts[2].trim().isEmpty() ? Float.parseFloat(parts[2].trim()) : min;
                if (min <= 0.0F || max <= 0.0F) {
                    LOG.warn("mobsizes.Sizes: sizes must be above 0 in \"{}\"", raw);
                    return null;
                }
                return new Rule(ConfigResolver.compileEntityFilter(new String[]{parts[0].trim()}),
                        Math.min(min, max), Math.max(min, max));
            } catch (NumberFormatException e) {
                LOG.warn("mobsizes.Sizes: expected mob|min|max, got \"{}\"", raw);
                return null;
            }
        }
    }
}
