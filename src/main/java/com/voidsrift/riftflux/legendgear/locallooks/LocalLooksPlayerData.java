package com.voidsrift.riftflux.legendgear.locallooks;

import com.voidsrift.riftflux.net.sync.IPlayerSyncData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

/** Per-player LocalLooks state. Forge persists this with the world player save. */
public final class LocalLooksPlayerData implements IExtendedEntityProperties, IPlayerSyncData {
    public static final String EXT_PROP_NAME = "RiftFluxLocalLooks";
    private static final String CUSTOM_SKIN = "CustomSkin";
    private static final String SKIN_URL = "SkinURL";
    private static final String SLIM_ARMS = "SlimArms";
    private static final String SKIN_BYTES = "SkinBytes";

    private final EntityPlayer player;
    private boolean customSkin;
    private String skinUrl;
    private boolean slimArms;
    private byte[] skinBytes;
    private int stateVersion;

    public LocalLooksPlayerData(EntityPlayer player) {
        this.player = player;
        this.skinUrl = "";
    }

    public static void register(EntityPlayer player) {
        if (player != null && player.getExtendedProperties(EXT_PROP_NAME) == null) {
            player.registerExtendedProperties(EXT_PROP_NAME, new LocalLooksPlayerData(player));
        }
    }

    public static LocalLooksPlayerData get(EntityPlayer player) {
        if (player == null) {
            return null;
        }
        Object properties = player.getExtendedProperties(EXT_PROP_NAME);
        return properties instanceof LocalLooksPlayerData
                ? (LocalLooksPlayerData) properties
                : null;
    }

    public boolean hasCustomSkin() {
        return this.customSkin;
    }

    public String getSkinUrl() {
        return this.skinUrl == null ? "" : this.skinUrl;
    }

    public boolean hasSlimArms() {
        return this.slimArms;
    }

    public byte[] getSkinBytes() {
        return this.skinBytes;
    }

    public int getStateVersion() {
        return this.stateVersion;
    }

    public void setState(boolean customSkin, String skinUrl, boolean slimArms, byte[] skinBytes) {
        this.customSkin = customSkin;
        this.skinUrl = skinUrl == null ? "" : skinUrl;
        this.slimArms = slimArms;
        this.skinBytes = skinBytes == null ? null : skinBytes.clone();
        this.stateVersion++;
    }

    public void copyFrom(LocalLooksPlayerData source) {
        if (source == null) {
            return;
        }
        this.setState(source.customSkin, source.getSkinUrl(), source.slimArms, source.skinBytes);
    }

    @Override
    public void saveNBTData(NBTTagCompound compound) {
        NBTTagCompound data = new NBTTagCompound();
        data.setBoolean(CUSTOM_SKIN, this.customSkin);
        data.setString(SKIN_URL, this.getSkinUrl());
        data.setBoolean(SLIM_ARMS, this.slimArms);
        if (this.skinBytes != null) {
            data.setByteArray(SKIN_BYTES, this.skinBytes);
        }
        compound.setTag(EXT_PROP_NAME, (NBTBase) data);
    }

    @Override
    public void loadNBTData(NBTTagCompound compound) {
        NBTTagCompound data = compound.getCompoundTag(EXT_PROP_NAME);
        this.customSkin = data.getBoolean(CUSTOM_SKIN);
        this.skinUrl = data.getString(SKIN_URL);
        this.slimArms = data.getBoolean(SLIM_ARMS);
        this.skinBytes = data.hasKey(SKIN_BYTES) ? data.getByteArray(SKIN_BYTES) : null;
        this.stateVersion++;
    }

    @Override
    public void init(Entity entity, World world) {
    }

    @Override
    public String rf$getSyncKey() {
        return EXT_PROP_NAME;
    }

    @Override
    public void rf$writeSyncData(NBTTagCompound tag) {
        tag.setBoolean(CUSTOM_SKIN, this.customSkin);
        tag.setString(SKIN_URL, this.getSkinUrl());
        tag.setBoolean(SLIM_ARMS, this.slimArms);
        if (this.skinBytes != null) {
            tag.setByteArray(SKIN_BYTES, this.skinBytes);
        }
    }

    @Override
    public void rf$readSyncData(NBTTagCompound tag) {
        this.customSkin = tag.getBoolean(CUSTOM_SKIN);
        this.skinUrl = tag.getString(SKIN_URL);
        this.slimArms = tag.getBoolean(SLIM_ARMS);
        this.skinBytes = tag.hasKey(SKIN_BYTES) ? tag.getByteArray(SKIN_BYTES) : null;
        this.stateVersion++;
    }
}
