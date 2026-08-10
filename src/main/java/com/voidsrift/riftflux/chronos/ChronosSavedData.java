package com.voidsrift.riftflux.chronos;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldServer;

/** World-persistent marker ensuring the special first daytime never repeats after time rewinds. */
public final class ChronosSavedData extends WorldSavedData {
    private static final String DATA_ID = "RiftFluxChronos";
    private static final String FIRST_DAY_COMPLETE = "FirstDayComplete";

    private boolean firstDayComplete;

    public ChronosSavedData() {
        super(DATA_ID);
    }

    public ChronosSavedData(String name) {
        super(name);
    }

    static ChronosSavedData get(WorldServer world) {
        ChronosSavedData data = (ChronosSavedData) world.perWorldStorage.loadData(
                ChronosSavedData.class,
                DATA_ID
        );
        if (data == null) {
            data = new ChronosSavedData();
            world.perWorldStorage.setData(DATA_ID, data);
            data.markDirty();
        }
        return data;
    }

    boolean isFirstDayComplete() {
        return firstDayComplete;
    }

    void completeFirstDay() {
        if (!firstDayComplete) {
            firstDayComplete = true;
            markDirty();
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        firstDayComplete = tag.getBoolean(FIRST_DAY_COMPLETE);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setBoolean(FIRST_DAY_COMPLETE, firstDayComplete);
    }
}
