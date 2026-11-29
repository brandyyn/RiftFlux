package com.voidsrift.riftflux.starsofdeath;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;

/**
 * One remembered death: where the star points to and when it happened (world total time). When the death made a
 * gravestone, the grave block position is kept so breaking that grave removes the star.
 */
public final class DeathStar {
    private static final String X = "X";
    private static final String Y = "Y";
    private static final String Z = "Z";
    private static final String TIME = "Time";
    private static final String GRAVE = "Grave";

    public final double x;
    public final double y;
    public final double z;
    public final long time;
    final boolean hasGrave;
    final int graveX;
    final int graveY;
    final int graveZ;

    public DeathStar(double x, double y, double z, long time) {
        this(x, y, z, time, false, 0, 0, 0);
    }

    DeathStar(double x, double y, double z, long time, boolean hasGrave, int graveX, int graveY, int graveZ) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.time = time;
        this.hasGrave = hasGrave;
        this.graveX = graveX;
        this.graveY = graveY;
        this.graveZ = graveZ;
    }

    /** A star centred above the grave block, linked to it. */
    static DeathStar atGrave(int x, int y, int z, long time) {
        return new DeathStar(x + 0.5D, y, z + 0.5D, time, true, x, y, z);
    }

    /** Same death across syncs: clients receive fresh instances, so identity cannot be used. */
    public boolean sameDeath(DeathStar other) {
        return time == other.time && x == other.x && y == other.y && z == other.z;
    }

    boolean isGrave(int x, int y, int z) {
        return hasGrave && graveX == x && graveY == y && graveZ == z;
    }

    NBTTagCompound save() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setDouble(X, x);
        tag.setDouble(Y, y);
        tag.setDouble(Z, z);
        tag.setLong(TIME, time);
        if (hasGrave) {
            tag.setIntArray(GRAVE, new int[]{graveX, graveY, graveZ});
        }
        return tag;
    }

    /** Null when the saved position is not finite. */
    static DeathStar load(NBTTagCompound tag) {
        double x = tag.getDouble(X);
        double y = tag.getDouble(Y);
        double z = tag.getDouble(Z);
        if (!isFinite(x) || !isFinite(y) || !isFinite(z)) {
            return null;
        }
        int[] grave = tag.getIntArray(GRAVE);
        if (grave.length == 3) {
            return new DeathStar(x, y, z, tag.getLong(TIME), true, grave[0], grave[1], grave[2]);
        }
        return new DeathStar(x, y, z, tag.getLong(TIME));
    }

    /** Clients only need the star itself; grave links stay on the server. */
    void write(ByteBuf buf) {
        buf.writeDouble(x);
        buf.writeDouble(y);
        buf.writeDouble(z);
        buf.writeLong(time);
    }

    static DeathStar read(ByteBuf buf) {
        double x = buf.readDouble();
        double y = buf.readDouble();
        double z = buf.readDouble();
        long time = buf.readLong();
        if (!isFinite(x) || !isFinite(y) || !isFinite(z)) {
            throw new IllegalArgumentException("Non-finite death star position");
        }
        return new DeathStar(x, y, z, time);
    }

    private static boolean isFinite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }
}
