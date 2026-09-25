package com.voidsrift.riftflux.legendgear.locallooks;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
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

    private final Object2ObjectOpenHashMap<UUID, SkinState> states =
            new Object2ObjectOpenHashMap<UUID, SkinState>();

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

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        this.states.clear();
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
