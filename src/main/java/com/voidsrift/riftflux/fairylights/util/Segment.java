package com.voidsrift.riftflux.fairylights.util;

import com.voidsrift.riftflux.fairylights.util.vectormath.Point3f;
import com.voidsrift.riftflux.fairylights.util.vectormath.Vector3f;
import net.minecraft.util.MathHelper;

public class Segment {
    private final Point3f start;

    private Point3f to;

    private Vector3f rotation;

    private float length;

    public Segment(Point3f vertex) {
        start = vertex;
    }

    public void connectTo(Point3f to) {
        this.to = to;
        length = start.distance(to);
        float dx = start.x - to.x;
        float dy = start.y - to.y;
        float dz = start.z - to.z;
        float rotationYaw = (float) -Math.atan2(dz, dx) - CatenaryUtils.HALF_PI;
        float rotationPitch = (float) Math.atan2(dy, MathHelper.sqrt_float(dx * dx + dz * dz));
        rotation = new Vector3f(rotationYaw, rotationPitch, 0);
    }

    public float getLength() {
        return length;
    }

    public Vector3f getRotation() {
        return new Vector3f(rotation);
    }

    /** Direct read-only access for hot render paths; callers must not mutate. */
    public Vector3f getRotationRaw() {
        return rotation;
    }

    public Point3f getVertex() {
        return new Point3f(start);
    }

    /** Direct read-only access for hot render/bounds paths; callers must not mutate. */
    public Point3f getVertexRaw() {
        return start;
    }

    /** Direct read-only access to the segment endpoint; callers must not mutate. */
    public Point3f getEndRaw() {
        return to;
    }

    public Point3f pointAt(float t) {
        Point3f interpolated = new Point3f(start);
        interpolated.interpolate(to, t);
        return interpolated;
    }

    public void setLength(float length) {
        this.length = length;
    }
}
