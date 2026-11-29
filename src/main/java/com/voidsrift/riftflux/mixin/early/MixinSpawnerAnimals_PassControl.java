package com.voidsrift.riftflux.mixin.early;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashSet2D;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.spawning.ConfiguredMobSpawns;
import com.voidsrift.riftflux.spawning.FactorySpawnListEntry;
import com.voidsrift.riftflux.spawning.HostileSpawnRules;
import com.voidsrift.riftflux.spawning.PlayerProximityZones;
import com.voidsrift.riftflux.spawning.SpawnPrechecks;
import com.voidsrift.riftflux.spawning.CurseCapHolder;
import com.voidsrift.riftflux.spawning.SpawnTypeMobCapHandler;
import cpw.mods.fml.common.eventhandler.Event;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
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
 * around players are reused until their chunk positions change, then shuffled for the cycle. Mobs are counted once
 * (one loop over loaded entities, counting each mob toward every type it belongs to).</li>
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
    /**
     * Creature types, resolved when this world's spawner is created (world load), after every mod has added its
     * own types through EnumHelper; resolving them when the class loads would leave those types out.
     */
    @Unique private final EnumCreatureType[] RIFTFLUX_TYPES = EnumCreatureType.values();
    @Unique private final int RIFTFLUX_TYPE_COUNT = RIFTFLUX_TYPES.length;
    /** Vanilla's spawn radius around a player, in chunks. */
    @Unique private static final int RIFTFLUX_PLAYER_RANGE = 8;
    /** Chunks in one player's spawn area (17 x 17), the area a single-player vanilla cap is scaled by. */
    @Unique private static final int RIFTFLUX_PLAYER_AREA = 289;
    /** Above this many players in a dimension, nearby-player checks use a per-chunk grid instead of a full loop. */
    @Unique private static final int RIFTFLUX_PLAYER_GRID_THRESHOLD = 8;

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
    /** Per-anchor cap; differs from the base per-player cap only for Gravestone-cursed monster anchors. */
    @Unique private final int[][] riftflux$anchorCap = new int[RIFTFLUX_TYPE_COUNT][4];
    @Unique private final int[] riftflux$playerCount = new int[RIFTFLUX_TYPE_COUNT];
    @Unique private final int[] riftflux$anchorsWithRoom = new int[RIFTFLUX_TYPE_COUNT];
    @Unique private final int[][] riftflux$playerChunkX = new int[RIFTFLUX_TYPE_COUNT][4];
    @Unique private final int[][] riftflux$playerChunkZ = new int[RIFTFLUX_TYPE_COUNT][4];
    @Unique private final int[][] riftflux$playerMobs = new int[RIFTFLUX_TYPE_COUNT][4];
    @Unique private boolean riftflux$perPlayer;

    @Unique private final LongOpenHashSet riftflux$allChunks = new LongOpenHashSet();
    @Unique private final HashSet2D riftflux$footprintCenters = new HashSet2D();
    @Unique private final LongOpenHashSet riftflux$interiorChunks = new LongOpenHashSet();
    /** Unshuffled iteration order for the current ordered player chunk positions. */
    @Unique private long[] riftflux$interiorChunkKeys = new long[0];
    @Unique private boolean riftflux$spawnChunksDirty = true;
    @Unique private int riftflux$largestInteriorChunkCount;
    /** Current player chunk positions, refreshed each tick that does spawning work. */
    @Unique private int[] riftflux$liveChunkX = new int[4];
    @Unique private int[] riftflux$liveChunkZ = new int[4];
    @Unique private int riftflux$liveCount;
    @Unique private double[] riftflux$livePosX = new double[4];
    @Unique private double[] riftflux$livePosZ = new double[4];
    /** Player index lists per chunk, built on demand for large block-distance queries. */
    @Unique private Long2IntOpenHashMap riftflux$gridHead;
    @Unique private int[] riftflux$gridNext;
    @Unique private boolean riftflux$gridDirty = true;
    /** Block-distance results depend only on the live player snapshot and configured distance. */
    @Unique private final HashSet2D riftflux$distanceCheckedChunks = new HashSet2D();
    @Unique private final HashSet2D riftflux$distanceBlockedChunks = new HashSet2D();
    @Unique private int riftflux$distanceCacheRange = -1;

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
        // One bit per creature type ordinal; long so mod-added types do not wrap onto vanilla bits (see
        // SpawnTypeMobCapHandler). Types past ordinal 62 cannot be represented and do not run cycles.
        long startMask = 0L;
        boolean anyWork = false;
        for (EnumCreatureType type : RIFTFLUX_TYPES) {
            int index = type.ordinal();
            int interval = Math.max(1, riftflux$passInterval(type));
            long offset = index * 41L + dimension * 13L;
            boolean allowed = type == EnumCreatureType.monster ? monstersAllowed
                    : type.getPeacefulCreature() ? peaceful : hostile;
            if (!allowed) {
                this.riftflux$cycleTicksLeft[index] = 0;
            } else if (index < 63 && Math.floorMod(time + offset, (long) interval) == 0L) {
                startMask |= 1L << index;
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

    /** Rebuilds the eligible chunk footprint when a player joins, leaves, or changes chunk. */
    @Unique
    private void riftflux$refreshSpawnChunks() {
        if (!this.riftflux$spawnChunksDirty) {
            return;
        }
        LongOpenHashSet all = this.riftflux$allChunks;
        LongOpenHashSet interior = this.riftflux$interiorChunks;
        all.clear();
        interior.clear();
        this.riftflux$footprintCenters.clear();
        for (int p = 0; p < this.riftflux$liveCount; p++) {
            int cx = this.riftflux$liveChunkX[p];
            int cz = this.riftflux$liveChunkZ[p];
            if (!this.riftflux$footprintCenters.add(cx, cz)) {
                continue;
            }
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

        int count = interior.size();
        if (this.riftflux$interiorChunkKeys.length < count) {
            this.riftflux$interiorChunkKeys = new long[Math.max(count, this.riftflux$interiorChunkKeys.length * 2)];
        }
        int index = 0;
        for (LongIterator it = interior.iterator(); it.hasNext(); ) {
            this.riftflux$interiorChunkKeys[index++] = it.nextLong();
        }
        // A new high-water mark can resize the hash table during insertion.
        // Rebuild once at its settled capacity to match the next cycle's iteration order.
        this.riftflux$spawnChunksDirty = count > this.riftflux$largestInteriorChunkCount;
        if (this.riftflux$spawnChunksDirty) {
            this.riftflux$largestInteriorChunkCount = count;
        }
    }

    /** Shuffles the eligible chunks and counts mobs once for every type whose cycle starts now. */
    @Unique
    private void riftflux$startCycles(WorldServer world, long startMask) {
        this.riftflux$perPlayer = ModConfig.mobSpawnPerPlayerCap;
        this.riftflux$refreshSpawnChunks();
        int count = this.riftflux$interiorChunks.size();
        if (count == 0) {
            // No eligible chunks means no possible spawn: do not count every entity in an empty-player dimension.
            for (int index = 0; index < RIFTFLUX_TYPE_COUNT && index < 63; index++) {
                if ((startMask & (1L << index)) != 0L) {
                    this.riftflux$cycleTicksLeft[index] = 0;
                }
            }
            return;
        }
        int eligibleChunks = this.riftflux$allChunks.size();
        Random random = world.rand;
        for (EnumCreatureType type : RIFTFLUX_TYPES) {
            int index = type.ordinal();
            if ((startMask & (1L << index)) == 0) {
                continue;
            }
            long[] chunks = this.riftflux$cycleChunks[index];
            if (chunks.length < count) {
                chunks = new long[Math.max(count, chunks.length * 2)];
                this.riftflux$cycleChunks[index] = chunks;
            }
            System.arraycopy(this.riftflux$interiorChunkKeys, 0, chunks, 0, count);
            for (int i = count - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                long swap = chunks[i];
                chunks[i] = chunks[j];
                chunks[j] = swap;
            }
            this.riftflux$cycleChunkCount[index] = count;
            this.riftflux$cycleCursor[index] = 0;
            this.riftflux$cycleTicksLeft[index] = Math.max(1, riftflux$passInterval(type));
            this.riftflux$prepareCounts(world, index, type, eligibleChunks);
        }
        this.riftflux$countMobs(world, startMask);
        for (EnumCreatureType type : RIFTFLUX_TYPES) {
            int index = type.ordinal();
            if ((startMask & (1L << index)) != 0 && !this.riftflux$anyRoom(index)) {
                this.riftflux$cycleTicksLeft[index] = 0;
            }
        }
    }

    @Unique
    private void riftflux$prepareCounts(WorldServer world, int index, EnumCreatureType type, int eligibleChunks) {
        if (this.riftflux$perPlayer) {
            int players = this.riftflux$liveCount;
            if (this.riftflux$playerMobs[index].length < players) {
                int size = Math.max(players, this.riftflux$playerMobs[index].length * 2);
                this.riftflux$playerChunkX[index] = new int[size];
                this.riftflux$playerChunkZ[index] = new int[size];
                this.riftflux$playerMobs[index] = new int[size];
                this.riftflux$anchorCap[index] = new int[size];
            }
            int baseCap = type.getMaxNumberOfCreature() * RIFTFLUX_PLAYER_AREA / 256;
            int[] caps = this.riftflux$anchorCap[index];
            // Snapshot indices match world.playerEntities this tick.
            boolean curseRaises = type == EnumCreatureType.monster && ModConfig.enableGravestoneModule
                    && ModConfig.curseHostileMobCapBonus > 0;
            int cursedCap = baseCap + ModConfig.curseHostileMobCapBonus;
            List<EntityPlayer> playerList = world.playerEntities;
            // Players within MobSpawnPlayerGroupRange chunks of each other share almost the same spawn area, so they
            // share one cap anchor (the first player's chunk); grouped players add no extra counting or room checks.
            int[] xs = this.riftflux$playerChunkX[index];
            int[] zs = this.riftflux$playerChunkZ[index];
            int groupRange = ModConfig.mobSpawnPlayerGroupRange;
            int anchors = 0;
            for (int p = 0; p < players; p++) {
                int cx = this.riftflux$liveChunkX[p];
                int cz = this.riftflux$liveChunkZ[p];
                int anchor = -1;
                for (int a = 0; a < anchors; a++) {
                    if (Math.abs(xs[a] - cx) <= groupRange && Math.abs(zs[a] - cz) <= groupRange) {
                        anchor = a;
                        break;
                    }
                }
                if (anchor < 0) {
                    anchor = anchors++;
                    xs[anchor] = cx;
                    zs[anchor] = cz;
                    caps[anchor] = baseCap;
                }
                if (curseRaises && caps[anchor] == baseCap) {
                    EntityPlayer player = playerList.get(p);
                    if (player instanceof CurseCapHolder && ((CurseCapHolder) player).riftflux$isCursed()
                            && player.isEntityAlive()) {
                        caps[anchor] = cursedCap;
                    }
                }
            }
            java.util.Arrays.fill(this.riftflux$playerMobs[index], 0, anchors, 0);
            this.riftflux$playerCount[index] = anchors;
            int anchorsWithRoom = 0;
            for (int a = 0; a < anchors; a++) {
                if (caps[a] > 0) {
                    anchorsWithRoom++;
                }
            }
            this.riftflux$anchorsWithRoom[index] = anchorsWithRoom;
            this.riftflux$globalBudget[index] = Integer.MAX_VALUE;
        } else {
            this.riftflux$playerCount[index] = 0;
            this.riftflux$anchorsWithRoom[index] = 0;
            // Counted in riftflux$countMobs, then turned into the remaining budget.
            this.riftflux$globalBudget[index] = type.getMaxNumberOfCreature() * eligibleChunks / 256;
        }
    }

    /** One loop over loaded entities; each mob counts toward every starting type it belongs to. */
    @Unique
    private void riftflux$countMobs(WorldServer world, long startMask) {
        List<Entity> entities = world.loadedEntityList;
        for (int i = 0, size = entities.size(); i < size; i++) {
            Entity entity = entities.get(i);
            long countTypes = SpawnTypeMobCapHandler.getCountType(entity.getClass());
            if (countTypes == SpawnTypeMobCapHandler.SELF_DECIDES) {
                long due = startMask;
                while (due != 0L) {
                    int type = Long.numberOfTrailingZeros(due);
                    due &= due - 1;
                    if (entity.isCreatureType(RIFTFLUX_TYPES[type], true)) {
                        this.riftflux$countMob(entity, type);
                    }
                }
            } else {
                long due = countTypes & startMask;
                while (due != 0L) {
                    int type = Long.numberOfTrailingZeros(due);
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
            if (this.riftflux$perPlayer && !this.riftflux$chunkHasRoomForPlayer(index, chunkX, chunkZ)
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
                float fx = px + 0.5F;
                float fy = py;
                float fz = pz + 0.5F;
                float dx = fx - spawnPoint.posX;
                float dy = fy - spawnPoint.posY;
                float dz = fz - spawnPoint.posZ;
                if (dx * dx + dy * dy + dz * dz < 576.0F) {
                    continue;
                }
                // After the arithmetic spawn-point check: this one reads blocks.
                if (!canCreatureTypeSpawnAtLocation(type, world, px, py, pz)) {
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
            return (EntityLiving) com.voidsrift.riftflux.util.CachedConstructors.create(entry.entityClass, world);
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
        boolean chunksChanged = count != this.riftflux$liveCount;
        boolean positionsChanged = chunksChanged;
        if (this.riftflux$liveChunkX.length < count) {
            int size = Math.max(count, this.riftflux$liveChunkX.length * 2);
            this.riftflux$liveChunkX = new int[size];
            this.riftflux$liveChunkZ = new int[size];
        }
        if (this.riftflux$livePosX.length < count) {
            int size = Math.max(count, this.riftflux$livePosX.length * 2);
            this.riftflux$livePosX = new double[size];
            this.riftflux$livePosZ = new double[size];
        }
        for (int i = 0; i < count; i++) {
            EntityPlayer player = players.get(i);
            positionsChanged |= this.riftflux$livePosX[i] != player.posX || this.riftflux$livePosZ[i] != player.posZ;
            this.riftflux$livePosX[i] = player.posX;
            this.riftflux$livePosZ[i] = player.posZ;
            int chunkX = MathHelper.floor_double(player.posX / 16.0D);
            int chunkZ = MathHelper.floor_double(player.posZ / 16.0D);
            chunksChanged |= chunkX != this.riftflux$liveChunkX[i] || chunkZ != this.riftflux$liveChunkZ[i];
            this.riftflux$liveChunkX[i] = chunkX;
            this.riftflux$liveChunkZ[i] = chunkZ;
        }
        this.riftflux$liveCount = count;
        this.riftflux$spawnChunksDirty |= chunksChanged;
        this.riftflux$gridDirty |= chunksChanged;
        if (positionsChanged || this.riftflux$distanceCacheRange != ModConfig.mobSpawnMinPlayerDistance) {
            this.riftflux$distanceCheckedChunks.clear();
            this.riftflux$distanceBlockedChunks.clear();
            this.riftflux$distanceCacheRange = ModConfig.mobSpawnMinPlayerDistance;
        }
    }

    @Unique
    private void riftflux$refreshPlayerGrid() {
        if (!this.riftflux$gridDirty) {
            return;
        }
        if (this.riftflux$gridHead == null) {
            this.riftflux$gridHead = riftflux$newGridHead();
        } else {
            this.riftflux$gridHead.clear();
        }
        if (this.riftflux$gridNext == null || this.riftflux$gridNext.length < this.riftflux$liveCount) {
            this.riftflux$gridNext = new int[this.riftflux$liveChunkX.length];
        }
        for (int i = 0; i < this.riftflux$liveCount; i++) {
            long key = riftflux$chunkKey(this.riftflux$liveChunkX[i], this.riftflux$liveChunkZ[i]);
            this.riftflux$gridNext[i] = this.riftflux$gridHead.put(key, i);
        }
        this.riftflux$gridDirty = false;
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
        if (!this.riftflux$distanceCheckedChunks.add(chunkX, chunkZ)) {
            return this.riftflux$distanceBlockedChunks.contains(chunkX, chunkZ);
        }
        boolean blocked = this.riftflux$blockDistanceTooCloseToPlayer(chunkX, chunkZ, range);
        if (blocked) {
            this.riftflux$distanceBlockedChunks.add(chunkX, chunkZ);
        }
        return blocked;
    }

    @Unique
    private boolean riftflux$blockDistanceTooCloseToPlayer(int chunkX, int chunkZ, double range) {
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
        this.riftflux$refreshPlayerGrid();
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
        int[] caps = this.riftflux$anchorCap[index];
        for (int i = 0, n = this.riftflux$playerCount[index]; i < n; i++) {
            if (Math.abs(xs[i] - chunkX) <= RIFTFLUX_PLAYER_RANGE && Math.abs(zs[i] - chunkZ) <= RIFTFLUX_PLAYER_RANGE) {
                if (++mobs[i] == caps[i]) {
                    this.riftflux$anchorsWithRoom[index]--;
                }
            }
        }
    }

    @Unique
    private boolean riftflux$chunkHasRoomForPlayer(int index, int chunkX, int chunkZ) {
        int[] xs = this.riftflux$playerChunkX[index];
        int[] zs = this.riftflux$playerChunkZ[index];
        int[] mobs = this.riftflux$playerMobs[index];
        int[] caps = this.riftflux$anchorCap[index];
        for (int i = 0, n = this.riftflux$playerCount[index]; i < n; i++) {
            if (mobs[i] < caps[i] && Math.abs(xs[i] - chunkX) <= RIFTFLUX_PLAYER_RANGE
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
        return this.riftflux$anchorsWithRoom[index] > 0;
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
        // Identity checks, not a switch: an enum switch table is sized when first used and mod-added types
        // (EnumHelper) fall past its end.
        if (type == EnumCreatureType.monster) return ModConfig.mobSpawnIntervalMonster;
        if (type == EnumCreatureType.creature) return ModConfig.mobSpawnIntervalCreature;
        if (type == EnumCreatureType.ambient) return ModConfig.mobSpawnIntervalAmbient;
        if (type == EnumCreatureType.waterCreature) return ModConfig.mobSpawnIntervalWaterCreature;
        return 1;
    }
}
