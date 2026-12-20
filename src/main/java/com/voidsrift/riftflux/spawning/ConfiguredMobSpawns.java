package com.voidsrift.riftflux.spawning;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.mixin.accessor.EntityCustomDataAccessor;
import com.voidsrift.riftflux.avatar.appa.EntityFamiliar;
import com.voidsrift.riftflux.chester.EntityChester;
import com.voidsrift.riftflux.server.CelestialFogEventServerEvents;
import com.voidsrift.riftflux.util.ConfigResolver;
import com.voidsrift.riftflux.wheatfield.WheatfieldContent;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntLinkedOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.server.MinecraftServer;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.entity.EntityList;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAmbientCreature;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.world.WorldEvent;

public final class ConfiguredMobSpawns {
    private static final String EVENT_DESPAWN_MARKER = "RiftFluxEventDespawn";
    /** Ids of the whitelist rows whose events the mob spawned under; it stays while any of them still holds. */
    private static final String EVENT_DESPAWN_RULES = "RiftFluxEventDespawnRules";
    /** Event despawn checks run on this interval instead of every entity tick. */
    private static final int EVENT_DESPAWN_CHECK_INTERVAL = 20;
    /**
     * Marked mobs and the row ids they spawned under, mirrored from NBT once when they join so the sweep never reads
     * NBT. Weak keys: an unloaded mob must not be kept alive; no FastUtil map holds keys weakly.
     */
    private static final WeakHashMap<EntityLivingBase, int[]> EVENT_DESPAWN_ENTITIES =
            new WeakHashMap<EntityLivingBase, int[]>();
    /** Event conditions of every despawn-after-event whitelist row, by row id. */
    private static final Int2ObjectOpenHashMap<SpawnConditions> DESPAWN_RULE_CONDITIONS =
            new Int2ObjectOpenHashMap<SpawnConditions>();
    /** Per-sweep scratch: active despawn row ids per world, cleared after each sweep so no world is kept. */
    private static final Reference2ObjectOpenHashMap<World, IntOpenHashSet> SWEEP_ACTIVE_RULES =
            new Reference2ObjectOpenHashMap<World, IntOpenHashSet>();
    /** Blacklist rows for mobs that have no whitelist row, by entity class. */
    private static final Reference2ObjectOpenHashMap<Class<?>, SpawnRule[]> BLACKLIST_ONLY =
            new Reference2ObjectOpenHashMap<Class<?>, SpawnRule[]>();
    /** Rows naming biomes that were not registered at startup; resolved as worlds load. */
    private static final List<SpawnRule> PENDING_BIOME_RULES = new ArrayList<SpawnRule>();
    /** Whitelist mob names that build their mobs through a factory instead of a registered entity. */
    private static final Object2ObjectOpenHashMap<String, NamedFactory> NAMED_FACTORIES =
            new Object2ObjectOpenHashMap<String, NamedFactory>();
    private static final Reference2ObjectOpenHashMap<Class<? extends EntityLiving>, RuleSet> DEFAULT_RULES =
            new Reference2ObjectOpenHashMap<>();
    private static final Reference2ObjectOpenHashMap<Class<?>, RuleSet> ACTIVE_RULES =
            new Reference2ObjectOpenHashMap<Class<?>, RuleSet>();
    /** Rule sets indexed by creature type ordinal, built once rules are resolved. */
    private static RuleSet[][] RULES_BY_TYPE = new RuleSet[EnumCreatureType.values().length][0];
    /** Per biome id and type, rule sets whose mob is missing from the biome list; see addConfiguredCandidates. */
    private static RuleSet[][][] MISSING_BY_BIOME = new RuleSet[0][][];
    /** Biome list sizes when MISSING_BY_BIOME was built; a different size means the list changed since. */
    private static int[][] MISSING_LIST_SIZE = new int[0][];
    /** Scratch candidate weights for {@link #selectSpawn}; spawning runs only on the server thread. */
    private static long[] selectWeights = new long[16];
    /** Scratch rule set per candidate, parallel to selectWeights; rule sets live for the whole run. */
    private static RuleSet[] selectRuleSets = new RuleSet[16];
    private static final SpawnRule[] NO_RULES = new SpawnRule[0];
    /** Incremented per selectSpawn call; see RuleSet.pickStamp. */
    private static int selectStamp;
    /** Scratch list for addConfiguredCandidates; server thread only, valid for one spawnRandomCreature call. */
    private static final ArrayList<BiomeGenBase.SpawnListEntry> SCRATCH_CANDIDATES = new ArrayList<BiomeGenBase.SpawnListEntry>();
    private static final int[] EMPTY_IDS = new int[0];
    private static final BitSet WHITELIST_ONLY_BIOME_IDS = new BitSet();
    private static final Int2IntMap REALM_SPAWN_BIOMES = new Int2IntLinkedOpenHashMap();
    /** Biome ids in REALM_SPAWN_BIOMES, so the common non-realm case is one bit test instead of a hash lookup. */
    private static final BitSet REALM_BIOME_IDS = new BitSet();

    /** Dedicated realm biomes accept only spawn rows that explicitly target them. */
    public static void registerDedicatedSpawnBiome(int biomeId, int dimensionId) {
        REALM_SPAWN_BIOMES.put(biomeId, dimensionId);
        if (biomeId >= 0) REALM_BIOME_IDS.set(biomeId);
    }
    private static boolean initialized;
    /** Biome spawn lists before RiftFlux edited them, by biome id and creature type; see reload. */
    private static SpawnSnapshot[][] ORIGINAL_SPAWNS = new SpawnSnapshot[0][];
    /** Module default rows' biomes before WhitelistOnlyBiomes clipped them, so a reload can clip again from the start. */
    private static final Reference2ObjectOpenHashMap<SpawnRule, BitSet> DEFAULT_BIOMES = new Reference2ObjectOpenHashMap<SpawnRule, BitSet>();

    private ConfiguredMobSpawns() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        snapshotSpawnLists();
        build();
        MinecraftForge.EVENT_BUS.register(new ConfiguredMobSpawns());
        FMLCommonHandler.instance().bus().register(new DespawnSweep());
    }

    /**
     * Re-reads the Whitelist, Blacklist, WhitelistOnlyBiomes and spawn tier keys from the config file and rebuilds
     * every rule, without a restart. Biome spawn lists go back to how they were before RiftFlux first edited them, then
     * the new rows are applied the same way as at startup. Runs once per command on the server thread, between spawn
     * passes; spawning itself reads the same frozen arrays as before, so a reload adds no per-tick cost.
     *
     * @return the number of biome spawn lists that could not be restored (add-only lists from some mods)
     */
    public static int reload() {
        if (!initialized) {
            throw new IllegalStateException("Mob spawn rules are not initialized yet.");
        }
        int unrestored = restoreSpawnLists();
        ACTIVE_RULES.clear();
        BLACKLIST_ONLY.clear();
        PENDING_BIOME_RULES.clear();
        DESPAWN_RULE_CONDITIONS.clear();
        SWEEP_ACTIVE_RULES.clear();
        for (RuleSet defaults : DEFAULT_RULES.values()) {
            // Blacklist rows of the previous config were attached to module defaults; whitelist defaults stay.
            defaults.blacklist.clear();
        }
        KillUnlockSpawns.prepareReload();
        build();
        // Biomes that appeared after startup (dimensions already loaded) resolve now instead of on the next world load.
        if (!PENDING_BIOME_RULES.isEmpty()) {
            resolvePendingBiomes();
        }
        KillUnlockSpawns.finishReload();
        return unrestored;
    }

    /** Each biome's spawn entries and their weights before RiftFlux edited them; the starting point of a reload. */
    private static void snapshotSpawnLists() {
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        EnumCreatureType[] types = EnumCreatureType.values();
        ORIGINAL_SPAWNS = new SpawnSnapshot[biomes.length][];
        for (BiomeGenBase biome : biomes) {
            if (biome == null || biome.biomeID < 0 || biome.biomeID >= biomes.length) {
                continue;
            }
            SpawnSnapshot[] lists = new SpawnSnapshot[types.length];
            for (EnumCreatureType type : types) {
                List<BiomeGenBase.SpawnListEntry> list = biome.getSpawnableList(type);
                if (list != null) {
                    lists[type.ordinal()] = new SpawnSnapshot(list);
                }
            }
            ORIGINAL_SPAWNS[biome.biomeID] = lists;
        }
    }

    @SuppressWarnings("unchecked")
    private static int restoreSpawnLists() {
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        EnumCreatureType[] types = EnumCreatureType.values();
        int unrestored = 0;
        for (BiomeGenBase biome : biomes) {
            if (biome == null || biome.biomeID < 0 || biome.biomeID >= biomes.length) {
                continue;
            }
            SpawnSnapshot[] lists = biome.biomeID < ORIGINAL_SPAWNS.length ? ORIGINAL_SPAWNS[biome.biomeID] : null;
            for (EnumCreatureType type : types) {
                List<BiomeGenBase.SpawnListEntry> list = biome.getSpawnableList(type);
                SpawnSnapshot snapshot = lists == null ? null : lists[type.ordinal()];
                if (list == null) {
                    continue;
                }
                if (snapshot == null) {
                    // Biome or list created after startup (a dimension's biome): no snapshot, so remove the entries of
                    // configured mobs, which the rebuild re-adds. Spawns old rows removed from it cannot come back.
                    Iterator<BiomeGenBase.SpawnListEntry> iterator = list.iterator();
                    while (iterator.hasNext()) {
                        if (ACTIVE_RULES.containsKey(iterator.next().entityClass) && !tryRemove(iterator)) {
                            unrestored++;
                            break;
                        }
                    }
                    continue;
                }
                if (!snapshot.restore(list)) {
                    unrestored++;
                }
            }
        }
        return unrestored;
    }

    /** One biome spawn list as it was at startup, including each entry's weight and group size (addSpawn edits those in place). */
    private static final class SpawnSnapshot {
        private final BiomeGenBase.SpawnListEntry[] entries;
        private final int[] values;

        private SpawnSnapshot(List<BiomeGenBase.SpawnListEntry> list) {
            entries = list.toArray(new BiomeGenBase.SpawnListEntry[list.size()]);
            values = new int[entries.length * 3];
            for (int i = 0; i < entries.length; i++) {
                values[i * 3] = entries[i].itemWeight;
                values[i * 3 + 1] = entries[i].minGroupCount;
                values[i * 3 + 2] = entries[i].maxGroupCount;
            }
        }

        /** @return false for add-only lists (DragonAPI), which keep their current entries; see tryRemove. */
        private boolean restore(List<BiomeGenBase.SpawnListEntry> list) {
            for (int i = 0; i < entries.length; i++) {
                entries[i].itemWeight = values[i * 3];
                entries[i].minGroupCount = values[i * 3 + 1];
                entries[i].maxGroupCount = values[i * 3 + 2];
            }
            try {
                list.clear();
            } catch (UnsupportedOperationException addOnlyList) {
                return false;
            }
            Collections.addAll(list, entries);
            return true;
        }
    }

    /** Parses the configured rows and applies them to the biome spawn lists; startup and /riftflux spawns reload. */
    private static void build() {
        List<SpawnRule> whitelist = parseRules(ModConfig.mobSpawnWhitelist, true);
        List<SpawnRule> blacklist = parseRules(ModConfig.mobSpawnBlacklist, false);
        setWhitelistOnlyBiomes(parseWhitelistOnlyBiomes(ModConfig.mobSpawnWhitelistOnlyBiomes));

        for (SpawnRule rule : whitelist) {
            NamedFactory namedFactory = NAMED_FACTORIES.get(rule.mobName.toLowerCase(Locale.ROOT));
            Class<? extends EntityLiving> entityClass = namedFactory != null ? namedFactory.representativeClass
                    : rule.resolvedClass != null ? rule.resolvedClass : resolveLivingClass(rule.mobName);
            if (entityClass == null) {
                FMLLog.warning("[RiftFlux] Ignoring mob spawn whitelist entry with unknown living entity '%s'.", rule.mobName);
                continue;
            }
            if (rule.weight <= 0) {
                continue;
            }

            RuleSet ruleSet = ACTIVE_RULES.get(entityClass);
            if (ruleSet == null) {
                RuleSet defaults = DEFAULT_RULES.get(entityClass);
                ruleSet = new RuleSet(entityClass, defaults == null ? inferCreatureType(entityClass) : defaults.creatureType,
                        namedFactory == null ? null : namedFactory.factory);
                ACTIVE_RULES.put(entityClass, ruleSet);
            }
            ruleSet.whitelist.add(rule);
            rule.ruleSet = ruleSet;
            KillUnlockSpawns.track(rule.conditions);
            if (!rule.pendingBiomeNames.isEmpty()) {
                PENDING_BIOME_RULES.add(rule);
            }
            rule.spawnEntry = ruleSet.factory == null
                    ? new BiomeGenBase.SpawnListEntry(entityClass, rule.weight, rule.minGroup, rule.maxGroup)
                    : new FactorySpawnListEntry(entityClass, rule.weight, rule.minGroup, rule.maxGroup, ruleSet.factory);
            if (rule.despawnAfterEvent && rule.conditions.hasEventTrigger()) {
                DESPAWN_RULE_CONDITIONS.put(rule.id, rule.conditions);
            }
        }

        for (RuleSet defaults : DEFAULT_RULES.values()) {
            if (defaults.whitelist.isEmpty() || ACTIVE_RULES.containsKey(defaults.entityClass)) continue;
            for (SpawnRule rule : defaults.whitelist) {
                // Kept unclipped so a reload with different WhitelistOnlyBiomes starts from the module's own biomes.
                BitSet original = DEFAULT_BIOMES.get(rule);
                if (original == null) {
                    DEFAULT_BIOMES.put(rule, (BitSet) rule.matchingBiomeIds.clone());
                } else {
                    rule.matchingBiomeIds.clear();
                    rule.matchingBiomeIds.or(original);
                }
                rule.matchingBiomeIds.andNot(WHITELIST_ONLY_BIOME_IDS);
            }
            ACTIVE_RULES.put(defaults.entityClass, defaults);
        }

        Reference2ObjectOpenHashMap<Class<?>, ObjectArrayList<SpawnRule>> blacklistOnly =
                new Reference2ObjectOpenHashMap<Class<?>, ObjectArrayList<SpawnRule>>();
        for (SpawnRule rule : blacklist) {
            Class<? extends EntityLiving> entityClass = rule.resolvedClass != null
                    ? rule.resolvedClass : resolveLivingClass(rule.mobName);
            if (entityClass == null) {
                FMLLog.warning("[RiftFlux] Ignoring mob spawn blacklist entry with unknown living entity '%s'.", rule.mobName);
                continue;
            }
            KillUnlockSpawns.track(rule.conditions);

            RuleSet ruleSet = ACTIVE_RULES.get(entityClass);
            if (ruleSet != null) {
                ruleSet.blacklist.add(rule);
            } else {
                // Mobs without whitelist rows keep their own natural spawns, minus what their blacklist rows exclude.
                ObjectArrayList<SpawnRule> rules = blacklistOnly.get(entityClass);
                if (rules == null) {
                    rules = new ObjectArrayList<SpawnRule>(1);
                    blacklistOnly.put(entityClass, rules);
                }
                rules.add(rule);
            }
            if (!rule.pendingBiomeNames.isEmpty()) {
                PENDING_BIOME_RULES.add(rule);
            }
        }

        // Spawn checks read frozen arrays from here on.
        for (Reference2ObjectMap.Entry<Class<?>, ObjectArrayList<SpawnRule>> entry : blacklistOnly.reference2ObjectEntrySet()) {
            BLACKLIST_ONLY.put(entry.getKey(), entry.getValue().toArray(NO_RULES));
        }
        for (RuleSet ruleSet : ACTIVE_RULES.values()) {
            ruleSet.freeze();
        }

        for (RuleSet ruleSet : ACTIVE_RULES.values()) {
            removeExistingSpawns(ruleSet.entityClass);
            registerWhitelistSpawns(ruleSet);
        }
        removeUnwhitelistedSpawnsFromWhitelistOnlyBiomes();
        indexRulesByType();
        KillUnlockSpawns.activate();
    }

    /**
     * Resolves biome names that did not exist at startup. Some mods create a biome only when its dimension first
     * loads (AM2's Moo Moo Farm), so pending rows are retried whenever a server world loads. Once resolved, a
     * whitelist row's mob is registered into that biome like any other.
     */
    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        if (PENDING_BIOME_RULES.isEmpty() || event.world == null || event.world.isRemote) {
            return;
        }
        resolvePendingBiomes();
    }

    private static void resolvePendingBiomes() {
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        boolean registered = false;
        for (int i = PENDING_BIOME_RULES.size() - 1; i >= 0; i--) {
            SpawnRule rule = PENDING_BIOME_RULES.get(i);
            it.unimi.dsi.fastutil.ints.IntList resolved = rule.resolvePendingBiomes();
            if (rule.pendingBiomeNames.isEmpty()) {
                PENDING_BIOME_RULES.remove(i);
            }
            if (rule.ruleSet == null) {
                continue;
            }
            for (int r = 0; r < resolved.size(); r++) {
                BiomeGenBase biome = biomes[resolved.getInt(r)];
                if (biome == null) {
                    continue;
                }
                removeExistingSpawns(rule.ruleSet.entityClass, biome);
                EntityRegistry.addSpawn(rule.ruleSet.entityClass, rule.getRegistrationWeight(biome),
                        rule.minGroup, rule.maxGroup, rule.ruleSet.creatureType, biome);
                registered = true;
            }
        }
        if (registered) {
            indexRulesByType();
        }
    }

    /** True when a mob without whitelist rows is excluded here by one of its blacklist rows. */
    private static boolean isBlacklistedOnly(Class<?> entityClass, World world, int x, int y, int z, BiomeGenBase biome) {
        SpawnRule[] rules = BLACKLIST_ONLY.get(entityClass);
        return rules != null && anyBlacklistMatches(rules, world, world.provider.dimensionId, x, y, z, biome);
    }

    /**
     * Lets a whitelist row name a mob that is built by code instead of a registered entity id, for example
     * invasion:night_mobs. Must be called before load-complete, when whitelist rows are resolved.
     *
     * @param representativeClass stands in for rule lookup, hostile checks, and mob cap counting
     */
    public static void registerSpawnFactory(String name, Class<? extends EntityLiving> representativeClass,
            FactorySpawnListEntry.Factory factory) {
        NAMED_FACTORIES.put(name.toLowerCase(Locale.ROOT), new NamedFactory(representativeClass, factory));
    }

    /**
     * Supplies a module's default natural spawn. Explicit whitelist rows replace all defaults for the class.
     * An empty dimension set permits the named biomes in any dimension.
     */
    public static void registerDefaultSpawn(Class<? extends EntityLiving> mob, EnumCreatureType type, int weight,
            int minGroup, int maxGroup, IntSet dimensions, IntSet biomes) {
        if (initialized) throw new IllegalStateException("Register default mob spawns before load-complete.");
        RuleSet defaults = DEFAULT_RULES.get(mob);
        if (defaults == null) {
            defaults = new RuleSet(mob, type, null);
            DEFAULT_RULES.put(mob, defaults);
        } else if (defaults.creatureType != type) {
            throw new IllegalArgumentException("Conflicting default creature types for " + mob.getName());
        }
        if (weight <= 0 || biomes.isEmpty()) return;
        SpawnRule rule = new SpawnRule(mob.getName(), weight, minGroup, maxGroup, false,
                new IntLinkedOpenHashSet(dimensions), Collections.emptySet(), new IntLinkedOpenHashSet(biomes),
                new Int2IntLinkedOpenHashMap(), Collections.emptyList(), new IntArrayList(),
                SpawnConditions.parse(new String[0]));
        rule.ruleSet = defaults;
        rule.spawnEntry = new BiomeGenBase.SpawnListEntry(mob, weight, minGroup, maxGroup);
        defaults.whitelist.add(rule);
    }

    private static final class NamedFactory {
        private final Class<? extends EntityLiving> representativeClass;
        private final FactorySpawnListEntry.Factory factory;

        private NamedFactory(Class<? extends EntityLiving> representativeClass, FactorySpawnListEntry.Factory factory) {
            this.representativeClass = representativeClass;
            this.factory = factory;
        }
    }

    private static void indexRulesByType() {
        EnumCreatureType[] creatureTypes = EnumCreatureType.values();
        RuleSet[][] byType = new RuleSet[creatureTypes.length][];
        for (EnumCreatureType creatureType : creatureTypes) {
            List<RuleSet> matching = new ArrayList<RuleSet>();
            for (Map.Entry<Class<?>, RuleSet> entry : ACTIVE_RULES.entrySet()) {
                RuleSet ruleSet = entry.getValue();
                // Factory rows also map the classes they build to the same rule set; index each rule set once.
                if (entry.getKey() == ruleSet.entityClass && ruleSet.creatureType == creatureType) {
                    matching.add(ruleSet);
                }
            }
            byType[creatureType.ordinal()] = matching.toArray(new RuleSet[matching.size()]);
        }
        RULES_BY_TYPE = byType;
        indexMissingRulesByBiome(creatureTypes);
    }

    /** For each biome and type, the rule sets whose mob is not already in that biome's spawn list. */
    @SuppressWarnings("unchecked")
    private static void indexMissingRulesByBiome(EnumCreatureType[] creatureTypes) {
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        MISSING_BY_BIOME = new RuleSet[biomes.length][][];
        MISSING_LIST_SIZE = new int[biomes.length][creatureTypes.length];
        for (BiomeGenBase biome : biomes) {
            if (biome == null || biome.biomeID < 0 || biome.biomeID >= biomes.length) {
                continue;
            }
            RuleSet[][] missing = new RuleSet[creatureTypes.length][];
            for (EnumCreatureType creatureType : creatureTypes) {
                int typeIndex = creatureType.ordinal();
                List<BiomeGenBase.SpawnListEntry> list = biome.getSpawnableList(creatureType);
                List<RuleSet> absent = new ArrayList<RuleSet>();
                for (RuleSet ruleSet : RULES_BY_TYPE[typeIndex]) {
                    if (list == null || !containsEntityClass(list, ruleSet.entityClass)) {
                        absent.add(ruleSet);
                    }
                }
                missing[typeIndex] = absent.toArray(new RuleSet[absent.size()]);
                MISSING_LIST_SIZE[biome.biomeID][typeIndex] = list == null ? -1 : list.size();
            }
            MISSING_BY_BIOME[biome.biomeID] = missing;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
        if (event == null
                || event.entityLiving == null
                || event.entityLiving.worldObj == null
                || event.entityLiving.worldObj.isRemote) {
            return;
        }

        // Fired for every spawn check from any source: most mobs are not hostile, have no rows and are not affected by
        // blacklist-only or whitelist-only rules, so they leave before any position or biome work.
        Class<?> entityClass = event.entityLiving.getClass();
        RuleSet ruleSet = ACTIVE_RULES.get(entityClass);
        boolean hostile = HostileSpawnRules.isHostile(event.entityLiving);
        boolean biomeRules = ruleSet != null || !WHITELIST_ONLY_BIOME_IDS.isEmpty() || BLACKLIST_ONLY.containsKey(entityClass);
        if (!hostile && !biomeRules) {
            return;
        }

        World world = event.entityLiving.worldObj;
        int x = MathHelper.floor_double(event.x);
        int y = MathHelper.floor_double(event.entityLiving.boundingBox.minY);
        int z = MathHelper.floor_double(event.z);
        // The biome only matters to rows (including a row's own time window) and the biome lists.
        BiomeGenBase biome = biomeRules ? world.getBiomeGenForCoords(x, z) : null;
        if (hostile && rejectsHostile(ruleSet, world, x, y, z, biome)) {
            event.setResult(Event.Result.DENY);
            return;
        }

        if (ruleSet == null && isBlacklistedOnly(event.entityLiving.getClass(), world, x, y, z, biome)) {
            event.setResult(Event.Result.DENY);
            return;
        }
        if (ruleSet == null && WHITELIST_ONLY_BIOME_IDS.isEmpty()) {
            return;
        }

        boolean whitelistOnlyBiome = biome != null && isWhitelistOnlyBiome(biome.biomeID);
        if (ruleSet == null) {
            if (whitelistOnlyBiome) {
                event.setResult(Event.Result.DENY);
            }
            return;
        }
        if (!ruleSet.allows(world, x, y, z, biome)) {
            event.setResult(Event.Result.DENY);
            return;
        }
        if (event.entityLiving instanceof EntityMob && world.provider.lightBrightnessTable[0] > 0.5F) {
            if (!canMobSpawnInBrightDimension((EntityMob) event.entityLiving)) {
                event.setResult(Event.Result.DENY);
                return;
            }
            event.setResult(Event.Result.ALLOW);
        }

        markEventSpawn(event.entityLiving, ruleSet, world, x, y, z, biome);
    }

    /**
     * EntityMob also needs 0.5 - rendered brightness >= 0 to spawn. A dimension whose brightness table never drops to
     * 0.5 (AM2's Moo Moo Farm renders every block bright) therefore never spawns a configured mob, however dark it is;
     * only mobs with their own spawn check (AM2's Hell Cow) appeared. A mob whose own check passes spawns as before;
     * otherwise EntityMob's check is repeated with the real light level in place of the rendered brightness.
     */
    private static boolean canMobSpawnInBrightDimension(EntityMob mob) {
        if (mob.getCanSpawnHere()) {
            return true;
        }
        World world = mob.worldObj;
        if (world.difficultySetting == EnumDifficulty.PEACEFUL) {
            return false;
        }
        // EntityMob.isValidLightLevel
        int x = MathHelper.floor_double(mob.posX);
        int y = MathHelper.floor_double(mob.boundingBox.minY);
        int z = MathHelper.floor_double(mob.posZ);
        if (world.getSavedLightValue(EnumSkyBlock.Sky, x, y, z) > mob.getRNG().nextInt(32)) {
            return false;
        }
        int light = world.getBlockLightValue(x, y, z);
        if (world.isThundering()) {
            int skylightSubtracted = world.skylightSubtracted;
            world.skylightSubtracted = 10;
            light = world.getBlockLightValue(x, y, z);
            world.skylightSubtracted = skylightSubtracted;
        }
        if (light > mob.getRNG().nextInt(8)) {
            return false;
        }
        // EntityLiving.getCanSpawnHere
        return world.checkNoEntityCollision(mob.boundingBox)
                && world.getCollidingBoundingBoxes(mob, mob.boundingBox).isEmpty()
                && !world.isAnyLiquid(mob.boundingBox);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        // No event-despawn rows configured: no mob can carry the marker.
        if (DESPAWN_RULE_CONDITIONS.isEmpty()) {
            return;
        }
        if (event == null || event.world == null || event.world.isRemote
                || !(event.entity instanceof EntityLivingBase)) {
            return;
        }

        EntityLivingBase entity = (EntityLivingBase) event.entity;
        // Read without getEntityData(), which would create (and save) an empty compound on every mob.
        NBTTagCompound data = ((EntityCustomDataAccessor) entity).riftflux$getCustomEntityDataOrNull();
        if (data != null && data.getBoolean(EVENT_DESPAWN_MARKER)) {
            EVENT_DESPAWN_ENTITIES.put(entity, data.getIntArray(EVENT_DESPAWN_RULES));
        }
    }

    /** Removes event-spawned mobs whose events have ended, checking only marked mobs on a fixed interval. */
    public static final class DespawnSweep {
        @SubscribeEvent
        public void onServerTick(TickEvent.ServerTickEvent event) {
            if (event.phase != TickEvent.Phase.END || EVENT_DESPAWN_ENTITIES.isEmpty()
                    || MinecraftServer.getServer().getTickCounter() % EVENT_DESPAWN_CHECK_INTERVAL != 0) {
                return;
            }
            // Each world's event state is evaluated once per sweep for every despawn row, then each mob is only a few set
            // lookups. Evaluating per mob would rebuild WorldEventSnapshot whenever consecutive mobs are in different worlds.
            Iterator<Map.Entry<EntityLivingBase, int[]>> iterator = EVENT_DESPAWN_ENTITIES.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<EntityLivingBase, int[]> entry = iterator.next();
                // The iterator holds the key strongly while visiting it; cleared keys are skipped.
                EntityLivingBase entity = entry.getKey();
                if (entity.isDead || entity.worldObj == null) {
                    iterator.remove();
                } else if (!isEventStillActive(entry.getValue(), activeRuleIds(entity.worldObj))) {
                    iterator.remove();
                    if (isTamed(entity)) {
                        clearEventDespawnMarker(entity.getEntityData());
                    } else {
                        entity.setDead();
                    }
                }
            }
            SWEEP_ACTIVE_RULES.clear();
        }
    }

    /** Ids of the despawn rows whose events hold in this world now; built at most once per world per sweep. */
    private static IntOpenHashSet activeRuleIds(World world) {
        IntOpenHashSet active = SWEEP_ACTIVE_RULES.get(world);
        if (active == null) {
            active = new IntOpenHashSet();
            WorldEventSnapshot snapshot = WorldEventSnapshot.of(world);
            for (Int2ObjectMap.Entry<SpawnConditions> rule : DESPAWN_RULE_CONDITIONS.int2ObjectEntrySet()) {
                if (rule.getValue().matchesEvents(snapshot)) {
                    active.add(rule.getIntKey());
                }
            }
            SWEEP_ACTIVE_RULES.put(world, active);
        }
        return active;
    }

    /** True while any whitelist row the mob spawned under still has its events active. */
    private static boolean isEventStillActive(int[] ruleIds, IntOpenHashSet activeIds) {
        boolean anyKnown = false;
        for (int id : ruleIds) {
            if (activeIds.contains(id)) {
                return true;
            }
            anyKnown |= DESPAWN_RULE_CONDITIONS.containsKey(id);
        }
        // Rows edited or removed since the mob spawned no longer define an event; keep the mob.
        return !anyKnown;
    }

    private static void markEventSpawn(EntityLivingBase entity, RuleSet ruleSet,
            World world, int x, int y, int z, BiomeGenBase biome) {
        int[] ruleIds = ruleSet.getEventDespawnRuleIds(world, x, y, z, biome);
        if (ruleIds.length == 0) {
            return;
        }

        NBTTagCompound data = entity.getEntityData();
        data.setBoolean(EVENT_DESPAWN_MARKER, true);
        data.setIntArray(EVENT_DESPAWN_RULES, ruleIds);
    }

    private static void clearEventDespawnMarker(NBTTagCompound data) {
        data.removeTag(EVENT_DESPAWN_MARKER);
        data.removeTag(EVENT_DESPAWN_RULES);
    }

    private static boolean isTamed(EntityLivingBase entity) {
        if (entity instanceof EntityTameable && ((EntityTameable) entity).isTamed()) {
            return true;
        }
        if (entity instanceof EntityHorse && ((EntityHorse) entity).isTame()) {
            return true;
        }
        if (entity instanceof EntityChester && ((EntityChester) entity).isTamed()) {
            return true;
        }
        if (entity instanceof IEntityOwnable) {
            IEntityOwnable ownable = (IEntityOwnable) entity;
            String ownerId = ownable.func_152113_b();
            return ownable.getOwner() != null || (ownerId != null && !ownerId.isEmpty());
        }
        return entity instanceof EntityFamiliar
                && ((EntityFamiliar) entity).owner != null
                && !((EntityFamiliar) entity).owner.isEmpty();
    }

    private static void registerWhitelistSpawns(RuleSet ruleSet) {
        for (SpawnRule rule : ruleSet.whitelist) {
            Int2ObjectLinkedOpenHashMap<List<BiomeGenBase>> biomesByWeight = collectRegistrationBiomesByWeight(rule);
            for (Int2ObjectMap.Entry<List<BiomeGenBase>> entry : biomesByWeight.int2ObjectEntrySet()) {
                if (entry.getIntKey() <= 0 || entry.getValue().isEmpty()) {
                    continue;
                }
                EntityRegistry.addSpawn(
                        ruleSet.entityClass,
                        entry.getIntKey(),
                        rule.minGroup,
                        rule.maxGroup,
                        ruleSet.creatureType,
                        entry.getValue().toArray(new BiomeGenBase[entry.getValue().size()])
                );
            }
        }
    }

    /** Filter before the weighted roll; inactive events must not consume spawn attempts. */
    public static BiomeGenBase.SpawnListEntry selectSpawn(
            World world, List<BiomeGenBase.SpawnListEntry> candidates,
            EnumCreatureType creatureType, int x, int y, int z) {
        if (world == null || candidates == null || candidates.isEmpty()) {
            return null;
        }

        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        boolean hostileAllowed = HostileSpawnRules.allowsNaturalHostileSpawning(world);
        int dimension = world.provider.dimensionId;
        int size = candidates.size();
        if (selectWeights.length < size) {
            int capacity = Math.max(size, selectWeights.length * 2);
            selectWeights = new long[capacity];
            selectRuleSets = new RuleSet[capacity];
        }
        long[] weights = selectWeights;
        // Each candidate's rule set is looked up once per roll and reused by the weighting and the final pick.
        RuleSet[] ruleSets = selectRuleSets;
        int pickStamp = ++selectStamp;
        long total = 0;
        for (int i = 0; i < size; i++) {
            BiomeGenBase.SpawnListEntry candidate = candidates.get(i);
            RuleSet rules = ACTIVE_RULES.get(candidate.entityClass);
            ruleSets[i] = rules;
            long weight;
            if (rules != null && rules.pickStamp == pickStamp) {
                // A mob with configured rules is weighted by its rules, not by the entry, so only its first entry in
                // the list may count. Further entries (several rule rows in one biome, or another mod's entry that
                // could not be removed from an add-only list) would otherwise multiply its share. O(1) per entry:
                // each rule set remembers the last pick it was counted in.
                weight = 0;
            } else {
                if (rules != null) rules.pickStamp = pickStamp;
                weight = activeWeight(candidate, rules, world, dimension, biome, x, y, z, hostileAllowed);
            }
            weights[i] = weight;
            total += weight;
        }
        if (total == 0) return null;
        long roll = (long) (world.rand.nextDouble() * total);
        BiomeGenBase.SpawnListEntry picked = null;
        for (int i = 0; i < size; i++) {
            long weight = weights[i];
            if (roll >= weight) { roll -= weight; continue; }
            RuleSet rules = ruleSets[i];
            if (rules == null) { picked = candidates.get(i); break; }
            SpawnRule[] whitelist = rules.whitelistRules;
            for (int r = 0; r < whitelist.length; r++) {
                SpawnRule rule = whitelist[r];
                if (!rule.matchesWhitelist(dimension, biome) || !rule.conditions.matches(world, x, y, z)) continue;
                int ruleWeight = rule.getRegistrationWeight(biome);
                if (roll < ruleWeight) { picked = rule.spawnEntry; break; }
                roll -= ruleWeight;
            }
            if (picked != null) break;
        }
        return picked;
    }

    /** Add active configured mobs before potential-spawn event handlers run. */
    public static List<BiomeGenBase.SpawnListEntry> addConfiguredCandidates(
            World world, EnumCreatureType creatureType,
            List<BiomeGenBase.SpawnListEntry> candidates, int x, int y, int z) {
        if (world == null || creatureType == null || candidates == null) {
            return candidates;
        }

        RuleSet[] ruleSets = RULES_BY_TYPE[creatureType.ordinal()];
        if (ruleSets.length == 0) {
            return candidates;
        }
        List<BiomeGenBase.SpawnListEntry> expandedCandidates = candidates;
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        if (biome != null && biome.biomeID >= 0 && biome.biomeID < MISSING_BY_BIOME.length) {
            int typeIndex = creatureType.ordinal();
            RuleSet[][] missingForBiome = MISSING_BY_BIOME[biome.biomeID];
            // Fast path: the candidates are still the biome's own list as indexed at startup, so only rows whose
            // mob is not in that list need checking (usually none).
            if (missingForBiome != null && candidates == biome.getSpawnableList(creatureType)
                    && candidates.size() == MISSING_LIST_SIZE[biome.biomeID][typeIndex]) {
                ruleSets = missingForBiome[typeIndex];
            }
        }
        for (RuleSet ruleSet : ruleSets) {
            if (containsEntityClass(candidates, ruleSet.entityClass)
                    || !ruleSet.allows(world, x, y, z, biome)) {
                continue;
            }

            if (expandedCandidates == candidates) {
                // Reused server-thread scratch list: the expanded list only lives for this spawnRandomCreature call
                // (potential-spawns event, then selectSpawn), so no allocation per spawn attempt.
                expandedCandidates = SCRATCH_CANDIDATES;
                expandedCandidates.clear();
                expandedCandidates.addAll(candidates);
            }
            // Some dimension providers return a custom list instead of the biome
            // registry. Add configured entries here so dimension rules do not
            // depend on that provider exposing the target mob first.
            expandedCandidates.add(ruleSet.candidateEntry);
        }
        return expandedCandidates;
    }

    private static boolean containsEntityClass(
            List<BiomeGenBase.SpawnListEntry> candidates,
            Class<? extends EntityLiving> entityClass) {
        for (BiomeGenBase.SpawnListEntry candidate : candidates) {
            if (candidate != null && candidate.entityClass == entityClass) {
                return true;
            }
        }
        return false;
    }

    /** Natural spawn rules for one candidate, with its rule set, the biome and hostile window resolved once per roll. */
    private static long activeWeight(BiomeGenBase.SpawnListEntry candidate, RuleSet rules, World world, int dimension,
            BiomeGenBase biome, int x, int y, int z, boolean hostileAllowed) {
        if (!hostileAllowed && HostileSpawnRules.isHostileClass(candidate.entityClass)) return 0;
        if (rules == null) {
            return biome != null && isWhitelistOnlyBiome(biome.biomeID) || isBlacklistedOnly(candidate.entityClass, world, x, y, z, biome)
                    ? 0 : Math.max(0, candidate.itemWeight);
        }
        if (anyBlacklistMatches(rules.blacklistRules, world, dimension, x, y, z, biome)) return 0;
        SpawnRule[] whitelist = rules.whitelistRules;
        long weight = 0;
        for (int i = 0; i < whitelist.length; i++) {
            SpawnRule rule = whitelist[i];
            if (rule.matchesWhitelist(dimension, biome) && rule.conditions.matches(world, x, y, z)) {
                weight += rule.getRegistrationWeight(biome);
            }
        }
        return weight;
    }

    /** Biome and dimension first (bit tests), conditions last; blacklist rows match by biome alone. */
    private static boolean anyBlacklistMatches(SpawnRule[] rules, World world, int dimension, int x, int y, int z,
            BiomeGenBase biome) {
        for (int i = 0; i < rules.length; i++) {
            SpawnRule rule = rules[i];
            if (rule.matches(dimension, biome) && rule.conditions.matches(world, x, y, z)) return true;
        }
        return false;
    }

    private static boolean anyWhitelistMatches(SpawnRule[] rules, World world, int dimension, int x, int y, int z,
            BiomeGenBase biome) {
        for (int i = 0; i < rules.length; i++) {
            SpawnRule rule = rules[i];
            if (rule.matchesWhitelist(dimension, biome) && rule.conditions.matches(world, x, y, z)) return true;
        }
        return false;
    }

    private static Int2ObjectLinkedOpenHashMap<List<BiomeGenBase>> collectRegistrationBiomesByWeight(SpawnRule rule) {
        Int2ObjectLinkedOpenHashMap<List<BiomeGenBase>> out = new Int2ObjectLinkedOpenHashMap<List<BiomeGenBase>>();
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        if (biomes == null) {
            return out;
        }

        for (BiomeGenBase biome : biomes) {
            if (biome != null && rule.matchesRegistrationBiome(biome)) {
                int weight = rule.getRegistrationWeight(biome);
                List<BiomeGenBase> weightedBiomes = out.get(weight);
                if (weightedBiomes == null) {
                    weightedBiomes = new ArrayList<BiomeGenBase>();
                    out.put(weight, weightedBiomes);
                }
                weightedBiomes.add(biome);
            }
        }
        return out;
    }

    private static void removeExistingSpawns(Class<? extends EntityLiving> entityClass) {
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        if (biomes == null || entityClass == null) {
            return;
        }

        for (BiomeGenBase biome : biomes) {
            if (biome != null) {
                removeExistingSpawns(entityClass, biome);
            }
        }
    }

    private static void removeExistingSpawns(Class<? extends EntityLiving> entityClass, BiomeGenBase biome) {
        for (EnumCreatureType creatureType : EnumCreatureType.values()) {
            List spawnList = biome.getSpawnableList(creatureType);
            if (spawnList == null) {
                continue;
            }
            Iterator iterator = spawnList.iterator();
            while (iterator.hasNext()) {
                Object entryObj = iterator.next();
                if (entryObj instanceof BiomeGenBase.SpawnListEntry
                        && ((BiomeGenBase.SpawnListEntry) entryObj).entityClass == entityClass
                        && !tryRemove(iterator)) {
                    break;
                }
            }
        }
    }

    /**
     * Removes the current spawn entry. Some mods (DragonAPI) give biomes add-only spawn lists, which signal that through
     * the List contract with UnsupportedOperationException; those lists keep the entry. That is safe because
     * selectSpawn weighs configured mobs by their rules (counting each class once) and gives whitelist-only biomes
     * zero weight for other mobs, so a leftover entry cannot spawn anything the rules do not allow.
     *
     * @return false when the list does not support removal; the caller stops editing that list
     */
    private static boolean tryRemove(Iterator iterator) {
        try {
            iterator.remove();
            return true;
        } catch (UnsupportedOperationException addOnlyList) {
            return false;
        }
    }

    private static void removeUnwhitelistedSpawnsFromWhitelistOnlyBiomes() {
        if (WHITELIST_ONLY_BIOME_IDS.isEmpty()) {
            return;
        }

        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        if (biomes == null) {
            return;
        }

        for (BiomeGenBase biome : biomes) {
            if (biome == null || !isWhitelistOnlyBiome(biome.biomeID)) {
                continue;
            }

            EnumCreatureType[] creatureTypes = EnumCreatureType.values();
            for (EnumCreatureType creatureType : creatureTypes) {
                List spawnList = biome.getSpawnableList(creatureType);
                if (spawnList == null) {
                    continue;
                }

                Iterator iterator = spawnList.iterator();
                while (iterator.hasNext()) {
                    Object entryObj = iterator.next();
                    if (!(entryObj instanceof BiomeGenBase.SpawnListEntry)) {
                        continue;
                    }

                    Class entityClass = ((BiomeGenBase.SpawnListEntry) entryObj).entityClass;
                    RuleSet ruleSet = ACTIVE_RULES.get(entityClass);
                    if ((ruleSet == null || !ruleSet.allowsBiomeIgnoringDimension(biome)) && !tryRemove(iterator)) {
                        break;
                    }
                }
            }
        }
    }

    private static List<SpawnRule> parseRules(String[] entries, boolean whitelist) {
        List<SpawnRule> rules = new ArrayList<SpawnRule>();
        if (entries == null) {
            return rules;
        }

        for (String raw : entries) {
            try {
                String trimmed = raw == null ? "" : raw.trim();
                int bar = trimmed.indexOf('|');
                String mobName = (bar < 0 ? trimmed : trimmed.substring(0, bar)).trim();
                if (mobName.endsWith(":*") && !trimmed.startsWith("#")) {
                    // modid:* stands for one row per living entity that mod registered, all sharing the other fields.
                    List<Class<? extends EntityLiving>> mobs = livingClassesOfMod(mobName.substring(0, mobName.length() - 2).trim());
                    if (mobs.isEmpty()) {
                        FMLLog.warning("[RiftFlux] Spawn rule '%s' matches no living entity of mod '%s'.", raw, mobName);
                    } else {
                        FMLLog.info("[RiftFlux] Spawn rule '%s' expands to %d living entities of mod '%s'.", raw, mobs.size(), mobName);
                    }
                    String rest = bar < 0 ? "" : trimmed.substring(bar);
                    // Fields are parsed once and shared; each class keeps its own biome sets (pending biomes resolve per row).
                    SpawnConditions shared = null;
                    for (Class<? extends EntityLiving> mob : mobs) {
                        SpawnRule rule = SpawnRule.parse(EntityList.classToStringMapping.get(mob) + rest, whitelist, mob, shared);
                        if (rule == null) break;
                        shared = rule.conditions;
                        rules.add(rule);
                    }
                    continue;
                }
                SpawnRule rule = SpawnRule.parse(raw, whitelist);
                if (rule != null) rules.add(rule);
            } catch (IllegalArgumentException error) {
                // Config is an external boundary: reject the entire malformed rule, never broaden it.
                FMLLog.warning("[RiftFlux] Invalid spawn rule '%s': %s", raw, error.getMessage());
            }
        }
        return rules;
    }

    /** Every registered living entity of the mod; minecraft = entities no mod registered. */
    @SuppressWarnings("unchecked")
    static List<Class<? extends EntityLiving>> livingClassesOfMod(String modId) {
        List<Class<? extends EntityLiving>> out = new ArrayList<Class<? extends EntityLiving>>();
        for (Object entryObj : EntityList.classToStringMapping.entrySet()) {
            Map.Entry<?, ?> entry = (Map.Entry<?, ?>) entryObj;
            if (!(entry.getKey() instanceof Class) || !(entry.getValue() instanceof String)
                    || !EntityLiving.class.isAssignableFrom((Class<?>) entry.getKey())) {
                continue;
            }
            Class<? extends EntityLiving> type = (Class<? extends EntityLiving>) entry.getKey();
            EntityRegistry.EntityRegistration registration = EntityRegistry.instance().lookupModSpawn(type, false);
            String owner = registration == null || registration.getContainer() == null
                    ? "minecraft" : registration.getContainer().getModId();
            if (owner.equalsIgnoreCase(modId)) {
                out.add(type);
            }
        }
        return out;
    }

    private static IntSet parseWhitelistOnlyBiomes(String[] entries) {
        IntSet out = new IntLinkedOpenHashSet();
        if (entries == null) {
            return out;
        }

        for (String raw : entries) {
            out.addAll(SpawnRule.parseBiomeIdSet(raw, "WhitelistOnlyBiomes"));
        }
        return out;
    }

    private static void setWhitelistOnlyBiomes(IntSet biomeIds) {
        WHITELIST_ONLY_BIOME_IDS.clear();
        for (IntIterator iterator = REALM_SPAWN_BIOMES.keySet().iterator(); iterator.hasNext();) {
            WHITELIST_ONLY_BIOME_IDS.set(iterator.nextInt());
        }
        if (biomeIds == null) {
            return;
        }

        for (IntIterator iterator = biomeIds.iterator(); iterator.hasNext();) {
            int biomeId = iterator.nextInt();
            if (biomeId >= 0) {
                WHITELIST_ONLY_BIOME_IDS.set(biomeId);
            }
        }
    }

    private static boolean isWhitelistOnlyBiome(int biomeId) {
        return biomeId >= 0 && WHITELIST_ONLY_BIOME_IDS.get(biomeId);
    }

    /**
     * Whether the natural hostile spawn rules (grace period, moon phases, block light, surface time window, bright
     * daylight surface) reject a mob of this class here. The natural spawner asks this before building a mob, so
     * positions that would be rejected never pay for constructing one; CheckSpawn applies the same rule.
     */
    public static boolean rejectsNaturalSpawnBeforeCreation(Class<?> entityClass, World world, int x, int y, int z) {
        if (!HostileSpawnRules.isHostileClass(entityClass)) {
            return false;
        }
        return rejectsHostile(ACTIVE_RULES.get(entityClass), world, x, y, z, world.getBiomeGenForCoords(x, z));
    }

    private static boolean rejectsHostile(RuleSet ruleSet, World world, int x, int y, int z, BiomeGenBase biome) {
        boolean ownTime = ruleSet != null && ruleSet.overridesTime(world, x, y, z, biome);
        return !HostileSpawnRules.allowsNaturalHostileSpawnAt(world, x, y, z, ownTime)
                || !ownTime && isBrightDaylightSurface(world, x, y, z);
    }

    private static boolean isBrightDaylightSurface(World world, int x, int y, int z) {
        return world != null
                && world.provider != null
                && !world.provider.hasNoSky
                && world.isDaytime()
                && !world.isRaining()
                && !world.isThundering()
                && (world.canBlockSeeTheSky(x, y, z)
                || world.getSavedLightValue(EnumSkyBlock.Sky, x, y, z) >= 8);
    }

    @SuppressWarnings("unchecked")
    static Class<? extends EntityLiving> resolveLivingClass(String mobName) {
        if (mobName == null || mobName.trim().isEmpty()) {
            return null;
        }

        for (Object entryObj : EntityList.stringToClassMapping.entrySet()) {
            if (!(entryObj instanceof Map.Entry)) {
                continue;
            }

            Map.Entry<?, ?> entry = (Map.Entry<?, ?>) entryObj;
            Object rawName = entry.getKey();
            Object rawClass = entry.getValue();
            if (!(rawName instanceof String) || !(rawClass instanceof Class)) {
                continue;
            }

            Class<?> entityClass = (Class<?>) rawClass;
            if (!EntityLiving.class.isAssignableFrom(entityClass)) {
                continue;
            }

            if (matchesEntityName(mobName, (String) rawName, entityClass)) {
                return (Class<? extends EntityLiving>) entityClass;
            }
        }

        return null;
    }

    private static boolean matchesEntityName(String configuredName, String registeredName, Class<?> entityClass) {
        if (hasRiftFluxEntityPrefix(configuredName) && !isRiftFluxEntity(registeredName, entityClass)) {
            return false;
        }

        String configured = ConfigResolver.stripKnownEntityPrefixes(ConfigResolver.normalizeToken(configuredName));
        String configuredPath = ConfigResolver.stripKnownEntityPrefixes(ConfigResolver.normalizeToken(stripNamespace(configuredName)));
        if (configured.isEmpty() && configuredPath.isEmpty()) {
            return false;
        }

        String registered = ConfigResolver.stripKnownEntityPrefixes(ConfigResolver.normalizeToken(registeredName));
        String registeredPath = ConfigResolver.stripKnownEntityPrefixes(ConfigResolver.normalizeToken(stripNamespace(registeredName)));
        String simple = ConfigResolver.stripKnownEntityPrefixes(ConfigResolver.normalizeToken(entityClass.getSimpleName()));
        String full = ConfigResolver.normalizeToken(entityClass.getName());

        return configured.equals(registered)
                || configured.equals(registeredPath)
                || configured.equals(simple)
                || configured.equals(full)
                || configuredPath.equals(registered)
                || configuredPath.equals(registeredPath)
                || configuredPath.equals(simple)
                || configuredPath.equals(full);
    }

    private static boolean hasRiftFluxEntityPrefix(String configuredName) {
        if (configuredName == null) {
            return false;
        }

        String trimmed = configuredName.trim().toLowerCase(Locale.ROOT);
        if (trimmed.startsWith("riftflux:") || trimmed.startsWith("riftflux.")) {
            return true;
        }
        return ConfigResolver.normalizeToken(configuredName).startsWith("riftflux");
    }

    private static boolean isRiftFluxEntity(String registeredName, Class<?> entityClass) {
        if (entityClass != null && entityClass.getName().startsWith("com.voidsrift.riftflux.")) {
            return true;
        }
        return registeredName != null && ConfigResolver.normalizeToken(registeredName).startsWith("riftflux");
    }

    private static String stripNamespace(String value) {
        if (value == null) {
            return "";
        }
        int colon = value.indexOf(':');
        int dot = value.indexOf('.');
        int split = colon >= 0 ? colon : dot;
        return split >= 0 && split + 1 < value.length() ? value.substring(split + 1) : value;
    }

    /**
     * Spawn list a whitelisted mob is registered into. Mobs that already have natural spawns keep their mod's
     * choice; otherwise each module's own declaration, then the vanilla class hierarchy, decides.
     */
    private static EnumCreatureType inferCreatureType(Class<? extends EntityLiving> entityClass) {
        EnumCreatureType registeredType = findRegisteredCreatureType(entityClass);
        if (registeredType != null) {
            return registeredType;
        }
        EnumCreatureType creepType = com.voidsrift.riftflux.morecreeps.MoreCreepsContent.getCreatureType(entityClass);
        if (creepType != null) {
            return creepType;
        }
        EnumCreatureType aquaticType = com.voidsrift.riftflux.aquaticabyss.AquaticAbyssContent.getCreatureType(entityClass);
        if (aquaticType != null) {
            return aquaticType;
        }
        if (com.voidsrift.riftflux.axolotl.EntityAxolotl.class.isAssignableFrom(entityClass)
                || EntityWaterMob.class.isAssignableFrom(entityClass)) {
            return EnumCreatureType.waterCreature;
        }
        if (EntityAnimal.class.isAssignableFrom(entityClass)) {
            return EnumCreatureType.creature;
        }
        if (EntityAmbientCreature.class.isAssignableFrom(entityClass)) {
            return EnumCreatureType.ambient;
        }
        if (IMob.class.isAssignableFrom(entityClass)) {
            return EnumCreatureType.monster;
        }
        return EnumCreatureType.creature;
    }

    private static EnumCreatureType findRegisteredCreatureType(Class<? extends EntityLiving> entityClass) {
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        if (biomes == null || entityClass == null) {
            return null;
        }

        EnumCreatureType[] creatureTypes = EnumCreatureType.values();
        int[] counts = new int[creatureTypes.length];
        for (BiomeGenBase biome : biomes) {
            if (biome == null) {
                continue;
            }
            for (EnumCreatureType creatureType : creatureTypes) {
                List spawnList = biome.getSpawnableList(creatureType);
                if (spawnList == null) {
                    continue;
                }
                for (Object entryObj : spawnList) {
                    if (entryObj instanceof BiomeGenBase.SpawnListEntry
                            && ((BiomeGenBase.SpawnListEntry) entryObj).entityClass == entityClass) {
                        counts[creatureType.ordinal()]++;
                        break;
                    }
                }
            }
        }

        int bestIndex = -1;
        int bestCount = 0;
        for (int i = 0; i < counts.length; i++) {
            if (counts[i] > bestCount) {
                bestCount = counts[i];
                bestIndex = i;
            }
        }
        return bestIndex < 0 ? null : creatureTypes[bestIndex];
    }

    private static final class RuleSet {
        private final Class<? extends EntityLiving> entityClass;
        private final EnumCreatureType creatureType;
        /** Builds this row's mobs when the row names a spawn factory; null for registered entities. */
        private final FactorySpawnListEntry.Factory factory;
        /** Entry added to dimension-provided candidate lists; its weight is replaced by the rule weights. */
        private final BiomeGenBase.SpawnListEntry candidateEntry;
        /** Rows while rules are being collected at startup; spawn checks read the frozen arrays below. */
        private final ObjectArrayList<SpawnRule> whitelist = new ObjectArrayList<SpawnRule>();
        private final ObjectArrayList<SpawnRule> blacklist = new ObjectArrayList<SpawnRule>();
        /** Frozen copies read by every spawn check: indexed loops, no iterator per call. */
        private SpawnRule[] whitelistRules = NO_RULES;
        private SpawnRule[] blacklistRules = NO_RULES;
        /** Whether any whitelist row has its own time window; otherwise overridesTime is always false. */
        private boolean anyTimeWindow;
        /** Whether any whitelist row despawns after its events; otherwise no mob of this set is marked. */
        private boolean anyEventDespawn;
        /** Last selectSpawn call this rule set was counted in; server thread only. */
        private int pickStamp;

        /** Called once every row is attached, before any spawn check. */
        private void freeze() {
            whitelistRules = whitelist.toArray(NO_RULES);
            blacklistRules = blacklist.toArray(NO_RULES);
            anyTimeWindow = false;
            anyEventDespawn = false;
            for (SpawnRule rule : whitelistRules) {
                anyTimeWindow |= rule.conditions.hasTimeWindow();
                anyEventDespawn |= rule.despawnAfterEvent && rule.conditions.hasEventTrigger();
            }
        }

        private RuleSet(Class<? extends EntityLiving> entityClass, EnumCreatureType creatureType,
                FactorySpawnListEntry.Factory factory) {
            this.entityClass = entityClass;
            this.creatureType = creatureType;
            this.factory = factory == null ? null : world -> {
                // Factory rows build several mob classes behind one representative; map each built class back
                // to this row so spawn checks and event despawning find it.
                EntityLiving mob = factory.create(world);
                if (mob != null && !ACTIVE_RULES.containsKey(mob.getClass())) {
                    ACTIVE_RULES.put(mob.getClass(), this);
                }
                return mob;
            };
            this.candidateEntry = factory == null
                    ? new BiomeGenBase.SpawnListEntry(entityClass, 1, 1, 1)
                    : new FactorySpawnListEntry(entityClass, 1, 1, 1, factory);
        }

        private boolean overridesTime(World world, int x, int y, int z, BiomeGenBase biome) {
            if (!anyTimeWindow) {
                return false;
            }
            int dimension = world.provider.dimensionId;
            SpawnRule[] rules = whitelistRules;
            for (int i = 0; i < rules.length; i++) {
                SpawnRule rule = rules[i];
                if (rule.conditions.hasTimeWindow() && rule.matchesWhitelist(dimension, biome)
                        && rule.conditions.matches(world, x, y, z)) return true;
            }
            return false;
        }

        private boolean allows(World world, int x, int y, int z, BiomeGenBase biome) {
            int dimension = world.provider.dimensionId;
            return !anyBlacklistMatches(blacklistRules, world, dimension, x, y, z, biome)
                    && anyWhitelistMatches(whitelistRules, world, dimension, x, y, z, biome);
        }

        /** Ids of the matching despawn-after-event rows; the mob stays while any of their events holds. */
        private int[] getEventDespawnRuleIds(World world, int x, int y, int z, BiomeGenBase biome) {
            if (!anyEventDespawn) {
                return EMPTY_IDS;
            }
            int dimension = world.provider.dimensionId;
            IntArrayList ids = null;
            SpawnRule[] rules = whitelistRules;
            for (int i = 0; i < rules.length; i++) {
                SpawnRule rule = rules[i];
                if (rule.despawnAfterEvent
                        && rule.conditions.hasEventTrigger()
                        && rule.matchesWhitelist(dimension, biome)
                        && rule.conditions.matches(world, x, y, z)) {
                    if (ids == null) {
                        ids = new IntArrayList(2);
                    }
                    ids.add(rule.id);
                }
            }
            return ids == null ? EMPTY_IDS : ids.toIntArray();
        }

        private boolean allowsBiomeIgnoringDimension(BiomeGenBase biome) {
            for (SpawnRule rule : blacklist) {
                if (rule.conditions.isUnconditional() && rule.matchesBiome(biome)) {
                    return false;
                }
            }
            for (SpawnRule rule : whitelist) {
                if (rule.matchesRegistrationBiome(biome)) {
                    return true;
                }
            }
            return false;
        }
    }

    private static final class SpawnRule {
        private final SpawnConditions conditions;
        /** Stable id of this row (hash of its text), stored on event-spawned mobs to find their row again. */
        private int id;
        private final String mobName;
        /** Entity class known at parse time (modid:* rows); null when mobName is resolved at init. */
        private Class<? extends EntityLiving> resolvedClass;
        private final int weight;
        private final int minGroup;
        private final int maxGroup;
        private final boolean despawnAfterEvent;
        private final IntSet dimensions;
        private final Set<BiomeDictionary.Type> biomeTypes;
        private final IntSet biomeIds;
        private final boolean anyBiome;
        private final BitSet matchingBiomeIds;
        private final Int2IntMap biomeWeights;
        /** Biome names not registered yet at startup (for example AM2's Moo Moo Farm, created with its dimension). */
        private final List<String> pendingBiomeNames;
        /** Weight override per pending name, or -1 for the row weight. */
        private final it.unimi.dsi.fastutil.ints.IntList pendingBiomeWeights;
        /** The whitelist rule set this row belongs to; null for blacklist rows. */
        private RuleSet ruleSet;
        /** Entry handed to the spawner when this rule wins the roll; only class and group size are read. */
        private BiomeGenBase.SpawnListEntry spawnEntry;
        private SpawnRule(
                String mobName,
                int weight,
                int minGroup,
                int maxGroup,
                boolean despawnAfterEvent,
                IntSet dimensions,
                Set<BiomeDictionary.Type> biomeTypes,
                IntSet biomeIds,
                Int2IntMap biomeWeights,
                List<String> pendingBiomeNames,
                it.unimi.dsi.fastutil.ints.IntList pendingBiomeWeights,
                SpawnConditions conditions
        ) {
            this.conditions = conditions;
            this.mobName = mobName;
            this.weight = weight;
            this.minGroup = minGroup;
            this.maxGroup = maxGroup;
            this.despawnAfterEvent = despawnAfterEvent;
            this.dimensions = dimensions;
            this.biomeTypes = biomeTypes;
            this.biomeIds = biomeIds;
            this.pendingBiomeNames = pendingBiomeNames;
            this.pendingBiomeWeights = pendingBiomeWeights;
            // A row whose biome names are only pending is restricted to those biomes, never widened to every biome.
            this.anyBiome = biomeTypes.isEmpty() && biomeIds.isEmpty() && pendingBiomeNames.isEmpty();
            this.matchingBiomeIds = compileMatchingBiomeIds(biomeTypes, biomeIds);
            this.biomeWeights = biomeWeights;
        }

        private static SpawnRule parse(String raw, boolean whitelist) {
            return parse(raw, whitelist, null, null);
        }

        /**
         * @param resolved the entity class when the caller already knows it (modid:* rows), or null to resolve the name
         * @param shared conditions already parsed from identical fields (modid:* rows), or null to parse them
         */
        private static SpawnRule parse(String raw, boolean whitelist, Class<? extends EntityLiving> resolved,
                SpawnConditions shared) {
            if (raw == null) {
                return null;
            }

            String trimmed = raw.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                return null;
            }

            String[] parts = trimmed.split("\\|", -1);
            String mobName = getPart(parts, 0);
            if (mobName.isEmpty()) {
                return null;
            }

            int weight = whitelist ? parsePositiveInt(getPart(parts, 1), 0) : 0;
            if (whitelist && weight <= 0) {
                return null;
            }

            int[] group = parseGroupSize(getPart(parts, 2));
            BiomeSelectorParse biomeSelectors = parseBiomeSelectors(getPart(parts, 5), mobName);
            SpawnConditions conditions = shared != null ? shared : SpawnConditions.parse(parts);
            SpawnRule rule = new SpawnRule(
                    mobName,
                    weight,
                    group[0],
                    group[1],
                    parseBoolean(getPart(parts, 10), conditions.hasEventTrigger()),
                    parseIntegerSet(getPart(parts, 3)),
                    parseBiomeTypeSet(getPart(parts, 4)),
                    biomeSelectors.biomeIds,
                    biomeSelectors.biomeWeights,
                    biomeSelectors.pendingNames,
                    biomeSelectors.pendingWeights,
                    conditions
            );
            rule.id = trimmed.hashCode();
            rule.resolvedClass = resolved;
            return rule;
        }

        private boolean matches(int dimension, BiomeGenBase biome) {
            return matchesDimension(dimension) && matchesBiome(biome);
        }

        private boolean matchesWhitelist(int dimension, BiomeGenBase biome) {
            return matchesDimension(dimension) && matchesRegistrationBiome(biome);
        }

        private boolean matchesRegistrationBiome(BiomeGenBase biome) {
            if (!matchesBiome(biome)) return false;
            if (biome.biomeID < 0 || !REALM_BIOME_IDS.get(biome.biomeID)) return true;
            int realm = REALM_SPAWN_BIOMES.get(biome.biomeID);
            return dimensions.contains(realm) || (dimensions.isEmpty() && biomeIds.contains(biome.biomeID));
        }

        private boolean matchesDimension(int dimension) {
            return dimensions.isEmpty() || dimensions.contains(dimension);
        }

        private boolean matchesBiome(BiomeGenBase biome) {
            if (biome == null) {
                return false;
            }
            if (anyBiome) {
                return true;
            }
            return biome.biomeID >= 0 && matchingBiomeIds.get(biome.biomeID);
        }

        private int getRegistrationWeight(BiomeGenBase biome) {
            if (biome == null) {
                return weight;
            }
            return biomeWeights.getOrDefault(biome.biomeID, weight);
        }

        private static String getPart(String[] parts, int index) {
            return parts != null && index >= 0 && index < parts.length && parts[index] != null
                    ? parts[index].trim()
                    : "";
        }

        private static int parsePositiveInt(String value, int fallback) {
            if (value == null || value.trim().isEmpty()) {
                return fallback;
            }
            try {
                return Math.max(0, Integer.parseInt(value.trim()));
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }

        private static boolean parseBoolean(String value, boolean defaultValue) {
            if (value == null || value.trim().isEmpty()) {
                return defaultValue;
            }
            if ("true".equalsIgnoreCase(value.trim())) {
                return true;
            }
            if ("false".equalsIgnoreCase(value.trim())) {
                return false;
            }
            throw new IllegalArgumentException("Event despawn flag must be true or false: " + value);
        }

        private static int[] parseGroupSize(String value) {
            if (value == null || value.trim().isEmpty()) {
                return new int[]{1, 1};
            }

            String trimmed = value.trim();
            String[] parts = trimmed.split("-", 2);
            int min = parsePositiveInt(parts[0], 1);
            int max = parts.length > 1 ? parsePositiveInt(parts[1], min) : min;
            min = Math.max(1, min);
            max = Math.max(min, max);
            return new int[]{min, max};
        }

        private static IntSet parseIntegerSet(String value) {
            IntSet out = new IntLinkedOpenHashSet();
            if (value == null || value.trim().isEmpty()) {
                return out;
            }

            String[] parts = value.trim().split("[,; ]+");
            for (String part : parts) {
                if (part == null) {
                    continue;
                }
                String token = part.trim();
                if (token.isEmpty() || !ConfigResolver.isInteger(token)) {
                    continue;
                }
                out.add(Integer.valueOf(token));
            }
            return out;
        }

        private static Set<BiomeDictionary.Type> parseBiomeTypeSet(String value) {
            Set<BiomeDictionary.Type> out = new ObjectLinkedOpenHashSet<BiomeDictionary.Type>();
            if (value == null || value.trim().isEmpty()) {
                return out;
            }

            String[] parts = value.trim().split("[,;]+");
            for (String part : parts) {
                if (part == null) {
                    continue;
                }
                String token = part.trim();
                if (token.isEmpty()) {
                    continue;
                }

                String normalized = token.toUpperCase(Locale.ROOT);
                if (normalized.startsWith("TYPE:")) {
                    normalized = normalized.substring(5).trim();
                }
                if ("MAGIC".equals(normalized)) {
                    normalized = "MAGICAL";
                }
                if ("ICE".equals(normalized) || "ICY".equals(normalized)) {
                    normalized = "SNOWY";
                }

                try {
                    out.add(BiomeDictionary.Type.valueOf(normalized));
                } catch (IllegalArgumentException ignored) {
                }
            }
            return out;
        }

        private static BitSet compileMatchingBiomeIds(Set<BiomeDictionary.Type> biomeTypes, IntSet biomeIds) {
            BitSet out = new BitSet();
            if (biomeIds != null) {
                for (IntIterator iterator = biomeIds.iterator(); iterator.hasNext();) {
                    int biomeId = iterator.nextInt();
                    if (biomeId >= 0) {
                        out.set(biomeId);
                    }
                }
            }

            if (biomeTypes == null || biomeTypes.isEmpty()) {
                return out;
            }

            BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
            if (biomes == null) {
                return out;
            }

            for (BiomeGenBase biome : biomes) {
                if (biome == null || biome.biomeID < 0) {
                    continue;
                }

                for (BiomeDictionary.Type type : biomeTypes) {
                    if (BiomeDictionary.isBiomeOfType(biome, type)) {
                        out.set(biome.biomeID);
                        break;
                    }
                }
            }
            return out;
        }

        private static IntSet parseBiomeIdSet(String value, String mobName) {
            return parseBiomeSelectors(value, mobName).biomeIds;
        }

        private static BiomeSelectorParse parseBiomeSelectors(String value, String mobName) {
            IntSet out = new IntLinkedOpenHashSet();
            Int2IntMap weights = new Int2IntLinkedOpenHashMap();
            List<String> pendingNames = new ArrayList<String>(0);
            it.unimi.dsi.fastutil.ints.IntList pendingWeights = new it.unimi.dsi.fastutil.ints.IntArrayList(0);
            if (value == null || value.trim().isEmpty()) {
                return new BiomeSelectorParse(out, weights, pendingNames, pendingWeights);
            }

            String[] parts = value.trim().split("[,;]+");
            for (String part : parts) {
                if (part == null) {
                    continue;
                }
                String token = part.trim();
                if (token.isEmpty()) {
                    continue;
                }

                String rawToken = token;
                Integer weightOverride = null;
                int openParen = token.lastIndexOf('(');
                if (openParen > 0 && token.endsWith(")")) {
                    String weightText = token.substring(openParen + 1, token.length() - 1).trim();
                    if (ConfigResolver.isInteger(weightText)) {
                        weightOverride = Integer.valueOf(Math.max(0, ConfigResolver.parseIntSafe(weightText, 0)));
                        token = token.substring(0, openParen).trim();
                    }
                }

                String lowered = token.toLowerCase(Locale.ROOT);
                if (lowered.startsWith("id:")) {
                    token = token.substring(3).trim();
                    lowered = token.toLowerCase(Locale.ROOT);
                } else if (lowered.startsWith("name:")) {
                    token = token.substring(5).trim();
                    lowered = token.toLowerCase(Locale.ROOT);
                }

                if (ConfigResolver.isInteger(token)) {
                    Integer biomeId = Integer.valueOf(ConfigResolver.parseIntSafe(token, Integer.MIN_VALUE));
                    out.add(biomeId);
                    if (weightOverride != null) {
                        weights.put(biomeId, weightOverride);
                    }
                    continue;
                }

                if ("wheatfield".equals(lowered) || "name:wheatfield".equals(lowered)) {
                    Integer wheatfieldId = getWheatfieldBiomeId();
                    if (wheatfieldId != null) {
                        out.add(wheatfieldId);
                        if (weightOverride != null) {
                            weights.put(wheatfieldId, weightOverride);
                        }
                    }
                    continue;
                }

                Integer biomeId = resolveBiomeName(token);
                if (biomeId == null) {
                    biomeId = resolveBiomeName(stripNamespace(token));
                }
                if (biomeId != null) {
                    out.add(biomeId);
                    if (weightOverride != null) {
                        weights.put(biomeId, weightOverride);
                    }
                } else {
                    // Some biomes only exist once their dimension loads; resolve the name then (see resolvePendingBiomes).
                    pendingNames.add(token);
                    pendingWeights.add(weightOverride == null ? -1 : weightOverride.intValue());
                    FMLLog.info("[RiftFlux] Natural mob spawn biome '%s' in rule for '%s' is not registered yet; it will apply once that biome exists.", rawToken, mobName);
                }
            }
            return new BiomeSelectorParse(out, weights, pendingNames, pendingWeights);
        }

        private static Integer resolveBiomeName(String value) {
            String normalized = ConfigResolver.normalizeToken(value);
            if (normalized.isEmpty()) {
                return null;
            }

            BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
            if (biomes == null) {
                return null;
            }

            for (BiomeGenBase biome : biomes) {
                if (biome != null
                        && biome.biomeName != null
                        && normalized.equals(ConfigResolver.normalizeToken(biome.biomeName))) {
                    return Integer.valueOf(biome.biomeID);
                }
            }
            return null;
        }

        private static Integer getWheatfieldBiomeId() {
            return WheatfieldContent.wheatfieldBiome == null
                    ? null
                    : Integer.valueOf(WheatfieldContent.wheatfieldBiome.biomeID);
        }

        private static final class BiomeSelectorParse {
            private final IntSet biomeIds;
            private final Int2IntMap biomeWeights;
            private final List<String> pendingNames;
            private final it.unimi.dsi.fastutil.ints.IntList pendingWeights;

            private BiomeSelectorParse(IntSet biomeIds, Int2IntMap biomeWeights, List<String> pendingNames,
                    it.unimi.dsi.fastutil.ints.IntList pendingWeights) {
                this.biomeIds = biomeIds;
                this.biomeWeights = biomeWeights;
                this.pendingNames = pendingNames;
                this.pendingWeights = pendingWeights;
            }
        }

        /**
         * Resolves pending biome names that are registered now.
         *
         * @return the newly resolved biome ids, empty when nothing changed
         */
        private it.unimi.dsi.fastutil.ints.IntList resolvePendingBiomes() {
            it.unimi.dsi.fastutil.ints.IntList resolved = new it.unimi.dsi.fastutil.ints.IntArrayList(0);
            for (int i = this.pendingBiomeNames.size() - 1; i >= 0; i--) {
                String name = this.pendingBiomeNames.get(i);
                Integer biomeId = resolveBiomeName(name);
                if (biomeId == null) {
                    biomeId = resolveBiomeName(stripNamespace(name));
                }
                if (biomeId == null || biomeId.intValue() < 0) {
                    continue;
                }
                int id = biomeId.intValue();
                this.biomeIds.add(id);
                this.matchingBiomeIds.set(id);
                int weightOverride = this.pendingBiomeWeights.getInt(i);
                if (weightOverride >= 0) {
                    this.biomeWeights.put(id, weightOverride);
                }
                this.pendingBiomeNames.remove(i);
                this.pendingBiomeWeights.removeInt(i);
                resolved.add(id);
            }
            return resolved;
        }
    }
}
