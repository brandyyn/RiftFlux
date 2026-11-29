package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockOre;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.WorldEvent;

public final class GaiaOreRite {
    private static final int RADIUS = 6;
    private static final int WIDTH = 2 * RADIUS + 1;
    private static final int DEPTH = 200;
    private static final int WORLD_BUDGET = 384;
    private static final int JOB_SLICE = 96;
    private static final int MAX_ACTIVE_RITES_PER_WORLD = 8;
    private static final Map<World, ArrayDeque<GaiaOreRite>> ACTIVE = new WeakHashMap<>();
    private final UUID caster;
    private final GaiaStatue shrine;
    private final int x;
    private final int y;
    private final int z;
    private int column;
    private int scanY;
    private int moved;

    private GaiaOreRite(EntityPlayerMP caster, GaiaStatue shrine, int x, int y, int z) {
        this.caster = caster.getUniqueID();
        this.shrine = shrine;
        this.x = x;
        this.y = y;
        this.z = z;
        scanY = y - 2;
    }

    static boolean start(World world, EntityPlayerMP caster, GaiaStatue shrine, int x, int y, int z) {
        ArrayDeque<GaiaOreRite> jobs = ACTIVE.get(world);
        if (jobs == null) {
            jobs = new ArrayDeque<>();
            ACTIVE.put(world, jobs);
        }
        if (jobs.size() >= MAX_ACTIVE_RITES_PER_WORLD) {
            return false;
        }
        for (GaiaOreRite job : jobs) {
            if (job.caster.equals(caster.getUniqueID()) || job.x == x && job.y == y && job.z == z) {
                return false;
            }
        }
        jobs.addLast(new GaiaOreRite(caster, shrine, x, y, z));
        return true;
    }

    private void advance(World world, EntityPlayerMP player, int budget) {
        while (column < WIDTH * WIDTH && budget > 0) {
            int bx = x + column % WIDTH - RADIUS;
            int bz = z + column / WIDTH - RADIUS;
            int cx = bx >> 4, cz = bz >> 4;
            if (!world.getChunkProvider().chunkExists(cx, cz)) {
                advanceColumn();
                budget--;
                continue;
            }
            Chunk chunk = world.getChunkFromChunkCoords(cx, cz);
            Block surface = chunk.getBlock(bx & 15, y - 1, bz & 15);
            if (surface != Blocks.stone && surface != Blocks.cobblestone
                    && surface != Blocks.dirt && surface != Blocks.grass) {
                advanceColumn();
                budget--;
                continue;
            }
            int floor = Math.max(1, y - DEPTH);
            boolean completedColumn = false;
            while (scanY >= floor && budget > 0) {
                int by = scanY--;
                budget--;
                Block block = chunk.getBlock(bx & 15, by, bz & 15);
                if (!(block instanceof BlockOre)) {
                    continue;
                }
                int metadata = chunk.getBlockMetadata(bx & 15, by, bz & 15);
                if (!block.hasTileEntity(metadata) && moveOre(world, player, bx, by, bz, block, metadata, surface)) {
                    moved++;
                    completedColumn = true;
                    break;
                }
            }
            if (completedColumn || scanY < floor) {
                advanceColumn();
            }
        }
    }

    private void advanceColumn() {
        column++;
        scanY = y - 2;
    }

    private boolean moveOre(World world, EntityPlayerMP player, int bx, int by, int bz, Block ore, int metadata,
            Block surface) {
        int surfaceY = y - 1;
        int surfaceMeta = world.getBlockMetadata(bx, surfaceY, bz);
        if (!world.canMineBlock(player, bx, by, bz) || !world.canMineBlock(player, bx, surfaceY, bz)
                || MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(bx, by, bz, world, ore, metadata, player))
                || MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(bx, surfaceY, bz, world, surface,
                        surfaceMeta, player))) {
            return false;
        }
        if (world.getBlock(bx, by, bz) != ore || world.getBlockMetadata(bx, by, bz) != metadata
                || world.getBlock(bx, surfaceY, bz) != surface || world.getBlockMetadata(bx, surfaceY, bz) != surfaceMeta) {
            return false;
        }
        BlockSnapshot snapshot = new BlockSnapshot(world, bx, surfaceY, bz, surface, surfaceMeta);
        if (!world.setBlock(bx, surfaceY, bz, ore, metadata, 2)) {
            return false;
        }
        BlockEvent.PlaceEvent event = new BlockEvent.PlaceEvent(snapshot, world.getBlock(bx, surfaceY - 1, bz), player);
        if (MinecraftForge.EVENT_BUS.post(event) || !world.setBlock(bx, by, bz, Blocks.stone, 0, 3)) {
            world.setBlock(bx, surfaceY, bz, surface, surfaceMeta, 3);
            return false;
        }
        world.notifyBlocksOfNeighborChange(bx, surfaceY, bz, ore);
        return true;
    }

    public static final class Events {
        @SubscribeEvent
        public void onWorldTick(TickEvent.WorldTickEvent event) {
            if (ACTIVE.isEmpty() || event.phase != TickEvent.Phase.END || event.world.isRemote) {
                return;
            }
            World world = event.world;
            ArrayDeque<GaiaOreRite> jobs = ACTIVE.get(world);
            if (jobs == null) {
                return;
            }
            // Ore depth requires a scan. Share a fixed budget among active rites in this dimension.
            for (int i = 0; i < WORLD_BUDGET / JOB_SLICE && !jobs.isEmpty(); i++) {
                GaiaOreRite job = jobs.removeFirst();
                EntityPlayerMP player = OccultWhispersPlayerData.onlinePlayer(job.caster);
                if (player == null || player.worldObj != world || !player.isEntityAlive()
                        || player.getDistanceSq(job.x + 0.5, job.y + 0.5, job.z + 0.5) > 64
                        || !BaphometStatue.isLoadedBlock(world, job.x, job.y, job.z, job.shrine)) {
                    continue;
                }
                job.advance(world, player, JOB_SLICE);
                if (job.column < WIDTH * WIDTH) {
                    jobs.addLast(job);
                } else {
                    CultStatue.tell(player, "gaia.ore_finished", job.moved);
                }
            }
            if (jobs.isEmpty()) {
                ACTIVE.remove(world);
            }
        }

        @SubscribeEvent
        public void onWorldUnload(WorldEvent.Unload event) {
            if (!event.world.isRemote) {
                ACTIVE.remove(event.world);
            }
        }
    }
}
