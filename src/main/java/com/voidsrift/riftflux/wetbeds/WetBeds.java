package com.voidsrift.riftflux.wetbeds;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashMap3D;
import com.voidsrift.riftflux.respawnhistory.IndexedPoint;
import com.voidsrift.riftflux.respawnhistory.RespawnHistory;
import com.voidsrift.riftflux.respawnhistory.RespawnHistoryData;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.GameData;
import cpw.mods.fml.relauncher.Side;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockDirectional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent;

/**
 * Server side of Wet Beds. Wetness is a dry time per bed (head position) in {@link WetBedsData}; {@link #OPEN} means
 * "wet while the current rain lasts". Nothing scans on an interval:
 * <ul>
 * <li>rain starting or stopping (one boolean compare per world tick; 1.7.10 has no weather event) evaluates the
 * remembered respawn beds in loaded chunks once, or closes the open entries;</li>
 * <li>a chunk holding a remembered bed that loads while it rains, or soon enough after rain to still be wet, is
 * evaluated once at the end of that world tick;</li>
 * <li>respawning, sleeping and More Creeps bums evaluate the bed involved on the spot.</li>
 * </ul>
 * Beds are never chunk-loaded for this. A bed counts as rained on when the sky is open above either half in a rainy,
 * snowless biome, and rain fell after its respawn point was set. Clients in the dimension receive the wet set.
 */
public final class WetBeds {
    /** Dry time meaning "until the current rain stops". */
    static final long OPEN = Long.MAX_VALUE;
    private static final String CHANNEL_NAME = "RFWetBeds";
    private static SimpleNetworkWrapper channel;
    private static final ReferenceOpenHashSet<Block> extraBeds = new ReferenceOpenHashSet<Block>();
    private static final ReferenceOpenHashSet<Block> blacklist = new ReferenceOpenHashSet<Block>();
    /** Per-dimension data, looked up once per world instead of through the storage map every tick; cleared on unload. */
    private static final Int2ObjectOpenHashMap<WetBedsData> dataByDimension = new Int2ObjectOpenHashMap<WetBedsData>();

    /* Server-thread scratch for the two halves of a bed. */
    private static int headX;
    private static int headZ;
    private static int footX;
    private static int footZ;

    private WetBeds() {
    }

    public static boolean isEnabled() {
        return WetBedsConfig.enableModule;
    }

    public static void init() {
        if (!isEnabled()) {
            return;
        }
        channel = NetworkRegistry.INSTANCE.newSimpleChannel(CHANNEL_NAME);
        channel.registerMessage(MsgWetBeds.Handler.class, MsgWetBeds.class, 0, Side.CLIENT);
        Events events = new Events();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance().bus().register(events);
        if (FMLCommonHandler.instance().getSide().isClient()) {
            com.voidsrift.riftflux.wetbeds.client.WetBedsClient.registerEvents();
        }
    }

    /** Resolves the block lists once every block is registered. */
    public static void postInit() {
        if (!isEnabled()) {
            return;
        }
        resolve(WetBedsConfig.extraBedBlocks, extraBeds);
        resolve(WetBedsConfig.blacklist, blacklist);
    }

    private static void resolve(String[] names, ReferenceOpenHashSet<Block> out) {
        out.clear();
        for (String name : names) {
            if (name == null || name.trim().isEmpty()) {
                continue;
            }
            Block block = GameData.getBlockRegistry().getObject(name.trim());
            if (block != null && block != Blocks.air) {
                out.add(block);
            }
        }
    }

    public static boolean isBed(Block block) {
        return (block instanceof BlockBed || extraBeds.contains(block)) && !blacklist.contains(block);
    }

    private static WetBedsData data(World world) {
        int dimension = world.provider.dimensionId;
        WetBedsData data = dataByDimension.get(dimension);
        if (data == null) {
            data = WetBedsData.get(world);
            dataByDimension.put(dimension, data);
        }
        return data;
    }

    /**
     * Sets {@code headX/headZ} and {@code footX/footZ}. Vanilla-style beds point head and foot at each other through
     * their metadata; other bed blocks are treated as one block.
     */
    private static void locateHalves(World world, Block block, int x, int y, int z) {
        headX = x;
        headZ = z;
        footX = x;
        footZ = z;
        if (block instanceof BlockBed) {
            int meta = world.getBlockMetadata(x, y, z);
            int[] offset = BlockBed.field_149981_a[BlockDirectional.getDirection(meta)];
            if (BlockBed.isBlockHeadOfBed(meta)) {
                footX = x - offset[0];
                footZ = z - offset[1];
            } else {
                headX = x + offset[0];
                headZ = z + offset[1];
            }
        }
    }

    /** Rain could reach either half: open sky just above it in a rainy biome that does not snow. */
    private static boolean isExposed(World world, int y) {
        return isExposed(world, headX, y + 1, headZ)
                || (footX != headX || footZ != headZ) && world.blockExists(footX, y, footZ)
                && isExposed(world, footX, y + 1, footZ);
    }

    private static boolean isExposed(World world, int x, int y, int z) {
        if (!world.canBlockSeeTheSky(x, y, z) || world.getPrecipitationHeight(x, z) > y) {
            return false;
        }
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        return !biome.getEnableSnow() && biome.canSpawnLightningBolt();
    }

    /**
     * Whether the bed is wet now, recording it when rain explains it: raining on it now (wet until the rain stops) or,
     * after {@code since}, the last rain ended less than WetDays ago.
     */
    private static boolean evaluate(World world, WetBedsData data, Block block, int x, int y, int z, long since) {
        locateHalves(world, block, x, y, z);
        long key = WetBedsData.key(headX, y, headZ);
        long now = world.getTotalWorldTime();
        if (data.isWet(key, now)) {
            return true;
        }
        if (!isExposed(world, y)) {
            return false;
        }
        long until;
        if (world.isRaining()) {
            until = OPEN;
        } else {
            long end = data.lastRainEnd;
            if (end == 0L || end <= since) {
                return false;
            }
            until = end + WetBedsConfig.wetTicks();
            if (until <= now) {
                return false;
            }
        }
        setWet(world, data, key, headX, y, headZ, until, now);
        return true;
    }

    /** A newly wet bed tells its owners; any change of dry time is sent to clients in the dimension. */
    private static void setWet(World world, WetBedsData data, long key, int x, int y, int z, long until, long now) {
        if (data.wet(key, until, now)) {
            tellOwners(world, x, y, z);
        }
        long current = data.wetUntil.get(key);
        if (data.sentUntil.get(key) != current) {
            data.sentUntil.put(key, current);
            channel.sendToDimension(new MsgWetBeds(false, new long[]{key}, new long[]{current}), world.provider.dimensionId);
        }
    }

    /**
     * Respawn History asks this for every bed-like point before using it. {@code since} is when the point was set:
     * rain before that cannot have wet this bed for this player.
     */
    public static boolean blocksRespawn(World world, int x, int y, int z, Block block, long since, EntityPlayer player) {
        if (!isEnabled() || WetBedsConfig.respawnMode == WetBedsConfig.RESPAWN_ALLOW || !isBed(block)) {
            return false;
        }
        WetBedsData data = data(world);
        if (!evaluate(world, data, block, x, y, z, since)) {
            return false;
        }
        boolean blocked = WetBedsConfig.respawnMode == WetBedsConfig.RESPAWN_BLOCK
                || data.spent.contains(WetBedsData.key(headX, y, headZ));
        if (blocked) {
            player.addChatMessage(new ChatComponentTranslation("text.riftflux.wetbeds.wet"));
        }
        return blocked;
    }

    /** ONCE mode: a wet bed that was just respawned at stops working until it is dry. */
    public static void onRespawnedAt(World world, int x, int y, int z, Block block) {
        if (!isEnabled() || WetBedsConfig.respawnMode != WetBedsConfig.RESPAWN_ONCE || !isBed(block)) {
            return;
        }
        locateHalves(world, block, x, y, z);
        long key = WetBedsData.key(headX, y, headZ);
        WetBedsData data = data(world);
        if (data.isWet(key, world.getTotalWorldTime()) && data.spent.add(key)) {
            data.markDirty();
        }
    }

    /** Called by the More Creeps bum when it starts peeing; wets a bed at its feet or up to two blocks ahead. */
    public static void onPee(Entity bum) {
        if (!isEnabled() || !WetBedsConfig.bumPee || bum.worldObj.isRemote) {
            return;
        }
        World world = bum.worldObj;
        int y = MathHelper.floor_double(bum.boundingBox.minY);
        float yaw = bum.rotationYaw * (float) Math.PI / 180.0F;
        double dirX = -MathHelper.sin(yaw);
        double dirZ = MathHelper.cos(yaw);
        // Step 0 is the bum's own column: the block it stands in and the one it stands on.
        for (int step = 0; step <= 2; step++) {
            int tx = MathHelper.floor_double(bum.posX + dirX * step);
            int tz = MathHelper.floor_double(bum.posZ + dirZ * step);
            for (int ty = y; ty >= y - 1; ty--) {
                Block block = world.getBlock(tx, ty, tz);
                if (isBed(block)) {
                    locateHalves(world, block, tx, ty, tz);
                    long now = world.getTotalWorldTime();
                    // With WetDays 0 a pee still leaves the bed wet for a minute.
                    long until = now + Math.max(WetBedsConfig.wetTicks(), 1200L);
                    setWet(world, data(world), WetBedsData.key(headX, ty, headZ), headX, ty, headZ, until, now);
                    return;
                }
            }
        }
    }

    /** "My bed is wet..." for every online player whose respawn history holds this bed. */
    private static void tellOwners(World world, int x, int y, int z) {
        if (!RespawnHistory.isEnabled()) {
            return;
        }
        HashMap3D<IndexedPoint> points = RespawnHistoryData.get().points(world.provider.dimensionId);
        IndexedPoint indexed = points == null ? null : points.get(x, y, z);
        if (indexed == null) {
            return;
        }
        ArrayList<UUID> owners = indexed.owners;
        // 1.7.10 has no UUID index of online players; this runs only when a remembered bed turns wet.
        List<?> players = MinecraftServer.getServer().getConfigurationManager().playerEntityList;
        for (int i = 0; i < players.size(); i++) {
            EntityPlayerMP player = (EntityPlayerMP) players.get(i);
            if (owners.contains(player.getUniqueID())) {
                player.addChatMessage(new ChatComponentTranslation("text.riftflux.wetbeds.wet"));
            }
        }
    }

    /** The dimension's current wet set; {@code null} target sends it to every player in the dimension. */
    private static void sendAll(World world, EntityPlayerMP target) {
        WetBedsData data = data(world);
        long now = world.getTotalWorldTime();
        long[] keys = new long[data.wetUntil.size()];
        long[] until = new long[keys.length];
        int count = 0;
        ObjectIterator<Long2LongMap.Entry> iterator = data.wetUntil.long2LongEntrySet().fastIterator();
        while (iterator.hasNext()) {
            Long2LongMap.Entry entry = iterator.next();
            if (entry.getLongValue() > now) {
                keys[count] = entry.getLongKey();
                until[count] = entry.getLongValue();
                data.sentUntil.put(entry.getLongKey(), entry.getLongValue());
                count++;
            }
        }
        if (count != keys.length) {
            long[] trimmedKeys = new long[count];
            long[] trimmedUntil = new long[count];
            System.arraycopy(keys, 0, trimmedKeys, 0, count);
            System.arraycopy(until, 0, trimmedUntil, 0, count);
            keys = trimmedKeys;
            until = trimmedUntil;
        }
        MsgWetBeds message = new MsgWetBeds(true, keys, until);
        if (target == null) {
            channel.sendToDimension(message, world.provider.dimensionId);
        } else {
            channel.sendTo(message, target);
        }
    }

    /** Rain started: remembered beds in loaded chunks that it falls on are wet until it stops. */
    private static void onRainStart(World world, WetBedsData data) {
        evaluateRemembered(world, data, false);
    }

    /** Rain stopped: open entries get their dry time (or dry at once with WetDays 0) and clients get the new set. */
    private static void onRainStop(World world, WetBedsData data, long now) {
        data.lastRainEnd = now;
        data.markDirty();
        long until = now + WetBedsConfig.wetTicks();
        boolean changed = false;
        ObjectIterator<Long2LongMap.Entry> iterator = data.wetUntil.long2LongEntrySet().fastIterator();
        while (iterator.hasNext()) {
            Long2LongMap.Entry entry = iterator.next();
            if (entry.getLongValue() == OPEN) {
                changed = true;
                if (until <= now) {
                    data.spent.remove(entry.getLongKey());
                    iterator.remove();
                } else {
                    entry.setValue(until);
                }
            }
        }
        if (changed) {
            sendAll(world, null);
        }
    }

    /**
     * Evaluates remembered beds in loaded chunks; with {@code pendingOnly}, only those in chunks that loaded this tick.
     */
    private static void evaluateRemembered(World world, WetBedsData data, boolean pendingOnly) {
        HashMap3D<IndexedPoint> points = RespawnHistory.isEnabled()
                ? RespawnHistoryData.get().points(world.provider.dimensionId) : null;
        if (points != null) {
            for (HashMap3D.Entry3D<IndexedPoint> entry : points.fastEntryIterable()) {
                int x = entry.getX();
                int y = entry.getY();
                int z = entry.getZ();
                int chunkX = x >> 4;
                int chunkZ = z >> 4;
                if (pendingOnly && !data.pendingChunks.contains(chunkKey(chunkX, chunkZ))
                        || !world.getChunkProvider().chunkExists(chunkX, chunkZ)) {
                    continue;
                }
                Block block = world.getBlock(x, y, z);
                if (isBed(block)) {
                    evaluate(world, data, block, x, y, z, entry.getValue().since);
                }
            }
        }
        if (pendingOnly) {
            data.pendingChunks.clear();
        }
    }

    private static long chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
    }

    public static final class Events {
        @SubscribeEvent
        public void onWorldTick(TickEvent.WorldTickEvent event) {
            if (event.phase != TickEvent.Phase.END || event.side != Side.SERVER) {
                return;
            }
            World world = event.world;
            WetBedsData data = data(world);
            boolean raining = world.isRaining();
            if (!data.mirrorReady) {
                data.mirrorReady = true;
                data.rainingMirror = raining;
                if (raining) {
                    onRainStart(world, data);
                }
            } else if (raining != data.rainingMirror) {
                data.rainingMirror = raining;
                if (raining) {
                    onRainStart(world, data);
                } else {
                    onRainStop(world, data, world.getTotalWorldTime());
                }
            }
            if (!data.pendingChunks.isEmpty()) {
                evaluateRemembered(world, data, true);
            }
        }

        /**
         * Queues a loaded chunk with remembered beds, but only while it rains or a past rain can still have left them
         * wet; otherwise one comparison rejects it. Evaluated at the end of the world tick, outside chunk loading.
         */
        @SubscribeEvent
        public void onChunkLoad(ChunkEvent.Load event) {
            World world = event.world;
            if (world.isRemote || !RespawnHistory.isEnabled()) {
                return;
            }
            WetBedsData data = data(world);
            if (!world.isRaining() && (data.lastRainEnd == 0L
                    || data.lastRainEnd + WetBedsConfig.wetTicks() <= world.getTotalWorldTime())) {
                return;
            }
            int chunkX = event.getChunk().xPosition;
            int chunkZ = event.getChunk().zPosition;
            if (RespawnHistoryData.get().hasPointsInChunk(world.provider.dimensionId, chunkX, chunkZ)) {
                data.pendingChunks.add(chunkKey(chunkX, chunkZ));
            }
        }

        @SubscribeEvent
        public void onWorldUnload(WorldEvent.Unload event) {
            if (!event.world.isRemote) {
                dataByDimension.remove(event.world.provider.dimensionId);
            }
        }

        /** Rain before now does not count here: the bed's placement time is unknown, current rain does. */
        @SubscribeEvent
        public void onSleep(PlayerSleepInBedEvent event) {
            EntityPlayer player = event.entityPlayer;
            World world = player.worldObj;
            if (world.isRemote || event.result != null || !WetBedsConfig.preventSleep) {
                return;
            }
            Block block = world.getBlock(event.x, event.y, event.z);
            if (isBed(block) && evaluate(world, data(world), block, event.x, event.y, event.z, world.getTotalWorldTime())) {
                event.result = EntityPlayer.EnumStatus.OTHER_PROBLEM;
                player.addChatMessage(new ChatComponentTranslation("text.riftflux.wetbeds.wet"));
            }
        }

        @SubscribeEvent
        public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.player instanceof EntityPlayerMP) {
                sendAll(event.player.worldObj, (EntityPlayerMP) event.player);
            }
        }

        @SubscribeEvent
        public void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
            if (event.player instanceof EntityPlayerMP) {
                sendAll(event.player.worldObj, (EntityPlayerMP) event.player);
            }
        }

        @SubscribeEvent
        public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
            if (event.player instanceof EntityPlayerMP) {
                sendAll(event.player.worldObj, (EntityPlayerMP) event.player);
            }
        }
    }
}
