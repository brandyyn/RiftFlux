package com.voidsrift.riftflux.chronos;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldServer;

/** World-persistent markers ensuring each dimension's special first daytime never repeats. */
public final class ChronosSavedData extends WorldSavedData {
    private static final String DATA_ID = "RiftFluxChronos";
    private static final String COMPLETED_FIRST_DAY_DIMENSIONS = "CompletedFirstDayDimensions";

    private final IntOpenHashSet completedFirstDayDimensions = new IntOpenHashSet();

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

    boolean isFirstDayComplete(int dimensionId) {
        return completedFirstDayDimensions.contains(dimensionId);
    }

    void completeFirstDay(int dimensionId) {
        if (completedFirstDayDimensions.add(dimensionId)) {
            markDirty();
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        completedFirstDayDimensions.clear();
        int[] dimensionIds = tag.getIntArray(COMPLETED_FIRST_DAY_DIMENSIONS);
        for (int dimensionId : dimensionIds) {
            completedFirstDayDimensions.add(dimensionId);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setIntArray(COMPLETED_FIRST_DAY_DIMENSIONS, completedFirstDayDimensions.toIntArray());
    }
}
