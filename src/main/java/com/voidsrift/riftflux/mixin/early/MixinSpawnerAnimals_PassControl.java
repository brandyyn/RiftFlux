package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.spawning.ConfiguredMobSpawns;
import com.voidsrift.riftflux.spawning.FactorySpawnListEntry;
import com.voidsrift.riftflux.spawning.HostileSpawnRules;
import com.voidsrift.riftflux.spawning.PlayerProximityZones;
import com.voidsrift.riftflux.spawning.SpawnPrechecks;
import com.voidsrift.riftflux.spawning.SpawnTypeMobCapHandler;
import cpw.mods.fml.common.eventhandler.Event;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.lang.reflect.Constructor;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.ForgeEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Time-sliced natural spawner, replacing vanilla's findChunksForSpawning with the same per-chunk spawn routine
 * (same random positions, pack sizes, Forge events, and entity checks) organised for less work:
 * <ul>
 * <li>Each creature type runs in cycles of MobSpawnInterval* ticks. At the start of a cycle the eligible chunks
 * around players are collected and shuffled once, and mobs are counted once (one loop over loaded entities, every
 * mob counted toward each type it belongs to, exactly like vanilla).</li>
 * <li>The cycle's chunks are then processed a few per tick, spread evenly across the cycle, so spawning is a steady
 * trickle with no per-pass lag spike and no batches of mobs appearing at once.</li>
 * <li>Spawns are counted against the cap as they happen (hard cap), globally or per player; full areas are skipped
 * and the cycle ends early once every player is full.</li>
 * <li>Hostile spawn rules (grace period, moon phases, block light, surface daylight) are checked before a mob is
 * constructed, so rejected positions never pay for building an entity, and the monster cycle is skipped entirely
 * while hostiles cannot spawn. Constructors are looked up once per class instead of on every attempt.</li>
 * <li>Chunks are only spawned in while still loaded, so a cycle never loads or generates chunks; chunks are skipped
 * when a player is within MobSpawnMinPlayerDistance of them, checked once per chunk.</li>
 * </ul>
 * Cycle offsets stagger types and dimensions so no two cycles start on the same tick. Runs on the server thread only.
 */
@Mixin(SpawnerAnimals.class)
public abstract class MixinSpawnerAnimals_PassControl {
    @Unique private static final EnumCreatureType[] RIFTFLUX_TYPES = EnumCreatureType.values();
    @Unique private static final int RIFTFLUX_TYPE_COUNT = RIFTFLUX_TYPES.length;
    /** Vanilla's spawn radius around a player, in chunks. */
    @Unique private static final int RIFTFLUX_PLAYER_RANGE = 8;
    /** Chunks in one player's spawn area (17 x 17), the area a single-player vanilla cap is scaled by. */
    @Unique private static final int RIFTFLUX_PLAYER_AREA = 289;
    /** Above this many players in a dimension, nearby-player checks use a per-chunk grid instead of a full loop. */
    @Unique private static final int RIFTFLUX_PLAYER_GRID_THRESHOLD = 8;
    @Unique private static final Reference2ObjectOpenHashMap<Class<?>, Constructor<?>> RIFTFLUX_CONSTRUCTORS =
            new Reference2ObjectOpenHashMap<Class<?>, Constructor<?>>();

    @Shadow
    protected static ChunkPosition func_151350_a(World world, int chunkX, int chunkZ) {
        throw new AssertionError();
    }

    @Shadow
    public static boolean canCreatureTypeSpawnAtLocation(EnumCreatureType type, World world, int x, int y, int z) {
        throw new AssertionError();
    }

    // Per creature type cycle state, indexed by type ordinal.
    @Unique private final long[][] riftflux$cycleChunks = new long[RIFTFLUX_TYPE_COUNT][0];
    @Unique private final int[] riftflux$cycleChunkCount = new int[RIFTFLUX_TYPE_COUNT];
    @Unique private final int[] riftflux$cycleCursor = new int[RIFTFLUX_TYPE_COUNT];
    @Unique private final int[] riftflux$cycleTicksLeft = new int[RIFTFLUX_TYPE_COUNT];
    /** Mobs the cycle may still spawn under the global cap; MAX_VALUE when uncapped or per-player. */
    @Unique private final int[] riftflux$globalBudget = new int[RIFTFLUX_TYPE_COUNT];
    @Unique private final int[] riftflux$playerCap = new int[RIFTFLUX_TYPE_COUNT];
    @Unique private final int[] riftflux$playerCount = new int[RIFTFLUX_TYPE_COUNT];
    @Unique private final int[][] riftflux$playerChunkX = new int[RIFTFLUX_TYPE_COUNT][4];
    @Unique private final int[][] riftflux$playerChunkZ = new int[RIFTFLUX_TYPE_COUNT][4];
    @Unique private final int[][] riftflux$playerMobs = new int[RIFTFLUX_TYPE_COUNT][4];
    @Unique private boolean riftflux$perPlayer;

    @Unique private final LongOpenHashSet riftflux$allChunks = new LongOpenHashSet();
    @Unique private final LongOpenHashSet riftflux$interiorChunks = new LongOpenHashSet();
    /** Current player chunk positions, refreshed each tick that does spawning work. */
    @Unique private int[] riftflux$liveChunkX = new int[4];
    @Unique private int[] riftflux$liveChunkZ = new int[4];
    @Unique private int riftflux$liveCount;
    @Unique private double[] riftflux$livePosX = new double[4];
    @Unique private double[] riftflux$livePosZ = new double[4];
    /** Player index lists per chunk (head per chunk, then next per player), built when there are many players. */
    @Unique private final Long2IntOpenHashMap riftflux$gridHead = riftflux$newGridHead();
    @Unique private int[] riftflux$gridNext = new int[4];

    @Inject(method = "findChunksForSpawning", at = @At("HEAD"), cancellable = true)
    private void riftflux$spawn(WorldServer world, boolean hostile, boolean peaceful, boolean animals,
            CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(riftflux$runCycles(world, hostile, peaceful));
    }

    @Unique
    private int riftflux$runCycles(WorldServer world, boolean hostile, boolean peaceful) {
        if (!hostile && !peaceful) {
            return 0;
        }
        long time = world.getTotalWorldTime();
        long dimension = world.provider.dimensionId;
        // During the grace period or a disabled moon phase every monster would be rejected, so no monster cycle runs.
        boolean monstersAllowed = hostile && HostileSpawnRules.allowsNaturalHostileSpawning(world);
        int startMask = 0;
        boolean anyWork = false;
        for (EnumCreatureType type : RIFTFLUX_TYPES) {
            int index = type.ordinal();
            int interval = Math.max(1, riftflux$passInterval(type));
            long offset = index * 41L + dimension * 13L;
            boolean allowed = type == EnumCreatureType.monster ? monstersAllowed
                    : type.getPeacefulCreature() ? peaceful : hostile;
            if (!allowed) {
                this.riftflux$cycleTicksLeft[index] = 0;
            } else if (Math.floorMod(time + offset, (long) interval) == 0L) {
                startMask |= 1 << index;
                anyWork = true;
            } else if (this.riftflux$cycleTicksLeft[index] > 0) {
                anyWork = true;
            }
        }
        if (!anyWork) {
            return 0;
        }

        this.riftflux$snapshotLivePlayers(world);
        if (startMask != 0) {
            this.riftflux$startCycles(world, startMask);
        }

        ChunkCoordinates spawnPoint = null;
        int spawned = 0;
        for (EnumCreatureType type : RIFTFLUX_TYPES) {
            int index = type.ordinal();
            int ticksLeft = this.riftflux$cycleTicksLeft[index];
            if (ticksLeft <= 0) {
                continue;
            }
            this.riftflux$cycleTicksLeft[index] = ticksLeft - 1;
            int remaining = this.riftflux$cycleChunkCount[index] - this.riftflux$cycleCursor[index];
            // Spread the remaining chunks evenly over the ticks left in the cycle.
            int slice = (remaining + ticksLeft - 1) / ticksLeft;
            if (slice <= 0) {
                continue;
            }
            if (spawnPoint == null) {
                spawnPoint = world.getSpawnPoint();
            }
            spawned += this.riftflux$spawnSlice(world, type, index, slice, spawnPoint);
        }
        return spawned;
    }

    /** Collects and shuffles the eligible chunks and counts mobs once for every type whose cycle starts now. */
    @Unique
    private void riftflux$startCycles(WorldServer world, int startMask) {
        this.riftflux$perPlayer = ModConfig.mobSpawnPerPlayerCap;
        LongOpenHashSet all = this.riftflux$allChunks;
        LongOpenHashSet interior = this.riftflux$interiorChunks;
        all.clear();
        interior.clear();
        for (int p = 0; p < this.riftflux$liveCount; p++) {
            int cx = this.riftflux$liveChunkX[p];
            int cz = this.riftflux$liveChunkZ[p];
            for (int dx = -RIFTFLUX_PLAYER_RANGE; dx <= RIFTFLUX_PLAYER_RANGE; dx++) {
                for (int dz = -RIFTFLUX_PLAYER_RANGE; dz <= RIFTFLUX_PLAYER_RANGE; dz++) {
                    long key = riftflux$chunkKey(cx + dx, cz + dz);
                    all.add(key);
                    // Like vanilla, the outer ring is counted for the cap but never spawned in.
                    if (Math.abs(dx) != RIFTFLUX_PLAYER_RANGE && Math.abs(dz) != RIFTFLUX_PLAYER_RANGE) {
                        interior.add(key);
                    }
                }
            }
        }

        Random random = world.rand;
        for (EnumCreatureType type : RIFTFLUX_TYPES) {
            int index = type.ordinal();
            if ((startMask & (1 << index)) == 0) {
                continue;
            }
            long[] chunks = this.riftflux$cycleChunks[index];
            if (chunks.length < interior.size()) {
                chunks = new long[Math.max(interior.size(), chunks.length * 2)];
                this.riftflux$cycleChunks[index] = chunks;
            }
            int count = 0;
            for (LongIterator it = interior.iterator(); it.hasNext(); ) {
                chunks[count++] = it.nextLong();
            }
            for (int i = count - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                long swap = chunks[i];
                chunks[i] = chunks[j];
                chunks[j] = swap;
            }
            this.riftflux$cycleChunkCount[index] = count;
            this.riftflux$cycleCursor[index] = 0;
            this.riftflux$cycleTicksLeft[index] = Math.max(1, riftflux$passInterval(type));
            this.riftflux$prepareCounts(index, type, all.size());
        }
        this.riftflux$countMobs(world, startMask);
        for (EnumCreatureType type : RIFTFLUX_TYPES) {
            int index = type.ordinal();
            if ((startMask & (1 << index)) != 0 && !this.riftflux$anyRoom(index)) {
                this.riftflux$cycleTicksLeft[index] = 0;
            }
        }
    }

    @Unique
    private void riftflux$prepareCounts(int index, EnumCreatureType type, int eligibleChunks) {
        if (this.riftflux$perPlayer) {
            int players = this.riftflux$liveCount;
            if (this.riftflux$playerMobs[index].length < players) {
                int size = Math.max(players, this.riftflux$playerMobs[index].length * 2);
                this.riftflux$playerChunkX[index] = new int[size];
                this.riftflux$playerChunkZ[index] = new int[size];
                this.riftflux$playerMobs[index] = new int[size];
            }
            // Players within MobSpawnPlayerGroupRange chunks of each other share almost the same spawn area, so they
            // share one cap anchor (the first player's chunk); grouped players add no extra counting or room checks.
            int[] xs = this.riftflux$playerChunkX[index];
            int[] zs = this.riftflux$playerChunkZ[index];
            int groupRange = ModConfig.mobSpawnPlayerGroupRange;
            int anchors = 0;
            for (int p = 0; p < players; p++) {
                int cx = this.riftflux$liveChunkX[p];
                int cz = this.riftflux$liveChunkZ[p];
                boolean duplicate = false;
                for (int a = 0; a < anchors; a++) {
                    if (Math.abs(xs[a] - cx) <= groupRange && Math.abs(zs[a] - cz) <= groupRange) {
                        duplicate = true;
                        break;
                    }
                }
                if (!duplicate) {
                    xs[anchors] = cx;
                    zs[anchors] = cz;
                    anchors++;
                }
            }
            java.util.Arrays.fill(this.riftflux$playerMobs[index], 0, anchors, 0);
            this.riftflux$playerCount[index] = anchors;
            this.riftflux$playerCap[index] = type.getMaxNumberOfCreature() * RIFTFLUX_PLAYER_AREA / 256;
            this.riftflux$globalBudget[index] = Integer.MAX_VALUE;
        } else {
            this.riftflux$playerCount[index] = 0;
            // Counted in riftflux$countMobs, then turned into the remaining budget.
            this.riftflux$globalBudget[index] = type.getMaxNumberOfCreature() * eligibleChunks / 256;
        }
    }

    /** One loop over loaded entities; each mob counts toward every starting type it belongs to. */
    @Unique
    private void riftflux$countMobs(WorldServer world, int startMask) {
        List<Entity> entities = world.loadedEntityList;
        for (int i = 0, size = entities.size(); i < size; i++) {
            Entity entity = entities.get(i);
            byte countTypes = SpawnTypeMobCapHandler.getCountType(entity.getClass());
            if (countTypes == SpawnTypeMobCapHandler.NONE) {
                continue;
            }
            if (countTypes == SpawnTypeMobCapHandler.SELF_DECIDES) {
                for (int type = 0; type < RIFTFLUX_TYPE_COUNT; type++) {
                    if ((startMask & (1 << type)) != 0 && entity.isCreatureType(RIFTFLUX_TYPES[type], true)) {
                        this.riftflux$countMob(entity, type);
                    }
                }
            } else {
                int due = countTypes & startMask;
                while (due != 0) {
                    int type = Integer.numberOfTrailingZeros(due);
                    due &= due - 1;
                    this.riftflux$countMob(entity, type);
                }
            }
        }
    }

    @Unique
    private void riftflux$countMob(Entity entity, int type) {
        if (this.riftflux$perPlayer) {
            this.riftflux$addMobNearPlayers(type,
                    MathHelper.floor_double(entity.posX) >> 4, MathHelper.floor_double(entity.posZ) >> 4);
        } else {
            this.riftflux$globalBudget[type]--;
        }
    }

    @Unique
    private int riftflux$spawnSlice(WorldServer world, EnumCreatureType type, int index, int slice,
            ChunkCoordinates spawnPoint) {
        long[] chunks = this.riftflux$cycleChunks[index];
        int end = Math.min(this.riftflux$cycleCursor[index] + slice, this.riftflux$cycleChunkCount[index]);
        int spawned = 0;
        for (int i = this.riftflux$cycleCursor[index]; i < end; i++) {
            if (!this.riftflux$anyRoom(index)) {
                this.riftflux$cycleTicksLeft[index] = 0;
                break;
            }
            long key = chunks[i];
            int chunkX = (int) (key >> 32);
            int chunkZ = (int) key;
            if (!this.riftflux$chunkHasRoom(index, chunkX, chunkZ)
                    || this.riftflux$chunkTooCloseToPlayer(world, chunkX, chunkZ)
                    || !world.getChunkProvider().chunkExists(chunkX, chunkZ)) {
                continue;
            }
            spawned += this.riftflux$spawnInChunk(world, type, index, chunkX, chunkZ, spawnPoint);
        }
        this.riftflux$cycleCursor[index] = end;
        return spawned;
    }

    /** Vanilla's per-chunk routine: up to 3 packs, each trying 4 nearby positions. */
    @Unique
    private int riftflux$spawnInChunk(WorldServer world, EnumCreatureType type, int index, int chunkX, int chunkZ,
            ChunkCoordinates spawnPoint) {
        ChunkPosition origin = func_151350_a(world, chunkX, chunkZ);
        int x = origin.chunkPosX;
        int y = origin.chunkPosY;
        int z = origin.chunkPosZ;
        Block originBlock = world.getBlock(x, y, z);
        if (originBlock.isNormalCube() || originBlock.getMaterial() != type.getCreatureMaterial()) {
            return 0;
        }
        Random random = world.rand;
        int spawned = 0;
        for (int pack = 0; pack < 3; pack++) {
            int px = x;
            int py = y;
            int pz = z;
            BiomeGenBase.SpawnListEntry entry = null;
            IEntityLivingData livingData = null;
            int packSpawned = 0;
            for (int attempt = 0; attempt < 4; attempt++) {
                px += random.nextInt(6) - random.nextInt(6);
                py += random.nextInt(1) - random.nextInt(1);
                pz += random.nextInt(6) - random.nextInt(6);
                if (!canCreatureTypeSpawnAtLocation(type, world, px, py, pz)) {
                    continue;
                }
                float fx = px + 0.5F;
                float fy = py;
                float fz = pz + 0.5F;
                float dx = fx - spawnPoint.posX;
                float dy = fy - spawnPoint.posY;
                float dz = fz - spawnPoint.posZ;
                if (dx * dx + dy * dy + dz * dz < 576.0F) {
                    continue;
                }
                if (entry == null) {
                    entry = world.spawnRandomCreature(type, px, py, pz);
                    if (entry == null) {
                        break;
                    }
                }
                if (SpawnPrechecks.failsMonsterLight(entry.entityClass, world, px, py, pz)
                        || ConfiguredMobSpawns.rejectsNaturalSpawnBeforeCreation(entry.entityClass, world, px, py, pz)) {
                    continue;
                }
                EntityLiving mob = riftflux$create(entry, world);
                if (mob == null) {
                    return spawned;
                }
                mob.setLocationAndAngles(fx, fy, fz, random.nextFloat() * 360.0F, 0.0F);
                Event.Result result = ForgeEventFactory.canEntitySpawn(mob, world, fx, fy, fz);
                if (result == Event.Result.ALLOW || result == Event.Result.DEFAULT && mob.getCanSpawnHere()) {
                    packSpawned++;
                    world.spawnEntityInWorld(mob);
                    this.riftflux$recordSpawn(index, px >> 4, pz >> 4);
                    if (!ForgeEventFactory.doSpecialSpawn(mob, world, fx, fy, fz)) {
                        livingData = mob.onSpawnWithEgg(livingData);
                    }
                    if (packSpawned >= ForgeEventFactory.getMaxSpawnPackSize(mob)) {
                        return spawned + packSpawned;
                    }
                }
            }
            spawned += packSpawned;
        }
        return spawned;
    }

    @Unique
    private static EntityLiving riftflux$create(BiomeGenBase.SpawnListEntry entry, World world) {
        if (entry instanceof FactorySpawnListEntry) {
            return ((FactorySpawnListEntry) entry).create(world);
        }
        try {
            Constructor<?> constructor = RIFTFLUX_CONSTRUCTORS.get(entry.entityClass);
            if (constructor == null) {
                constructor = entry.entityClass.getConstructor(World.class);
                RIFTFLUX_CONSTRUCTORS.put(entry.entityClass, constructor);
            }
            return (EntityLiving) constructor.newInstance(world);
        } catch (Exception e) {
            // Like vanilla, report a mob that cannot be constructed and give up on this chunk.
            e.printStackTrace();
            return null;
        }
    }

    @Unique
    private void riftflux$snapshotLivePlayers(WorldServer world) {
        List<EntityPlayer> players = world.playerEntities;
        int count = players.size();
        if (this.riftflux$liveChunkX.length < count) {
            int size = Math.max(count, this.riftflux$liveChunkX.length * 2);
            this.riftflux$liveChunkX = new int[size];
            this.riftflux$liveChunkZ = new int[size];
        }
        if (this.riftflux$livePosX.length < count) {
            int size = Math.max(count, this.riftflux$livePosX.length * 2);
            this.riftflux$livePosX = new double[size];
            this.riftflux$livePosZ = new double[size];
            this.riftflux$gridNext = new int[size];
        }
        boolean grid = count > RIFTFLUX_PLAYER_GRID_THRESHOLD;
        if (grid) {
            this.riftflux$gridHead.clear();
        }
        for (int i = 0; i < count; i++) {
            EntityPlayer player = players.get(i);
            this.riftflux$livePosX[i] = player.posX;
            this.riftflux$livePosZ[i] = player.posZ;
            this.riftflux$liveChunkX[i] = MathHelper.floor_double(player.posX / 16.0D);
            this.riftflux$liveChunkZ[i] = MathHelper.floor_double(player.posZ / 16.0D);
            if (grid) {
                long key = riftflux$chunkKey(this.riftflux$liveChunkX[i], this.riftflux$liveChunkZ[i]);
                this.riftflux$gridNext[i] = this.riftflux$gridHead.get(key);
                this.riftflux$gridHead.put(key, i);
            }
        }
        this.riftflux$liveCount = count;
    }

    /**
     * Loose version of vanilla's rule that natural mobs never spawn close to a player: a chunk is skipped when any
     * player is within MobSpawnMinPlayerDistance of it horizontally, checked once per chunk instead of on every spawn
     * attempt. Attempts can drift up to 20 blocks from their chunk, so a mob may still end up somewhat closer than
     * the distance, but never right on top of a player.
     */
    @Unique
    private boolean riftflux$chunkTooCloseToPlayer(WorldServer world, int chunkX, int chunkZ) {
        if (ModConfig.mobSpawnPlayerDistanceInChunks) {
            // One lookup in the shared proximity map, which marks blocked chunks only when a player changes chunk.
            return ModConfig.mobSpawnMinPlayerChunkDistance >= 0
                    && PlayerProximityZones.isSpawnBlocked(world, chunkX, chunkZ);
        }
        double range = ModConfig.mobSpawnMinPlayerDistance;
        if (range <= 0.0D) {
            return false;
        }
        double minX = chunkX * 16;
        double maxX = chunkX * 16 + 16;
        double minZ = chunkZ * 16;
        double maxZ = chunkZ * 16 + 16;
        double rangeSq = range * range;
        if (this.riftflux$liveCount <= RIFTFLUX_PLAYER_GRID_THRESHOLD) {
            for (int i = 0; i < this.riftflux$liveCount; i++) {
                if (this.riftflux$horizontalBoxDistanceSq(i, minX, maxX, minZ, maxZ) < rangeSq) {
                    return true;
                }
            }
            return false;
        }
        int fromX = MathHelper.floor_double((minX - range) / 16.0D);
        int toX = MathHelper.floor_double((maxX + range) / 16.0D);
        int fromZ = MathHelper.floor_double((minZ - range) / 16.0D);
        int toZ = MathHelper.floor_double((maxZ + range) / 16.0D);
        for (int cx = fromX; cx <= toX; cx++) {
            for (int cz = fromZ; cz <= toZ; cz++) {
                for (int i = this.riftflux$gridHead.get(riftflux$chunkKey(cx, cz)); i >= 0; i = this.riftflux$gridNext[i]) {
                    if (this.riftflux$horizontalBoxDistanceSq(i, minX, maxX, minZ, maxZ) < rangeSq) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Unique
    private double riftflux$horizontalBoxDistanceSq(int player, double minX, double maxX, double minZ, double maxZ) {
        double px = this.riftflux$livePosX[player];
        double pz = this.riftflux$livePosZ[player];
        double dx = px < minX ? minX - px : px > maxX ? px - maxX : 0.0D;
        double dz = pz < minZ ? minZ - pz : pz > maxZ ? pz - maxZ : 0.0D;
        return dx * dx + dz * dz;
    }


    @Unique
    private void riftflux$recordSpawn(int index, int chunkX, int chunkZ) {
        if (!ModConfig.mobSpawnHardCap) {
            return;
        }
        if (this.riftflux$perPlayer) {
            this.riftflux$addMobNearPlayers(index, chunkX, chunkZ);
        } else {
            this.riftflux$globalBudget[index]--;
        }
    }

    @Unique
    private void riftflux$addMobNearPlayers(int index, int chunkX, int chunkZ) {
        int[] xs = this.riftflux$playerChunkX[index];
        int[] zs = this.riftflux$playerChunkZ[index];
        int[] mobs = this.riftflux$playerMobs[index];
        for (int i = 0, n = this.riftflux$playerCount[index]; i < n; i++) {
            if (Math.abs(xs[i] - chunkX) <= RIFTFLUX_PLAYER_RANGE && Math.abs(zs[i] - chunkZ) <= RIFTFLUX_PLAYER_RANGE) {
                mobs[i]++;
            }
        }
    }

    @Unique
    private boolean riftflux$chunkHasRoom(int index, int chunkX, int chunkZ) {
        if (!this.riftflux$perPlayer) {
            return this.riftflux$globalBudget[index] > 0;
        }
        int[] xs = this.riftflux$playerChunkX[index];
        int[] zs = this.riftflux$playerChunkZ[index];
        int[] mobs = this.riftflux$playerMobs[index];
        int cap = this.riftflux$playerCap[index];
        for (int i = 0, n = this.riftflux$playerCount[index]; i < n; i++) {
            if (mobs[i] < cap && Math.abs(xs[i] - chunkX) <= RIFTFLUX_PLAYER_RANGE
                    && Math.abs(zs[i] - chunkZ) <= RIFTFLUX_PLAYER_RANGE) {
                return true;
            }
        }
        return false;
    }

    @Unique
    private boolean riftflux$anyRoom(int index) {
        if (!this.riftflux$perPlayer) {
            return this.riftflux$globalBudget[index] > 0;
        }
        int[] mobs = this.riftflux$playerMobs[index];
        int cap = this.riftflux$playerCap[index];
        for (int i = 0, n = this.riftflux$playerCount[index]; i < n; i++) {
            if (mobs[i] < cap) {
                return true;
            }
        }
        return false;
    }

    @Unique
    private static Long2IntOpenHashMap riftflux$newGridHead() {
        Long2IntOpenHashMap head = new Long2IntOpenHashMap();
        head.defaultReturnValue(-1);
        return head;
    }

    @Unique
    private static long riftflux$chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
    }

    @Unique
    private static int riftflux$passInterval(EnumCreatureType type) {
        switch (type) {
            case monster:
                return ModConfig.mobSpawnIntervalMonster;
            case creature:
                return ModConfig.mobSpawnIntervalCreature;
            case ambient:
                return ModConfig.mobSpawnIntervalAmbient;
            case waterCreature:
                return ModConfig.mobSpawnIntervalWaterCreature;
            default:
                return 1;
        }
    }
}
