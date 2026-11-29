package com.voidsrift.riftflux.pets;

import Reika.CritterPet.API.TamedCritter;
import cpw.mods.fml.common.Loader;
import java.util.UUID;
import net.minecraft.entity.EntityLivingBase;

/**
 * Reika's CritterPet tamed spiders, slimes and flyers implement neither {@code IEntityOwnable} nor
 * {@code EntityTameable}; their owner is the username returned by the public {@link TamedCritter} API. Wolf-based
 * critters extend {@code EntityWolf} but never set its tamed flag, so every critter uses this owner instead.
 *
 * <p>{@link #LOADED} is the lazy compatibility boundary: callers test it before touching {@link TamedCritter}, so the
 * CritterPet API class is never resolved when the mod is absent.</p>
 */
public final class CritterPetOwnership {
    public static final boolean LOADED = Loader.isModLoaded("CritterPet");

    private CritterPetOwnership() {
    }

    /** Only call when {@link #LOADED}. */
    public static boolean isCritter(EntityLivingBase entity) {
        return entity instanceof TamedCritter;
    }

    /** Only call when {@link #LOADED} and {@link #isCritter} holds. */
    public static boolean hasOwner(EntityLivingBase entity) {
        String owner = ((TamedCritter) entity).getMobOwner();
        return owner != null && !owner.isEmpty();
    }

    /** Only call when {@link #LOADED} and {@link #isCritter} holds. */
    public static UUID owner(EntityLivingBase entity) {
        // The owner name lives in a DataWatcher string that is replaced (new instance) whenever the owner changes,
        // so an identity match means the cached id is still current. Name resolution (player list scan, profile
        // cache) then runs once per owner change instead of on every roster/knockdown check.
        String name = ((TamedCritter) entity).getMobOwner();
        // The runtime mixin is only applied while the Pet Roster is enabled; without it there is nowhere to cache.
        if (!(entity instanceof PetRosterRuntime)) return PetRosterService.resolveOwnerId(entity, name);
        PetRosterRuntime runtime = (PetRosterRuntime) entity;
        if (name == runtime.riftflux$getResolvedOwnerName()) {
            UUID cached = runtime.riftflux$getResolvedOwnerUuid();
            if (cached != null) return cached;
        }
        UUID uuid = PetRosterService.resolveOwnerId(entity, name);
        // Unresolved (offline, uncached) names are retried next call rather than remembered as ownerless.
        runtime.riftflux$setResolvedOwner(name, uuid);
        return uuid;
    }
}
