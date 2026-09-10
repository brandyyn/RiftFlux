package com.voidsrift.riftflux.pets;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.Map;
import java.util.WeakHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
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
    private final Object2ObjectOpenHashMap<UUID, PetRosterEntry> pets =
            new Object2ObjectOpenHashMap<UUID, PetRosterEntry>();
    /** Shared owner cooldowns when per-pet cooldown mode is disabled. */
    private final Object2LongOpenHashMap<UUID> globalTeleportCooldowns =
            new Object2LongOpenHashMap<UUID>();
    private long nextTameOrder = 1L;

    public PetRosterData(String name) {
        super(name);
        this.globalTeleportCooldowns.defaultReturnValue(Long.MIN_VALUE);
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

    public long getGlobalTeleportCooldown(UUID ownerUuid) {
        return ownerUuid == null ? Long.MIN_VALUE : this.globalTeleportCooldowns.getLong(ownerUuid);
    }

    public void setGlobalTeleportCooldown(UUID ownerUuid, long until) {
        if (ownerUuid == null) {
            return;
        }
        if (until <= Long.MIN_VALUE) {
            this.globalTeleportCooldowns.removeLong(ownerUuid);
        } else {
            this.globalTeleportCooldowns.put(ownerUuid, until);
        }
        this.markDirty();
    }

    public Collection<PetRosterEntry> values() {
        return this.pets.values();
    }

    public long allocateTameOrder() {
        return this.nextTameOrder++;
    }

    public List<PetRosterEntry> getForOwner(UUID ownerUuid) {
        List<PetRosterEntry> result = new ObjectArrayList<PetRosterEntry>();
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
        this.globalTeleportCooldowns.clear();
        NBTTagList cooldowns = tag.getTagList("GlobalTeleportCooldowns", 10);
        for (int i = 0; i < cooldowns.tagCount(); ++i) {
            NBTTagCompound cooldown = cooldowns.getCompoundTagAt(i);
            if (cooldown.hasKey("OwnerMost") && cooldown.hasKey("OwnerLeast") && cooldown.hasKey("Until")) {
                UUID ownerUuid = new UUID(cooldown.getLong("OwnerMost"), cooldown.getLong("OwnerLeast"));
                this.globalTeleportCooldowns.put(ownerUuid, cooldown.getLong("Until"));
            }
        }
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
        NBTTagList cooldowns = new NBTTagList();
        ObjectIterator<Object2LongMap.Entry<UUID>> iterator =
                this.globalTeleportCooldowns.object2LongEntrySet().fastIterator();
        while (iterator.hasNext()) {
            Object2LongMap.Entry<UUID> entry = iterator.next();
            NBTTagCompound cooldown = new NBTTagCompound();
            UUID ownerUuid = entry.getKey();
            cooldown.setLong("OwnerMost", ownerUuid.getMostSignificantBits());
            cooldown.setLong("OwnerLeast", ownerUuid.getLeastSignificantBits());
            cooldown.setLong("Until", entry.getLongValue());
            cooldowns.appendTag(cooldown);
        }
        tag.setTag("GlobalTeleportCooldowns", cooldowns);
    }
}
