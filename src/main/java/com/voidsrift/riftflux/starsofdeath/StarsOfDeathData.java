package com.voidsrift.riftflux.starsofdeath;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.Constants;

/**
 * Server-wide death histories per player UUID and per dimension, newest first. Every dimension keeps its own latest
 * star and its own {@code MaxOldStars} older ones. Kept in the global map storage so one record covers every dimension.
 */
public final class StarsOfDeathData extends WorldSavedData {
    private static final String DATA_ID = "RiftFluxStarsOfDeath";
    private static final String PLAYERS = "Players";
    private static final String UUID_MOST = "UUIDMost";
    private static final String UUID_LEAST = "UUIDLeast";
    private static final String DIMENSIONS = "Dimensions";
    private static final String DIMENSION = "Dim";
    private static final String STARS = "Stars";

    private final Map<UUID, Int2ObjectOpenHashMap<ArrayList<DeathStar>>> histories =
            new Object2ObjectOpenHashMap<UUID, Int2ObjectOpenHashMap<ArrayList<DeathStar>>>();

    public StarsOfDeathData() {
        super(DATA_ID);
    }

    public StarsOfDeathData(String name) {
        super(name);
    }

    static StarsOfDeathData get() {
        WorldServer overworld = MinecraftServer.getServer().worldServerForDimension(0);
        StarsOfDeathData data = (StarsOfDeathData) overworld.mapStorage.loadData(StarsOfDeathData.class, DATA_ID);
        if (data == null) {
            data = new StarsOfDeathData();
            overworld.mapStorage.setData(DATA_ID, data);
        }
        return data;
    }

    void record(UUID player, int dimension, DeathStar star) {
        Int2ObjectOpenHashMap<ArrayList<DeathStar>> dimensions = histories.get(player);
        if (dimensions == null) {
            dimensions = new Int2ObjectOpenHashMap<ArrayList<DeathStar>>();
            histories.put(player, dimensions);
        }
        ArrayList<DeathStar> history = dimensions.get(dimension);
        if (history == null) {
            history = new ArrayList<DeathStar>(StarsOfDeathConfig.maxRememberedDeaths());
            dimensions.put(dimension, history);
        }
        history.add(0, star);
        trim(history);
        markDirty();
    }

    /** Removes the star linked to the grave at this block; false when no star of the player points at it. */
    boolean removeGrave(UUID player, int dimension, int x, int y, int z) {
        Int2ObjectOpenHashMap<ArrayList<DeathStar>> dimensions = histories.get(player);
        if (dimensions == null) {
            return false;
        }
        ArrayList<DeathStar> history = dimensions.get(dimension);
        if (history == null) {
            return false;
        }
        for (int i = 0; i < history.size(); i++) {
            if (history.get(i).isGrave(x, y, z)) {
                history.remove(i);
                if (history.isEmpty()) {
                    dimensions.remove(dimension);
                    if (dimensions.isEmpty()) {
                        histories.remove(player);
                    }
                }
                markDirty();
                return true;
            }
        }
        return false;
    }

    boolean clear(UUID player) {
        if (histories.remove(player) == null) {
            return false;
        }
        markDirty();
        return true;
    }

    /** Copies the player's histories for a packet; empty when the player has none. */
    Int2ObjectOpenHashMap<DeathStar[]> snapshot(UUID player) {
        Int2ObjectOpenHashMap<DeathStar[]> copy = new Int2ObjectOpenHashMap<DeathStar[]>();
        Int2ObjectOpenHashMap<ArrayList<DeathStar>> dimensions = histories.get(player);
        if (dimensions == null) {
            return copy;
        }
        ObjectIterator<Int2ObjectMap.Entry<ArrayList<DeathStar>>> iterator = dimensions.int2ObjectEntrySet().fastIterator();
        while (iterator.hasNext()) {
            Int2ObjectMap.Entry<ArrayList<DeathStar>> entry = iterator.next();
            ArrayList<DeathStar> history = entry.getValue();
            copy.put(entry.getIntKey(), history.toArray(new DeathStar[history.size()]));
        }
        return copy;
    }

    private static void trim(ArrayList<DeathStar> history) {
        int limit = StarsOfDeathConfig.maxRememberedDeaths();
        while (history.size() > limit) {
            history.remove(history.size() - 1);
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        histories.clear();
        NBTTagList players = tag.getTagList(PLAYERS, Constants.NBT.TAG_COMPOUND);
        for (int p = 0; p < players.tagCount(); p++) {
            NBTTagCompound playerTag = players.getCompoundTagAt(p);
            Int2ObjectOpenHashMap<ArrayList<DeathStar>> dimensions = new Int2ObjectOpenHashMap<ArrayList<DeathStar>>();
            NBTTagList dimensionTags = playerTag.getTagList(DIMENSIONS, Constants.NBT.TAG_COMPOUND);
            for (int d = 0; d < dimensionTags.tagCount(); d++) {
                NBTTagCompound dimensionTag = dimensionTags.getCompoundTagAt(d);
                NBTTagList stars = dimensionTag.getTagList(STARS, Constants.NBT.TAG_COMPOUND);
                ArrayList<DeathStar> history = new ArrayList<DeathStar>(StarsOfDeathConfig.maxRememberedDeaths());
                for (int s = 0; s < stars.tagCount(); s++) {
                    DeathStar star = DeathStar.load(stars.getCompoundTagAt(s));
                    if (star != null) {
                        history.add(star);
                    }
                }
                trim(history);
                if (!history.isEmpty()) {
                    dimensions.put(dimensionTag.getInteger(DIMENSION), history);
                }
            }
            if (!dimensions.isEmpty()) {
                histories.put(new UUID(playerTag.getLong(UUID_MOST), playerTag.getLong(UUID_LEAST)), dimensions);
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList players = new NBTTagList();
        for (Map.Entry<UUID, Int2ObjectOpenHashMap<ArrayList<DeathStar>>> playerEntry : histories.entrySet()) {
            NBTTagCompound playerTag = new NBTTagCompound();
            playerTag.setLong(UUID_MOST, playerEntry.getKey().getMostSignificantBits());
            playerTag.setLong(UUID_LEAST, playerEntry.getKey().getLeastSignificantBits());
            NBTTagList dimensionTags = new NBTTagList();
            ObjectIterator<Int2ObjectMap.Entry<ArrayList<DeathStar>>> iterator =
                    playerEntry.getValue().int2ObjectEntrySet().fastIterator();
            while (iterator.hasNext()) {
                Int2ObjectMap.Entry<ArrayList<DeathStar>> entry = iterator.next();
                NBTTagCompound dimensionTag = new NBTTagCompound();
                dimensionTag.setInteger(DIMENSION, entry.getIntKey());
                NBTTagList stars = new NBTTagList();
                for (DeathStar star : entry.getValue()) {
                    stars.appendTag(star.save());
                }
                dimensionTag.setTag(STARS, stars);
                dimensionTags.appendTag(dimensionTag);
            }
            playerTag.setTag(DIMENSIONS, dimensionTags);
            players.appendTag(playerTag);
        }
        tag.setTag(PLAYERS, players);
    }
}
