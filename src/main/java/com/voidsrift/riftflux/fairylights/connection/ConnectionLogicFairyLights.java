package com.voidsrift.riftflux.fairylights.connection;

import com.voidsrift.riftflux.fairylights.eggs.Jingle;
import com.voidsrift.riftflux.fairylights.eggs.JinglePlayer;
import com.voidsrift.riftflux.fairylights.item.LightVariant;
import com.voidsrift.riftflux.fairylights.tileentity.connection.Connection;
import com.voidsrift.riftflux.fairylights.util.Catenary;
import com.voidsrift.riftflux.fairylights.util.Segment;
import com.voidsrift.riftflux.fairylights.util.mc.EnumDyeColor;
import com.voidsrift.riftflux.fairylights.util.vectormath.Point3f;
import com.voidsrift.riftflux.fairylights.util.vectormath.Vector3f;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import java.util.ArrayList;
import java.util.List;

public class ConnectionLogicFairyLights extends ConnectionLogic {
    private Light[] lightPoints;

    private Light[] prevLightPoints;

    private List<PatternLightData> pattern;

    private boolean twinkle;

    private boolean tight;

    private boolean hasAlwaysTwinkleLight;

    public JinglePlayer jinglePlayer;

    public ConnectionLogicFairyLights(Connection connection) {
        super(connection);
        pattern = new ArrayList<PatternLightData>();
        jinglePlayer = new JinglePlayer();
    }

    public Light[] getLightPoints() {
        return lightPoints;
    }

    public Light[] getPrevLightPoints() {
        return prevLightPoints;
    }

    public List<PatternLightData> getPattern() {
        return pattern;
    }

    public boolean isTight() {
        return tight;
    }

    public void play(Jingle jingle, int lightOffset) {
        if (!jinglePlayer.isPlaying()) {
            jinglePlayer.play(jingle, lightOffset);
        }
    }

    public void setPatern(List<PatternLightData> pattern) {
        this.pattern = pattern;
        applyPatternToLights();
    }

    @Override
    public void onUpdate() {
        prevLightPoints = lightPoints;
    }

    @Override
    public void onUpdateEnd() {
        updateLights();
    }

    @Override
    public void onRecalculateCatenary() {
        updateLightVertices();
    }

    @Override
    public Catenary createCatenary(Point3f to) {
        return Catenary.from(new Vector3f(to), tight);
    }

    private void applyPatternToLights() {
        hasAlwaysTwinkleLight = false;
        if (lightPoints == null) {
            return;
        }
        int patternSize = pattern.size();
        for (int i = 0; i < lightPoints.length; i++) {
            Light light = lightPoints[i];
            if (patternSize > 0) {
                PatternLightData lightData = pattern.get(i % patternSize);
                LightVariant variant = lightData.getLightVariant();
                light.setVariant(variant);
                light.setColor(EnumDyeColor.byDyeDamage(lightData.getColor()).getMapColor().colorValue);
                if (variant.alwaysDoTwinkleLogic()) {
                    hasAlwaysTwinkleLight = true;
                }
            }
        }
    }

    public void updateLights() {
        if (lightPoints == null) {
            return;
        }
        boolean playing = jinglePlayer.isPlaying();
        boolean isRemote = getConnection().getWorldObj().isRemote;
        if (twinkle || hasAlwaysTwinkleLight || playing) {
            Point3f origin = (playing && isRemote) ? getConnection().getFastener().getConnectionPoint() : null;
            for (int i = 0; i < lightPoints.length; i++) {
                Light light = lightPoints[i];
                light.tick(this, twinkle);
                if (origin != null) {
                    jinglePlayer.play(i, origin, light);
                }
            }
            if (playing) {
                jinglePlayer.tick();
            }
        } else if (isRemote) {
            // Still finish any residual jingle sway animation even after jinglePlayer stops.
            for (int i = 0; i < lightPoints.length; i++) {
                Light light = lightPoints[i];
                if (light.isSwaying()) {
                    light.tick(this, false);
                }
            }
        }
    }

    private void updateLightVertices() {
        Catenary catenary = getConnection().getCatenary();
        if (catenary != null) {
            float spacing = 16;
            for (int i = 0; i < pattern.size(); i++) {
                float lightSpacing = pattern.get(i).getLightVariant().getSpacing();
                if (lightSpacing > spacing) {
                    spacing = lightSpacing;
                }
            }
            float totalLength = catenary.getLength();
            // simplified version of t / 2 - ((int) (t / s) - 1) * s / 2
            float distance = (totalLength % spacing + spacing) / 2;
            Segment[] segments = catenary.getSegments();
            prevLightPoints = lightPoints;
            lightPoints = new Light[(int) (totalLength / spacing)];
            int lightIndex = 0;
            for (int i = 0; i < segments.length; i++) {
                Segment segment = segments[i];
                float length = segment.getLength();
                while (distance < length && lightIndex < lightPoints.length) {
                    Light light = new Light(segment.pointAt(distance / length));
                    if (prevLightPoints != null && lightIndex < prevLightPoints.length) {
                        light.setTwinkleTime(prevLightPoints[lightIndex].getTwinkleTime());
                    }
                    light.setRotation(segment.getRotation());
                    lightPoints[lightIndex++] = light;
                    distance += spacing;
                }
                distance -= length;
            }
            applyPatternToLights();
        }
    }

    public boolean canCurrentlyPlayAJingle() {
        return !jinglePlayer.isPlaying();
    }

    @Override
    public void writeToNBT(NBTTagCompound compound) {
        NBTTagList tagList = new NBTTagList();
        for (int i = 0; i < pattern.size(); i++) {
            PatternLightData b = pattern.get(i);
            NBTTagCompound patternCompound = new NBTTagCompound();
            patternCompound.setInteger("light", b.getLightVariant().ordinal());
            patternCompound.setByte("color", b.getColor());
            tagList.appendTag(patternCompound);
        }
        compound.setTag("pattern", tagList);
        compound.setBoolean("twinkle", twinkle);
        compound.setBoolean("tight", tight);
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        NBTTagList tagList = compound.getTagList("pattern", 10);
        int count = tagList.tagCount();
        pattern = new ArrayList<PatternLightData>(count);
        for (int i = 0; i < count; i++) {
            NBTTagCompound lightCompound = tagList.getCompoundTagAt(i);
            LightVariant lightVariant = LightVariant.getLightVariant(lightCompound.getInteger("light"));
            byte color = lightCompound.getByte("color");
            pattern.add(new PatternLightData(lightVariant, color));
        }
        twinkle = compound.getBoolean("twinkle");
        tight = compound.getBoolean("tight");
        applyPatternToLights();
    }
}
