package com.voidsrift.riftflux.server;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.net.MsgSyncCelestialFogEvents;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.nmccoy.legendgear.entity.EntityFallingStar;
import net.minecraftforge.event.world.WorldEvent;

public final class CelestialFogEventServerEvents {
    public static final int FALLING_STARS_EVENT_FLAG = 128;
    /** Runtime event selectors exposed by /riftflux event and its /rf alias. */
    public enum ManualEvent {
        FOG,
        DAY_FOG,
        NIGHT_FOG,
        WEATHER_FOG,
        MIST,
        DAY_MIST,
        NIGHT_MIST,
        SUN,
        MOON,
        STAR_SHOWER
    }

    private static final int DAY_EVENT_START_TICK = 23000;
    private static final int DAY_EVENT_END_TICK = 13000;
    private static final int NIGHT_EVENT_START_TICK = 12000;
    private static final int NIGHT_EVENT_END_TICK = 24000;
    private static final int DAY_EVENT_SALT = 0x47A3B21;
    private static final int NIGHT_EVENT_SALT = 0x7D13F5B;
    private static final int WEATHER_EVENT_SALT = 0x3E9C1A71;
    private static final int FALLING_STARS_NIGHT_EVENT_SALT = 0x6F4A9D13;
    private static final long UPDATE_INTERVAL_TICKS = 20L;

    private static final Int2ObjectOpenHashMap<DimensionState> states = new Int2ObjectOpenHashMap<DimensionState>();

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event == null || event.world == null || event.world.isRemote || event.phase != TickEvent.Phase.END) {
            return;
        }

        long totalTime = event.world.getTotalWorldTime();
        if (totalTime % UPDATE_INTERVAL_TICKS == 0L) {
            updateAndSync(event.world, false, null);
        }
        spawnFallingStarShower(event.world);
    }

    /** Spawn quiet Stardust-only falling stars in staggered groups during the nightly event. */
    private static void spawnFallingStarShower(World world) {
        DimensionState state = getState(world);
        if (!(world instanceof WorldServer)
                || world.provider == null
                || world.provider.hasNoSky
                || world.provider.dimensionId != 0
                || !state.starShower) {
            resetStarShowerSchedule(state);
            return;
        }

        long timeOfDay = Math.floorMod(world.getWorldTime(), 24000L);
        if (timeOfDay < NIGHT_EVENT_START_TICK || timeOfDay >= NIGHT_EVENT_END_TICK) {
            resetStarShowerSchedule(state);
            return;
        }

        long now = world.getTotalWorldTime();
        if (state.starShowerGroupRemaining <= 0) {
            if (state.starShowerNextGroupTick == Long.MIN_VALUE) {
                state.starShowerNextGroupTick = now;
            }
            if (now < state.starShowerNextGroupTick || !hasStarShowerPlayers(world)) {
                return;
            }
            int min = Math.min(ModConfig.celestialFallingStarsGroupMin, ModConfig.celestialFallingStarsGroupMax);
            int max = Math.max(ModConfig.celestialFallingStarsGroupMin, ModConfig.celestialFallingStarsGroupMax);
            state.starShowerGroupRemaining = min + world.rand.nextInt(max - min + 1);
            state.starShowerNextSpawnTick = now;
        }

        if (now < state.starShowerNextSpawnTick) {
            return;
        }

        boolean spawned = false;
        for (Object entry : world.playerEntities) {
            if (!(entry instanceof EntityPlayer)) {
                continue;
            }
            EntityFallingStar star = new EntityFallingStar((EntityPlayer) entry);
            star.markRiftFluxStarShower();
            world.spawnEntityInWorld(star);
            spawned = true;
        }
        if (!spawned) {
            return;
        }

        --state.starShowerGroupRemaining;
        if (state.starShowerGroupRemaining > 0) {
            float minBetween = Math.min(
                    ModConfig.celestialFallingStarsBetweenMinSeconds,
                    ModConfig.celestialFallingStarsBetweenMaxSeconds
            );
            float maxBetween = Math.max(
                    ModConfig.celestialFallingStarsBetweenMinSeconds,
                    ModConfig.celestialFallingStarsBetweenMaxSeconds
            );
            float between = minBetween + world.rand.nextFloat() * (maxBetween - minBetween);
            state.starShowerNextSpawnTick = now + secondsToTicks(between);
        } else {
            float minWait = Math.min(
                    ModConfig.celestialFallingStarsGroupWaitMinSeconds,
                    ModConfig.celestialFallingStarsGroupWaitMaxSeconds
            );
            float maxWait = Math.max(
                    ModConfig.celestialFallingStarsGroupWaitMinSeconds,
                    ModConfig.celestialFallingStarsGroupWaitMaxSeconds
            );
            float wait = minWait + world.rand.nextFloat() * (maxWait - minWait);
            state.starShowerNextGroupTick = now + secondsToTicks(wait);
            state.starShowerNextSpawnTick = Long.MIN_VALUE;
        }
    }

    private static boolean hasStarShowerPlayers(World world) {
        for (Object entry : world.playerEntities) {
            if (entry instanceof EntityPlayer) {
                return true;
            }
        }
        return false;
    }

    private static long secondsToTicks(float seconds) {
        return Math.max(1L, Math.round(Math.max(0.0F, seconds) * 20.0F));
    }

    private static void resetStarShowerSchedule(DimensionState state) {
        state.starShowerGroupRemaining = 0;
        state.starShowerNextSpawnTick = Long.MIN_VALUE;
        state.starShowerNextGroupTick = Long.MIN_VALUE;
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        syncPlayer(event == null ? null : event.player);
    }

    /**
     * Restore command-controlled selectors as soon as the dimension opens.
     * Login sync is still authoritative for clients, but loading here also
     * restores the sun/moon texture maps before any server-side event query.
     */
    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        if (event == null || !(event.world instanceof WorldServer) || event.world.isRemote) {
            return;
        }
        World world = event.world;
        DimensionState state = getState(world);
        updateState(world, state);
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        syncPlayer(event == null ? null : event.player);
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        syncPlayer(event == null ? null : event.player);
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event == null || event.world == null || event.world.isRemote) {
            return;
        }
        int dimensionId = getDimensionId(event.world);
        states.remove(dimensionId);
        com.voidsrift.riftflux.mist.CelestialSpawnEvents.clearEventOverrides(dimensionId);
        com.voidsrift.riftflux.spawning.WorldEventSnapshot.forget(event.world);
        com.voidsrift.riftflux.spawning.PlayerProximityZones.forget(event.world);
    }

    private void syncPlayer(EntityPlayer player) {
        if (!(player instanceof EntityPlayerMP) || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        updateAndSync(player.worldObj, true, (EntityPlayerMP) player);
    }

    private void updateAndSync(World world, boolean force, EntityPlayerMP target) {
        if (world == null || world.provider == null || RFNetwork.CH == null) {
            return;
        }

        int dimensionId = getDimensionId(world);
        DimensionState state = getState(world);
        boolean changed = updateState(world, state);

        if (target != null) {
            RFNetwork.CH.sendTo(new MsgSyncCelestialFogEvents(
                    dimensionId, state.dayFog, state.nightFog, state.weatherFog,
                    state.dayMist, state.nightMist, state.mistHeight, world.getSeed(),
                    state.sunOverride, state.moonOverride,
                    state.sunTextureOverride, state.moonTextureOverride
            ), target);
            return;
        }

        // Reliable packets plus login/respawn/dimension hooks cover consumers;
        // unchanged event state does not need periodic rebroadcasting.
        if (force || changed) {
            RFNetwork.CH.sendToDimension(
                    new MsgSyncCelestialFogEvents(
                            dimensionId, state.dayFog, state.nightFog, state.weatherFog,
                            state.dayMist, state.nightMist, state.mistHeight, world.getSeed(),
                            state.sunOverride, state.moonOverride,
                            state.sunTextureOverride, state.moonTextureOverride
                    ),
                    dimensionId
            );
        }
    }

    /**
     * Toggle the mist event for this dimension without waiting for the natural
     * time-of-day roll. The override remains active until another command sets
     * it, so the event can be used at any time of day.
     */
    public static boolean toggleMist(World world) {
        return toggleEvent(world, ManualEvent.MIST);
    }

    /** Toggle one of the server-authoritative celestial events. */
    public static boolean toggleEvent(World world, ManualEvent event) {
        if (!isServerWorld(world) || event == null) {
            return false;
        }

        DimensionState state = getState(world);
        updateState(world, state);
        boolean active = isEventActive(world, state, event);
        setEventOverride(world, event, !active);
        return !active;
    }

    /** Set the command-controlled mist state and immediately sync its result. */
    public static void setMistOverride(World world, boolean active) {
        setEventOverride(world, ManualEvent.MIST, active);
    }

    /** Set one event override and immediately sync the resulting state. */
    public static void setEventOverride(World world, ManualEvent event, boolean active) {
        if (!isServerWorld(world) || event == null) {
            return;
        }

        DimensionState state = getState(world);
        byte value = (byte) (active ? 1 : 0);
        applyOverride(state, event, value, getDimensionId(world));
        savePersistentOverrides(world, state);
        updateState(world, state);
        syncDimension(world, state);
    }

    /** Toggle one configured sun/moon texture as its own event identity. */
    public static boolean toggleEventTexture(World world, boolean sun, String texture) {
        if (!isServerWorld(world) || !isConfiguredEventTexture(sun, texture)) {
            return false;
        }
        DimensionState state = getState(world);
        updateState(world, state);
        String activeTexture = sun
                ? com.voidsrift.riftflux.mist.CelestialSpawnEvents.getActiveSunEventTexture(world)
                : com.voidsrift.riftflux.mist.CelestialSpawnEvents.getActiveMoonEventTexture(world);
        boolean active = texture.equalsIgnoreCase(activeTexture);
        setEventTextureOverride(world, sun, texture, !active);
        return !active;
    }

    /** Force one configured sun/moon texture on or off. */
    public static void setEventTextureOverride(World world, boolean sun, String texture, boolean active) {
        String canonicalTexture = canonicalEventTexture(sun, texture);
        if (!isServerWorld(world) || canonicalTexture == null) {
            return;
        }
        DimensionState state = getState(world);
        int dimensionId = getDimensionId(world);
        if (sun) {
            state.sunOverride = (byte) (active ? 1 : 0);
            state.sunTextureOverride = active ? canonicalTexture : null;
            com.voidsrift.riftflux.mist.CelestialSpawnEvents.setSunEventOverride(dimensionId, state.sunOverride);
            com.voidsrift.riftflux.mist.CelestialSpawnEvents.setSunEventTextureOverride(dimensionId, state.sunTextureOverride);
        } else {
            state.moonOverride = (byte) (active ? 1 : 0);
            state.moonTextureOverride = active ? canonicalTexture : null;
            com.voidsrift.riftflux.mist.CelestialSpawnEvents.setMoonEventOverride(dimensionId, state.moonOverride);
            com.voidsrift.riftflux.mist.CelestialSpawnEvents.setMoonEventTextureOverride(dimensionId, state.moonTextureOverride);
        }
        savePersistentOverrides(world, state);
        updateState(world, state);
        syncDimension(world, state);
    }

    /** Clear the manual override for one configured sun/moon texture family. */
    public static void clearEventTextureOverride(World world, boolean sun) {
        if (!isServerWorld(world)) {
            return;
        }
        DimensionState state = getState(world);
        int dimensionId = getDimensionId(world);
        if (sun) {
            state.sunOverride = -1;
            state.sunTextureOverride = null;
            com.voidsrift.riftflux.mist.CelestialSpawnEvents.setSunEventOverride(dimensionId, (byte) -1);
            com.voidsrift.riftflux.mist.CelestialSpawnEvents.setSunEventTextureOverride(dimensionId, null);
        } else {
            state.moonOverride = -1;
            state.moonTextureOverride = null;
            com.voidsrift.riftflux.mist.CelestialSpawnEvents.setMoonEventOverride(dimensionId, (byte) -1);
            com.voidsrift.riftflux.mist.CelestialSpawnEvents.setMoonEventTextureOverride(dimensionId, null);
        }
        savePersistentOverrides(world, state);
        updateState(world, state);
        syncDimension(world, state);
    }

    /** Clear one event override so its natural schedule controls it again. */
    public static void clearEventOverride(World world, ManualEvent event) {
        if (!isServerWorld(world) || event == null) {
            return;
        }

        DimensionState state = getState(world);
        clearOverride(state, event);
        if (event == ManualEvent.SUN) {
            com.voidsrift.riftflux.mist.CelestialSpawnEvents.setSunEventOverride(getDimensionId(world), (byte) -1);
            com.voidsrift.riftflux.mist.CelestialSpawnEvents.setSunEventTextureOverride(getDimensionId(world), null);
        } else if (event == ManualEvent.MOON) {
            com.voidsrift.riftflux.mist.CelestialSpawnEvents.setMoonEventOverride(getDimensionId(world), (byte) -1);
            com.voidsrift.riftflux.mist.CelestialSpawnEvents.setMoonEventTextureOverride(getDimensionId(world), null);
        }
        savePersistentOverrides(world, state);
        updateState(world, state);
        syncDimension(world, state);
    }

    /** Clear every command-controlled event override for this dimension. */
    public static void clearEventOverrides(World world) {
        if (!isServerWorld(world)) {
            return;
        }

        DimensionState state = getState(world);
        state.fogOverride = -1;
        state.dayFogOverride = -1;
        state.nightFogOverride = -1;
        state.weatherFogOverride = -1;
        state.mistOverride = -1;
        state.dayMistOverride = -1;
        state.nightMistOverride = -1;
        state.starShowerOverride = -1;
        state.sunOverride = -1;
        state.moonOverride = -1;
        state.sunTextureOverride = null;
        state.moonTextureOverride = null;
        com.voidsrift.riftflux.mist.CelestialSpawnEvents.clearEventOverrides(getDimensionId(world));
        savePersistentOverrides(world, state);
        updateState(world, state);
        syncDimension(world, state);
    }

    private static void syncDimension(World world, DimensionState state) {
        if (RFNetwork.CH == null) {
            return;
        }
        int dimensionId = getDimensionId(world);
        RFNetwork.CH.sendToDimension(
                new MsgSyncCelestialFogEvents(
                        dimensionId,
                        state.dayFog,
                        state.nightFog,
                        state.weatherFog,
                        state.dayMist,
                        state.nightMist,
                        state.mistHeight,
                        world.getSeed(),
                        state.sunOverride,
                        state.moonOverride,
                        state.sunTextureOverride,
                        state.moonTextureOverride
                ),
                dimensionId
        );
    }

    private static boolean isServerWorld(World world) {
        return world != null && world.provider != null && !world.isRemote;
    }

    private static DimensionState getState(World world) {
        int dimensionId = getDimensionId(world);
        DimensionState state = states.get(dimensionId);
        if (state == null) {
            state = new DimensionState();
            loadPersistentOverrides(world, state);
            states.put(dimensionId, state);
        }
        return state;
    }

    private static void loadPersistentOverrides(World world, DimensionState state) {
        if (!(world instanceof WorldServer)) {
            return;
        }
        CelestialFogEventWorldData data = CelestialFogEventWorldData.get((WorldServer) world);
        state.fogOverride = data.getFogOverride();
        state.dayFogOverride = data.getDayFogOverride();
        state.nightFogOverride = data.getNightFogOverride();
        state.weatherFogOverride = data.getWeatherFogOverride();
        state.mistOverride = data.getMistOverride();
        state.dayMistOverride = data.getDayMistOverride();
        state.nightMistOverride = data.getNightMistOverride();
        state.starShowerOverride = data.getStarShowerOverride();
        state.sunOverride = data.getSunOverride();
        state.moonOverride = data.getMoonOverride();
        state.sunTextureOverride = data.getSunTextureOverride();
        state.moonTextureOverride = data.getMoonTextureOverride();
        int dimensionId = getDimensionId(world);
        com.voidsrift.riftflux.mist.CelestialSpawnEvents.setSunEventOverride(dimensionId, state.sunOverride);
        com.voidsrift.riftflux.mist.CelestialSpawnEvents.setMoonEventOverride(dimensionId, state.moonOverride);
        com.voidsrift.riftflux.mist.CelestialSpawnEvents.setSunEventTextureOverride(dimensionId, state.sunTextureOverride);
        com.voidsrift.riftflux.mist.CelestialSpawnEvents.setMoonEventTextureOverride(dimensionId, state.moonTextureOverride);
    }

    private static void savePersistentOverrides(World world, DimensionState state) {
        if (!(world instanceof WorldServer)) {
            return;
        }
        CelestialFogEventWorldData.get((WorldServer) world).setOverrides(
                state.fogOverride,
                state.dayFogOverride,
                state.nightFogOverride,
                state.weatherFogOverride,
                state.mistOverride,
                state.dayMistOverride,
                state.nightMistOverride,
                state.starShowerOverride,
                state.sunOverride,
                state.moonOverride,
                state.sunTextureOverride,
                state.moonTextureOverride
        );
    }

    private static boolean updateState(World world, DimensionState state) {
        int dimensionId = getDimensionId(world);
        boolean dimensionAllowed = ModConfig.isCelestialFogChanceEventDimensionAllowed(dimensionId);
        if (!dimensionAllowed) {
            state.inWeather = false;
            state.weatherRoll = false;
        }
        boolean hasSky = dimensionAllowed && world.provider != null && !world.provider.hasNoSky;
        boolean dayFog = hasSky && isTimedEventEnabled(
                world,
                DAY_EVENT_START_TICK,
                DAY_EVENT_END_TICK,
                DAY_EVENT_SALT,
                ModConfig.celestialBetaStyleFogBiomeTintDayEventChancePercent
        );
        boolean nightFog = hasSky && isTimedEventEnabled(
                world,
                NIGHT_EVENT_START_TICK,
                NIGHT_EVENT_END_TICK,
                NIGHT_EVENT_SALT,
                ModConfig.celestialBetaStyleFogBiomeTintNightEventChancePercent
        );
        boolean weatherFog = hasSky && updateWeatherEvent(world, state);

        boolean starShower = hasSky
                && dimensionId == 0
                && ModConfig.enableLegendGearModule
                && isTimedEventEnabled(
                world,
                NIGHT_EVENT_START_TICK,
                NIGHT_EVENT_END_TICK,
                FALLING_STARS_NIGHT_EVENT_SALT,
                ModConfig.celestialFallingStarsNightEventChancePercent
        );

        if (state.fogOverride >= 0) {
            boolean active = state.fogOverride == 1;
            dayFog = active;
            nightFog = active;
            weatherFog = active;
        }
        if (state.dayFogOverride >= 0) {
            dayFog = state.dayFogOverride == 1;
        }
        if (state.nightFogOverride >= 0) {
            nightFog = state.nightFogOverride == 1;
        }
        if (state.weatherFogOverride >= 0) {
            weatherFog = state.weatherFogOverride == 1;
        }

        boolean mistAllowed = com.voidsrift.riftflux.mist.MistConfig.enabled && dimensionId == 0
                && (com.voidsrift.riftflux.mist.MistConfig.allowFogOverlap || !(dayFog || nightFog || weatherFog));
        boolean dayMist = mistAllowed && isTimedEventEnabled(world, 0, 12000, 0x4D157,
                com.voidsrift.riftflux.mist.MistConfig.dayChance);
        boolean nightMist = mistAllowed && isTimedEventEnabled(world, 12000, 24000, 0x4D158,
                com.voidsrift.riftflux.mist.MistConfig.nightChance);
        CelestialEventExclusions.Group[] exclusions = CelestialEventExclusions.groups();
        if (exclusions.length > 0) {
            // Applied to natural rolls; mist/star overrides below still force their event on,
            // and command-forced fog is never suppressed.
            boolean fogForced = state.fogOverride >= 0 || state.dayFogOverride >= 0
                    || state.nightFogOverride >= 0 || state.weatherFogOverride >= 0;
            boolean[] a = SCRATCH_ACTIVE;
            a[0] = dayFog;
            a[1] = nightFog;
            a[2] = weatherFog;
            a[3] = dayMist;
            a[4] = nightMist;
            a[5] = starShower;
            applyExclusions(world, exclusions, fogForced);
            dayFog = a[0];
            nightFog = a[1];
            weatherFog = a[2];
            dayMist = a[3];
            nightMist = a[4];
            starShower = a[5];
        }
        if (state.mistOverride >= 0) {
            dayMist = state.mistOverride == 1;
            nightMist = state.mistOverride == 1;
        }
        if (state.dayMistOverride >= 0) {
            dayMist = state.dayMistOverride == 1;
        }
        if (state.nightMistOverride >= 0) {
            nightMist = state.nightMistOverride == 1;
        }
        if (state.starShowerOverride >= 0) {
            starShower = state.starShowerOverride == 1;
        }
        int[] heights = com.voidsrift.riftflux.mist.MistConfig.heights;
        long period = Math.floorDiv(world.getWorldTime(), 12000L);
        // The height only changes every 12000 ticks; roll it once per period instead of building a Random each update.
        if (state.mistHeightPeriod != period || state.mistHeightOptions != heights) {
            state.mistHeightPeriod = period;
            state.mistHeightOptions = heights;
            state.rolledMistHeight = heights[new java.util.Random(world.getSeed() ^ period * 341873128712L ^ 0x4D159L)
                    .nextInt(heights.length)];
        }
        int height = state.rolledMistHeight;
        boolean changed = state.dayFog != dayFog || state.nightFog != nightFog || state.weatherFog != weatherFog
                || state.dayMist != dayMist || state.nightMist != nightMist || state.mistHeight != height
                || state.starShower != starShower;
        state.dayMist = dayMist;
        state.nightMist = nightMist;
        state.mistHeight = height;
        state.dayFog = dayFog;
        state.nightFog = nightFog;
        state.weatherFog = weatherFog;
        state.starShower = starShower;
        return changed;
    }

    /** Server-thread scratch: dayFog, nightFog, weatherFog, dayMist, nightMist, starShower. */
    private static final boolean[] SCRATCH_ACTIVE = new boolean[6];

    private static void applyExclusions(World world, CelestialEventExclusions.Group[] groups, boolean fogForced) {
        String sunTexture = null;
        String moonTexture = null;
        boolean celestialResolved = false;
        for (CelestialEventExclusions.Group group : groups) {
            int[] tokens = group.tokens;
            int winner = -1;
            // Sun/moon events are computed client-side from the shared seed and cannot be suppressed,
            // so an active one always wins its group; otherwise the first listed active event wins.
            for (int pass = 0; pass < 2 && winner < 0; pass++) {
                boolean celestialPass = pass == 0;
                for (int i = 0; i < tokens.length; i++) {
                    int token = tokens[i];
                    if (CelestialEventExclusions.isCelestial(token) != celestialPass) continue;
                    boolean active;
                    if (celestialPass) {
                        if (!celestialResolved) {
                            sunTexture = com.voidsrift.riftflux.mist.CelestialSpawnEvents.getActiveSunEventTexture(world);
                            moonTexture = com.voidsrift.riftflux.mist.CelestialSpawnEvents.getActiveMoonEventTexture(world);
                            celestialResolved = true;
                        }
                        active = isCelestialActive(token, group.textures[i], sunTexture, moonTexture);
                    } else {
                        active = isNaturalActive(token);
                    }
                    if (active) {
                        winner = i;
                        break;
                    }
                }
            }
            if (winner < 0) continue;
            for (int i = 0; i < tokens.length; i++) {
                if (i != winner) suppress(tokens[i], fogForced);
            }
        }
    }

    private static boolean isCelestialActive(int token, String texture, String sunTexture, String moonTexture) {
        switch (token) {
            case CelestialEventExclusions.SUN_EVENT: return sunTexture != null;
            case CelestialEventExclusions.MOON_EVENT: return moonTexture != null;
            case CelestialEventExclusions.NAMED_SUN: return texture.equalsIgnoreCase(sunTexture);
            case CelestialEventExclusions.NAMED_MOON: return texture.equalsIgnoreCase(moonTexture);
            default: return false;
        }
    }

    private static boolean isNaturalActive(int token) {
        boolean[] a = SCRATCH_ACTIVE;
        switch (token) {
            case CelestialEventExclusions.FOG: return a[0] || a[1] || a[2];
            case CelestialEventExclusions.DAY_FOG: return a[0];
            case CelestialEventExclusions.NIGHT_FOG: return a[1];
            case CelestialEventExclusions.WEATHER_FOG: return a[2];
            case CelestialEventExclusions.MIST: return a[3] || a[4];
            case CelestialEventExclusions.DAY_MIST: return a[3];
            case CelestialEventExclusions.NIGHT_MIST: return a[4];
            case CelestialEventExclusions.STAR_SHOWER: return a[5];
            default: return false;
        }
    }

    private static void suppress(int token, boolean fogForced) {
        boolean[] a = SCRATCH_ACTIVE;
        switch (token) {
            case CelestialEventExclusions.FOG:
                if (!fogForced) {
                    a[0] = false;
                    a[1] = false;
                    a[2] = false;
                }
                break;
            case CelestialEventExclusions.DAY_FOG: if (!fogForced) a[0] = false; break;
            case CelestialEventExclusions.NIGHT_FOG: if (!fogForced) a[1] = false; break;
            case CelestialEventExclusions.WEATHER_FOG: if (!fogForced) a[2] = false; break;
            case CelestialEventExclusions.MIST: a[3] = false; a[4] = false; break;
            case CelestialEventExclusions.DAY_MIST: a[3] = false; break;
            case CelestialEventExclusions.NIGHT_MIST: a[4] = false; break;
            case CelestialEventExclusions.STAR_SHOWER: a[5] = false; break;
            default: break; // Sun/moon events are client-computed and never suppressed.
        }
    }

    private static boolean updateWeatherEvent(World world, DimensionState state) {
        boolean weatherVisible = world.isRaining()
                || world.isThundering()
                || world.getRainStrength(1.0F) > 0.001F
                || world.getWeightedThunderStrength(1.0F) > 0.001F;
        if (!weatherVisible
                || !ModConfig.celestialBetaStyleFogBiomeTintWeatherEvent
                || ModConfig.celestialBetaStyleFogBiomeTintWeatherEventChancePercent <= 0.0F) {
            state.inWeather = false;
            state.weatherRoll = false;
            return false;
        }

        if (!state.inWeather) {
            state.inWeather = true;
            state.weatherRoll = rollChance(
                    world,
                    world.getTotalWorldTime(),
                    WEATHER_EVENT_SALT,
                    ModConfig.celestialBetaStyleFogBiomeTintWeatherEventChancePercent
            );
        }
        return state.weatherRoll;
    }

    private static boolean isTimedEventEnabled(World world, int startTick, int endTick, int salt, float chancePercent) {
        if (chancePercent <= 0.0F) {
            return false;
        }

        long worldTime = world.getWorldTime();
        long dayIndex = Math.floorDiv(worldTime, 24000L);
        long timeOfDay = worldTime % 24000L;
        if (timeOfDay < 0L) {
            timeOfDay += 24000L;
        }

        boolean wraps = startTick > endTick;
        boolean active = wraps
                ? timeOfDay >= startTick || timeOfDay < endTick
                : timeOfDay >= startTick && timeOfDay < endTick;
        if (!active) {
            return false;
        }

        long period = wraps && timeOfDay < endTick ? dayIndex - 1L : dayIndex;
        return rollChance(world, period, salt, chancePercent);
    }

    private static boolean rollChance(World world, long period, int salt, float chancePercent) {
        float chance = clamp01(chancePercent / 100.0F);
        if (chance <= 0.0F) {
            return false;
        }
        if (chance >= 1.0F) {
            return true;
        }

        int dimension = getDimensionId(world);
        long hash = period;
        hash ^= (long) dimension * 0x9E3779B97F4A7C15L;
        hash ^= (long) salt * 0xBF58476D1CE4E5B9L;
        hash ^= hash >>> 30;
        hash *= 0xBF58476D1CE4E5B9L;
        hash ^= hash >>> 27;
        hash *= 0x94D049BB133111EBL;
        hash ^= hash >>> 31;

        float roll = (float) (hash & 0xFFFFFFL) / (float) 0x1000000;
        return roll < chance;
    }

    private static int getDimensionId(World world) {
        return world != null && world.provider != null ? world.provider.dimensionId : 0;
    }

    private static float clamp01(float value) {
        if (value < 0.0F) {
            return 0.0F;
        }
        if (value > 1.0F) {
            return 1.0F;
        }
        return value;
    }

    /** Server-authoritative event flags shared by natural spawn rules. */
    public static int getActiveEventFlags(World world) {
        DimensionState state = isServerWorld(world) ? getState(world) : states.get(getDimensionId(world));
        if (state == null) return com.voidsrift.riftflux.mist.CelestialSpawnEvents.flags(world);
        return (state.dayFog ? 1 : 0) | (state.nightFog ? 2 : 0) | (state.weatherFog ? 4 : 0)
                | (state.dayMist ? 8 : 0) | (state.nightMist ? 16 : 0)
                | (state.starShower ? FALLING_STARS_EVENT_FLAG : 0)
                | com.voidsrift.riftflux.mist.CelestialSpawnEvents.flags(world);
    }

    private static final class DimensionState {
        private long mistHeightPeriod = Long.MIN_VALUE;
        private int[] mistHeightOptions;
        private int rolledMistHeight;
        private boolean dayMist;
        private boolean nightMist;
        private int mistHeight;
        private boolean dayFog;
        private boolean nightFog;
        private boolean weatherFog;
        private boolean inWeather;
        private boolean weatherRoll;
        /** -1 follows the natural schedule, 0 forces off, 1 forces on. */
        private byte fogOverride = -1;
        private byte dayFogOverride = -1;
        private byte nightFogOverride = -1;
        private byte weatherFogOverride = -1;
        private byte mistOverride = -1;
        private byte dayMistOverride = -1;
        private byte nightMistOverride = -1;
        private byte starShowerOverride = -1;
        private boolean starShower;
        private int starShowerGroupRemaining;
        private long starShowerNextSpawnTick = Long.MIN_VALUE;
        private long starShowerNextGroupTick = Long.MIN_VALUE;
        private byte sunOverride = -1;
        private byte moonOverride = -1;
        private String sunTextureOverride;
        private String moonTextureOverride;
    }

    private static boolean isEventActive(World world, DimensionState state, ManualEvent event) {
        switch (event) {
            case FOG:
                return state.dayFog || state.nightFog || state.weatherFog;
            case DAY_FOG:
                return state.dayFog;
            case NIGHT_FOG:
                return state.nightFog;
            case WEATHER_FOG:
                return state.weatherFog;
            case MIST:
                return state.dayMist || state.nightMist;
            case DAY_MIST:
                return state.dayMist;
            case NIGHT_MIST:
                return state.nightMist;
            case SUN:
                return com.voidsrift.riftflux.mist.CelestialSpawnEvents.isSunEventActive(world);
            case MOON:
                return com.voidsrift.riftflux.mist.CelestialSpawnEvents.isMoonEventActive(world);
            case STAR_SHOWER:
                return state.starShower;
            default:
                return false;
        }
    }

    private static void applyOverride(DimensionState state, ManualEvent event, byte value, int dimensionId) {
        switch (event) {
            case FOG:
                state.fogOverride = value;
                state.dayFogOverride = -1;
                state.nightFogOverride = -1;
                state.weatherFogOverride = -1;
                break;
            case DAY_FOG:
                state.fogOverride = -1;
                state.dayFogOverride = value;
                break;
            case NIGHT_FOG:
                state.fogOverride = -1;
                state.nightFogOverride = value;
                break;
            case WEATHER_FOG:
                state.fogOverride = -1;
                state.weatherFogOverride = value;
                break;
            case MIST:
                state.mistOverride = value;
                state.dayMistOverride = -1;
                state.nightMistOverride = -1;
                break;
            case DAY_MIST:
                state.mistOverride = -1;
                state.dayMistOverride = value;
                break;
            case NIGHT_MIST:
                state.mistOverride = -1;
                state.nightMistOverride = value;
                break;
            case SUN:
                state.sunOverride = value;
                state.sunTextureOverride = null;
                com.voidsrift.riftflux.mist.CelestialSpawnEvents.setSunEventOverride(dimensionId, value);
                com.voidsrift.riftflux.mist.CelestialSpawnEvents.setSunEventTextureOverride(dimensionId, null);
                break;
            case MOON:
                state.moonOverride = value;
                state.moonTextureOverride = null;
                com.voidsrift.riftflux.mist.CelestialSpawnEvents.setMoonEventOverride(dimensionId, value);
                com.voidsrift.riftflux.mist.CelestialSpawnEvents.setMoonEventTextureOverride(dimensionId, null);
                break;
            case STAR_SHOWER:
                state.starShowerOverride = value;
                break;
            default:
                break;
        }
    }

    private static void clearOverride(DimensionState state, ManualEvent event) {
        switch (event) {
            case FOG:
                state.fogOverride = -1;
                state.dayFogOverride = -1;
                state.nightFogOverride = -1;
                state.weatherFogOverride = -1;
                break;
            case DAY_FOG:
                state.dayFogOverride = -1;
                break;
            case NIGHT_FOG:
                state.nightFogOverride = -1;
                break;
            case WEATHER_FOG:
                state.weatherFogOverride = -1;
                break;
            case MIST:
                state.mistOverride = -1;
                state.dayMistOverride = -1;
                state.nightMistOverride = -1;
                break;
            case DAY_MIST:
                state.dayMistOverride = -1;
                break;
            case NIGHT_MIST:
                state.nightMistOverride = -1;
                break;
            case SUN:
                state.sunOverride = -1;
                state.sunTextureOverride = null;
                break;
            case MOON:
                state.moonOverride = -1;
                state.moonTextureOverride = null;
                break;
            case STAR_SHOWER:
                state.starShowerOverride = -1;
                break;
            default:
                break;
        }
    }

    private static boolean isConfiguredEventTexture(boolean sun, String texture) {
        return canonicalEventTexture(sun, texture) != null;
    }

    private static String canonicalEventTexture(boolean sun, String texture) {
        return sun
                ? com.voidsrift.riftflux.mist.CelestialSpawnEvents.canonicalSunEventTexture(texture)
                : com.voidsrift.riftflux.mist.CelestialSpawnEvents.canonicalMoonEventTexture(texture);
    }
}
