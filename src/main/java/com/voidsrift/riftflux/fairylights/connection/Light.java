package com.voidsrift.riftflux.fairylights.connection;

import com.voidsrift.riftflux.fairylights.item.LightVariant;
import com.voidsrift.riftflux.fairylights.tileentity.TileEntityConnectionFastener;
import com.voidsrift.riftflux.fairylights.util.CubicBezier;
import com.voidsrift.riftflux.fairylights.util.MathUtils;
import com.voidsrift.riftflux.fairylights.util.vectormath.Point3f;
import com.voidsrift.riftflux.fairylights.util.vectormath.Vector3f;

import java.awt.Color;

public class Light {
    private static final CubicBezier EASE_IN_OUT = new CubicBezier(0.4F, 0, 0.6F, 1);

    private static final int NORMAL_LIGHT = -1;

    private final Point3f point;

    private Vector3f rotation;

    private LightVariant variant;

    private final Vector3f color;

    private float hue;

    private float saturation;

    private float colorBrightness;

    private int prevTwinkleTime;

    private int twinkleTime;

    private boolean isTwinkling;

    private int sway;

    private boolean swaying;

    private boolean swayDirection;

    private final int swayRate = 10;

    private final int swayPeakCount = 5;

    private final int swayCycle = swayRate * swayPeakCount;

    public Light(Point3f point) {
        this.point = point;
        this.rotation = new Vector3f();
        this.color = new Vector3f();
        setColor(0xFFEAC1);
        this.twinkleTime = NORMAL_LIGHT;
        this.sway = 0;
        this.swaying = false;
    }

    public Point3f getAbsolutePoint(TileEntityConnectionFastener fastener) {
        Point3f abs = new Point3f(point);
        abs.scale(0.0625F);
        abs.add(fastener.getConnectionPoint());
        return abs;
    }

    public boolean isTwinkling() {
        return isTwinkling;
    }

    public float getBrightness(float delta) {
        return twinkleTime == NORMAL_LIGHT
                ? (isTwinkling ? 0 : 1)
                : brightnessFunc((prevTwinkleTime + (twinkleTime - prevTwinkleTime) * delta) / getVariant().getTickCycle());
    }

    public float getTwinkleTimePercent(float delta) {
        return twinkleTime == NORMAL_LIGHT
                ? 0
                : (prevTwinkleTime + (twinkleTime - prevTwinkleTime) * delta) / getVariant().getTickCycle();
    }

    private float brightnessFunc(float x) {
        return x < 0.25F
                ? EASE_IN_OUT.eval(x / 0.25F)
                : 1 - EASE_IN_OUT.eval(MathUtils.linearTransformf(x, 0.25F, 1, 0, 1));
    }

    public LightVariant getVariant() {
        return variant == null ? LightVariant.FAIRY : variant;
    }

    public Vector3f getLight() {
        return color;
    }

    public float getHue() {
        return hue;
    }

    public float getSaturation() {
        return saturation;
    }

    public float getColorBrightness() {
        return colorBrightness;
    }

    public Point3f getPoint() {
        return new Point3f(point);
    }

    /** Direct read-only access for hot render paths; callers must not mutate. */
    public Point3f getPointRaw() {
        return point;
    }

    public Vector3f getRotation() {
        return new Vector3f(rotation);
    }

    /** Direct read-only access for hot render paths; callers must not mutate. */
    public Vector3f getRotationRaw() {
        return rotation;
    }

    public void setVariant(LightVariant variant) {
        this.variant = variant;
    }

    public void setColor(int colorValue) {
        int r = (colorValue >> 16) & 0xFF;
        int g = (colorValue >> 8) & 0xFF;
        int b = colorValue & 0xFF;
        color.x = r / 255F;
        color.y = g / 255F;
        color.z = b / 255F;
        // Precompute HSB hue & saturation once per color change so ModelLight.render does zero RGBtoHSB/array allocs.
        float[] hsb = Color.RGBtoHSB(r, g, b, null);
        this.hue = hsb[0];
        this.saturation = hsb[1];
        this.colorBrightness = hsb[2];
    }

    public void setRotation(Vector3f rotation) {
        this.rotation = rotation;
    }

    public void setTwinkleTime(int twinkleTime) {
        this.twinkleTime = twinkleTime;
    }

    public int getTwinkleTime() {
        return twinkleTime;
    }

    public void startSwaying() {
        swayDirection = Math.random() < 0.5F;
        swaying = true;
        sway = 0;
    }

    public void stopSwaying() {
        sway = 0;
        rotation.z = 0;
        swaying = false;
    }

    public boolean isSwaying() {
        return swaying;
    }

    public void tick(ConnectionLogicFairyLights connectionLogic, boolean twinkle) {
        prevTwinkleTime = twinkleTime;
        isTwinkling = twinkle;
        LightVariant activeVariant = getVariant();
        if (isTwinkling || activeVariant.alwaysDoTwinkleLogic()) {
            if (twinkleTime == NORMAL_LIGHT
                    && connectionLogic.getConnection().getWorldObj().rand.nextFloat() < activeVariant.getTwinkleChance()) {
                twinkleTime = 0;
            }
            if (twinkleTime >= 0) {
                twinkleTime++;
            }
            if (twinkleTime == activeVariant.getTickCycle()) {
                twinkleTime = NORMAL_LIGHT;
            }
        }
        if (swaying) {
            if (sway == swayCycle) {
                stopSwaying();
            }
            rotation.z = (float) (Math.sin((swayDirection ? 1 : -1) * 2 * Math.PI / swayRate * sway)
                    * Math.pow(180 / Math.PI * 2, -sway++ / (float) swayCycle));
        }
    }
}
