package com.voidsrift.riftflux.fairylights.tileentity;

import com.google.common.base.Charsets;
import com.voidsrift.riftflux.fairylights.FairyLights;
import com.voidsrift.riftflux.fairylights.block.BlockConnectionFastener;
import com.voidsrift.riftflux.fairylights.connection.ConnectionType;
import com.voidsrift.riftflux.fairylights.tileentity.connection.Connection;
import com.voidsrift.riftflux.fairylights.tileentity.connection.ConnectionFastener;
import com.voidsrift.riftflux.fairylights.tileentity.connection.ConnectionPlayer;
import com.voidsrift.riftflux.fairylights.util.Catenary;
import com.voidsrift.riftflux.fairylights.util.MathUtils;
import com.voidsrift.riftflux.fairylights.util.Segment;
import com.voidsrift.riftflux.fairylights.util.vectormath.Point3f;
import com.voidsrift.riftflux.fairylights.world.FastenerWorldIndex;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;

public class TileEntityConnectionFastener extends TileEntity {
    private final Object2ObjectOpenHashMap<UUID, Connection> connections;

    private final Point3f min;

    private final Point3f max;

    private Point3f connectionPoint;

    private AxisAlignedBB cachedBoundingBox;

    public TileEntityConnectionFastener() {
        connections = new Object2ObjectOpenHashMap<UUID, Connection>();
        min = new Point3f();
        max = new Point3f();
    }

    @Override
    public void validate() {
        super.validate();
        FastenerWorldIndex.track(this);
    }

    @Override
    public void invalidate() {
        FastenerWorldIndex.untrack(this);
        super.invalidate();
    }

    @Override
    public void onChunkUnload() {
        FastenerWorldIndex.untrack(this);
        super.onChunkUnload();
    }

    private void calculateBoundingBox() {
        min.x = Float.NaN;
        min.y = 0;
        min.z = 0;
        max.x = Float.NaN;
        max.y = 0;
        max.z = 0;
        for (Connection connection : connections.values()) {
            if (!connection.isOrigin()) {
                continue;
            }
            Catenary catenary = connection.getCatenary();
            if (catenary == null) {
                continue;
            }
            Segment[] segments = catenary.getSegments();
            if (segments == null || segments.length == 0) {
                continue;
            }
            for (int i = 0; i < segments.length; i++) {
                Point3f vertex = segments[i].getVertexRaw();
                MathUtils.minmax(min, max, vertex.x / 16F, vertex.y / 16F, vertex.z / 16F);
            }
            Point3f endVertex = segments[segments.length - 1].getEndRaw();
            MathUtils.minmax(min, max, endVertex.x / 16F, endVertex.y / 16F, endVertex.z / 16F);
        }
        if (min.x != min.x) {
            min.x = 0;
            max.x = 0;
        }
        cachedBoundingBox = null;
    }

    public boolean hasConnectionWith(TileEntityConnectionFastener fastener) {
        for (Connection connection : connections.values()) {
            if (connection.getToX() == fastener.xCoord && connection.getToY() == fastener.yCoord && connection.getToZ() == fastener.zCoord) {
                return true;
            }
        }
        return false;
    }

    public void connectWith(EntityPlayer entity, ConnectionType type, NBTTagCompound tagCompound) {
        connections.put(UUID.randomUUID(), new ConnectionPlayer(type, this, worldObj, entity, tagCompound));
    }

    public void connectWith(TileEntityConnectionFastener fairyLightsFastener, ConnectionType type, NBTTagCompound tagCompound) {
        connections.put(UUID.randomUUID(), new ConnectionFastener(type, this, worldObj, fairyLightsFastener.xCoord, fairyLightsFastener.yCoord, fairyLightsFastener.zCoord, true, tagCompound));
        fairyLightsFastener.connections.put(UUID.randomUUID(), new ConnectionFastener(type, this, worldObj, xCoord, yCoord, zCoord, false, tagCompound));
    }

    public Point3f getConnectionPoint() {
        if (connectionPoint == null) {
            connectionPoint = ((BlockConnectionFastener) getBlockType()).getOffsetForData(getBlockMetadata(), 0.125F).add(xCoord, yCoord, zCoord);
            cachedBoundingBox = null;
        }
        return connectionPoint;
    }

    public Set<Entry<UUID, Connection>> getConnectionEntrySet() {
        return connections.entrySet();
    }

    public Collection<Connection> getConnections() {
        return connections.values();
    }

    public Connection getConnection(UUID uuid) {
        return connections.get(uuid);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tagCompound = new NBTTagCompound();
        writeToNBT(tagCompound);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tagCompound);
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return getCachedBoundingBox();
    }

    /** Cached bounding box for read-only frustum/render checks; callers must not mutate it. */
    public AxisAlignedBB getCachedBoundingBox() {
        AxisAlignedBB box = cachedBoundingBox;
        if (box == null) {
            Point3f fromOffset = getConnectionPoint();
            box = AxisAlignedBB.getBoundingBox(
                    min.x - 0.75F + fromOffset.x,
                    min.y - 2.0 + fromOffset.y,
                    min.z - 0.75F + fromOffset.z,
                    max.x + 0.75F + fromOffset.x,
                    max.y + 2.0 + fromOffset.y,
                    max.z + 0.75F + fromOffset.z);
            cachedBoundingBox = box;
        }
        return box;
    }

    public AxisAlignedBB getBoundingBox() {
        AxisAlignedBB box = getCachedBoundingBox();
        return AxisAlignedBB.getBoundingBox(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
        readFromNBT(pkt.func_148857_g());
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    public void removeConnection(Entity entity) {
        UUID offlineUuid = null;
        if (entity instanceof EntityPlayer) {
            offlineUuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + ((EntityPlayer) entity).getGameProfile().getName()).getBytes(Charsets.UTF_8));
        }
        UUID entityUuid = entity.getUniqueID();
        for (Connection connection : connections.values()) {
            if (connection instanceof ConnectionPlayer) {
                UUID playerUuid = ((ConnectionPlayer) connection).getPlayerUUID();
                if (entityUuid.equals(playerUuid) || (offlineUuid != null && offlineUuid.equals(playerUuid))) {
                    ((ConnectionPlayer) connection).forceRemove = true;
                }
            }
        }
    }

    @Override
    public void setWorldObj(World worldObj) {
        World prev = this.worldObj;
        if (prev != null && prev != worldObj) {
            FastenerWorldIndex.untrack(this);
        }
        super.setWorldObj(worldObj);
        for (Connection connection : connections.values()) {
            connection.setWorldObj(worldObj);
        }
        if (worldObj != null && !isInvalid()) {
            FastenerWorldIndex.track(this);
        }
    }

    @Override
    public void updateEntity() {
        if (!(worldObj.getBlock(xCoord, yCoord, zCoord) instanceof BlockConnectionFastener)) {
            return;
        }
        if (!worldObj.isRemote && connections.isEmpty()) {
            if (getBlockType() == FairyLights.fastenerFence) {
                worldObj.setBlock(xCoord, yCoord, zCoord, Blocks.fence);
            } else {
                worldObj.setBlockToAir(xCoord, yCoord, zCoord);
            }
            return;
        }
        Iterator<Connection> connectionIterator = connections.values().iterator();
        Point3f fromOffset = getConnectionPoint();
        boolean update = false;
        boolean playerUpdateBoundingBox = false;
        while (connectionIterator.hasNext()) {
            Connection connection = connectionIterator.next();
            update |= connection.shouldRecalculateCatenery();
            connection.update(fromOffset);
            if (worldObj.isRemote && connection instanceof ConnectionPlayer) {
                playerUpdateBoundingBox = true;
            }
            if (connection.shouldDisconnect()) {
                update = true;
                connection.onRemove();
                connectionIterator.remove();
            }
        }
        if (update || playerUpdateBoundingBox) {
            calculateBoundingBox();
        }
        if (update) {
            markDirty();
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        NBTTagList listConnections = new NBTTagList();
        for (Map.Entry<UUID, Connection> connectionEntry : connections.entrySet()) {
            UUID uuid = connectionEntry.getKey();
            Connection connection = connectionEntry.getValue();
            NBTTagCompound connectionCompound = new NBTTagCompound();
            connection.writeToNBT(connectionCompound);
            connectionCompound.setInteger("type", connection.getType().ordinal());
            connectionCompound.setLong("UUIDMost", uuid.getMostSignificantBits());
            connectionCompound.setLong("UUIDLeast", uuid.getLeastSignificantBits());
            listConnections.appendTag(connectionCompound);
        }
        compound.setTag("connections", listConnections);
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        if (compound.hasKey("connections", 9)) {
            NBTTagList listConnections = compound.getTagList("connections", 10);
            int count = listConnections.tagCount();
            ObjectOpenHashSet<UUID> nbtUUIDs = new ObjectOpenHashSet<UUID>(count);
            for (int i = 0; i < count; i++) {
                NBTTagCompound connectionCompound = listConnections.getCompoundTagAt(i);
                UUID uuid;
                if (connectionCompound.hasKey("UUIDMost", 4) && connectionCompound.hasKey("UUIDLeast", 4)) {
                    uuid = new UUID(connectionCompound.getLong("UUIDMost"), connectionCompound.getLong("UUIDLeast"));
                } else {
                    uuid = UUID.randomUUID();
                }
                nbtUUIDs.add(uuid);
                if (connections.containsKey(uuid)) {
                    continue;
                }
                Connection connection;
                ConnectionType type = ConnectionType.from(connectionCompound.getInteger("type"));
                if (connectionCompound.hasKey("PlayerUUIDMost", 4) && connectionCompound.hasKey("PlayerUUIDLeast", 4)) {
                    connection = new ConnectionPlayer(type, this, worldObj);
                } else if (connectionCompound.hasKey("x", 99) && connectionCompound.hasKey("y", 99) && connectionCompound.hasKey("z", 99)) {
                    connection = new ConnectionFastener(type, this, worldObj);
                } else {
                    continue;
                }
                connection.readFromNBT(connectionCompound);
                connections.put(uuid, connection);
            }
            Iterator<UUID> currentUUIDsIterator = connections.keySet().iterator();
            while (currentUUIDsIterator.hasNext()) {
                UUID uuid = currentUUIDsIterator.next();
                if (!nbtUUIDs.contains(uuid)) {
                    currentUUIDsIterator.remove();
                }
            }
        }
    }
}
