package com.voidsrift.riftflux.invasion.wyrm;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.world.RiftFluxChunkTickets;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeChunkManager;

/** Keeps the invasion Wyrm and its full segmented body active while it hunts bound players. */
public final class VoidWyrmChunkLoader implements ForgeChunkManager.LoadingCallback {
    private static final String TICKET_MARKER = "RiftFluxVoidWyrm";
    private static final String BOSS_UUID_MOST = "BossUuidMost";
    private static final String BOSS_UUID_LEAST = "BossUuidLeast";
    private static final VoidWyrmChunkLoader INSTANCE = new VoidWyrmChunkLoader();
    /** Reused only from the Minecraft server thread by the head segment's five-tick refresh. */
    private static final LongOpenHashSet DESIRED_CHUNKS = new LongOpenHashSet();
    private static final LongOpenHashSet ALREADY_FORCED_CHUNKS = new LongOpenHashSet();
    private static final ArrayList<ChunkCoordIntPair> TICKET_CHUNKS = new ArrayList<ChunkCoordIntPair>();
    private static boolean registered;

    private VoidWyrmChunkLoader() {
    }

    public static void register() {
        if (!registered) {
            registered = true;
            RiftFluxChunkTickets.register(INSTANCE);
        }
    }

    public static void refresh(EntityWormSegment head) {
        if (head == null || head.worldObj == null || head.worldObj.isRemote || head.segNumber != 0 || !head.isInvasionBoss()) {
            return;
        }

        LongOpenHashSet desired = DESIRED_CHUNKS;
        desired.clear();
        addChunkRegion(desired, floorChunk(head.posX), floorChunk(head.posZ));
        desired.add(pack(head.getInvasionNexusX() >> 4, head.getInvasionNexusZ() >> 4));

        EntityWormSegment segment = head.child;
        while (segment != null) {
            addChunkRegion(desired, floorChunk(segment.posX), floorChunk(segment.posZ));
            segment = segment.child;
        }

        syncTickets(head, desired);
    }

    public static void release(EntityWormSegment head) {
        if (head == null || head.worldObj == null || head.worldObj.isRemote || head.segNumber != 0) {
            return;
        }
        List<ForgeChunkManager.Ticket> tickets = head.getVoidWyrmChunkTickets();
        for (ForgeChunkManager.Ticket ticket : new ArrayList<ForgeChunkManager.Ticket>(tickets)) {
            ForgeChunkManager.releaseTicket(ticket);
        }
        tickets.clear();
    }

    private static void syncTickets(EntityWormSegment head, LongOpenHashSet desired) {
        List<ForgeChunkManager.Ticket> tickets = head.getVoidWyrmChunkTickets();
        if (tickets.isEmpty() && !requestTicket(head, ForgeChunkManager.Type.ENTITY)) {
            return;
        }

        LongOpenHashSet alreadyForced = ALREADY_FORCED_CHUNKS;
        alreadyForced.clear();
        for (ForgeChunkManager.Ticket ticket : tickets) {
            TICKET_CHUNKS.clear();
            TICKET_CHUNKS.addAll(ticket.getChunkList());
            for (int i = 0; i < TICKET_CHUNKS.size(); i++) {
                ChunkCoordIntPair chunk = TICKET_CHUNKS.get(i);
                long key = pack(chunk.chunkXPos, chunk.chunkZPos);
                if (!desired.contains(key)) {
                    ForgeChunkManager.unforceChunk(ticket, chunk);
                } else {
                    alreadyForced.add(key);
                }
            }
        }

        LongIterator iterator = desired.iterator();
        while (iterator.hasNext()) {
            long key = iterator.nextLong();
            if (alreadyForced.contains(key)) {
                continue;
            }
            ForgeChunkManager.Ticket ticket = findTicketWithRoom(tickets);
            if (ticket == null) {
                if (!requestTicket(head, ForgeChunkManager.Type.NORMAL)) {
                    break;
                }
                ticket = tickets.get(tickets.size() - 1);
            }
            int chunkX = unpackX(key);
            int chunkZ = unpackZ(key);
            ChunkCoordIntPair chunk = new ChunkCoordIntPair(chunkX, chunkZ);
            ForgeChunkManager.forceChunk(ticket, chunk);
            head.worldObj.getChunkFromChunkCoords(chunkX, chunkZ);
        }

        for (int i = tickets.size() - 1; i >= 0; --i) {
            ForgeChunkManager.Ticket ticket = tickets.get(i);
            if (ticket.getType() == ForgeChunkManager.Type.NORMAL && ticket.getChunkList().isEmpty()) {
                ForgeChunkManager.releaseTicket(ticket);
                tickets.remove(i);
            }
        }
    }

    private static ForgeChunkManager.Ticket findTicketWithRoom(List<ForgeChunkManager.Ticket> tickets) {
        for (ForgeChunkManager.Ticket ticket : tickets) {
            int depth = ticket.getChunkListDepth();
            if (depth <= 0 || ticket.getChunkList().size() < depth) {
                return ticket;
            }
        }
        return null;
    }

    private static boolean requestTicket(EntityWormSegment head, ForgeChunkManager.Type type) {
        ForgeChunkManager.Ticket ticket = ForgeChunkManager.requestTicket(riftflux.instance, head.worldObj, type);
        if (ticket == null) {
            return false;
        }
        if (type == ForgeChunkManager.Type.ENTITY) {
            ticket.bindEntity(head);
        }
        markTicket(ticket, head.getPersistentID());
        head.attachVoidWyrmChunkTicket(ticket);
        return true;
    }

    private static void markTicket(ForgeChunkManager.Ticket ticket, UUID bossId) {
        NBTTagCompound data = ticket.getModData();
        data.setBoolean(TICKET_MARKER, true);
        data.setLong(BOSS_UUID_MOST, bossId.getMostSignificantBits());
        data.setLong(BOSS_UUID_LEAST, bossId.getLeastSignificantBits());
    }

    @Override
    public void ticketsLoaded(List<ForgeChunkManager.Ticket> tickets, World world) {
        Map<UUID, EntityWormSegment> restoredBosses = new Object2ObjectOpenHashMap<UUID, EntityWormSegment>();
        for (ForgeChunkManager.Ticket ticket : tickets) {
            if (!isVoidWyrmTicket(ticket)) {
                continue;
            }
            Entity entity = ticket.getEntity();
            if (entity instanceof EntityWormSegment) {
                EntityWormSegment head = (EntityWormSegment)entity;
                if (head.segNumber == 0 && head.isInvasionBoss()) {
                    UUID bossId = head.getPersistentID();
                    restoredBosses.put(bossId, head);
                    head.attachVoidWyrmChunkTicket(ticket);
                }
            }
        }

        for (ForgeChunkManager.Ticket ticket : tickets) {
            if (!isVoidWyrmTicket(ticket) || ticket.getType() == ForgeChunkManager.Type.ENTITY) {
                continue;
            }
            UUID bossId = readBossId(ticket);
            EntityWormSegment head = restoredBosses.get(bossId);
            if (head != null) {
                head.attachVoidWyrmChunkTicket(ticket);
            } else {
                ForgeChunkManager.releaseTicket(ticket);
            }
        }
    }

    private static boolean isVoidWyrmTicket(ForgeChunkManager.Ticket ticket) {
        return ticket != null && ticket.getModData().getBoolean(TICKET_MARKER);
    }

    private static UUID readBossId(ForgeChunkManager.Ticket ticket) {
        NBTTagCompound data = ticket.getModData();
        return new UUID(data.getLong(BOSS_UUID_MOST), data.getLong(BOSS_UUID_LEAST));
    }


    private static void addChunkRegion(LongOpenHashSet chunks, int centreX, int centreZ) {
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                chunks.add(pack(centreX + dx, centreZ + dz));
            }
        }
    }
    private static int floorChunk(double coordinate) {
        return ((int)Math.floor(coordinate)) >> 4;
    }

    private static long pack(int chunkX, int chunkZ) {
        return ((long)chunkX << 32) ^ (chunkZ & 0xFFFFFFFFL);
    }

    private static int unpackX(long packed) {
        return (int)(packed >> 32);
    }

    private static int unpackZ(long packed) {
        return (int)packed;
    }
}
