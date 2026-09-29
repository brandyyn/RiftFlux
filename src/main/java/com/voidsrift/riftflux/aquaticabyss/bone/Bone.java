package com.voidsrift.riftflux.aquaticabyss.bone;

import net.minecraft.util.Vec3;

/** One body segment: a length and a rotation relative to its parent. */
public class Bone {
    protected float length = 1.0F;
    protected final Euler angle = new Euler();

    public void setLength(float length) {
        this.length = length;
    }

    public float getLength() {
        return length;
    }

    public void setRotation(float pitch, float yaw, float roll) {
        angle.setAngles(pitch, yaw, roll);
    }

    public Euler getRotation() {
        return angle;
    }

    public Vec3 getRotatedVector() {
        return angle.rotateVector(length);
    }
}
