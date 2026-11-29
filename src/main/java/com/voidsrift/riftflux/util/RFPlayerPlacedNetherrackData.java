package com.voidsrift.riftflux.util;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashMap3D;
import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Persistent owner markers for player-placed Netherrack outside the Nether, stored per dimension.
 * Lets the Netherrack tweak drop a block back to the player who placed it.
 */
public final class RFPlayerPlacedNetherrackData extends WorldSavedData {
    private static final String NAME = "riftflux_player_placed_netherrack";
    // Weak keys: World instances are released on unload without an explicit unload hook.
    private static final Map<World, RFPlayerPlacedNetherrackData> CACHE =
            new WeakHashMap<World, RFPlayerPlacedNetherrackData>();

    private final HashMap3D<UUID> owners = new HashMap3D<UUID>();

    // Server-thread handoff: breakBlock removes the marker before harvestBlock runs.
    private static World brokenWorld;
    private static int brokenX, brokenY, brokenZ;
    private static UUID brokenOwner;
    private static boolean ownerHarvesting;

    public RFPlayerPlacedNetherrackData(String name) {
        super(name);
    }

    private static RFPlayerPlacedNetherrackData get(World world) {
        synchronized (CACHE) {
            RFPlayerPlacedNetherrackData data = CACHE.get(world);
            if (data == null) {
                data = (RFPlayerPlacedNetherrackData) world.perWorldStorage.loadData(
                        RFPlayerPlacedNetherrackData.class, NAME);
                if (data == null) {
                    data = new RFPlayerPlacedNetherrackData(NAME);
                    world.perWorldStorage.setData(NAME, data);
                }
                CACHE.put(world, data);
            }
            return data;
        }
    }

    public static void markPlaced(World world, int x, int y, int z, EntityPlayer player) {
        RFPlayerPlacedNetherrackData data = get(world);
        UUID owner = player.getUniqueID();
        if (!owner.equals(data.owners.put(x, y, z, owner))) data.markDirty();
    }

    /** Called from breakBlock: drops the marker and remembers its owner for the following harvest. */
    public static void onBroken(World world, int x, int y, int z) {
        RFPlayerPlacedNetherrackData data = get(world);
        UUID owner = data.owners.remove(x, y, z);
        if (owner != null) data.markDirty();
        brokenWorld = owner == null ? null : world;
        brokenX = x;
        brokenY = y;
        brokenZ = z;
        brokenOwner = owner;
    }

    public static void beginHarvest(World world, EntityPlayer player, int x, int y, int z) {
        ownerHarvesting = brokenWorld == world
                && brokenX == x && brokenY == y && brokenZ == z
                && player != null
                && brokenOwner.equals(player.getUniqueID());
        brokenWorld = null;
        brokenOwner = null;
    }

    public static void endHarvest() {
        ownerHarvesting = false;
    }

    public static boolean isOwnerHarvesting() {
        return ownerHarvesting;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        owners.clear();
        NBTTagList ownerList = tag.getTagList("Owners", 8);
        UUID[] ownerTable = new UUID[ownerList.tagCount()];
        for (int i = 0; i < ownerTable.length; i++) {
            ownerTable[i] = UUID.fromString(ownerList.getStringTagAt(i));
        }
        int[] entries = tag.getIntArray("Positions");
        for (int i = 0; i + 3 < entries.length; i += 4) {
            int ownerIndex = entries[i + 3];
            if (ownerIndex >= 0 && ownerIndex < ownerTable.length) {
                owners.put(entries[i], entries[i + 1], entries[i + 2], ownerTable[ownerIndex]);
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        Object2IntOpenHashMap<UUID> ownerIndexes = new Object2IntOpenHashMap<UUID>();
        ownerIndexes.defaultReturnValue(-1);
        ArrayList<UUID> ownerTable = new ArrayList<UUID>();
        int[] entries = new int[owners.size() * 4];
        int index = 0;
        for (ObjectIterator<Long2ObjectMap.Entry<UUID>> iterator = owners.long2ObjectEntrySet().fastIterator();
             iterator.hasNext();) {
            Long2ObjectMap.Entry<UUID> entry = iterator.next();
            long position = entry.getLongKey();
            UUID owner = entry.getValue();
            int ownerIndex = ownerIndexes.getInt(owner);
            if (ownerIndex < 0) {
                ownerIndex = ownerTable.size();
                ownerTable.add(owner);
                ownerIndexes.put(owner, ownerIndex);
            }
            entries[index++] = CoordinatePacker.unpackX(position);
            entries[index++] = CoordinatePacker.unpackY(position);
            entries[index++] = CoordinatePacker.unpackZ(position);
            entries[index++] = ownerIndex;
        }
        NBTTagList ownerList = new NBTTagList();
        for (int i = 0; i < ownerTable.size(); i++) {
            ownerList.appendTag(new NBTTagString(ownerTable.get(i).toString()));
        }
        tag.setTag("Owners", ownerList);
        tag.setIntArray("Positions", entries);
    }
}
