package com.voidsrift.riftflux.aquaticabyss.bone;

import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

/** Pitch/yaw/roll angles in degrees, used to chain the segments of Aquatic Abyss bodies. */
public class Euler {
    public float x;
    public float y;
    public float z;

    public Euler() {
    }

    public Euler(float x, float y, float z) {
        setAngles(x, y, z);
    }

    public Euler(Euler angle) {
        setAngles(angle);
    }

    public void setAngles(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void setAngles(Euler angle) {
        this.x = angle.x;
        this.y = angle.y;
        this.z = angle.z;
    }

    public void rotate(Euler angle) {
        this.x += angle.x;
        this.y += angle.y;
        this.z += angle.z;
    }

    /**
     * Unit direction of this rotation into {@code out} (x, y, z): {@link #rotateVector} without the length and without
     * allocating, for code that runs every tick or frame.
     */
    public void direction(double[] out) {
        float conv = (float)Math.PI / 180.0F;
        float yawOffset = (float)Math.PI / 2.0F;
        float xSin = MathHelper.sin(x * conv);
        float xCos = MathHelper.cos(x * conv);
        float ySin = MathHelper.sin(y * conv + yawOffset);
        float yCos = MathHelper.cos(y * conv + yawOffset);
        float zSin = MathHelper.sin(z * conv);
        float zCos = MathHelper.cos(z * conv);
        out[0] = xCos * yCos;
        out[1] = xCos * ySin * zSin - zCos * xSin;
        out[2] = xSin * zSin + xCos * zCos * ySin;
    }

    public Vec3 rotateVector(float length) {
        if (length == 0.0F) {
            return Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
        }
        float conv = (float)Math.PI / 180.0F;
        float yawOffset = (float)Math.PI / 2.0F;
        float xSin = MathHelper.sin(x * conv);
        float xCos = MathHelper.cos(x * conv);
        float ySin = MathHelper.sin(y * conv + yawOffset);
        float yCos = MathHelper.cos(y * conv + yawOffset);
        float zSin = MathHelper.sin(z * conv);
        float zCos = MathHelper.cos(z * conv);
        double xOffset = xCos * yCos;
        double yOffset = xCos * ySin * zSin - zCos * xSin;
        double zOffset = xSin * zSin + xCos * zCos * ySin;
        return Vec3.createVectorHelper(xOffset * length, yOffset * length, zOffset * length);
    }

    public Euler getRotated(Euler angle) {
        Euler newAngle = new Euler(this);
        newAngle.rotate(angle);
        return newAngle;
    }
}
