package com.voidsrift.riftflux.pets;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;

public final class PetRosterData extends WorldSavedData {
    private static final String DATA_NAME = "riftflux_pet_roster";
    /** Main-thread cache; WorldSavedData is stable for each server world lifetime. */
    private static final Map<World, PetRosterData> CACHE = new WeakHashMap<World, PetRosterData>();
    private final Map<UUID, PetRosterEntry> pets = new HashMap<UUID, PetRosterEntry>();
    private long nextTameOrder = 1L;

    public PetRosterData(String name) {
        super(name);
    }

    public static PetRosterData get(World context) {
        if (context == null) {
            return null;
        }
        World storageWorld = context;
        MinecraftServer server = MinecraftServer.getServer();
        if (server != null && server.worldServerForDimension(0) != null) {
            storageWorld = server.worldServerForDimension(0);
        }
        PetRosterData cached = CACHE.get(storageWorld);
        if (cached != null) {
            return cached;
        }
        MapStorage storage = storageWorld.mapStorage;
        PetRosterData data = (PetRosterData) storage.loadData(PetRosterData.class, DATA_NAME);
        if (data == null) {
            data = new PetRosterData(DATA_NAME);
            storage.setData(DATA_NAME, data);
        }
        CACHE.put(storageWorld, data);
        return data;
    }

    public PetRosterEntry get(UUID uuid) {
        return uuid == null ? null : this.pets.get(uuid);
    }

    public void put(PetRosterEntry entry) {
        if (entry != null && entry.petUuid != null) {
            this.pets.put(entry.petUuid, entry);
            this.markDirty();
        }
    }

    public void remove(UUID uuid) {
        if (uuid != null && this.pets.remove(uuid) != null) {
            this.markDirty();
        }
    }

    public Collection<PetRosterEntry> values() {
        return this.pets.values();
    }

    public long allocateTameOrder() {
        return this.nextTameOrder++;
    }

    public List<PetRosterEntry> getForOwner(UUID ownerUuid) {
        List<PetRosterEntry> result = new ArrayList<PetRosterEntry>();
        if (ownerUuid == null) {
            return result;
        }
        for (PetRosterEntry entry : this.pets.values()) {
            if (ownerUuid.equals(entry.ownerUuid)) {
                result.add(entry);
            }
        }
        return result;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        this.pets.clear();
        this.nextTameOrder = Math.max(1L, tag.getLong("NextTameOrder"));
        boolean assignedMissingOrder = false;
        NBTTagList list = tag.getTagList("Pets", 10);
        for (int i = 0; i < list.tagCount(); ++i) {
            PetRosterEntry entry = PetRosterEntry.readFromNBT(list.getCompoundTagAt(i));
            if (entry != null) {
                if (entry.tameOrder <= 0L) {
                    entry.tameOrder = this.nextTameOrder++;
                    assignedMissingOrder = true;
                } else if (entry.tameOrder >= this.nextTameOrder) {
                    this.nextTameOrder = entry.tameOrder + 1L;
                }
                this.pets.put(entry.petUuid, entry);
            }
        }
        if (assignedMissingOrder) {
            this.markDirty();
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (PetRosterEntry entry : this.pets.values()) {
            list.appendTag(entry.writeToNBT(true));
        }
        tag.setTag("Pets", list);
        tag.setLong("NextTameOrder", this.nextTameOrder);
    }
}
