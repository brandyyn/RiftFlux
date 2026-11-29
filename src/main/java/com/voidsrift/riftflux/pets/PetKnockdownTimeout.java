package com.voidsrift.riftflux.pets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.net.MsgSyncPetKnockdownTimeout;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.util.ConfigResolver;
import cpw.mods.fml.common.network.NetworkRegistry;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

public final class PetKnockdownTimeout {
    private static final String NBT_ACTIVE = "RiftFluxPetTimeoutActive";
    private static final String NBT_DEADLINE = "RiftFluxPetTimeoutDeadline";
    private static final String NBT_LAST_SYNC_TICK = "RiftFluxPetTimeoutLastSync";
    private static final String CLIENT_ACTIVE = "RiftFluxPetTimeoutClientActive";
    private static final String CLIENT_DEADLINE = "RiftFluxPetTimeoutClientDeadline";
    private static final double SYNC_RANGE = 160.0D;
    private static final int MAX_SECONDS = 31536000;
    private static String[] cachedBlacklistEntries;
    private static ConfigResolver.CompiledEntityFilter cachedBlacklistFilter;
    private static String[] cachedWhitelistEntries;
    private static ConfigResolver.CompiledEntityFilter cachedWhitelistFilter;
    private static boolean cachedWhitelistConfigured;

    private PetKnockdownTimeout() {
    }

    public static void tick(EntityLivingBase entity) {
        if (entity == null || entity.worldObj == null || entity.worldObj.isRemote || entity.isDead) {
            return;
        }

        PetKnockdownTimeoutAccess runtime = entity instanceof PetKnockdownTimeoutAccess
                ? (PetKnockdownTimeoutAccess) entity
                : null;
        boolean runtimeActive = runtime != null && runtime.riftflux$isKnockdownTimeoutActive();
        // Healthy entities cannot have a newly-created timeout. Only keep
        // visiting them when a persisted/runtime timer is already active.
        if (!runtimeActive && !PetKnockdown.isKnockedDown(entity)) {
            return;
        }

        NBTTagCompound data = entity.getEntityData();
        boolean persistedActive = data.getBoolean(NBT_ACTIVE);
        if (!PetKnockdown.isKnockedDown(entity) || !appliesTo(entity)) {
            if (runtimeActive || persistedActive) {
                clearServerTimer(entity);
            }
            return;
        }

        long now = entity.worldObj.getTotalWorldTime();
        if (!persistedActive) {
            int durationSeconds = resolveDurationSeconds(entity);
            if (durationSeconds <= 0) {
                return;
            }

            data.setBoolean(NBT_ACTIVE, true);
            data.setLong(NBT_DEADLINE, now + (long) durationSeconds * 20L);
            data.setLong(NBT_LAST_SYNC_TICK, Long.MIN_VALUE);
        }
        if (runtime != null) {
            runtime.riftflux$setKnockdownTimeoutActive(true);
        }
        if (!persistedActive) {
            // Timer just started: the roster shows the countdown.
            PetRosterService.onKnockdownChanged(entity);
        }

        long deadline = data.getLong(NBT_DEADLINE);
        long remaining = deadline - now;
        if (remaining <= 0L) {
            clearServerTimer(entity);
            PetKnockdown.expire(entity);
            return;
        }

        long lastSyncTick = data.getLong(NBT_LAST_SYNC_TICK);
        if (lastSyncTick == Long.MIN_VALUE || now - lastSyncTick >= 100L) {
            data.setLong(NBT_LAST_SYNC_TICK, now);
            syncAround(entity, clampRemainingTicks(remaining));
        }
    }

    public static void syncTo(EntityLivingBase entity, EntityPlayerMP player) {
        if (entity == null || player == null || RFNetwork.CH == null || entity.worldObj == null) {
            return;
        }
        // Peeked: called whenever a player starts tracking an entity, so most entities have no timer data.
        NBTTagCompound data = PetRosterService.peekForgeData(entity);
        if (data == null || !data.getBoolean(NBT_ACTIVE)) {
            return;
        }

        long remaining = data.getLong(NBT_DEADLINE) - entity.worldObj.getTotalWorldTime();
        if (remaining > 0L) {
            RFNetwork.CH.sendTo(
                    new MsgSyncPetKnockdownTimeout(entity.getEntityId(), clampRemainingTicks(remaining)),
                    player
            );
        }
    }

    public static void applyClientSync(EntityLivingBase entity, int remainingTicks) {
        if (entity == null || entity.worldObj == null) {
            return;
        }
        if (remainingTicks < 0) {
            NBTTagCompound data = PetRosterService.peekForgeData(entity);
            if (data != null) {
                data.removeTag(CLIENT_ACTIVE);
                data.removeTag(CLIENT_DEADLINE);
            }
            return;
        }

        NBTTagCompound data = entity.getEntityData();
        data.setBoolean(CLIENT_ACTIVE, true);
        data.setLong(CLIENT_DEADLINE, entity.worldObj.getTotalWorldTime() + (long) remainingTicks);
    }

    public static int getClientRemainingTicks(EntityLivingBase entity) {
        if (entity == null || entity.worldObj == null) {
            return -1;
        }
        NBTTagCompound data = PetRosterService.peekForgeData(entity);
        if (data == null || !data.getBoolean(CLIENT_ACTIVE)) {
            return -1;
        }

        long remaining = data.getLong(CLIENT_DEADLINE) - entity.worldObj.getTotalWorldTime();
        return remaining <= 0L ? 0 : clampRemainingTicks(remaining);
    }

    /**
     * Returns the server timer deadline for roster synchronization, or
     * {@link Long#MIN_VALUE} when no revive timer is active.
     */
    public static long getDeadline(EntityLivingBase entity) {
        if (entity == null || entity.worldObj == null || entity.worldObj.isRemote) {
            return Long.MIN_VALUE;
        }
        // The runtime mirror says whether a timer exists, so pets without one never touch their Forge data here.
        if (entity instanceof PetKnockdownTimeoutAccess
                && !((PetKnockdownTimeoutAccess) entity).riftflux$isKnockdownTimeoutActive()) {
            return Long.MIN_VALUE;
        }
        NBTTagCompound data = PetRosterService.peekForgeData(entity);
        return data != null && data.getBoolean(NBT_ACTIVE) ? data.getLong(NBT_DEADLINE) : Long.MIN_VALUE;
    }

    public static void refresh(EntityLivingBase entity) {
        if (entity == null || entity.worldObj == null || entity.worldObj.isRemote || !PetKnockdown.isKnockedDown(entity)) {
            return;
        }
        int durationSeconds = resolveDurationSeconds(entity);
        if (!appliesTo(entity) || durationSeconds <= 0) {
            return;
        }
        NBTTagCompound data = entity.getEntityData();
        data.setBoolean(NBT_ACTIVE, true);
        data.setLong(NBT_DEADLINE, entity.worldObj.getTotalWorldTime() + (long) durationSeconds * 20L);
        data.setLong(NBT_LAST_SYNC_TICK, Long.MIN_VALUE);
        if (entity instanceof PetKnockdownTimeoutAccess) {
            ((PetKnockdownTimeoutAccess) entity).riftflux$setKnockdownTimeoutActive(true);
        }
        PetRosterService.onKnockdownChanged(entity);
        syncAround(entity, durationSeconds * 20);
    }

    private static boolean appliesTo(EntityLivingBase entity) {
        if (!ModConfig.enablePetKnockdownTimeout) {
            return false;
        }
        if (matchesConfiguredEntity(entity, ModConfig.petKnockdownTimeoutMobBlacklist, true)) {
            return false;
        }
        String[] whitelist = ModConfig.petKnockdownTimeoutMobWhitelist;
        if (whitelist != cachedWhitelistEntries) {
            cachedWhitelistFilter = ConfigResolver.compileEntityFilter(whitelist);
            cachedWhitelistConfigured = hasEntries(whitelist);
            cachedWhitelistEntries = whitelist;
        }
        return !cachedWhitelistConfigured
                || matchesConfiguredEntity(entity, ModConfig.petKnockdownTimeoutMobWhitelist, false);
    }

    private static String[] cachedOverrides;
    private static DurationOverride[] compiledOverrides = new DurationOverride[0];

    private static int resolveDurationSeconds(EntityLivingBase entity) {
        String[] overrides = ModConfig.petKnockdownTimeoutOverrides;
        if (overrides != cachedOverrides) {
            java.util.ArrayList<DurationOverride> parsed = new java.util.ArrayList<>();
            if (overrides != null) {
                for (String override : overrides) {
                    if (override == null) {
                        continue;
                    }
                    String[] parts = override.split("\\|", 2);
                    if (parts.length != 2) {
                        continue;
                    }
                    try {
                        int seconds = clampSeconds(Integer.parseInt(parts[1].trim()));
                        parsed.add(new DurationOverride(
                                ConfigResolver.compileEntityFilter(new String[] {parts[0]}), seconds));
                    } catch (NumberFormatException ignored) {
                        // Invalid entries must not hide later valid overrides.
                    }
                }
            }
            compiledOverrides = parsed.toArray(new DurationOverride[0]);
            cachedOverrides = overrides;
        }
        for (DurationOverride override : compiledOverrides) {
            if (override.filter.matches(entity)) {
                return override.seconds;
            }
        }
        return clampSeconds(ModConfig.petKnockdownTimeoutSeconds);
    }

    private static final class DurationOverride {
        private final ConfigResolver.CompiledEntityFilter filter;
        private final int seconds;

        private DurationOverride(ConfigResolver.CompiledEntityFilter filter, int seconds) {
            this.filter = filter;
            this.seconds = seconds;
        }
    }

    private static int clampSeconds(int seconds) {
        return Math.max(0, Math.min(MAX_SECONDS, seconds));
    }

    private static int clampRemainingTicks(long ticks) {
        return (int) Math.max(0L, Math.min((long) Integer.MAX_VALUE, ticks));
    }

    private static void clearServerTimer(EntityLivingBase entity) {
        PetKnockdownTimeoutAccess runtime = entity instanceof PetKnockdownTimeoutAccess
                ? (PetKnockdownTimeoutAccess) entity
                : null;
        NBTTagCompound data = PetRosterService.peekForgeData(entity);
        boolean active = data != null && data.getBoolean(NBT_ACTIVE);
        if (!active && (runtime == null || !runtime.riftflux$isKnockdownTimeoutActive())) {
            return;
        }
        if (runtime != null) {
            runtime.riftflux$setKnockdownTimeoutActive(false);
        }
        if (data != null) {
            data.removeTag(NBT_ACTIVE);
            data.removeTag(NBT_DEADLINE);
            data.removeTag(NBT_LAST_SYNC_TICK);
        }
        if (active) {
            syncAround(entity, -1);
        }
        PetRosterService.onKnockdownChanged(entity);
    }

    private static void syncAround(EntityLivingBase entity, int remainingTicks) {
        if (RFNetwork.CH == null || entity.worldObj == null || entity.worldObj.isRemote) {
            return;
        }
        RFNetwork.CH.sendToAllAround(
                new MsgSyncPetKnockdownTimeout(entity.getEntityId(), remainingTicks),
                new NetworkRegistry.TargetPoint(
                        entity.dimension,
                        entity.posX,
                        entity.posY,
                        entity.posZ,
                        SYNC_RANGE
                )
        );
    }

    private static boolean hasEntries(String[] entries) {
        if (entries == null) {
            return false;
        }
        for (String entry : entries) {
            if (entry != null && !entry.trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesConfiguredEntity(
            EntityLivingBase entity,
            String[] entries,
            boolean blacklist
    ) {
        if (entries == null || entries.length == 0) {
            return false;
        }
        if (blacklist) {
            if (entries != cachedBlacklistEntries) {
                cachedBlacklistEntries = entries;
                cachedBlacklistFilter = ConfigResolver.compileEntityFilter(entries);
            }
            return cachedBlacklistFilter.matches(entity);
        }
        if (entries != cachedWhitelistEntries) {
            cachedWhitelistConfigured = hasEntries(entries);
            cachedWhitelistEntries = entries;
            cachedWhitelistFilter = ConfigResolver.compileEntityFilter(entries);
        }
        return cachedWhitelistFilter.matches(entity);
    }
}
