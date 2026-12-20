package com.voidsrift.riftflux.spawning;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;

/**
 * Server-wide spawn tier kill counts, used when KillUnlockShared is on. Stored with the world (in the overworld's
 * map storage, which every dimension shares) as kill target name to count, like a player's own progress.
 */
public final class KillUnlockSavedData extends WorldSavedData {
    private static final String NAME = "riftflux_kill_unlocks";

    /** Kill target name to count; read once at load and kept in step by {@link KillUnlockSpawns}. */
    NBTTagCompound counts = new NBTTagCompound();

    public KillUnlockSavedData(String name) {
        super(name);
    }

    static KillUnlockSavedData get(World world) {
        MapStorage storage = world.mapStorage;
        KillUnlockSavedData data = (KillUnlockSavedData) storage.loadData(KillUnlockSavedData.class, NAME);
        if (data == null) {
            data = new KillUnlockSavedData(NAME);
            storage.setData(NAME, data);
        }
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        counts = tag.getCompoundTag("Counts");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setTag("Counts", counts);
    }
}
