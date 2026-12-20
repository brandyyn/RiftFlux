package com.voidsrift.riftflux.spawning;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.mixin.accessor.EntityCustomDataAccessor;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.world.WorldEvent;

/**
 * Kill progress for the kill field of Whitelist/Blacklist rows (see {@link SpawnConditions}): spawn tiers such as
 * "skeletons only after 50 zombie kills" or "a mod's mobs only after the Ender Dragon".
 *
 * <p>A kill target is one entity (Zombie) or every living entity of a mod (thaumcraft:*); a kill counts for every
 * target the mob belongs to. Each distinct requirement (target and count, such as Zombie*50) gets one bit (at most
 * 64). Progress is per player, or one server-wide record when KillUnlockShared is on. Counts are mirrored in memory
 * (from the player's persisted NBT at login, or the world's saved data), and the requirements they meet form a bit
 * mask, so spawning never reads NBT or counts. A kill only changes a mask when it crosses a required count.
 *
 * <p>Per player: per world, the masks of unlocking players are merged into a chunk map covering KillUnlockChunkRange,
 * rebuilt only when such a player changes chunk or their mask changes. A rule check is one cached lookup: consecutive
 * checks for the same chunk and tick return the previous answer. Shared: a rule check reads the one shared mask.
 * Nothing is registered when no row has a kill field. Server thread only.
 */
public final class KillUnlockSpawns {
    /** Persisted compound of kill target name to kill count. */
    private static final String NBT_KEY = "RiftFluxKillCounts";
    private static final int MAX_REQUIREMENTS = 64;
    private static final int MAX_KILL_COUNT = 1000000;
    private static final long[][] NO_KILLS = {new long[0], new long[0]};

    /** Mob class to the kill targets its kills count for. */
    private static final Reference2ObjectOpenHashMap<Class<?>, int[]> CLASS_TARGETS = new Reference2ObjectOpenHashMap<Class<?>, int[]>();
    /** Target name (registered entity name, or lower-case modid:*) to target index. */
    private static final Object2IntOpenHashMap<String> TARGET_INDEX = new Object2IntOpenHashMap<String>();
    /** Target name per index, the NBT key of its count so progress survives config reordering. */
    private static final ObjectArrayList<String> TARGET_NAMES = new ObjectArrayList<String>();
    /** Per target: the kill counts rows require and the bit of each. */
    private static final ObjectArrayList<IntArrayList> TARGET_THRESHOLDS = new ObjectArrayList<IntArrayList>();
    private static final ObjectArrayList<IntArrayList> TARGET_THRESHOLD_BITS = new ObjectArrayList<IntArrayList>();
    /** Per target: the highest required count. Counting stops there, so later kills write nothing. */
    private static final IntArrayList TARGET_CAPS = new IntArrayList();
    /** Per target: all of its requirement bits. */
    private static final LongArrayList TARGET_BITS = new LongArrayList();
    /** (target index << 32 | count) to requirement bit. */
    private static final Long2IntOpenHashMap REQUIREMENT_BITS = new Long2IntOpenHashMap();
    private static int requirementCount;
    /** Every parsed kill field, to tell players when a kill changed what can spawn. */
    private static final ObjectArrayList<SpawnConditions> KILL_CONDITIONS = new ObjectArrayList<SpawnConditions>();

    /** Online players with any kill progress (per-player mode). A small lifecycle index: login, respawn, logout, kills. */
    private static final Object2ObjectOpenHashMap<UUID, Progress> UNLOCKERS = new Object2ObjectOpenHashMap<UUID, Progress>();
    /** Same players as a list, iterated by index on spawn ticks without allocating an iterator. */
    private static final ObjectArrayList<Progress> UNLOCKER_LIST = new ObjectArrayList<Progress>();
    /** Online players whose mask is not empty; zero means every spawn check returns at once. */
    private static int maskedPlayers;
    private static final Reference2ObjectOpenHashMap<World, Area> AREAS = new Reference2ObjectOpenHashMap<World, Area>();
    /** Bumped whenever an unlocker joins, leaves, respawns, or changes mask; areas rebuild on mismatch. */
    private static int unlockVersion;

    /**
     * Players who recently hurt each kill target, for KillUnlockDamageCreditSeconds. Weak keys: a mob that unloads or
     * is never killed must not be kept alive; no FastUtil map holds keys weakly. Entries are removed on death.
     */
    private static final WeakHashMap<EntityLivingBase, DamageLog> DAMAGE_LOGS = new WeakHashMap<EntityLivingBase, DamageLog>();
    /** Scratch list of players credited for one death; server thread only. */
    private static final ObjectArrayList<EntityPlayerMP> CREDITED = new ObjectArrayList<EntityPlayerMP>();
    private static boolean damageHandlerRegistered;
    private static boolean handlerRegistered;

    /** Shared mode: the server-wide record and its saved data, loaded with the overworld; null otherwise. */
    private static Progress shared;
    private static KillUnlockSavedData sharedData;
    private static boolean active;

    // One-entry lookup cache; see the class comment.
    private static World lastWorld;
    private static Area lastArea;
    private static long lastTick = Long.MIN_VALUE;
    private static long lastChunk;
    private static long lastMask;

    static {
        TARGET_INDEX.defaultReturnValue(-1);
        REQUIREMENT_BITS.defaultReturnValue(-1);
    }

    private KillUnlockSpawns() {
    }

    /** True when at least one row has a kill field. */
    public static boolean isActive() {
        return active;
    }

    public static boolean isShared() {
        return ModConfig.killUnlockShared;
    }

    /**
     * Parses a kill field into required and forbidden masks per alternative. A part is Target or Target*count (at
     * least count kills), where Target is an entity or modid:*; !part means fewer than that. An unknown name or bad
     * count throws, which rejects the whole row like any other malformed field, so an unresolved name never changes
     * what spawns.
     */
    static long[][] parseKills(String value) {
        if (value.isEmpty()) {
            return NO_KILLS;
        }
        LongArrayList required = new LongArrayList();
        LongArrayList forbidden = new LongArrayList();
        for (String alternative : value.split(",")) {
            if (alternative.trim().isEmpty()) {
                continue;
            }
            long need = 0L;
            long not = 0L;
            for (String part : alternative.split("\\+")) {
                String name = part.trim();
                boolean negated = name.startsWith("!");
                if (negated) {
                    name = name.substring(1).trim();
                }
                int count = 1;
                int star = name.lastIndexOf('*');
                // The star of modid:* is part of the name; a count star is followed by digits.
                if (star > 0 && star < name.length() - 1) {
                    try {
                        count = Integer.parseInt(name.substring(star + 1).trim());
                    } catch (NumberFormatException error) {
                        throw new IllegalArgumentException("Kill count must be a whole number: " + part.trim());
                    }
                    if (count < 1 || count > MAX_KILL_COUNT) {
                        throw new IllegalArgumentException("Kill count must be 1.." + MAX_KILL_COUNT + ": " + part.trim());
                    }
                    name = name.substring(0, star).trim();
                }
                long bit = 1L << requirementBit(name, count);
                if (negated) {
                    not |= bit;
                } else {
                    need |= bit;
                }
            }
            if ((need & not) != 0L) {
                throw new IllegalArgumentException("Kill alternative both requires and forbids the same kills: " + alternative.trim());
            }
            required.add(need);
            forbidden.add(not);
        }
        return required.isEmpty() ? NO_KILLS : new long[][]{required.toLongArray(), forbidden.toLongArray()};
    }

    /** Remembers an accepted row's kill field; rows sharing parsed conditions (modid:*) are kept once. */
    static void track(SpawnConditions conditions) {
        if (conditions.hasKills() && !KILL_CONDITIONS.contains(conditions)) {
            KILL_CONDITIONS.add(conditions);
        }
    }

    private static int requirementBit(String name, int count) {
        int target = killTarget(name);
        long key = ((long) target << 32) | count;
        int bit = REQUIREMENT_BITS.get(key);
        if (bit >= 0) {
            return bit;
        }
        if (requirementCount >= MAX_REQUIREMENTS) {
            throw new IllegalArgumentException("More than " + MAX_REQUIREMENTS + " different kill requirements: " + name + "*" + count);
        }
        bit = requirementCount++;
        REQUIREMENT_BITS.put(key, bit);
        TARGET_THRESHOLDS.get(target).add(count);
        TARGET_THRESHOLD_BITS.get(target).add(bit);
        TARGET_CAPS.set(target, Math.max(TARGET_CAPS.getInt(target), count));
        TARGET_BITS.set(target, TARGET_BITS.getLong(target) | (1L << bit));
        return bit;
    }

    /** Target index of an entity name or modid:*, registering the target on first use. */
    private static int killTarget(String name) {
        List<Class<? extends EntityLiving>> classes;
        String key;
        if (name.endsWith(":*")) {
            key = name.toLowerCase(Locale.ROOT);
            int existing = TARGET_INDEX.getInt(key);
            if (existing >= 0) {
                return existing;
            }
            classes = ConfiguredMobSpawns.livingClassesOfMod(name.substring(0, name.length() - 2).trim());
            if (classes.isEmpty()) {
                throw new IllegalArgumentException("Kill target matches no living entity: " + name);
            }
        } else {
            Class<? extends EntityLiving> type = name.isEmpty() ? null : ConfiguredMobSpawns.resolveLivingClass(name);
            if (type == null) {
                throw new IllegalArgumentException("Unknown kill mob: " + name);
            }
            Object registered = EntityList.classToStringMapping.get(type);
            if (!(registered instanceof String)) {
                throw new IllegalArgumentException("Kill mob has no registered entity name to save: " + name);
            }
            key = (String) registered;
            int existing = TARGET_INDEX.getInt(key);
            if (existing >= 0) {
                return existing;
            }
            classes = Collections.<Class<? extends EntityLiving>>singletonList(type);
        }
        int target = TARGET_NAMES.size();
        TARGET_INDEX.put(key, target);
        TARGET_NAMES.add(key);
        TARGET_THRESHOLDS.add(new IntArrayList(1));
        TARGET_THRESHOLD_BITS.add(new IntArrayList(1));
        TARGET_CAPS.add(0);
        TARGET_BITS.add(0L);
        for (Class<? extends EntityLiving> type : classes) {
            int[] targets = CLASS_TARGETS.get(type);
            targets = targets == null ? new int[1] : Arrays.copyOf(targets, targets.length + 1);
            targets[targets.length - 1] = target;
            CLASS_TARGETS.put(type, targets);
        }
        return target;
    }

    /** Registers kill tracking once rows are resolved, only when some row uses a kill field. */
    static void activate() {
        active = !KILL_CONDITIONS.isEmpty();
        if (!active) {
            return;
        }
        FMLLog.info("[RiftFlux] Spawn rule kill fields: %d rows, %d kill requirements over %d targets, %s progress.",
                KILL_CONDITIONS.size(), requirementCount, TARGET_NAMES.size(), isShared() ? "server-wide" : "per-player");
        if (!handlerRegistered) {
            // Stays registered if a reload later removes every kill field; with no targets each event returns on its first lookup.
            handlerRegistered = true;
            Handler handler = new Handler();
            MinecraftForge.EVENT_BUS.register(handler);
            FMLCommonHandler.instance().bus().register(handler);
        }
        registerDamageHandler();
    }

    /** Forgets every parsed kill field and in-memory progress before /riftflux spawns reload re-parses the rows. */
    static void prepareReload() {
        CLASS_TARGETS.clear();
        TARGET_INDEX.clear();
        TARGET_NAMES.clear();
        TARGET_THRESHOLDS.clear();
        TARGET_THRESHOLD_BITS.clear();
        TARGET_CAPS.clear();
        TARGET_BITS.clear();
        REQUIREMENT_BITS.clear();
        requirementCount = 0;
        KILL_CONDITIONS.clear();
        UNLOCKERS.clear();
        UNLOCKER_LIST.clear();
        maskedPlayers = 0;
        AREAS.clear();
        lastWorld = null;
        lastArea = null;
        shared = null;
        sharedData = null;
        active = false;
        invalidate();
    }

    /**
     * Reloads progress against the new kill fields: saved counts are kept by target name, so a row that still names
     * a mob keeps everyone's progress. Online players are read once here, as at login.
     */
    static void finishReload() {
        if (!active) {
            return;
        }
        if (isShared()) {
            World overworld = DimensionManager.getWorld(0);
            if (overworld != null) {
                sharedData = KillUnlockSavedData.get(overworld);
                Progress progress = new Progress(null);
                fill(progress, sharedData.counts);
                shared = progress;
            }
        } else {
            List<EntityPlayerMP> online = MinecraftServer.getServer().getConfigurationManager().playerEntityList;
            for (int i = 0, n = online.size(); i < n; i++) {
                EntityPlayerMP player = online.get(i);
                Progress progress = load(player);
                if (progress != null) {
                    UNLOCKERS.put(player.getUniqueID(), progress);
                    UNLOCKER_LIST.add(progress);
                    if (progress.mask != 0L) {
                        maskedPlayers++;
                    }
                }
            }
        }
        invalidate();
    }

    private static void registerDamageHandler() {
        if (!damageHandlerRegistered
                && (ModConfig.killUnlockDamageCreditSeconds > 0 || ModConfig.killUnlockBossDamageCreditSeconds > 0)) {
            damageHandlerRegistered = true;
            MinecraftForge.EVENT_BUS.register(new DamageHandler());
        }
    }

    /** Requirement mask that applies at this chunk: the shared mask, or the merged masks of nearby unlocking players. */
    static long unlockedAt(World world, int chunkX, int chunkZ) {
        if (shared != null) {
            return shared.mask;
        }
        if (maskedPlayers == 0) {
            return 0L;
        }
        long tick = world.getTotalWorldTime();
        long chunk = chunkKey(chunkX, chunkZ);
        if (world == lastWorld && tick == lastTick && chunk == lastChunk) {
            return lastMask;
        }
        Area area = world == lastWorld ? lastArea : AREAS.get(world);
        if (area == null) {
            area = new Area();
            AREAS.put(world, area);
        }
        area.refresh(world, tick);
        lastWorld = world;
        lastArea = area;
        lastTick = tick;
        lastChunk = chunk;
        // No unlocker in this world: skip the map, which is empty.
        lastMask = area.builtCount == 0 ? 0L : area.masks.get(chunk);
        return lastMask;
    }

    // ----- Progress -----

    /** Every kill target name, for command completion. */
    public static List<String> allKillNames() {
        return TARGET_NAMES;
    }

    /** Target index of an entity name or modid:*, or -1 when no row names it. */
    public static int resolveKillMob(String name) {
        if (name.endsWith(":*")) {
            return TARGET_INDEX.getInt(name.toLowerCase(Locale.ROOT));
        }
        Class<? extends EntityLiving> type = ConfiguredMobSpawns.resolveLivingClass(name);
        Object registered = type == null ? null : EntityList.classToStringMapping.get(type);
        return registered instanceof String ? TARGET_INDEX.getInt(registered) : -1;
    }

    public static int mobCount() {
        return TARGET_NAMES.size();
    }

    public static String mobName(int target) {
        return TARGET_NAMES.get(target);
    }

    /** Display name: the entity's translated name, or modid:* as written. */
    public static IChatComponent displayName(int target) {
        String name = TARGET_NAMES.get(target);
        return name.endsWith(":*") ? new ChatComponentText(name) : new ChatComponentTranslation("entity." + name + ".name");
    }

    /** Highest kill count any row requires of this target. */
    public static int mobCap(int target) {
        return TARGET_CAPS.getInt(target);
    }

    /** Lowest required count above this many kills, or 0 when every requirement is met. */
    public static int nextThreshold(int target, int kills) {
        IntArrayList thresholds = TARGET_THRESHOLDS.get(target);
        int next = 0;
        for (int i = 0, n = thresholds.size(); i < n; i++) {
            int t = thresholds.getInt(i);
            if (t > kills && (next == 0 || t < next)) {
                next = t;
            }
        }
        return next;
    }

    /** Kills that count for this player: their own, or the server's in shared mode. */
    public static int killsOf(EntityPlayer player, int target) {
        Progress progress = shared != null ? shared : UNLOCKERS.get(player.getUniqueID());
        return progress == null ? 0 : progress.counts[target];
    }

    /**
     * Sets the kills of one target for this player (or the server in shared mode), clamped to 0..cap, saving it and
     * updating unlocks.
     *
     * @return false when nothing changed
     */
    public static boolean setKills(EntityPlayerMP player, int target, int kills) {
        int value = Math.max(0, Math.min(kills, TARGET_CAPS.getInt(target)));
        Progress progress = progressFor(player, value > 0);
        if (progress == null || progress.counts[target] == value) {
            return false;
        }
        progress.counts[target] = value;
        NBTTagCompound counts = shared != null ? sharedData.counts : persistedCounts(player);
        if (value == 0) {
            counts.removeTag(TARGET_NAMES.get(target));
        } else {
            counts.setInteger(TARGET_NAMES.get(target), value);
        }
        if (shared != null) {
            sharedData.markDirty();
        }
        long before = progress.mask;
        long after = (before & ~TARGET_BITS.getLong(target)) | targetMask(target, value);
        if (after != before) {
            setMask(progress, after);
            if (ModConfig.killUnlockMessage && (after & ~before) != 0L && changesSpawns(before, after)) {
                notify(player, new ChatComponentTranslation("text.riftflux.killunlocks.unlocked"));
            }
        }
        return true;
    }

    /** Progress record for this player or the server; created when asked to and the player has none yet. */
    private static Progress progressFor(EntityPlayerMP player, boolean create) {
        if (shared != null) {
            return shared;
        }
        UUID id = player.getUniqueID();
        Progress progress = UNLOCKERS.get(id);
        if (progress == null && create) {
            progress = new Progress(player);
            UNLOCKERS.put(id, progress);
            UNLOCKER_LIST.add(progress);
        }
        return progress;
    }

    /** One kill: counts only below the cap, so kills past every requirement write nothing. */
    private static void addKill(EntityPlayerMP player, int target) {
        int kills = killsOf(player, target);
        if (kills >= TARGET_CAPS.getInt(target) || !setKills(player, target, kills + 1)) {
            return;
        }
        if (!ModConfig.killUnlockProgressMessages) {
            return;
        }
        int now = kills + 1;
        int next = nextThreshold(target, kills);
        if (now == next) {
            notify(player, new ChatComponentTranslation("text.riftflux.killunlocks.reached", displayName(target), now));
        } else if (next >= 4 && now * 4 / next > kills * 4 / next) {
            // Quarter-way milestones toward the next required count; small counts would only repeat the reached line.
            notify(player, new ChatComponentTranslation("text.riftflux.killunlocks.progress", displayName(target), now, next));
        }
    }

    /** Sends to the player, or to everyone online in shared mode. */
    private static void notify(EntityPlayerMP player, IChatComponent message) {
        if (shared == null) {
            player.addChatComponentMessage(message);
            return;
        }
        List<EntityPlayerMP> players = MinecraftServer.getServer().getConfigurationManager().playerEntityList;
        for (int i = 0, n = players.size(); i < n; i++) {
            players.get(i).addChatComponentMessage(message);
        }
    }

    /** Forgets every kill of this player (or the server in shared mode), including counts no current row uses. */
    public static void reset(EntityPlayerMP player) {
        if (shared != null) {
            sharedData.counts = new NBTTagCompound();
            sharedData.markDirty();
            Arrays.fill(shared.counts, 0);
            setMask(shared, 0L);
            return;
        }
        NBTTagCompound data = ((EntityCustomDataAccessor) player).riftflux$getCustomEntityDataOrNull();
        if (data != null && data.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10)) {
            data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).removeTag(NBT_KEY);
        }
        Progress removed = UNLOCKERS.remove(player.getUniqueID());
        if (removed != null) {
            remove(removed);
        }
    }

    /** Requirement bits of one target that this many kills meet. */
    private static long targetMask(int target, int kills) {
        IntArrayList thresholds = TARGET_THRESHOLDS.get(target);
        IntArrayList bits = TARGET_THRESHOLD_BITS.get(target);
        long mask = 0L;
        for (int i = 0, n = thresholds.size(); i < n; i++) {
            if (kills >= thresholds.getInt(i)) {
                mask |= 1L << bits.getInt(i);
            }
        }
        return mask;
    }

    private static boolean changesSpawns(long before, long after) {
        for (int i = 0, n = KILL_CONDITIONS.size(); i < n; i++) {
            SpawnConditions conditions = KILL_CONDITIONS.get(i);
            if (conditions.matchesKills(before) != conditions.matchesKills(after)) {
                return true;
            }
        }
        return false;
    }

    private static NBTTagCompound persistedCounts(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        if (!data.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10)) {
            data.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
        }
        NBTTagCompound persisted = data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        if (!persisted.hasKey(NBT_KEY, 10)) {
            persisted.setTag(NBT_KEY, new NBTTagCompound());
        }
        return persisted.getCompoundTag(NBT_KEY);
    }

    /**
     * Fills a record from saved counts. Counts of targets no current row uses stay saved, so re-adding the row later
     * restores the progress.
     *
     * @return whether any count is above zero
     */
    private static boolean fill(Progress progress, NBTTagCompound counts) {
        boolean any = false;
        for (int target = 0, n = TARGET_NAMES.size(); target < n; target++) {
            int kills = Math.min(counts.getInteger(TARGET_NAMES.get(target)), TARGET_CAPS.getInt(target));
            if (kills > 0) {
                progress.counts[target] = kills;
                progress.mask |= targetMask(target, kills);
                any = true;
            }
        }
        return any;
    }

    /** Reads a player's saved counts without creating entity data for players who have none. */
    private static Progress load(EntityPlayerMP player) {
        NBTTagCompound data = ((EntityCustomDataAccessor) player).riftflux$getCustomEntityDataOrNull();
        if (data == null || !data.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10)) {
            return null;
        }
        Progress progress = new Progress(player);
        return fill(progress, data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).getCompoundTag(NBT_KEY)) ? progress : null;
    }

    private static void setMask(Progress progress, long mask) {
        if (progress != shared && (progress.mask == 0L) != (mask == 0L)) {
            maskedPlayers += mask == 0L ? -1 : 1;
        }
        progress.mask = mask;
        invalidate();
    }

    private static void remove(Progress progress) {
        UNLOCKER_LIST.remove(progress);
        if (progress.mask != 0L) {
            maskedPlayers--;
        }
        invalidate();
    }

    private static void invalidate() {
        unlockVersion++;
        lastTick = Long.MIN_VALUE;
    }

    private static long chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
    }

    // ----- Events -----

    public static final class Handler {
        /** Lowest priority so deaths another mod cancels are not counted. */
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onLivingDeath(LivingDeathEvent event) {
            // Cheapest decisive check first: almost every death is not a kill target.
            int[] targets = CLASS_TARGETS.get(event.entityLiving.getClass());
            if (targets == null || event.entityLiving.worldObj.isRemote) {
                return;
            }
            // A tamed pet's kill counts for its owner when the owner is online in the same world.
            Entity source = playerSource(event.source.getEntity());
            EntityPlayerMP killer = source instanceof EntityPlayerMP && !(source instanceof FakePlayer) ? (EntityPlayerMP) source : null;
            DamageLog log = DAMAGE_LOGS.isEmpty() ? null : DAMAGE_LOGS.remove(event.entityLiving);
            if (shared != null) {
                // Shared progress counts the kill once, for everyone, if any player took part.
                if (killer != null || log != null && log.anyActive(event.entityLiving.worldObj.getTotalWorldTime())) {
                    for (int target : targets) {
                        addKill(killer, target);
                    }
                }
                return;
            }
            ObjectArrayList<EntityPlayerMP> credited = CREDITED;
            credited.clear();
            if (killer != null) {
                credited.add(killer);
            }
            if (log != null) {
                log.collect(event.entityLiving.worldObj.getTotalWorldTime(), credited);
            }
            int radius = ModConfig.killUnlockShareRadius;
            if (radius > 0 && killer != null) {
                collectNearby(event.entityLiving, radius, credited);
            }
            for (int i = 0, n = credited.size(); i < n; i++) {
                for (int target : targets) {
                    addKill(credited.get(i), target);
                }
            }
            credited.clear();
        }

        /** Players near the kill, by KillUnlockShareRadius; only on kill-target deaths, one pass over the world's players. */
        private static void collectNearby(EntityLivingBase dead, int radius, ObjectArrayList<EntityPlayerMP> credited) {
            double radiusSq = (double) radius * radius;
            List<EntityPlayer> players = dead.worldObj.playerEntities;
            for (int i = 0, n = players.size(); i < n; i++) {
                EntityPlayer player = players.get(i);
                if (player instanceof EntityPlayerMP && !(player instanceof FakePlayer) && !credited.contains(player)
                        && player.getDistanceSqToEntity(dead) <= radiusSq) {
                    credited.add((EntityPlayerMP) player);
                }
            }
        }


        /** The player behind a damage source: the entity itself, or a tamed pet's owner online in the same world. */
        private static Entity playerSource(Entity source) {
            if (source instanceof IEntityOwnable) {
                Entity owner = ((IEntityOwnable) source).getOwner();
                return owner != null && owner.worldObj == source.worldObj ? owner : null;
            }
            return source;
        }

        @SubscribeEvent
        public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if (isShared() || !(event.player instanceof EntityPlayerMP)) {
                return;
            }
            Progress progress = load((EntityPlayerMP) event.player);
            if (progress != null) {
                UNLOCKERS.put(event.player.getUniqueID(), progress);
                UNLOCKER_LIST.add(progress);
                if (progress.mask != 0L) {
                    maskedPlayers++;
                }
                invalidate();
            }
        }

        /** Respawning replaces the player object; Forge copies the persisted data to it. */
        @SubscribeEvent
        public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
            Progress progress = UNLOCKERS.get(event.player.getUniqueID());
            if (progress != null && event.player instanceof EntityPlayerMP) {
                progress.player = (EntityPlayerMP) event.player;
                invalidate();
            }
        }

        @SubscribeEvent
        public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
            Progress removed = UNLOCKERS.remove(event.player.getUniqueID());
            if (removed != null) {
                remove(removed);
            }
        }

        /** Shared progress lives in the overworld's map storage, which every dimension shares. */
        @SubscribeEvent
        public void onWorldLoad(WorldEvent.Load event) {
            if (isShared() && !event.world.isRemote && event.world.provider.dimensionId == 0) {
                sharedData = KillUnlockSavedData.get(event.world);
                Progress progress = new Progress(null);
                fill(progress, sharedData.counts);
                shared = progress;
                invalidate();
            }
        }

        @SubscribeEvent
        public void onWorldUnload(WorldEvent.Unload event) {
            AREAS.remove(event.world);
            if (lastWorld == event.world) {
                lastWorld = null;
                lastArea = null;
                lastTick = Long.MIN_VALUE;
            }
            if (shared != null && !event.world.isRemote && event.world.provider.dimensionId == 0) {
                shared = null;
                sharedData = null;
            }
        }
    }

    /** Registered only when KillUnlockDamageCreditSeconds or KillUnlockBossDamageCreditSeconds is above 0, so other servers pay nothing per hit. */
    public static final class DamageHandler {
        /**
         * Remembers players who hurt a kill target, for KillUnlockDamageCreditSeconds. Registered only when that is
         * above 0; the class lookup rejects every other mob first.
         */
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onLivingHurt(LivingHurtEvent event) {
            if (CLASS_TARGETS.get(event.entityLiving.getClass()) == null || event.entityLiving.worldObj.isRemote) {
                return;
            }
            // Bosses are mobs with a boss health bar; they get the longer window.
            int seconds = event.entityLiving instanceof IBossDisplayData
                    ? ModConfig.killUnlockBossDamageCreditSeconds : ModConfig.killUnlockDamageCreditSeconds;
            if (seconds <= 0) {
                return;
            }
            Entity source = Handler.playerSource(event.source.getEntity());
            if (!(source instanceof EntityPlayerMP) || source instanceof FakePlayer) {
                return;
            }
            DamageLog log = DAMAGE_LOGS.get(event.entityLiving);
            if (log == null) {
                log = new DamageLog();
                DAMAGE_LOGS.put(event.entityLiving, log);
            }
            log.record((EntityPlayerMP) source,
                    event.entityLiving.worldObj.getTotalWorldTime() + seconds * 20L);
        }
    }

    // ----- Data -----

    /** Players who hurt one kill target and when their credit runs out (world tick). Usually one to a few players. */
    private static final class DamageLog {
        private UUID[] players = new UUID[2];
        private long[] deadlines = new long[2];
        private int size;

        private void record(EntityPlayerMP player, long deadline) {
            UUID id = player.getUniqueID();
            for (int i = 0; i < size; i++) {
                if (players[i].equals(id)) {
                    deadlines[i] = deadline;
                    return;
                }
            }
            if (size == players.length) {
                players = Arrays.copyOf(players, size * 2);
                deadlines = Arrays.copyOf(deadlines, size * 2);
            }
            players[size] = id;
            deadlines[size] = deadline;
            size++;
        }

        private boolean anyActive(long now) {
            for (int i = 0; i < size; i++) {
                if (deadlines[i] >= now) {
                    return true;
                }
            }
            return false;
        }

        /** Adds online players whose credit has not run out. Only on a tracked death, so one pass over the player list is fine. */
        private void collect(long now, ObjectArrayList<EntityPlayerMP> credited) {
            List<EntityPlayerMP> online = MinecraftServer.getServer().getConfigurationManager().playerEntityList;
            for (int i = 0; i < size; i++) {
                if (deadlines[i] < now) {
                    continue;
                }
                for (int p = 0, n = online.size(); p < n; p++) {
                    EntityPlayerMP player = online.get(p);
                    if (players[i].equals(player.getUniqueID()) && !credited.contains(player)) {
                        credited.add(player);
                        break;
                    }
                }
            }
        }
    }

    /** Kill counts and the requirement bits they meet, for one player or (player null) the whole server. */
    private static final class Progress {
        private EntityPlayerMP player;
        /** Kills per target index, each at most that target's cap. */
        private final int[] counts = new int[TARGET_NAMES.size()];
        private long mask;

        private Progress(EntityPlayerMP player) {
            this.player = player;
        }
    }

    /** One world's merged unlock map (per-player mode). */
    private static final class Area {
        private final Long2LongOpenHashMap masks = new Long2LongOpenHashMap();
        /** Chunk and mask of each unlocker in this world at the last build, in UNLOCKER_LIST order. */
        private long[] builtChunks = new long[4];
        private long[] builtMasks = new long[4];
        private int builtCount;
        private int builtVersion = -1;
        private int builtRange = -1;
        private long checkedTick = Long.MIN_VALUE;

        /** Rechecks unlocker positions at most once per world tick; rebuilds only when something changed. */
        private void refresh(World world, long tick) {
            if (tick == checkedTick && builtVersion == unlockVersion) {
                return;
            }
            checkedTick = tick;
            int range = ModConfig.killUnlockChunkRange;
            boolean changed = builtVersion != unlockVersion || builtRange != range;
            int count = 0;
            for (int u = 0, n = UNLOCKER_LIST.size(); u < n; u++) {
                Progress unlocker = UNLOCKER_LIST.get(u);
                EntityPlayerMP player = unlocker.player;
                // Players with progress but no met requirement unlock nothing.
                if (unlocker.mask == 0L || player.worldObj != world) {
                    continue;
                }
                long chunk = chunkKey(MathHelper.floor_double(player.posX) >> 4, MathHelper.floor_double(player.posZ) >> 4);
                if (count == builtChunks.length) {
                    builtChunks = Arrays.copyOf(builtChunks, count * 2);
                    builtMasks = Arrays.copyOf(builtMasks, count * 2);
                }
                if (count >= builtCount || builtChunks[count] != chunk || builtMasks[count] != unlocker.mask) {
                    changed = true;
                }
                builtChunks[count] = chunk;
                builtMasks[count] = unlocker.mask;
                count++;
            }
            changed |= count != builtCount;
            builtCount = count;
            builtVersion = unlockVersion;
            builtRange = range;
            if (!changed) {
                return;
            }
            masks.clear();
            for (int i = 0; i < count; i++) {
                int cx = (int) (builtChunks[i] >> 32);
                int cz = (int) builtChunks[i];
                long mask = builtMasks[i];
                // Unlockers sharing a chunk and kills add nothing new.
                boolean repeat = false;
                for (int j = 0; j < i && !repeat; j++) {
                    repeat = builtChunks[j] == builtChunks[i] && (builtMasks[j] | mask) == builtMasks[j];
                }
                if (repeat) {
                    continue;
                }
                for (int dx = -range; dx <= range; dx++) {
                    for (int dz = -range; dz <= range; dz++) {
                        long key = chunkKey(cx + dx, cz + dz);
                        masks.put(key, masks.get(key) | mask);
                    }
                }
            }
        }
    }
}
