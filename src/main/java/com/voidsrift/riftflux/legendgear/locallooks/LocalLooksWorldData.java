package com.voidsrift.riftflux.legendgear.locallooks;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.MapStorage;

import java.util.UUID;

/** World-save authority for per-player LocalLooks choices. */
public final class LocalLooksWorldData extends WorldSavedData {
    private static final String DATA_NAME = "riftflux_locallooks";
    private static final String PLAYERS = "Players";
    private static final String UUID_MOST = "UUIDMost";
    private static final String UUID_LEAST = "UUIDLeast";
    private static final String CUSTOM_SKIN = "CustomSkin";
    private static final String SKIN_URL = "SkinURL";
    private static final String SLIM_ARMS = "SlimArms";
    private static final String SKIN_BYTES = "SkinBytes";
    private static final String TROPHIES = "Trophies";
    private static final String VICTIMS = "Victims";
    private static final String VICTIM_NAME = "Name";

    private final Object2ObjectOpenHashMap<UUID, SkinState> states =
            new Object2ObjectOpenHashMap<UUID, SkinState>();
    /** Killer UUID to the skins they collected on this server world, oldest first. */
    private final Object2ObjectOpenHashMap<UUID, ObjectArrayList<Trophy>> trophies =
            new Object2ObjectOpenHashMap<UUID, ObjectArrayList<Trophy>>();

    public LocalLooksWorldData() {
        super(DATA_NAME);
    }

    public LocalLooksWorldData(String name) {
        super(name);
    }

    public static LocalLooksWorldData get(World context) {
        if (context == null || context.isRemote) {
            return null;
        }

        World storageWorld = context;
        MinecraftServer server = MinecraftServer.getServer();
        if (server != null) {
            WorldServer overworld = server.worldServerForDimension(0);
            if (overworld != null) {
                storageWorld = overworld;
            }
        }

        MapStorage storage = storageWorld.perWorldStorage != null
                ? storageWorld.perWorldStorage
                : storageWorld.mapStorage;
        if (storage == null) {
            return null;
        }
        LocalLooksWorldData data = (LocalLooksWorldData) storage.loadData(
                LocalLooksWorldData.class,
                DATA_NAME
        );
        if (data == null) {
            data = new LocalLooksWorldData(DATA_NAME);
            storage.setData(DATA_NAME, data);
        }
        return data;
    }

    public SkinState get(UUID playerUuid) {
        return playerUuid == null ? null : this.states.get(playerUuid);
    }

    public void set(UUID playerUuid, boolean customSkin, String skinUrl,
            boolean slimArms, byte[] skinBytes) {
        if (playerUuid == null) {
            return;
        }
        this.states.put(playerUuid, new SkinState(customSkin, skinUrl, slimArms, skinBytes));
        this.markDirty();
    }

    /** Returns the killer's collected skins, or null when they have none. */
    public ObjectArrayList<Trophy> getTrophies(UUID killerUuid) {
        return killerUuid == null ? null : this.trophies.get(killerUuid);
    }

    /**
     * Adds or refreshes a victim's skin in the killer's collection. A repeat
     * kill replaces the old entry and moves it to the newest position; the
     * oldest entry is dropped once the collection reaches its limit.
     */
    public void addTrophy(UUID killerUuid, UUID victimUuid, String victimName, String skinUrl,
            boolean slimArms, byte[] skinBytes, int limit) {
        if (killerUuid == null || victimUuid == null || limit <= 0) {
            return;
        }
        ObjectArrayList<Trophy> list = this.trophies.get(killerUuid);
        if (list == null) {
            list = new ObjectArrayList<Trophy>();
            this.trophies.put(killerUuid, list);
        }
        for (int i = list.size() - 1; i >= 0; i--) {
            if (victimUuid.equals(list.get(i).victimUuid)) {
                list.remove(i);
            }
        }
        while (list.size() >= limit) {
            list.remove(0);
        }
        list.add(new Trophy(victimUuid, victimName,
                new SkinState(true, skinUrl, slimArms, skinBytes)));
        this.markDirty();
    }

    /** Removes the victim's skin from the owner's collection; returns whether one was held. */
    public boolean removeTrophy(UUID ownerUuid, UUID victimUuid) {
        ObjectArrayList<Trophy> list = ownerUuid == null ? null : this.trophies.get(ownerUuid);
        if (list == null) {
            return false;
        }
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).victimUuid.equals(victimUuid)) {
                list.remove(i);
                if (list.isEmpty()) {
                    this.trophies.remove(ownerUuid);
                }
                this.markDirty();
                return true;
            }
        }
        return false;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        this.states.clear();
        this.trophies.clear();
        NBTTagList collections = tag.getTagList(TROPHIES, 10);
        for (int i = 0; i < collections.tagCount(); i++) {
            NBTTagCompound collection = collections.getCompoundTagAt(i);
            if (!collection.hasKey(UUID_MOST) || !collection.hasKey(UUID_LEAST)) {
                continue;
            }
            NBTTagList victims = collection.getTagList(VICTIMS, 10);
            ObjectArrayList<Trophy> list = new ObjectArrayList<Trophy>(victims.tagCount());
            for (int j = 0; j < victims.tagCount(); j++) {
                NBTTagCompound victim = victims.getCompoundTagAt(j);
                if (!victim.hasKey(UUID_MOST) || !victim.hasKey(UUID_LEAST)) {
                    continue;
                }
                list.add(new Trophy(
                        new UUID(victim.getLong(UUID_MOST), victim.getLong(UUID_LEAST)),
                        victim.getString(VICTIM_NAME),
                        new SkinState(
                                true,
                                victim.getString(SKIN_URL),
                                victim.getBoolean(SLIM_ARMS),
                                victim.hasKey(SKIN_BYTES) ? victim.getByteArray(SKIN_BYTES) : null
                        )
                ));
            }
            if (!list.isEmpty()) {
                this.trophies.put(new UUID(collection.getLong(UUID_MOST), collection.getLong(UUID_LEAST)), list);
            }
        }
        NBTTagList players = tag.getTagList(PLAYERS, 10);
        for (int i = 0; i < players.tagCount(); i++) {
            NBTTagCompound entry = players.getCompoundTagAt(i);
            if (!entry.hasKey(UUID_MOST) || !entry.hasKey(UUID_LEAST)) {
                continue;
            }
            UUID playerUuid = new UUID(entry.getLong(UUID_MOST), entry.getLong(UUID_LEAST));
            this.states.put(playerUuid, new SkinState(
                    entry.getBoolean(CUSTOM_SKIN),
                    entry.getString(SKIN_URL),
                    entry.getBoolean(SLIM_ARMS),
                    entry.hasKey(SKIN_BYTES) ? entry.getByteArray(SKIN_BYTES) : null
            ));
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList players = new NBTTagList();
        for (Object2ObjectOpenHashMap.Entry<UUID, SkinState> entry : this.states.object2ObjectEntrySet()) {
            UUID playerUuid = entry.getKey();
            SkinState state = entry.getValue();
            NBTTagCompound player = new NBTTagCompound();
            player.setLong(UUID_MOST, playerUuid.getMostSignificantBits());
            player.setLong(UUID_LEAST, playerUuid.getLeastSignificantBits());
            player.setBoolean(CUSTOM_SKIN, state.customSkin);
            player.setString(SKIN_URL, state.skinUrl);
            player.setBoolean(SLIM_ARMS, state.slimArms);
            if (state.skinBytes != null) {
                player.setByteArray(SKIN_BYTES, state.skinBytes);
            }
            players.appendTag(player);
        }
        tag.setTag(PLAYERS, players);

        NBTTagList collections = new NBTTagList();
        for (Object2ObjectOpenHashMap.Entry<UUID, ObjectArrayList<Trophy>> entry
                : this.trophies.object2ObjectEntrySet()) {
            NBTTagCompound collection = new NBTTagCompound();
            collection.setLong(UUID_MOST, entry.getKey().getMostSignificantBits());
            collection.setLong(UUID_LEAST, entry.getKey().getLeastSignificantBits());
            NBTTagList victims = new NBTTagList();
            for (Trophy trophy : entry.getValue()) {
                NBTTagCompound victim = new NBTTagCompound();
                victim.setLong(UUID_MOST, trophy.victimUuid.getMostSignificantBits());
                victim.setLong(UUID_LEAST, trophy.victimUuid.getLeastSignificantBits());
                victim.setString(VICTIM_NAME, trophy.victimName);
                victim.setString(SKIN_URL, trophy.skin.skinUrl);
                victim.setBoolean(SLIM_ARMS, trophy.skin.slimArms);
                if (trophy.skin.skinBytes != null) {
                    victim.setByteArray(SKIN_BYTES, trophy.skin.skinBytes);
                }
                victims.appendTag(victim);
            }
            collection.setTag(VICTIMS, victims);
            collections.appendTag(collection);
        }
        tag.setTag(TROPHIES, collections);
    }

    /** A skin taken from a player killed by the collection's owner. */
    public static final class Trophy {
        private final UUID victimUuid;
        private final String victimName;
        private final SkinState skin;

        private Trophy(UUID victimUuid, String victimName, SkinState skin) {
            this.victimUuid = victimUuid;
            this.victimName = victimName == null ? "" : victimName;
            this.skin = skin;
        }

        public String getVictimName() {
            return this.victimName;
        }

        public SkinState getSkin() {
            return this.skin;
        }
    }

    public static final class SkinState {
        private final boolean customSkin;
        private final String skinUrl;
        private final boolean slimArms;
        private final byte[] skinBytes;

        private SkinState(boolean customSkin, String skinUrl, boolean slimArms, byte[] skinBytes) {
            this.customSkin = customSkin;
            this.skinUrl = skinUrl == null ? "" : skinUrl;
            this.slimArms = slimArms;
            this.skinBytes = skinBytes == null ? null : skinBytes.clone();
        }

        public boolean hasCustomSkin() {
            return this.customSkin;
        }

        public String getSkinUrl() {
            return this.skinUrl;
        }

        public boolean hasSlimArms() {
            return this.slimArms;
        }

        public byte[] getSkinBytes() {
            return this.skinBytes == null ? null : this.skinBytes.clone();
        }
    }
}
