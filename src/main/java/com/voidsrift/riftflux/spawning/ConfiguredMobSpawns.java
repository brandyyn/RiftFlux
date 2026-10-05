package com.voidsrift.riftflux.spawning;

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
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.server.MinecraftServer;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.entity.EntityList;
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
    private static final Set<EntityLivingBase> EVENT_DESPAWN_ENTITIES =
            Collections.newSetFromMap(new WeakHashMap<EntityLivingBase, Boolean>());
    /** Event conditions of every despawn-after-event whitelist row, by row id. */
    private static final Int2ObjectOpenHashMap<SpawnConditions> DESPAWN_RULE_CONDITIONS =
            new Int2ObjectOpenHashMap<SpawnConditions>();
    /** Blacklist rows for mobs that have no whitelist row, by entity class. */
    private static final Reference2ObjectOpenHashMap<Class<?>, List<SpawnRule>> BLACKLIST_ONLY =
            new Reference2ObjectOpenHashMap<Class<?>, List<SpawnRule>>();
    /** Rows naming biomes that were not registered at startup; resolved as worlds load. */
    private static final List<SpawnRule> PENDING_BIOME_RULES = new ArrayList<SpawnRule>();
    /** Whitelist mob names that build their mobs through a factory instead of a registered entity. */
    private static final Map<String, NamedFactory> NAMED_FACTORIES = new HashMap<String, NamedFactory>();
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
    private static final int[] EMPTY_IDS = new int[0];
    private static final BitSet WHITELIST_ONLY_BIOME_IDS = new BitSet();
    private static boolean initialized;

    private ConfiguredMobSpawns() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        List<SpawnRule> whitelist = parseRules(ModConfig.mobSpawnWhitelist, true);
        List<SpawnRule> blacklist = parseRules(ModConfig.mobSpawnBlacklist, false);
        setWhitelistOnlyBiomes(parseWhitelistOnlyBiomes(ModConfig.mobSpawnWhitelistOnlyBiomes));

        for (SpawnRule rule : whitelist) {
            NamedFactory namedFactory = NAMED_FACTORIES.get(rule.mobName.toLowerCase(Locale.ROOT));
            Class<? extends EntityLiving> entityClass = namedFactory != null
                    ? namedFactory.representativeClass : resolveLivingClass(rule.mobName);
            if (entityClass == null) {
                FMLLog.warning("[RiftFlux] Ignoring mob spawn whitelist entry with unknown living entity '%s'.", rule.mobName);
                continue;
            }
            if (rule.weight <= 0) {
                continue;
            }

            RuleSet ruleSet = ACTIVE_RULES.get(entityClass);
            if (ruleSet == null) {
                ruleSet = new RuleSet(entityClass, inferCreatureType(entityClass),
                        namedFactory == null ? null : namedFactory.factory);
                ACTIVE_RULES.put(entityClass, ruleSet);
            }
            ruleSet.whitelist.add(rule);
            rule.ruleSet = ruleSet;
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

        for (SpawnRule rule : blacklist) {
            Class<? extends EntityLiving> entityClass = resolveLivingClass(rule.mobName);
            if (entityClass == null) {
                FMLLog.warning("[RiftFlux] Ignoring mob spawn blacklist entry with unknown living entity '%s'.", rule.mobName);
                continue;
            }

            RuleSet ruleSet = ACTIVE_RULES.get(entityClass);
            if (ruleSet != null) {
                ruleSet.blacklist.add(rule);
            } else {
                // Mobs without whitelist rows keep their own natural spawns, minus what their blacklist rows exclude.
                List<SpawnRule> rules = BLACKLIST_ONLY.get(entityClass);
                if (rules == null) {
                    rules = new ArrayList<SpawnRule>(1);
                    BLACKLIST_ONLY.put(entityClass, rules);
                }
                rules.add(rule);
            }
            if (!rule.pendingBiomeNames.isEmpty()) {
                PENDING_BIOME_RULES.add(rule);
            }
        }

        for (RuleSet ruleSet : ACTIVE_RULES.values()) {
            removeExistingSpawns(ruleSet.entityClass);
            registerWhitelistSpawns(ruleSet);
        }
        removeUnwhitelistedSpawnsFromWhitelistOnlyBiomes();
        indexRulesByType();

        MinecraftForge.EVENT_BUS.register(new ConfiguredMobSpawns());
        FMLCommonHandler.instance().bus().register(new DespawnSweep());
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
    private static boolean isBlacklistedOnly(Class<?> entityClass, World world, int y, BiomeGenBase biome) {
        List<SpawnRule> rules = BLACKLIST_ONLY.get(entityClass);
        if (rules == null) {
            return false;
        }
        int dimension = world.provider.dimensionId;
        for (int i = 0, n = rules.size(); i < n; i++) {
            SpawnRule rule = rules.get(i);
            if (rule.matches(dimension, biome) && rule.conditions.matches(world, y)) {
                return true;
            }
        }
        return false;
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

        World world = event.entityLiving.worldObj;
        int x = MathHelper.floor_double(event.x);
        int y = MathHelper.floor_double(event.entityLiving.boundingBox.minY);
        int z = MathHelper.floor_double(event.z);
        RuleSet ruleSet = ACTIVE_RULES.get(event.entityLiving.getClass());
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        if (HostileSpawnRules.isHostile(event.entityLiving) && rejectsHostile(ruleSet, world, x, y, z, biome)) {
            event.setResult(Event.Result.DENY);
            return;
        }

        if (ruleSet == null && isBlacklistedOnly(event.entityLiving.getClass(), world, y, biome)) {
            event.setResult(Event.Result.DENY);
            return;
        }
        if (ruleSet == null && WHITELIST_ONLY_BIOME_IDS.isEmpty()) {
            return;
        }

        int dimension = world.provider == null ? 0 : world.provider.dimensionId;
        boolean whitelistOnlyBiome = biome != null && isWhitelistOnlyBiome(biome.biomeID);
        if (ruleSet == null) {
            if (whitelistOnlyBiome) {
                event.setResult(Event.Result.DENY);
            }
            return;
        }
        if (!ruleSet.allows(world, y, biome)) {
            event.setResult(Event.Result.DENY);
            return;
        }

        markEventSpawn(event.entityLiving, ruleSet, world, y, biome);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (event == null || event.world == null || event.world.isRemote
                || !(event.entity instanceof EntityLivingBase)) {
            return;
        }

        EntityLivingBase entity = (EntityLivingBase) event.entity;
        // Read without getEntityData(), which would create (and save) an empty compound on every mob.
        NBTTagCompound data = ((EntityCustomDataAccessor) entity).riftflux$getCustomEntityDataOrNull();
        if (data != null && data.getBoolean(EVENT_DESPAWN_MARKER)) {
            EVENT_DESPAWN_ENTITIES.add(entity);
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
            Iterator<EntityLivingBase> iterator = EVENT_DESPAWN_ENTITIES.iterator();
            while (iterator.hasNext()) {
                EntityLivingBase entity = iterator.next();
                if (entity.isDead || entity.worldObj == null) {
                    iterator.remove();
                } else if (!isEventStillActive(entity)) {
                    iterator.remove();
                    if (isTamed(entity)) {
                        clearEventDespawnMarker(entity.getEntityData());
                    } else {
                        entity.setDead();
                    }
                }
            }
        }
    }

    /** True while any whitelist row the mob spawned under still has its events active. */
    private static boolean isEventStillActive(EntityLivingBase entity) {
        int[] ruleIds = entity.getEntityData().getIntArray(EVENT_DESPAWN_RULES);
        if (ruleIds.length == 0) {
            return true;
        }
        WorldEventSnapshot snapshot = WorldEventSnapshot.of(entity.worldObj);
        boolean anyKnown = false;
        for (int id : ruleIds) {
            SpawnConditions conditions = DESPAWN_RULE_CONDITIONS.get(id);
            if (conditions == null) {
                continue;
            }
            anyKnown = true;
            if (conditions.matchesEvents(snapshot)) {
                return true;
            }
        }
        // Rows edited or removed since the mob spawned no longer define an event; keep the mob.
        return !anyKnown;
    }

    private static void markEventSpawn(EntityLivingBase entity, RuleSet ruleSet,
            World world, int y, BiomeGenBase biome) {
        int[] ruleIds = ruleSet.getEventDespawnRuleIds(world, y, biome);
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

    public static boolean allowsNaturalSpawn(Class entityClass, World world, int x, int y, int z) {
        if (entityClass == null || world == null) {
            return true;
        }
        if (HostileSpawnRules.isHostileClass(entityClass)
                && !HostileSpawnRules.allowsNaturalHostileSpawning(world)) {
            return false;
        }

        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        RuleSet ruleSet = ACTIVE_RULES.get(entityClass);
        if (ruleSet != null) {
            return ruleSet.allows(world, y, biome);
        }
        return (biome == null || !isWhitelistOnlyBiome(biome.biomeID)) && !isBlacklistedOnly(entityClass, world, y, biome);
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
        int size = candidates.size();
        if (selectWeights.length < size) {
            selectWeights = new long[Math.max(size, selectWeights.length * 2)];
        }
        long[] weights = selectWeights;
        long total = 0;
        int index = 0;
        for (BiomeGenBase.SpawnListEntry candidate : candidates) {
            long weight = activeWeight(candidate, world, biome, y, hostileAllowed);
            weights[index++] = weight;
            total += weight;
        }
        if (total == 0) return null;
        long roll = (long) (world.rand.nextDouble() * total);
        index = 0;
        for (BiomeGenBase.SpawnListEntry candidate : candidates) {
            long weight = weights[index++];
            if (roll >= weight) { roll -= weight; continue; }
            RuleSet rules = ACTIVE_RULES.get(candidate.entityClass);
            if (rules == null) return candidate;
            int dimension = world.provider.dimensionId;
            for (SpawnRule rule : rules.whitelist) {
                if (!rule.matches(dimension, biome) || !rule.conditions.matches(world, y)) continue;
                int ruleWeight = rule.getRegistrationWeight(biome);
                if (roll < ruleWeight) return rule.spawnEntry;
                roll -= ruleWeight;
            }
        }
        return null;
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
                    || !ruleSet.allows(world, y, biome)) {
                continue;
            }

            if (expandedCandidates == candidates) {
                expandedCandidates = new ArrayList<BiomeGenBase.SpawnListEntry>(candidates);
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

    /** Same rules as {@link #allowsNaturalSpawn}, with the biome and hostile window resolved once per roll. */
    private static long activeWeight(BiomeGenBase.SpawnListEntry candidate, World world,
            BiomeGenBase biome, int y, boolean hostileAllowed) {
        if (!hostileAllowed && HostileSpawnRules.isHostileClass(candidate.entityClass)) return 0;
        RuleSet rules = ACTIVE_RULES.get(candidate.entityClass);
        if (rules == null) {
            return biome != null && isWhitelistOnlyBiome(biome.biomeID) || isBlacklistedOnly(candidate.entityClass, world, y, biome)
                    ? 0 : Math.max(0, candidate.itemWeight);
        }
        int dimension = world.provider.dimensionId;
        for (SpawnRule rule : rules.blacklist) {
            if (rule.matches(dimension, biome) && rule.conditions.matches(world, y)) return 0;
        }
        long weight = 0;
        for (SpawnRule rule : rules.whitelist) {
            if (rule.matches(dimension, biome) && rule.conditions.matches(world, y)) {
                weight += rule.getRegistrationWeight(biome);
            }
        }
        return weight;
    }

    private static Int2ObjectLinkedOpenHashMap<List<BiomeGenBase>> collectRegistrationBiomesByWeight(SpawnRule rule) {
        Int2ObjectLinkedOpenHashMap<List<BiomeGenBase>> out = new Int2ObjectLinkedOpenHashMap<List<BiomeGenBase>>();
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        if (biomes == null) {
            return out;
        }

        for (BiomeGenBase biome : biomes) {
            if (biome != null && rule.matchesBiome(biome)) {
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
                        && ((BiomeGenBase.SpawnListEntry) entryObj).entityClass == entityClass) {
                    iterator.remove();
                }
            }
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
                    if (ruleSet == null || !ruleSet.allowsBiomeIgnoringDimension(biome)) {
                        iterator.remove();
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
                SpawnRule rule = SpawnRule.parse(raw, whitelist);
                if (rule != null) rules.add(rule);
            } catch (IllegalArgumentException error) {
                // Config is an external boundary: reject the entire malformed rule, never broaden it.
                FMLLog.warning("[RiftFlux] Invalid spawn rule '%s': %s", raw, error.getMessage());
            }
        }
        return rules;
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
        boolean ownTime = ruleSet != null && ruleSet.overridesTime(world, y, biome);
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
    private static Class<? extends EntityLiving> resolveLivingClass(String mobName) {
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
        private final List<SpawnRule> whitelist = new ArrayList<SpawnRule>();
        private final List<SpawnRule> blacklist = new ArrayList<SpawnRule>();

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

        private boolean overridesTime(World world, int y, BiomeGenBase biome) {
            int dimension = world.provider.dimensionId;
            for (SpawnRule rule : whitelist) {
                if (rule.matches(dimension, biome) && rule.conditions.hasTimeWindow()
                        && rule.conditions.matches(world, y)) return true;
            }
            return false;
        }

        private boolean allows(World world, int y, BiomeGenBase biome) {
            int dimension = world.provider.dimensionId;
            for (SpawnRule rule : blacklist) {
                if (rule.matches(dimension, biome) && rule.conditions.matches(world, y)) {
                    return false;
                }
            }
            for (SpawnRule rule : whitelist) {
                if (rule.matches(dimension, biome) && rule.conditions.matches(world, y)) {
                    return true;
                }
            }
            return false;
        }

        /** Ids of the matching despawn-after-event rows; the mob stays while any of their events holds. */
        private int[] getEventDespawnRuleIds(World world, int y, BiomeGenBase biome) {
            int dimension = world.provider.dimensionId;
            IntArrayList ids = null;
            for (SpawnRule rule : whitelist) {
                if (rule.despawnAfterEvent
                        && rule.conditions.hasEventTrigger()
                        && rule.matches(dimension, biome)
                        && rule.conditions.matches(world, y)) {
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
                if (rule.matchesBiome(biome)) {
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
            SpawnConditions conditions = SpawnConditions.parse(parts);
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
            return rule;
        }

        private boolean matches(int dimension, BiomeGenBase biome) {
            return matchesDimension(dimension) && matchesBiome(biome);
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
            Set<BiomeDictionary.Type> out = new LinkedHashSet<BiomeDictionary.Type>();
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
