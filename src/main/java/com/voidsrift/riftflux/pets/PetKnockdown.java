package com.voidsrift.riftflux.pets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfigResolver;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;

/**
 * Shared rules for pets and explicitly whitelisted mobs protected by the
 * knockdown system.
 *
 * Knockdown state is deliberately derived from synchronized health instead of
 * separate NBT. This keeps server, clients, and old worlds in agreement: a
 * protected pet at one health is down, and any healing above one revives it.
 */
public final class PetKnockdown {
    public static final float KNOCKDOWN_HEALTH = 1.0F;
    private static final ThreadLocal<EntityLivingBase> FORCED_DEATH = new ThreadLocal<EntityLivingBase>();
    private static String[] cachedBlacklistEntries;
    private static ConfigResolver.CompiledEntityFilter cachedBlacklistFilter;
    private static String[] cachedWhitelistEntries;
    private static ConfigResolver.CompiledEntityFilter cachedWhitelistFilter;

    /** Knockdown rules last applied to loaded entities; see {@link #onConfigReloaded()}. */
    private static boolean appliedEnabled = ModConfig.enablePetKnockdownSystem;
    private static boolean appliedAllOwnedMobs = ModConfig.petKnockdownAllOwnedMobs;
    private static String[] appliedWhitelist = copy(ModConfig.petKnockdownMobWhitelist);
    private static String[] appliedBlacklist = copy(ModConfig.petKnockdownMobBlacklist);

    private PetKnockdown() {
    }

    /**
     * The server derives each entity's knockdown flag when its health is set, while the client re-derives it on every
     * metadata packet. A live config reload that changes which mobs are protected therefore left a pet already at
     * knockdown health downed on the client but not on the server (still damageable, not carriable, its mode still
     * cycling) until a relog reloaded it. A rule change re-derives the flag of every loaded living entity once, on the
     * server thread. This runs only on a config reload, never per tick.
     */
    public static void onConfigReloaded() {
        boolean changed = appliedEnabled != ModConfig.enablePetKnockdownSystem
                || appliedAllOwnedMobs != ModConfig.petKnockdownAllOwnedMobs
                || !java.util.Arrays.equals(appliedWhitelist, ModConfig.petKnockdownMobWhitelist)
                || !java.util.Arrays.equals(appliedBlacklist, ModConfig.petKnockdownMobBlacklist);
        if (!changed) {
            return;
        }
        appliedEnabled = ModConfig.enablePetKnockdownSystem;
        appliedAllOwnedMobs = ModConfig.petKnockdownAllOwnedMobs;
        appliedWhitelist = copy(ModConfig.petKnockdownMobWhitelist);
        appliedBlacklist = copy(ModConfig.petKnockdownMobBlacklist);
        if (net.minecraft.server.MinecraftServer.getServer() == null) {
            return;
        }
        com.voidsrift.riftflux.net.ServerPacketScheduler.enqueue(new Runnable() {
            @Override
            public void run() {
                refreshLoadedEntities();
            }
        });
    }

    private static void refreshLoadedEntities() {
        net.minecraft.server.MinecraftServer server = net.minecraft.server.MinecraftServer.getServer();
        if (server == null || server.worldServers == null) {
            return;
        }
        for (net.minecraft.world.WorldServer world : server.worldServers) {
            if (world == null) {
                continue;
            }
            for (Object object : world.loadedEntityList) {
                // The knockdown mixin is only present when the system was enabled at startup.
                if (object instanceof PetKnockdownHealthAccess) {
                    ((PetKnockdownHealthAccess) object).riftflux$refreshKnockdownHealth();
                }
            }
        }
    }

    private static String[] copy(String[] entries) {
        return entries == null ? null : entries.clone();
    }

    public static boolean isProtectedPet(EntityLivingBase entity) {
        if (!ModConfig.enablePetKnockdownSystem || entity == null) {
            return false;
        }
        if (matchesConfiguredEntity(entity, ModConfig.petKnockdownMobBlacklist, true)) {
            return false;
        }

        if (hasWhitelist()) {
            return matchesConfiguredEntity(entity, ModConfig.petKnockdownMobWhitelist, false);
        }

        if (CritterPetOwnership.LOADED && CritterPetOwnership.isCritter(entity)) {
            return CritterPetOwnership.hasOwner(entity);
        }
        if (!(entity instanceof IEntityOwnable)) {
            return false;
        }

        IEntityOwnable owned = (IEntityOwnable) entity;
        if (ModConfig.petKnockdownAllOwnedMobs) {
            return owned.getOwner() instanceof EntityPlayer;
        }

        boolean tame = entity instanceof EntityTameable && ((EntityTameable) entity).isTamed();
        if (!tame && entity instanceof EntityHorse) {
            tame = ((EntityHorse) entity).isTame();
        }
        if (!tame && entity instanceof com.voidsrift.riftflux.mixinhooks.IPetPig) {
            tame = ((com.voidsrift.riftflux.mixinhooks.IPetPig) entity).riftflux$isTamed();
        }
        if (!tame && entity instanceof ITamablePet) {
            tame = ((ITamablePet) entity).riftflux$isPetTamed();
        }
        return tame && hasOwner(owned);
    }

    /**
     * Called from movement, sound, fire, AI and render hooks for every living entity, so it is one field read: the
     * knockdown state is worked out when health changes or the entity is loaded (see {@link PetKnockdownHealthAccess}).
     */
    public static boolean isKnockedDown(EntityLivingBase entity) {
        // The knockdown mixin is applied whenever this system is enabled, so every living entity has the flag.
        return entity != null && ModConfig.enablePetKnockdownSystem
                && ((PetKnockdownHealthAccess) entity).riftflux$isKnockedDownPet();
    }

    /**
     * Keeps a knocked-down pet's air full. It cannot take damage while down, but drowning (in water, or a water mob
     * on land) kept emptying its air, so a revived pet drowned again at once and went straight back down. Water mobs
     * refill to their configured breath (water mob breath), everything else to vanilla's 300 ticks.
     */
    public static void refillAir(EntityLivingBase entity) {
        boolean waterMob = entity instanceof net.minecraft.entity.passive.EntityWaterMob
                || entity instanceof com.voidsrift.riftflux.aquaticabyss.entity.EntityAquaticCreature;
        int breath = waterMob ? com.voidsrift.riftflux.waterbreath.WaterBreath.getBreathTicks(entity) : 300;
        entity.setAir(breath == com.voidsrift.riftflux.waterbreath.WaterBreath.INFINITE ? 300 : breath);
    }

    public static boolean isForcingDeath(EntityLivingBase entity) {
        return entity != null && FORCED_DEATH.get() == entity;
    }

    public static void expire(EntityLivingBase entity) {
        if (entity == null || entity.worldObj == null || entity.worldObj.isRemote || entity.isDead) {
            return;
        }

        FORCED_DEATH.set(entity);
        try {
            entity.attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE);
            if (!entity.isDead && entity.getHealth() > 0.0F) {
                entity.setDead();
            }
        } finally {
            FORCED_DEATH.remove();
        }
    }

    public static boolean isDamageFromKnockedDownPet(DamageSource source) {
        if (source == null) {
            return false;
        }
        return isKnockedDownLiving(source.getEntity()) || isKnockedDownLiving(source.getSourceOfDamage());
    }

    private static boolean isKnockedDownLiving(Entity entity) {
        return entity instanceof EntityLivingBase && isKnockedDown((EntityLivingBase) entity);
    }

    private static boolean hasOwner(IEntityOwnable owned) {
        if (owned.getOwner() instanceof EntityPlayer) {
            return true;
        }
        String ownerId = owned.func_152113_b();
        return ownerId != null && !ownerId.isEmpty();
    }

    private static String[] cachedWhitelistArray;
    private static boolean cachedHasWhitelist;

    /** Whether the knockdown whitelist has any entry, recomputed only when the config array changes. */
    private static boolean hasWhitelist() {
        String[] entries = ModConfig.petKnockdownMobWhitelist;
        if (entries != cachedWhitelistArray) {
            cachedHasWhitelist = hasEntries(entries);
            cachedWhitelistArray = entries;
        }
        return cachedHasWhitelist;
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
            cachedWhitelistEntries = entries;
            cachedWhitelistFilter = ConfigResolver.compileEntityFilter(entries);
        }
        return cachedWhitelistFilter.matches(entity);
    }
}
