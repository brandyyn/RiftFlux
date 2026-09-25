package com.voidsrift.riftflux.server;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSavedData;

/**
 * Persistent command-controlled celestial event selectors for one saved world.
 * Natural event rolls remain derived from world time; only explicit command
 * overrides are stored here so a reconnect or dimension reload does not erase
 * an event that the world is currently running.
 */
public final class CelestialFogEventWorldData extends WorldSavedData {
    private static final String DATA_ID = "RiftFluxCelestialEvents";

    private static final String FOG = "FogOverride";
    private static final String DAY_FOG = "DayFogOverride";
    private static final String NIGHT_FOG = "NightFogOverride";
    private static final String WEATHER_FOG = "WeatherFogOverride";
    private static final String MIST = "MistOverride";
    private static final String DAY_MIST = "DayMistOverride";
    private static final String NIGHT_MIST = "NightMistOverride";
    private static final String STAR_SHOWER = "StarShowerOverride";
    private static final String SUN = "SunOverride";
    private static final String MOON = "MoonOverride";
    private static final String SUN_TEXTURE = "SunTextureOverride";
    private static final String MOON_TEXTURE = "MoonTextureOverride";

    private byte fogOverride = -1;
    private byte dayFogOverride = -1;
    private byte nightFogOverride = -1;
    private byte weatherFogOverride = -1;
    private byte mistOverride = -1;
    private byte dayMistOverride = -1;
    private byte nightMistOverride = -1;
    private byte starShowerOverride = -1;
    private byte sunOverride = -1;
    private byte moonOverride = -1;
    private String sunTextureOverride;
    private String moonTextureOverride;

    public CelestialFogEventWorldData() {
        super(DATA_ID);
    }

    public CelestialFogEventWorldData(String name) {
        super(name);
    }

    public static CelestialFogEventWorldData get(WorldServer world) {
        CelestialFogEventWorldData data = (CelestialFogEventWorldData) world.perWorldStorage.loadData(
                CelestialFogEventWorldData.class,
                DATA_ID
        );
        if (data == null) {
            data = new CelestialFogEventWorldData();
            world.perWorldStorage.setData(DATA_ID, data);
            data.markDirty();
        }
        return data;
    }

    public byte getFogOverride() {
        return fogOverride;
    }

    public byte getDayFogOverride() {
        return dayFogOverride;
    }

    public byte getNightFogOverride() {
        return nightFogOverride;
    }

    public byte getWeatherFogOverride() {
        return weatherFogOverride;
    }

    public byte getMistOverride() {
        return mistOverride;
    }

    public byte getDayMistOverride() {
        return dayMistOverride;
    }

    public byte getNightMistOverride() {
        return nightMistOverride;
    }

    public byte getStarShowerOverride() {
        return starShowerOverride;
    }

    public byte getSunOverride() {
        return sunOverride;
    }

    public byte getMoonOverride() {
        return moonOverride;
    }

    public String getSunTextureOverride() {
        return sunTextureOverride;
    }

    public String getMoonTextureOverride() {
        return moonTextureOverride;
    }

    public void setOverrides(
            byte fogOverride,
            byte dayFogOverride,
            byte nightFogOverride,
            byte weatherFogOverride,
            byte mistOverride,
            byte dayMistOverride,
            byte nightMistOverride,
            byte starShowerOverride,
            byte sunOverride,
            byte moonOverride,
            String sunTextureOverride,
            String moonTextureOverride
    ) {
        this.fogOverride = normalizeOverride(fogOverride);
        this.dayFogOverride = normalizeOverride(dayFogOverride);
        this.nightFogOverride = normalizeOverride(nightFogOverride);
        this.weatherFogOverride = normalizeOverride(weatherFogOverride);
        this.mistOverride = normalizeOverride(mistOverride);
        this.dayMistOverride = normalizeOverride(dayMistOverride);
        this.nightMistOverride = normalizeOverride(nightMistOverride);
        this.starShowerOverride = normalizeOverride(starShowerOverride);
        this.sunOverride = normalizeOverride(sunOverride);
        this.moonOverride = normalizeOverride(moonOverride);
        this.sunTextureOverride = cleanTexture(sunTextureOverride);
        this.moonTextureOverride = cleanTexture(moonTextureOverride);
        markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        fogOverride = readOverride(tag, FOG);
        dayFogOverride = readOverride(tag, DAY_FOG);
        nightFogOverride = readOverride(tag, NIGHT_FOG);
        weatherFogOverride = readOverride(tag, WEATHER_FOG);
        mistOverride = readOverride(tag, MIST);
        dayMistOverride = readOverride(tag, DAY_MIST);
        nightMistOverride = readOverride(tag, NIGHT_MIST);
        starShowerOverride = readOverride(tag, STAR_SHOWER);
        sunOverride = readOverride(tag, SUN);
        moonOverride = readOverride(tag, MOON);
        sunTextureOverride = readTexture(tag, SUN_TEXTURE);
        moonTextureOverride = readTexture(tag, MOON_TEXTURE);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setByte(FOG, fogOverride);
        tag.setByte(DAY_FOG, dayFogOverride);
        tag.setByte(NIGHT_FOG, nightFogOverride);
        tag.setByte(WEATHER_FOG, weatherFogOverride);
        tag.setByte(MIST, mistOverride);
        tag.setByte(DAY_MIST, dayMistOverride);
        tag.setByte(NIGHT_MIST, nightMistOverride);
        tag.setByte(STAR_SHOWER, starShowerOverride);
        tag.setByte(SUN, sunOverride);
        tag.setByte(MOON, moonOverride);
        tag.setString(SUN_TEXTURE, sunTextureOverride == null ? "" : sunTextureOverride);
        tag.setString(MOON_TEXTURE, moonTextureOverride == null ? "" : moonTextureOverride);
    }

    private static byte readOverride(NBTTagCompound tag, String key) {
        return tag.hasKey(key) ? normalizeOverride(tag.getByte(key)) : (byte) -1;
    }

    private static byte normalizeOverride(byte value) {
        return value < 0 ? (byte) -1 : value == 0 ? (byte) 0 : (byte) 1;
    }

    private static String readTexture(NBTTagCompound tag, String key) {
        if (!tag.hasKey(key)) {
            return null;
        }
        return cleanTexture(tag.getString(key));
    }

    private static String cleanTexture(String texture) {
        if (texture == null) {
            return null;
        }
        String trimmed = texture.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
