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

    private PetKnockdown() {
    }

    public static boolean isProtectedPet(EntityLivingBase entity) {
        if (!ModConfig.enablePetKnockdownSystem || entity == null) {
            return false;
        }
        if (matchesConfiguredEntity(entity, ModConfig.petKnockdownMobBlacklist, true)) {
            return false;
        }

        if (hasEntries(ModConfig.petKnockdownMobWhitelist)) {
            return matchesConfiguredEntity(entity, ModConfig.petKnockdownMobWhitelist, false);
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
        return tame && hasOwner(owned);
    }

    public static boolean isKnockedDown(EntityLivingBase entity) {
        if (entity == null || !ModConfig.enablePetKnockdownSystem) {
            return false;
        }
        // With no arbitrary-mob whitelist, only ownable entities can ever be
        // protected. Reject ordinary mobs before touching synchronized health;
        // this method is queried from several EntityLiving AI hooks.
        if (!hasEntries(ModConfig.petKnockdownMobWhitelist)
                && !(entity instanceof IEntityOwnable)) {
            return false;
        }
        // Most living entities are healthy. Reject them before configured
        // blacklist/whitelist and ownership resolution work.
        float health = entity.getHealth();
        return health > 0.0F
                && health <= KNOCKDOWN_HEALTH
                && isProtectedPet(entity);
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
