package com.voidsrift.riftflux.drops;

import com.voidsrift.riftflux.util.ConfigResolver;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Kill-condition drop rules. Parsed once in postInit after items are registered, and registered
 * only when EnableConditionalDrops has at least one valid rule. Each victim class resolves its
 * applicable rules once; deaths of unaffected mobs cost a single ClassValue lookup.
 */
public final class ConditionalDrops {
    private static final Logger LOG = LogManager.getLogger("RiftFlux/ConditionalDrops");
    // Numeric so the build's source copy cannot re-encode the formatting character.
    private static final char SECTION_SIGN = (char) 167;

    private static final class VictimRules {
        static final VictimRules NONE = new VictimRules(
                new ConditionalDropRule[0], new ConditionalDropRule[0], new ConditionalDropRule[0]);

        /** only, deny and replace rules, in config order. */
        final ConditionalDropRule[] filters;
        final ConditionalDropRule[] adds;
        final ConditionalDropRule[] xp;

        VictimRules(ConditionalDropRule[] filters, ConditionalDropRule[] adds, ConditionalDropRule[] xp) {
            this.filters = filters;
            this.adds = adds;
            this.xp = xp;
        }
    }

    /** Set once in postInit; null when conditional drops are off or have no valid rule. */
    private static ConditionalDrops instance;
    /**
     * XP multiplier of the mob currently inside onDeath/onDeathUpdate, applied to orbs created there.
     * Server thread only; 1 outside a scaled death.
     */
    private static float activeXpMultiplier = 1.0F;

    /**
     * Stack of non-player mobs inside onDeath, so items a mob spawns straight into the world (bypassing
     * Forge's drop capture) are filtered by that mob's own rules, even when one death causes another.
     * Server thread only. Arrays are reused and only grow for deeper nesting; depth 0 outside a tracked death.
     */
    private static int dyingDepth;
    private static EntityLivingBase[] dyingVictims = new EntityLivingBase[4];
    private static VictimRules[] dyingRules = new VictimRules[4];
    private static DamageSource[] dyingSources = new DamageSource[4];
    private static boolean[] dyingRecentlyHit = new boolean[4];
    /** Drops already filtered by onLivingDrops for each dying mob; Forge spawns these inside onDeath. */
    @SuppressWarnings("unchecked")
    private static List<EntityItem>[] dyingFilteredDrops = new List[4];

    private final ClassValue<VictimRules> rulesByVictim;
    // LivingDropsEvent only fires on the logical server thread, so one scratch buffer is safe.
    private boolean[] filterConditionScratch = new boolean[4];

    private final boolean hasFilterRules;

    private ConditionalDrops(final ConditionalDropRule[] rules) {
        boolean filters = false;
        for (ConditionalDropRule rule : rules) {
            filters |= rule.mode != ConditionalDropRule.MODE_ADD && rule.mode != ConditionalDropRule.MODE_XP;
        }
        this.hasFilterRules = filters;
        this.rulesByVictim = new ClassValue<VictimRules>() {
            @Override
            protected VictimRules computeValue(Class<?> type) {
                // PlayerDropsEvent extends LivingDropsEvent; never touch player death inventories.
                if (!EntityLivingBase.class.isAssignableFrom(type) || EntityPlayer.class.isAssignableFrom(type)) {
                    return VictimRules.NONE;
                }
                List<ConditionalDropRule> filters = new ArrayList<ConditionalDropRule>();
                List<ConditionalDropRule> adds = new ArrayList<ConditionalDropRule>();
                List<ConditionalDropRule> xp = new ArrayList<ConditionalDropRule>();
                for (ConditionalDropRule rule : rules) {
                    if (rule.anyVictim || ConfigResolver.matchesConfiguredEntityClass(type, rule.victims)) {
                        (rule.mode == ConditionalDropRule.MODE_ADD ? adds
                                : rule.mode == ConditionalDropRule.MODE_XP ? xp : filters).add(rule);
                    }
                }
                if (filters.isEmpty() && adds.isEmpty() && xp.isEmpty()) {
                    return VictimRules.NONE;
                }
                return new VictimRules(filters.toArray(new ConditionalDropRule[0]),
                        adds.toArray(new ConditionalDropRule[0]), xp.toArray(new ConditionalDropRule[0]));
            }
        };
    }

    /** Parses the rules and registers the handler when at least one is valid. Called once from postInit. */
    public static void init(String[] entries) {
        instance = create(entries);
        if (instance != null) {
            MinecraftForge.EVENT_BUS.register(instance);
            if (instance.hasFilterRules) {
                MinecraftForge.EVENT_BUS.register(new DirectSpawnFilter());
            }
        }
    }

    /**
     * Starts filtering direct spawns for a dying mob. Returns false (nothing to end) when nothing needs
     * tracking. A mob without filter rules is still pushed while another death is tracked, so its spawns
     * are not filtered by the outer mob's rules.
     */
    public static boolean beginMobDeath(EntityLivingBase victim, DamageSource source, boolean recentlyHit) {
        ConditionalDrops drops = instance;
        if (drops == null || !drops.hasFilterRules) {
            return false;
        }
        VictimRules rules = drops.rulesByVictim.get(victim.getClass());
        if (rules.filters.length == 0 && dyingDepth == 0) {
            return false;
        }
        int depth = dyingDepth;
        if (depth == dyingVictims.length) {
            int size = depth * 2;
            dyingVictims = java.util.Arrays.copyOf(dyingVictims, size);
            dyingRules = java.util.Arrays.copyOf(dyingRules, size);
            dyingSources = java.util.Arrays.copyOf(dyingSources, size);
            dyingRecentlyHit = java.util.Arrays.copyOf(dyingRecentlyHit, size);
            dyingFilteredDrops = java.util.Arrays.copyOf(dyingFilteredDrops, size);
        }
        dyingVictims[depth] = victim;
        dyingRules[depth] = rules;
        dyingSources[depth] = source;
        dyingRecentlyHit[depth] = recentlyHit;
        dyingFilteredDrops[depth] = null;
        dyingDepth = depth + 1;
        return true;
    }

    /** Pops the death started by the matching successful {@link #beginMobDeath} call. */
    public static void endMobDeath() {
        int depth = --dyingDepth;
        dyingVictims[depth] = null;
        dyingRules[depth] = null;
        dyingSources[depth] = null;
        dyingFilteredDrops[depth] = null;
    }

    /** Registered only when some rule filters drops; bails on one static read for every other join. */
    public static final class DirectSpawnFilter {
        @SubscribeEvent
        public void onEntityJoinWorld(EntityJoinWorldEvent event) {
            int top = dyingDepth - 1;
            if (top < 0 || !(event.entity instanceof EntityItem)) {
                return;
            }
            ConditionalDropRule[] filters = dyingRules[top].filters;
            if (filters.length == 0) {
                return;
            }
            EntityItem drop = (EntityItem) event.entity;
            List<EntityItem> filtered = dyingFilteredDrops[top];
            if (filtered != null && filtered.contains(drop)) {
                return;
            }
            ItemStack stack = drop.getEntityItem();
            if (stack == null) {
                return;
            }
            EntityLivingBase victim = dyingVictims[top];
            DamageSource source = dyingSources[top];
            boolean recentlyHit = dyingRecentlyHit[top];
            boolean[] conditions = instance.conditionScratch(filters.length);
            Entity killer = source == null ? null : source.getEntity();
            for (int i = 0; i < filters.length; ++i) {
                conditions[i] = filters[i].conditionMatches(victim, source, killer, recentlyHit);
            }
            if (!filterDrop(drop, stack, filters, conditions, victim.getRNG())) {
                event.setCanceled(true);
            }
        }
    }

    private boolean[] conditionScratch(int size) {
        boolean[] conditions = this.filterConditionScratch;
        if (conditions.length < size) {
            conditions = this.filterConditionScratch = new boolean[size];
        }
        return conditions;
    }

    /**
     * Combined mode=xp multiplier for a mob that is starting to die, or 1 when no xp rule applies.
     * Called from onDeath, where the damage source and recent-hit state are still known.
     */
    public static float deathXpMultiplier(EntityLivingBase victim, DamageSource source, boolean recentlyHit) {
        ConditionalDrops drops = instance;
        if (drops == null) {
            return 1.0F;
        }
        VictimRules rules = drops.rulesByVictim.get(victim.getClass());
        if (rules.xp.length == 0) {
            return 1.0F;
        }
        Entity killer = source == null ? null : source.getEntity();
        Random random = victim.getRNG();
        float multiplier = 1.0F;
        for (ConditionalDropRule rule : rules.xp) {
            if (rule.conditionMatches(victim, source, killer, recentlyHit) && rule.rollChance(random)) {
                multiplier *= rule.xpMultiplier;
            }
        }
        return multiplier;
    }

    /** @return the previous multiplier, restored by {@link #endDeathXp(float)} */
    public static float beginDeathXp(float multiplier) {
        float previous = activeXpMultiplier;
        activeXpMultiplier = multiplier;
        return previous;
    }

    public static void endDeathXp(float previous) {
        activeXpMultiplier = previous;
    }

    /** Scales a new orb inside a scaled death; random rounding keeps the average exact. */
    public static int scaleNewOrb(int value, Random random) {
        float multiplier = activeXpMultiplier;
        if (multiplier == 1.0F) {
            return value;
        }
        float scaled = value * multiplier;
        int whole = (int) scaled;
        return random.nextFloat() < scaled - whole ? whole + 1 : whole;
    }

    /** Returns null when no rule is valid. */
    private static ConditionalDrops create(String[] entries) {
        List<ConditionalDropRule> rules = new ArrayList<ConditionalDropRule>();
        if (entries != null) {
            for (String entry : entries) {
                if (entry == null || entry.trim().isEmpty()) {
                    continue;
                }
                ConditionalDropRule rule = parse(entry.trim());
                if (rule != null) {
                    rules.add(rule);
                }
            }
        }
        return rules.isEmpty() ? null : new ConditionalDrops(rules.toArray(new ConditionalDropRule[0]));
    }

    // LOW so drops added by other mods at normal priority are already in the list.
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onLivingDrops(LivingDropsEvent event) {
        EntityLivingBase victim = event.entityLiving;
        VictimRules rules = this.rulesByVictim.get(victim.getClass());
        if (rules == VictimRules.NONE) {
            return;
        }
        Entity killer = event.source == null ? null : event.source.getEntity();
        Random random = victim.getRNG();

        ConditionalDropRule[] filters = rules.filters;
        int top = dyingDepth - 1;
        if (top >= 0 && dyingVictims[top] == victim) {
            dyingFilteredDrops[top] = event.drops;
        }
        if (filters.length > 0 && !event.drops.isEmpty()) {
            boolean[] conditions = this.conditionScratch(filters.length);
            for (int i = 0; i < filters.length; ++i) {
                conditions[i] = filters[i].conditionMatches(victim, event.source, killer, event.recentlyHit);
            }
            for (Iterator<EntityItem> it = event.drops.iterator(); it.hasNext(); ) {
                EntityItem drop = it.next();
                ItemStack stack = drop.getEntityItem();
                if (stack != null && !filterDrop(drop, stack, filters, conditions, random)) {
                    it.remove();
                }
            }
        }

        // Forge fires LivingDropsEvent even when doMobLoot is off; vanilla drops are already absent then.
        if (rules.adds.length == 0 || !victim.worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
            return;
        }
        for (ConditionalDropRule rule : rules.adds) {
            if (!rule.conditionMatches(victim, event.source, killer, event.recentlyHit) || !rule.rollChance(random)) {
                continue;
            }
            int count = rule.minCount + (rule.maxCount > rule.minCount
                    ? random.nextInt(rule.maxCount - rule.minCount + 1) : 0);
            if (rule.lootingPerLevel > 0 && event.lootingLevel > 0) {
                count += random.nextInt(rule.lootingPerLevel * event.lootingLevel + 1);
            }
            if (count <= 0) {
                continue;
            }
            EntityItem drop = new EntityItem(victim.worldObj, victim.posX, victim.posY, victim.posZ,
                    rule.createOutput(rule.item, count, rule.meta));
            drop.delayBeforeCanPickup = 10;
            event.drops.add(drop);
        }
    }

    /**
     * Returns false to remove the drop. Chance is rolled per drop stack: deny removes it at chance%,
     * only lets it through at chance%, and the first matching replace swaps it at chance%.
     */
    private static boolean filterDrop(EntityItem drop, ItemStack stack, ConditionalDropRule[] filters,
                                      boolean[] conditions, Random random) {
        boolean restricted = false;
        boolean allowed = false;
        ConditionalDropRule replacement = null;
        for (int i = 0; i < filters.length; ++i) {
            ConditionalDropRule rule = filters[i];
            if (!conditions[i] && rule.mode != ConditionalDropRule.MODE_ONLY || !rule.itemMatches(stack)) {
                continue;
            }
            if (rule.mode == ConditionalDropRule.MODE_DENY) {
                if (rule.rollChance(random)) {
                    return false;
                }
            } else if (rule.mode == ConditionalDropRule.MODE_ONLY) {
                restricted = true;
                if (!allowed && conditions[i] && rule.rollChance(random)) {
                    allowed = true;
                }
            } else if (replacement == null && rule.rollChance(random)) {
                replacement = rule;
            }
        }
        if (restricted && !allowed) {
            return false;
        }
        if (replacement != null) {
            drop.setEntityItemStack(replacement.createOutput(
                    replacement.replaceItem, stack.stackSize, replacement.replaceMeta));
        }
        return true;
    }

    private static ConditionalDropRule parse(String entry) {
        String[] parts = entry.split(";");
        int arrow = parts[0].indexOf("->");
        if (arrow < 0) {
            return invalid(entry, "missing '->'");
        }
        ConditionalDropRule rule = new ConditionalDropRule();
        rule.victims = splitList(parts[0].substring(0, arrow));
        if (rule.victims.length == 0) {
            return invalid(entry, "no mobs listed");
        }
        for (String victim : rule.victims) {
            rule.anyVictim |= "*".equals(victim);
        }
        String itemToken = parts[0].substring(arrow + 2).trim();

        List<String> killerEntities = new ArrayList<String>();
        List<String> causeTypes = new ArrayList<String>();
        String replaceToken = null;
        String nameValue = null;
        String loreValue = null;
        boolean hasMultiplier = false;
        for (int i = 1; i < parts.length; ++i) {
            String part = parts[i].trim();
            if (part.isEmpty()) {
                continue;
            }
            int eq = part.indexOf('=');
            if (eq < 0) {
                return invalid(entry, "expected key=value, got '" + part + "'");
            }
            String key = part.substring(0, eq).trim().toLowerCase(Locale.ROOT);
            String value = part.substring(eq + 1).trim();
            String lowered = value.toLowerCase(Locale.ROOT);
            if ("mode".equals(key)) {
                if ("only".equals(lowered)) {
                    rule.mode = ConditionalDropRule.MODE_ONLY;
                } else if ("deny".equals(lowered)) {
                    rule.mode = ConditionalDropRule.MODE_DENY;
                } else if ("add".equals(lowered)) {
                    rule.mode = ConditionalDropRule.MODE_ADD;
                } else if ("replace".equals(lowered)) {
                    rule.mode = ConditionalDropRule.MODE_REPLACE;
                } else if ("xp".equals(lowered)) {
                    rule.mode = ConditionalDropRule.MODE_XP;
                } else {
                    return invalid(entry, "unknown mode '" + value + "'");
                }
            } else if ("killer".equals(key)) {
                for (String killer : splitList(value)) {
                    if ("player".equalsIgnoreCase(killer)) {
                        rule.killerPlayer = true;
                    } else if ("none".equalsIgnoreCase(killer)) {
                        rule.killerNone = true;
                    } else {
                        killerEntities.add(killer);
                    }
                }
            } else if ("cause".equals(key)) {
                for (String cause : splitList(value)) {
                    String causeLowered = cause.toLowerCase(Locale.ROOT);
                    if ("explosion".equals(causeLowered)) {
                        rule.causeFlags |= ConditionalDropRule.CAUSE_EXPLOSION;
                    } else if ("fire".equals(causeLowered)) {
                        rule.causeFlags |= ConditionalDropRule.CAUSE_FIRE;
                    } else if ("projectile".equals(causeLowered)) {
                        rule.causeFlags |= ConditionalDropRule.CAUSE_PROJECTILE;
                    } else if ("magic".equals(causeLowered)) {
                        rule.causeFlags |= ConditionalDropRule.CAUSE_MAGIC;
                    } else {
                        causeTypes.add(cause);
                    }
                }
            } else if ("hit".equals(key)) {
                if (!"player".equals(lowered)) {
                    return invalid(entry, "hit only supports 'player'");
                }
                rule.requireRecentlyHit = true;
            } else if ("baby".equals(key) || "named".equals(key)) {
                int flag = "true".equals(lowered) ? ConditionalDropRule.FLAG_YES
                        : "false".equals(lowered) ? ConditionalDropRule.FLAG_NO : ConditionalDropRule.FLAG_ANY;
                if (flag == ConditionalDropRule.FLAG_ANY) {
                    return invalid(entry, key + " must be true or false");
                }
                if ("baby".equals(key)) {
                    rule.baby = flag;
                } else {
                    rule.named = flag;
                }
            } else if ("spawned".equals(key)) {
                if ("spawner".equals(lowered)) {
                    rule.spawner = ConditionalDropRule.FLAG_YES;
                } else if ("natural".equals(lowered)) {
                    rule.spawner = ConditionalDropRule.FLAG_NO;
                } else {
                    return invalid(entry, "spawned must be spawner or natural");
                }
            } else if ("name".equals(key)) {
                nameValue = value;
            } else if ("lore".equals(key)) {
                loreValue = value;
            } else if ("multiplier".equals(key)) {
                try {
                    rule.xpMultiplier = Math.max(0.0F, Float.parseFloat(value));
                } catch (NumberFormatException e) {
                    return invalid(entry, "bad multiplier '" + value + "'");
                }
                hasMultiplier = true;
            } else if ("dim".equals(key)) {
                String[] values = splitList(value);
                rule.dimensions = new int[values.length];
                for (int d = 0; d < values.length; ++d) {
                    try {
                        rule.dimensions[d] = Integer.parseInt(values[d]);
                    } catch (NumberFormatException e) {
                        return invalid(entry, "bad dimension '" + values[d] + "'");
                    }
                }
            } else if ("looting".equals(key)) {
                rule.lootingPerLevel = parseInt(value, -1);
                if (rule.lootingPerLevel < 0) {
                    return invalid(entry, "bad looting '" + value + "'");
                }
            } else if ("into".equals(key)) {
                replaceToken = value;
            } else if ("chance".equals(key)) {
                try {
                    rule.chancePercent = Math.max(0.0D, Math.min(100.0D, Double.parseDouble(value)));
                } catch (NumberFormatException e) {
                    return invalid(entry, "bad chance '" + value + "'");
                }
            } else {
                return invalid(entry, "unknown key '" + key + "'");
            }
        }
        if (rule.mode < 0) {
            return invalid(entry, "missing mode=only|deny|add|replace|xp");
        }
        boolean xpMode = rule.mode == ConditionalDropRule.MODE_XP;
        if (xpMode != "xp".equalsIgnoreCase(itemToken)) {
            return invalid(entry, "use 'xp' as the item together with mode=xp");
        }
        if (xpMode != hasMultiplier) {
            return invalid(entry, xpMode ? "mode=xp needs multiplier=<number>" : "multiplier only applies to mode=xp");
        }
        if (nameValue != null || loreValue != null) {
            if (rule.mode != ConditionalDropRule.MODE_ADD && rule.mode != ConditionalDropRule.MODE_REPLACE) {
                return invalid(entry, "name and lore only apply to mode=add or mode=replace");
            }
            rule.outputTag = buildDisplayTag(nameValue, loreValue);
        }
        if (xpMode) {
            rule.setKillerEntities(killerEntities.toArray(new String[0]));
            rule.causeTypes = causeTypes.toArray(new String[0]);
            rule.finish();
            return rule;
        }
        if (rule.lootingPerLevel > 0 && rule.mode != ConditionalDropRule.MODE_ADD) {
            return invalid(entry, "looting only applies to mode=add");
        }
        if (rule.mode == ConditionalDropRule.MODE_REPLACE) {
            if (replaceToken == null) {
                return invalid(entry, "mode=replace needs into=<item>");
            }
            String id = replaceToken;
            int at = id.lastIndexOf('@');
            if (at >= 0) {
                rule.replaceMeta = parseInt(id.substring(at + 1), -1);
                if (rule.replaceMeta < 0 || rule.replaceMeta > 32767) {
                    return invalid(entry, "bad metadata in '" + replaceToken + "'");
                }
                id = id.substring(0, at).trim();
            }
            rule.replaceItem = resolveItem(id);
            if (rule.replaceItem == null) {
                return invalid(entry, "unknown item '" + id + "'");
            }
        } else if (replaceToken != null) {
            return invalid(entry, "into only applies to mode=replace");
        }

        if (rule.mode == ConditionalDropRule.MODE_ADD) {
            rule.meta = 0;
        }
        if ("any".equalsIgnoreCase(itemToken)) {
            if (rule.mode == ConditionalDropRule.MODE_ADD) {
                return invalid(entry, "'any' cannot be used with mode=add");
            }
        } else if (itemToken.regionMatches(true, 0, "ore:", 0, 4)) {
            if (rule.mode == ConditionalDropRule.MODE_ADD) {
                return invalid(entry, "ore: names cannot be used with mode=add");
            }
            List<ItemStack> ores = OreDictionary.getOres(itemToken.substring(4).trim());
            List<ItemStack> valid = new ArrayList<ItemStack>(ores.size());
            for (ItemStack ore : ores) {
                if (ore != null && ore.getItem() != null) {
                    valid.add(ore.copy());
                }
            }
            if (valid.isEmpty()) {
                return invalid(entry, "ore name matches no items");
            }
            rule.oreStacks = valid.toArray(new ItemStack[0]);
        } else {
            String id = itemToken;
            int at = id.lastIndexOf('@');
            if (at >= 0) {
                rule.meta = parseInt(id.substring(at + 1), -1);
                if (rule.meta < 0 || rule.meta > 32767) {
                    return invalid(entry, "bad metadata in '" + itemToken + "'");
                }
                id = id.substring(0, at).trim();
            }
            int star = id.lastIndexOf('*');
            if (star >= 0) {
                if (rule.mode != ConditionalDropRule.MODE_ADD) {
                    return invalid(entry, "counts only apply to mode=add");
                }
                String range = id.substring(star + 1).trim();
                int dash = range.indexOf('-');
                rule.minCount = parseInt(dash < 0 ? range : range.substring(0, dash), -1);
                rule.maxCount = dash < 0 ? rule.minCount : parseInt(range.substring(dash + 1), -1);
                if (rule.minCount < 0 || rule.maxCount < rule.minCount) {
                    return invalid(entry, "bad count in '" + itemToken + "'");
                }
                id = id.substring(0, star).trim();
            }
            rule.item = resolveItem(id);
            if (rule.item == null) {
                return invalid(entry, "unknown item '" + id + "'");
            }
        }

        rule.setKillerEntities(killerEntities.toArray(new String[0]));
        rule.causeTypes = causeTypes.toArray(new String[0]);
        rule.finish();
        return rule;
    }

    /** Vanilla display tag; '&' colour codes become section signs. Lore lines are separated by |. */
    private static NBTTagCompound buildDisplayTag(String name, String lore) {
        NBTTagCompound display = new NBTTagCompound();
        if (name != null) {
            display.setString("Name", name.replace('&', SECTION_SIGN));
        }
        if (lore != null) {
            NBTTagList lines = new NBTTagList();
            for (String line : splitList(lore)) {
                lines.appendTag(new NBTTagString(line.replace('&', SECTION_SIGN)));
            }
            display.setTag("Lore", lines);
        }
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("display", display);
        return tag;
    }

    private static String[] splitList(String raw) {
        List<String> values = new ArrayList<String>();
        for (String value : raw.split("\\|")) {
            String trimmed = value.trim();
            if (!trimmed.isEmpty()) {
                values.add(trimmed);
            }
        }
        return values.toArray(new String[0]);
    }

    private static int parseInt(String raw, int fallback) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static Item resolveItem(String rawId) {
        String id = rawId.indexOf(':') >= 0 ? rawId : "minecraft:" + rawId;
        Object item = Item.itemRegistry.getObject(id);
        if (item instanceof Item) {
            return (Item) item;
        }
        Object block = Block.blockRegistry.getObject(id);
        if (block instanceof Block && block != Blocks.air) {
            return Item.getItemFromBlock((Block) block);
        }
        return null;
    }

    private static ConditionalDropRule invalid(String entry, String reason) {
        LOG.warn("Ignoring conditional drop rule '{}': {}", entry, reason);
        return null;
    }
}
