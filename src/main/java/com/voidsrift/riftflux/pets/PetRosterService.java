package com.voidsrift.riftflux.pets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.kimchi.EntityKimchi;
import com.voidsrift.riftflux.avatar.appa.EntityBison;
import com.voidsrift.riftflux.avatar.appa.EntityFamiliar;
import com.voidsrift.riftflux.net.MsgPetTeleportEffect;
import com.voidsrift.riftflux.net.MsgPetRosterUpdate;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.util.CaseInsensitiveString;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.UUID;
import java.util.WeakHashMap;
import com.voidsrift.riftflux.mixin.accessor.EntityCustomDataAccessor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StringUtils;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import cpw.mods.fml.common.network.NetworkRegistry;

public final class PetRosterService {
    public enum TeleportResult {
        SUCCESS,
        COOLDOWN,
        UNCONSCIOUS,
        FAILED
    }

    public static final String ENTITY_GENERATION_TAG = "RiftFluxPetTeleportGeneration";
    public static final String ENTITY_PROVISIONAL_TELEPORT_TAG = "RiftFluxPetProvisionalTeleport";
    public static final String BEASTMASTER_TAME_TAG = "RiftFluxBeastmasterTamed";
    public static final String BEASTMASTER_OWNER_MOST_TAG = "RiftFluxBeastmasterOwnerMost";
    public static final String BEASTMASTER_OWNER_LEAST_TAG = "RiftFluxBeastmasterOwnerLeast";
    public static final String RARE_CANDY_MAX_HEALTH_TAG = "RiftFluxRareCandyMaxHealth";
    private static final double EFFECT_RANGE = 160.0D;
    private static final int SAFE_TELEPORT_HORIZONTAL_RADIUS = 12;
    private static final int SAFE_TELEPORT_VERTICAL_RADIUS = 12;
    private static final int SAFE_TELEPORT_SURFACE_RADIUS = 32;
    private static final Object2ObjectOpenHashMap<UUID, WeakReference<EntityLivingBase>> LOADED_PETS =
            new Object2ObjectOpenHashMap<UUID, WeakReference<EntityLivingBase>>();
    private static final Reference2ObjectOpenHashMap<World, ObjectOpenHashSet<UUID>> LOADED_PETS_BY_WORLD =
            new Reference2ObjectOpenHashMap<World, ObjectOpenHashSet<UUID>>();
    private static final WeakHashMap<World, ObjectOpenHashSet<EntityLivingBase>> PENDING_PET_DISCOVERY =
            new WeakHashMap<World, ObjectOpenHashSet<EntityLivingBase>>();
    private static final int PENDING_DISCOVERY_BUDGET = 32;

    private PetRosterService() {
    }

    public static UUID getOwnerUuid(EntityLivingBase entity) {
        if (entity instanceof EntityFamiliar) {
            return ((EntityFamiliar) entity).getOwnerUuid();
        }
        if (entity != null && hasBeastmasterTameTag(entity)
                && entity.getEntityData().hasKey(BEASTMASTER_OWNER_MOST_TAG)
                && entity.getEntityData().hasKey(BEASTMASTER_OWNER_LEAST_TAG)) {
            return new UUID(
                    entity.getEntityData().getLong(BEASTMASTER_OWNER_MOST_TAG),
                    entity.getEntityData().getLong(BEASTMASTER_OWNER_LEAST_TAG)
            );
        }
        PetLoyalty loyalty = getLoyalty(entity);
        if (loyalty != null && loyalty.riftflux$hasLoyalty()) {
            return loyalty.riftflux$getLoyaltyOwnerUuid();
        }
        if (CritterPetOwnership.LOADED && CritterPetOwnership.isCritter(entity)) {
            return CritterPetOwnership.owner(entity);
        }
        if (entity instanceof EntityHorse) {
            String horseOwnerId = ((EntityHorse) entity).func_152119_ch();
            if (horseOwnerId != null && !horseOwnerId.isEmpty()) {
                try {
                    return UUID.fromString(horseOwnerId);
                } catch (IllegalArgumentException ignored) {
                    EntityPlayer namedOwner = entity.worldObj == null
                            ? null
                            : entity.worldObj.getPlayerEntityByName(horseOwnerId);
                    return namedOwner == null ? null : namedOwner.getUniqueID();
                }
            }
            return null;
        }
        if (!(entity instanceof IEntityOwnable)) {
            return entity == null ? null : ConfiguredPetOwnership.owner(entity);
        }
        IEntityOwnable ownable = (IEntityOwnable) entity;
        Entity owner = ownable.getOwner();
        if (owner instanceof EntityPlayer) {
            return owner.getUniqueID();
        }
        String ownerId = ownable.func_152113_b();
        if (ownerId == null || ownerId.isEmpty()) {
            return null;
        }
        try {
            return UUID.fromString(ownerId);
        } catch (IllegalArgumentException ignored) {
            EntityPlayer namedOwner = entity.worldObj == null
                    ? null
                    : entity.worldObj.getPlayerEntityByName(ownerId);
            return namedOwner == null ? null : namedOwner.getUniqueID();
        }
    }

    public static PetLoyalty getLoyalty(EntityLivingBase entity) {
        return ModConfig.petRosterInstilledLoyalty && entity instanceof PetRosterRuntime
                ? ((PetRosterRuntime) entity).riftflux$getLoyalty() : null;
    }

    public static UUID resolveOwnerId(EntityLivingBase entity, String id) {
        if (id == null || id.isEmpty()) return null;
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException name) {
            EntityPlayer player = entity.worldObj == null ? null : entity.worldObj.getPlayerEntityByName(id);
            if (player != null) return player.getUniqueID();
            MinecraftServer server = MinecraftServer.getServer();
            if (server == null || entity.worldObj == null || entity.worldObj.isRemote) return null;
            com.mojang.authlib.GameProfile profile = server.func_152358_ax().func_152655_a(id);
            return profile == null ? null : profile.getId();
        }
    }

    /**
     * Reads the Beastmaster tag without creating Forge data: ownership checks run for every mob joining the world,
     * and getEntityData() would add an empty compound to each of them (and to their saves).
     */
    private static boolean hasBeastmasterTameTag(EntityLivingBase entity) {
        NBTTagCompound data = peekForgeData(entity);
        return data != null && data.getBoolean(BEASTMASTER_TAME_TAG);
    }

    /** Forge's per-entity data, or null when the entity has none (without creating it). */
    public static NBTTagCompound peekForgeData(Entity entity) {
        return ((EntityCustomDataAccessor) entity).riftflux$getCustomEntityDataOrNull();
    }

    public static boolean isOwnedPet(EntityLivingBase entity) {
        return entity != null && !entity.isDead && isOwnedPetAtDeath(entity);
    }

    /**
     * Fast type gate for event hooks. Ownership resolution is much more expensive than
     * these interface checks and cannot succeed for any other entity type supported here.
     */
    public static boolean isKnownOwnedPetType(EntityLivingBase entity) {
        return entity instanceof EntityTameable
                || entity instanceof EntityHorse
                || entity instanceof EntityFamiliar
                || entity instanceof IEntityOwnable
                || (CritterPetOwnership.LOADED && CritterPetOwnership.isCritter(entity));
    }

    public static boolean isPotentiallyOwnedPet(EntityLivingBase entity) {
        // Known types cover normal pets without touching EntityData. The tag
        // fallback is only for Beastmaster's arbitrary modded creatures.
        return (isKnownOwnedPetType(entity)
                || (entity != null && hasBeastmasterTameTag(entity))
                || (getLoyalty(entity) != null && getLoyalty(entity).riftflux$hasLoyalty())
                || ConfiguredPetOwnership.supports(entity)) && !isTrackingExcluded(entity);
    }

    private static boolean isTrackingExcluded(EntityLivingBase entity) {
        String[] excluded = ModConfig.petRosterBlacklist;
        if (entity == null || excluded == null || excluded.length == 0) {
            return false;
        }
        String id = EntityList.getEntityString(entity);
        for (String excludedId : excluded) {
            if (excludedId != null && !excludedId.isEmpty() && excludedId.equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    /** Queues a join/load candidate when ownership data was not ready yet. */
    public static void queuePotentialPetDiscovery(EntityLivingBase entity) {
        if (!ModConfig.enablePetRosterSystem
                || entity == null
                || entity.worldObj == null
                || entity.worldObj.isRemote
                || entity.isDead
                || !isPotentiallyOwnedPet(entity)) {
            return;
        }
        ObjectOpenHashSet<EntityLivingBase> pending = PENDING_PET_DISCOVERY.get(entity.worldObj);
        if (pending == null) {
            pending = new ObjectOpenHashSet<EntityLivingBase>();
            PENDING_PET_DISCOVERY.put(entity.worldObj, pending);
        }
        pending.add(entity);
    }

    /** Ownership check for LivingDeathEvent, where dead-state timing differs between entities. */
    public static boolean isOwnedPetAtDeath(EntityLivingBase entity) {
        if (entity == null || !isPotentiallyOwnedPet(entity) || !hasOwnershipState(entity)) {
            return false;
        }
        return getOwnerUuid(entity) != null;
    }

    private static boolean hasOwnershipState(EntityLivingBase entity) {
        if (entity == null) {
            return false;
        }
        PetLoyalty loyalty = getLoyalty(entity);
        if (loyalty != null && loyalty.riftflux$hasLoyalty()) return true;
        if (CritterPetOwnership.LOADED && CritterPetOwnership.isCritter(entity)) {
            return CritterPetOwnership.hasOwner(entity);
        }
        if (entity instanceof EntityTameable) {
            return ((EntityTameable) entity).isTamed()
                    || hasBeastmasterTameTag(entity);
        }
        if (entity instanceof EntityHorse) {
            return ((EntityHorse) entity).isTame()
                    || hasBeastmasterTameTag(entity);
        }
        if (entity instanceof IEntityOwnable || entity instanceof EntityFamiliar) {
            return true;
        }
        return hasBeastmasterTameTag(entity) || ConfiguredPetOwnership.supports(entity);
    }

    public static boolean isOwnedBy(EntityLivingBase entity, EntityPlayer player) {
        if (entity == null || player == null) {
            return false;
        }
        PetRosterEntry runtimeEntry = getRuntimeEntry(entity);
        if (runtimeEntry != null) {
            return player.getUniqueID().equals(runtimeEntry.ownerUuid);
        }
        UUID ownerUuid = getOwnerUuid(entity);
        return player != null && ownerUuid != null && ownerUuid.equals(player.getUniqueID());
    }

    /** Reapplies Rare Candy's saved max-health target after tameable/NBT restore. */
    public static void applyRareCandyHealthBonus(EntityLivingBase entity) {
        if (entity == null || !entity.getEntityData().hasKey(RARE_CANDY_MAX_HEALTH_TAG, 6)) {
            return;
        }
        double savedMaxHealth = entity.getEntityData().getDouble(RARE_CANDY_MAX_HEALTH_TAG);
        IAttributeInstance maxHealth = entity.getEntityAttribute(SharedMonsterAttributes.maxHealth);
        if (maxHealth != null && savedMaxHealth > maxHealth.getBaseValue()) {
            maxHealth.setBaseValue(savedMaxHealth);
        }
    }

    public static boolean isAppa(PetRosterEntry entry) {
        if (entry == null) {
            return false;
        }
        if (EntityBison.class.getName().equals(entry.entityType)
                || "riftflux.Bison".equals(entry.entityType)
                || "Bison".equals(entry.entityType)) {
            return true;
        }
        return entry.entitySnapshot != null
                && ("riftflux.Bison".equals(entry.entitySnapshot.getString("id"))
                || "Bison".equals(entry.entitySnapshot.getString("id"))
                || EntityBison.class.getName().equals(entry.entitySnapshot.getString("id")));
    }

    public static boolean isVisibleInRoster(PetRosterEntry entry) {
        if (entry == null || (entry.instilledLoyaltyOnly && !ModConfig.petRosterInstilledLoyalty)
                || matchesRosterFilter(entry, ModConfig.petRosterBlacklist)) {
            return false;
        }
        // A disabled More Creeps creature stays saved in the world but is refused whenever it loads, so its entry is
        // hidden until the creature is enabled again.
        if (entry.entitySnapshot != null
                && !com.voidsrift.riftflux.morecreeps.MoreCreepsContent.isEntityEnabled(
                        (Class<?>) EntityList.stringToClassMapping.get(entry.entitySnapshot.getString("id")))) {
            return false;
        }
        return true;
    }

    private static boolean matchesRosterFilter(PetRosterEntry entry, String[] configuredIds) {
        if (entry == null || configuredIds == null) {
            return false;
        }
        String snapshotId = entry.entitySnapshot == null ? "" : entry.entitySnapshot.getString("id");
        for (String configuredId : configuredIds) {
            if (configuredId != null && !configuredId.isEmpty()
                    && (CaseInsensitiveString.equals(configuredId, entry.entityType)
                    || CaseInsensitiveString.equals(configuredId, snapshotId))) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasMode(EntityLivingBase entity, PetBehaviorMode mode) {
        if (entity == null || mode == null || entity.worldObj == null) {
            return false;
        }
        PetRosterEntry entry = getOrLoadRuntimeEntry(entity);
        return entry != null && entry.mode == mode;
    }

    /**
     * How far a following pet lets its owner get before it heads back: the pet's roam radius, as the vanilla
     * follow-owner AI uses for tameables (MixinEntityAIFollowOwner_PetBehavior). Every following pet uses this.
     */
    public static double getFollowStartDistance(PetRosterEntry entry) {
        return Math.max(1.0D, Math.min(64.0D, (double) entry.wanderRadius));
    }

    /** Returns the follow-owner emergency teleport distance for this pet. */
    public static double getFollowingTeleportDistance(EntityLivingBase entity, double fallback) {
        double defaultDistance = Math.max(0.0D, fallback);
        if (!ModConfig.enablePetRosterSystem || entity == null || entity.worldObj == null
                || entity.worldObj.isRemote) {
            return defaultDistance;
        }
        PetRosterEntry entry = getOrLoadRuntimeEntry(entity);
        if (entry == null || entry.mode != PetBehaviorMode.FOLLOWING) {
            return defaultDistance;
        }
        return getFollowStartDistance(entry);
    }

    public static boolean allowsOwnerRecall(EntityBison appa) {
        return allowsOwnerRecall((EntityLivingBase) appa);
    }

    /** True only for roster pets whose active mode permits an owner recall. */
    public static boolean allowsOwnerRecall(EntityLivingBase entity) {
        if (entity == null || entity.worldObj == null || entity.worldObj.isRemote) {
            return true;
        }
        if (!ModConfig.enablePetRosterSystem) {
            return true;
        }
        PetRosterEntry entry = getOrLoadRuntimeEntry(entity);
        return entry != null && entry.mode == PetBehaviorMode.FOLLOWING;
    }

    public static PetRosterEntry track(EntityLivingBase entity) {
        return track(entity, false);
    }

    public static PetRosterEntry track(EntityLivingBase entity, boolean captureSnapshot) {
        if (!ModConfig.enablePetRosterSystem
                || entity == null
                || entity.worldObj == null
                || entity.worldObj.isRemote
                || !isPotentiallyOwnedPet(entity)
                || entity.isDead
                || !hasOwnershipState(entity)) {
            return null;
        }
        if (getRuntimeEntry(entity) == null) {
            // First bind of this entity (join, load, taming): the health bonuses stay on the entity after that, so the
            // periodic re-validation does not apply them again.
            applyRareCandyHealthBonus(entity);
            PetHealth.apply(entity);
            if (entity instanceof net.minecraft.entity.EntityLiving) {
                EntityAIRosterSit.install((net.minecraft.entity.EntityLiving) entity);
                EntityAIFetchFrisbee.install((net.minecraft.entity.EntityLiving) entity);
            }
        }
        UUID ownerUuid = getOwnerUuid(entity);
        PetRosterData data = PetRosterData.get(entity.worldObj);
        if (data == null || ownerUuid == null) {
            return null;
        }
        UUID petUuid = entity.getUniqueID();
        PetRosterEntry entry = data.get(petUuid);
        int entityGeneration = entity.getEntityData().getInteger(ENTITY_GENERATION_TAG);
        if (entry != null && entityGeneration < entry.teleportGeneration) {
            entity.setDead();
            return null;
        }
        boolean created = entry == null;
        if (created) {
            entry = new PetRosterEntry();
            entry.petUuid = petUuid;
            entry.ownerUuid = ownerUuid;
            entry.homeDimension = entity.dimension;
            entry.homeX = MathHelper.floor_double(entity.posX);
            entry.homeY = MathHelper.floor_double(entity.boundingBox.minY) - 1;
            entry.homeZ = MathHelper.floor_double(entity.posZ);
            entry.roamDimension = entry.homeDimension;
            entry.roamX = entry.homeX;
            entry.roamY = entry.homeY + 1;
            entry.roamZ = entry.homeZ;
            entry.wanderRadius = ModConfig.petDefaultWanderRadius;
            entry.mode = resolveInitialMode(entity);
            entry.teleportGeneration = entityGeneration;
            entry.tameOrder = data.allocateTameOrder();
        }
        boolean orderAssigned = false;
        if (entry.tameOrder <= 0L) {
            entry.tameOrder = data.allocateTameOrder();
            orderAssigned = true;
        }
        boolean ownerChanged = !ownerUuid.equals(entry.ownerUuid);
        entry.ownerUuid = ownerUuid;
        boolean changed = updateEntryFromEntity(entry, entity);
        PetLoyalty loyalty = getLoyalty(entity);
        boolean loyaltyOnly = loyalty != null && loyalty.riftflux$hasLoyalty()
                && !hasBeastmasterTameTag(entity)
                && !(entity instanceof EntityFamiliar)
                && !(entity instanceof EntityTameable && ((EntityTameable) entity).isTamed())
                && !(entity instanceof EntityHorse && ((EntityHorse) entity).isTame())
                && !(entity instanceof IEntityOwnable && !(entity instanceof EntityTameable));
        changed |= entry.instilledLoyaltyOnly != loyaltyOnly;
        entry.instilledLoyaltyOnly = loyaltyOnly;
        if (created || captureSnapshot) {
            captureEntitySnapshot(entry, entity);
        }
        if (created || orderAssigned || ownerChanged || changed || captureSnapshot) {
            data.put(entry);
            entry.lastLocationPersistTick = entity.worldObj.getTotalWorldTime();
        }
        bindRuntime(entity, entry);
        if (created) {
            notifyOwnerOfPetAddition(entry);
        }
        return entry;
    }

    /**
     * A pet's name, tame state or owner changed (name tag, taming, owner setter). Replaces the periodic re-check of
     * every loaded pet. These setters also run while an entity is read from save, before it is in the world; that
     * case is left to the join handler, which tracks the fully loaded pet.
     */
    public static void onPetIdentityChanged(EntityLivingBase entity) {
        if (entity.worldObj == null || entity.worldObj.isRemote || !entity.addedToChunk) {
            return;
        }
        track(entity);
    }

    public static boolean updateEntryFromEntity(PetRosterEntry entry, EntityLivingBase entity) {
        if (entry == null || entity == null) {
            return false;
        }
        String name = getPetDisplayName(entity);
        String entityType = EntityList.getEntityString(entity);
        entityType = entityType == null ? entity.getClass().getName() : entityType;
        int x = MathHelper.floor_double(entity.posX);
        int y = MathHelper.floor_double(entity.boundingBox.minY);
        int z = MathHelper.floor_double(entity.posZ);
        boolean knockedDown = PetKnockdown.isKnockedDown(entity);
        long knockdownTimeoutUntil = PetKnockdownTimeout.getDeadline(entity);
        boolean changed = !name.equals(entry.name)
                || !entityType.equals(entry.entityType)
                || entry.dimension != entity.dimension
                || entry.x != x
                || entry.y != y
                || entry.z != z
                || entry.knockedDown != knockedDown
                || entry.knockdownTimeoutUntil != knockdownTimeoutUntil;
        entry.name = name;
        entry.entityType = entityType;
        entry.dimension = entity.dimension;
        entry.x = x;
        entry.y = y;
        entry.z = z;
        entry.knockedDown = knockedDown;
        entry.knockdownTimeoutUntil = knockdownTimeoutUntil;
        return changed;
    }

    private static boolean updateEntryLocationFromEntity(PetRosterEntry entry, EntityLivingBase entity) {
        if (entry == null || entity == null) {
            return false;
        }
        int x = MathHelper.floor_double(entity.posX);
        int y = MathHelper.floor_double(entity.boundingBox.minY);
        int z = MathHelper.floor_double(entity.posZ);
        boolean changed = entry.dimension != entity.dimension
                || entry.x != x
                || entry.y != y
                || entry.z != z;
        entry.dimension = entity.dimension;
        entry.x = x;
        entry.y = y;
        entry.z = z;
        return changed;
    }

    public static void captureEntitySnapshot(PetRosterEntry entry, EntityLivingBase entity) {
        if (entry == null || entity == null) {
            return;
        }
        NBTTagCompound snapshot = new NBTTagCompound();
        if (entity.writeToNBTOptional(snapshot)) {
            entry.entitySnapshot = snapshot;
            entry.invalidatePersistedSnapshot();
        }
    }

    public static PetRosterEntry getRuntimeEntry(EntityLivingBase entity) {
        return entity instanceof PetRosterRuntime
                ? ((PetRosterRuntime) entity).riftflux$getRosterEntry()
                : null;
    }

    public static PetRosterEntry getOrLoadRuntimeEntry(EntityLivingBase entity) {
        PetRosterEntry entry = getRuntimeEntry(entity);
        if (entry == null && entity != null && entity.worldObj != null && !entity.worldObj.isRemote) {
            PetRosterRuntime runtime = entity instanceof PetRosterRuntime
                    ? (PetRosterRuntime) entity
                    : null;
            long now = entity.ticksExisted;
            if (runtime != null) {
                long lastLookup = runtime.riftflux$getRosterLookupTick();
                if (lastLookup != Long.MIN_VALUE
                        && now >= lastLookup
                        && now - lastLookup < 20L) {
                    return null;
                }
                runtime.riftflux$setRosterLookupTick(now);
            }
            PetRosterData data = PetRosterData.get(entity.worldObj);
            entry = data == null ? null : data.get(entity.getUniqueID());
            if (entry != null && entry.instilledLoyaltyOnly && !ModConfig.petRosterInstilledLoyalty) return null;
            if (entry != null && isTrackingExcluded(entity)) return null;
            bindRuntime(entity, entry);
        }
        return entry;
    }

    /**
     * A roster pet was knocked down or revived, or its knockdown timer started or stopped. Called from those
     * transitions instead of polling every loaded pet; persists and syncs the entry to the owner at once.
     */
    public static void onKnockdownChanged(EntityLivingBase entity) {
        if (entity == null || entity.worldObj == null || entity.worldObj.isRemote) {
            return;
        }
        PetRosterEntry entry = getRuntimeEntry(entity);
        if (entry == null) {
            return;
        }
        boolean knockedDown = PetKnockdown.isKnockedDown(entity);
        long knockdownTimeoutUntil = PetKnockdownTimeout.getDeadline(entity);
        boolean knockdownChanged = entry.knockedDown != knockedDown;
        if (!knockdownChanged && entry.knockdownTimeoutUntil == knockdownTimeoutUntil) {
            return;
        }
        entry.knockedDown = knockedDown;
        entry.knockdownTimeoutUntil = knockdownTimeoutUntil;
        updateEntryLocationFromEntity(entry, entity);
        if (knockdownChanged) {
            captureEntitySnapshot(entry, entity);
        }
        PetRosterData data = PetRosterData.get(entity.worldObj);
        if (data != null) {
            data.markDirty();
        }
        notifyOwnerOfPetUpdate(entry);
    }

    /**
     * Copies a loaded pet's current position into its entry. The position is only read when something needs it
     * (the roster sent to a player, a world save) rather than polled for every loaded pet; unloading pets record
     * theirs in {@link #captureForChunkUnload}.
     */
    public static boolean refreshLoadedLocation(PetRosterEntry entry) {
        if (entry == null || entry.petUuid == null) {
            return false;
        }
        WeakReference<EntityLivingBase> reference = LOADED_PETS.get(entry.petUuid);
        EntityLivingBase entity = reference == null ? null : reference.get();
        return entity != null && !entity.isDead && updateEntryLocationFromEntity(entry, entity);
    }

    /** World save: record where every loaded pet of that world is, so the saved roster is current. */
    public static void onWorldSave(World world) {
        if (world == null || world.isRemote) {
            return;
        }
        ObjectOpenHashSet<UUID> worldPets = LOADED_PETS_BY_WORLD.get(world);
        PetRosterData data = PetRosterData.get(world);
        if (worldPets == null || data == null) {
            return;
        }
        boolean changed = false;
        for (UUID petUuid : worldPets) {
            changed |= refreshLoadedLocation(data.get(petUuid));
        }
        if (changed) {
            data.markDirty();
        }
    }

    public static void captureForChunkUnload(EntityLivingBase entity) {
        if (entity == null || entity.worldObj == null || entity.worldObj.isRemote) {
            return;
        }
        PetRosterEntry entry = getRuntimeEntry(entity);
        if (entry == null) {
            track(entity, true);
            return;
        }
        updateEntryFromEntity(entry, entity);
        captureEntitySnapshot(entry, entity);
        PetRosterData data = PetRosterData.get(entity.worldObj);
        if (data != null) {
            data.put(entry);
        }
    }

    public static void releaseLoadedPet(EntityLivingBase entity) {
        if (entity == null) {
            return;
        }
        removePendingPet(entity);
        UUID petUuid = entity.getUniqueID();
        WeakReference<EntityLivingBase> reference = LOADED_PETS.get(petUuid);
        if (reference != null && reference.get() == entity) {
            LOADED_PETS.remove(petUuid);
        }
        removeFromWorldIndex(entity.worldObj, petUuid);
    }

    /**
     * Drops all runtime-only indexes for a world after Forge unloads it.
     *
     * <p>The world index intentionally uses identity keys for fast per-world
     * ticking, so it cannot be left to weak-key collection. The pending
     * discovery values contain entities, and those entities point back to their
     * world, so a weak key alone would not reliably break that retention cycle.
     * Persisted roster entries remain in {@link PetRosterData}; only live
     * runtime references are removed here.</p>
     */
    public static void clearWorld(World world) {
        if (world == null) {
            return;
        }

        ObjectOpenHashSet<UUID> worldPets = LOADED_PETS_BY_WORLD.remove(world);
        if (worldPets != null) {
            ObjectIterator<UUID> iterator = worldPets.iterator();
            while (iterator.hasNext()) {
                UUID petUuid = iterator.next();
                WeakReference<EntityLivingBase> reference = LOADED_PETS.get(petUuid);
                EntityLivingBase entity = reference == null ? null : reference.get();
                if (entity == null || entity.worldObj == world || entity.worldObj == null) {
                    LOADED_PETS.remove(petUuid);
                }
            }
        }

        PENDING_PET_DISCOVERY.remove(world);
    }

    /**
     * Drops every live runtime index when the server is stopping. Persisted
     * roster data is world saved data and is intentionally left untouched.
     */
    public static void clearAllRuntimeState() {
        LOADED_PETS.clear();
        LOADED_PETS_BY_WORLD.clear();
        PENDING_PET_DISCOVERY.clear();
    }

    /**
     * Fallback discovery for modded pets whose spawn/load path does not post a
     * useful join event. Join candidates are retried from a small index; the
     * loaded-entity fallback is cursor-based and bounded to avoid a full-world
     * scan spike.
     */
    public static void discoverUntrackedPets(World world) {
        if (world == null || world.isRemote) {
            return;
        }

        ObjectOpenHashSet<EntityLivingBase> pending = PENDING_PET_DISCOVERY.get(world);
        if (pending != null && !pending.isEmpty()) {
            ObjectIterator<EntityLivingBase> iterator = pending.iterator();
            int budget = PENDING_DISCOVERY_BUDGET;
            while (iterator.hasNext() && budget-- > 0) {
                EntityLivingBase entity = iterator.next();
                if (entity == null
                        || entity.isDead
                        || entity.worldObj != world
                        || getRuntimeEntry(entity) != null
                        || !isPotentiallyOwnedPet(entity)
                        || !hasOwnershipState(entity)
                        || getOwnerUuid(entity) == null) {
                    iterator.remove();
                    continue;
                }
                if (track(entity, true) != null) {
                    iterator.remove();
                }
            }
            if (pending.isEmpty()) {
                PENDING_PET_DISCOVERY.remove(world);
            }
        }
    }

    private static void removePendingPet(EntityLivingBase entity) {
        if (entity == null || entity.worldObj == null) {
            return;
        }
        ObjectOpenHashSet<EntityLivingBase> pending = PENDING_PET_DISCOVERY.get(entity.worldObj);
        if (pending != null) {
            pending.remove(entity);
            if (pending.isEmpty()) {
                PENDING_PET_DISCOVERY.remove(entity.worldObj);
            }
        }
    }


    /**
     * Ticks only entities already known to the roster. The old event handler
     * performed the same work from LivingUpdateEvent, which forced a pet
     * lookup/type gate for every living mob every tick even when no pets were
     * present. Chunk join/interaction paths populate this small loaded index;
     * chunk unload/death paths remove entries.
     */
    public static void tickLoadedPets(World world) {
        if (world == null || world.isRemote) {
            return;
        }

        ObjectOpenHashSet<UUID> worldPets = LOADED_PETS_BY_WORLD.get(world);
        if (worldPets == null || worldPets.isEmpty()) {
            return;
        }

        ObjectIterator<UUID> iterator = worldPets.iterator();
        while (iterator.hasNext()) {
            UUID petUuid = iterator.next();
            WeakReference<EntityLivingBase> reference = LOADED_PETS.get(petUuid);
            EntityLivingBase entity = reference == null ? null : reference.get();
            if (entity == null || entity.isDead) {
                iterator.remove();
                LOADED_PETS.remove(petUuid);
                continue;
            }
            if (entity.worldObj != world) {
                iterator.remove();
                continue;
            }

            PetRosterEntry rosterEntry = getRuntimeEntry(entity);
            if (rosterEntry == null) {
                // A runtime entry is installed by bindRuntime whenever a pet
                // is added to this index. Drop stale references rather than
                // doing a world-wide roster lookup here.
                iterator.remove();
                continue;
            }

            tickBehavior(entity, rosterEntry);
        }
        if (worldPets.isEmpty()) {
            LOADED_PETS_BY_WORLD.remove(world);
        }
    }

    public static NBTTagCompound createPreviewSnapshot(PetRosterEntry entry) {
        if (entry == null) {
            return new NBTTagCompound();
        }
        EntityLivingBase live = findEntity(entry, false);
        if (live != null) {
            NBTTagCompound snapshot = new NBTTagCompound();
            if (live.writeToNBTOptional(snapshot)) {
                return snapshot;
            }
        }
        return entry.entitySnapshot == null
                ? new NBTTagCompound()
                : (NBTTagCompound) entry.entitySnapshot.copy();
    }

    /** The cage owns the entity data until release. Keep roster settings, but invalidate recall data. */
    public static void suspendStoredPet(EntityLivingBase entity) {
        PetRosterEntry entry = getOrLoadRuntimeEntry(entity);
        if (entry != null) {
            entry.entitySnapshot = new NBTTagCompound();
            PetRosterData.get(entity.worldObj).put(entry);
        }
        releaseLoadedPet(entity);
    }

    public static void removeDeadPet(EntityLivingBase entity) {
        if (entity == null || entity.worldObj == null || entity.worldObj.isRemote) {
            return;
        }
        PetRosterData data = PetRosterData.get(entity.worldObj);
        PetRosterEntry entry = getRuntimeEntry(entity);
        if (entry == null && data != null) {
            entry = data.get(entity.getUniqueID());
        }
        if (ModConfig.notifyOwnerWhenPetDies && entry != null && !isTrackingExcluded(entity)) {
            notifyOwnerOfPetDeath(entry, entity);
        }
        if (data != null) {
            data.remove(entity.getUniqueID());
        }
        removePendingPet(entity);
        UUID petUuid = entity.getUniqueID();
        LOADED_PETS.remove(petUuid);
        removeFromWorldIndex(entity.worldObj, petUuid);
        if (entity instanceof PetRosterRuntime) {
            PetRosterRuntime runtime = (PetRosterRuntime) entity;
            runtime.riftflux$setRosterEntry(null);
            runtime.riftflux$setRosterLookupTick(Long.MIN_VALUE);
        }
    }

    private static void notifyOwnerOfPetDeath(PetRosterEntry entry, EntityLivingBase entity) {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null || server.getConfigurationManager() == null) {
            return;
        }
        EntityPlayerMP owner = null;
        for (Object object : server.getConfigurationManager().playerEntityList) {
            if (object instanceof EntityPlayerMP
                    && entry.ownerUuid.equals(((EntityPlayerMP) object).getUniqueID())) {
                owner = (EntityPlayerMP) object;
                break;
            }
        }
        if (owner == null) {
            return;
        }
        int deathX = MathHelper.floor_double(entity.posX);
        int deathY = MathHelper.floor_double(entity.boundingBox == null ? entity.posY : entity.boundingBox.minY);
        int deathZ = MathHelper.floor_double(entity.posZ);
        owner.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.s_died_at_s_s_s_dimension_s", entry.name, deathX, deathY, deathZ, entity.dimension));
    }

    /** Sends a newly discovered tame to an online owner without waiting for relog. */
    private static void notifyOwnerOfPetAddition(PetRosterEntry entry) {
        notifyOwnerOfPetUpdate(entry);
    }

    private static void notifyOwnerOfPetUpdate(PetRosterEntry entry) {
        if (entry == null || entry.ownerUuid == null
                || !isVisibleInRoster(entry) || RFNetwork.CH == null) {
            return;
        }
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null || server.getConfigurationManager() == null) {
            return;
        }
        for (Object object : server.getConfigurationManager().playerEntityList) {
            if (object instanceof EntityPlayerMP
                    && entry.ownerUuid.equals(((EntityPlayerMP) object).getUniqueID())) {
                EntityPlayerMP owner = (EntityPlayerMP) object;
                RFNetwork.CH.sendTo(new MsgPetRosterUpdate(owner, entry), owner);
                return;
            }
        }
    }

    public static void setMode(EntityPlayerMP player, PetRosterEntry entry, PetBehaviorMode mode) {
        if (!owns(player, entry) || mode == null) {
            return;
        }
        entry.mode = mode;
        EntityLivingBase entity = findEntity(entry, true);
        if (entity != null) {
            if (mode == PetBehaviorMode.WANDERING) {
                // Wandering starts at the pet's current position. Do not
                // silently replace the selected area with its home point.
                setRoamAnchorAtEntity(entry, entity);
            }
            applyMode(entity, mode);
            updateEntryFromEntity(entry, entity);
        }
        PetRosterData data = PetRosterData.get(player.worldObj);
        if (data != null) {
            data.put(entry);
        }
        player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.s_is_now_s", entry.name, modeName(mode)));
    }

    public static void setWanderRadius(EntityPlayerMP player, PetRosterEntry entry, int radius) {
        if (!owns(player, entry)) {
            return;
        }
        entry.wanderRadius = Math.max(1, Math.min(64, radius));
        PetRosterData data = PetRosterData.get(player.worldObj);
        if (data != null) {
            data.put(entry);
        }
    }

    /** Tests horizontal distance from the persisted wander anchor. */
    public static boolean isInsideWanderRadius(EntityLivingBase entity, double x, double z) {
        if (entity == null || entity.worldObj == null || entity.worldObj.isRemote
                || !ModConfig.enablePetRosterSystem) {
            return true;
        }
        PetRosterEntry entry = getRuntimeEntry(entity);
        if (entry == null) {
            // Preserve fallback discovery for pets whose join event arrives
            // before ownership data is ready. Tracked pets take the fast path
            // above and avoid ownership NBT and saved-data lookups each time
            // vanilla evaluates EntityAIWander.
            if (!isPotentiallyOwnedPet(entity) || !hasOwnershipState(entity)) {
                return true;
            }
            entry = getOrLoadRuntimeEntry(entity);
        }
        if (entry == null || entry.mode != PetBehaviorMode.WANDERING
                || entry.roamDimension != entity.dimension) {
            return true;
        }
        double anchorX = (double) entry.roamX + 0.5D;
        double anchorZ = (double) entry.roamZ + 0.5D;
        double radius = Math.max(1.0D, Math.min(64.0D, entry.wanderRadius));
        double dx = x - anchorX;
        double dz = z - anchorZ;
        return dx * dx + dz * dz <= radius * radius;
    }

    public static void setPinned(EntityPlayerMP player, PetRosterEntry entry, boolean pinned) {
        if (!owns(player, entry) || entry.pinned == pinned) {
            return;
        }
        entry.pinned = pinned;
        PetRosterData data = PetRosterData.get(player.worldObj);
        if (data != null) {
            data.put(entry);
        }
    }

    public static void setNameColor(EntityPlayerMP player, PetRosterEntry entry, int color) {
        if (!owns(player, entry) || color < -1 || color > 15) {
            return;
        }
        entry.nameColor = color;
        String displayName = formatPetName(entry.name, color);
        EntityLivingBase entity = findEntity(entry, true);
        if (entity != null) {
            setEntityName(entity, displayName);
            updateEntryFromEntity(entry, entity);
        } else {
            updateSnapshotName(entry, displayName);
        }
        PetRosterData data = PetRosterData.get(player.worldObj);
        if (data != null) {
            data.put(entry);
        }
    }

    public static void setHome(EntityPlayer player, PetRosterEntry entry, int dimension, int x, int y, int z) {
        if (player == null || entry == null || !player.getUniqueID().equals(entry.ownerUuid)) {
            return;
        }
        entry.homeDimension = dimension;
        entry.homeX = x;
        entry.homeY = y;
        entry.homeZ = z;
        EntityLivingBase entity = findEntity(entry, false);
        if (entity != null && entry.mode == PetBehaviorMode.WANDERING) {
            setRoamAnchor(entry, entity);
        }
        PetRosterData data = PetRosterData.get(player.worldObj);
        if (data != null) {
            data.put(entry);
        }
    }

    public static TeleportResult summon(EntityPlayerMP player, PetRosterEntry entry) {
        if (!owns(player, entry)) {
            return TeleportResult.FAILED;
        }
        if (isTeleportOnCooldown(player, entry)) {
            return TeleportResult.COOLDOWN;
        }
        if (isKnockedDownTeleportBlocked(player, entry, false)) {
            notifyUnconscious(player, entry);
            return TeleportResult.UNCONSCIOUS;
        }
        WorldServer targetWorld = (WorldServer) player.worldObj;
        EntityLivingBase pet = teleport(
                entry,
                targetWorld,
                MathHelper.floor_double(player.posX),
                MathHelper.floor_double(player.boundingBox.minY),
                MathHelper.floor_double(player.posZ),
                isAppa(entry)
        );
        if (pet == null) {
            return TeleportResult.FAILED;
        }
        entry.mode = PetBehaviorMode.FOLLOWING;
        applyMode(pet, entry.mode);
        persist(player.worldObj, entry, pet);
        applyTeleportCooldown(player, entry);
        sendTeleportEffect(pet);
        return TeleportResult.SUCCESS;
    }

    public static TeleportResult sendHome(EntityPlayerMP player, PetRosterEntry entry) {
        if (!owns(player, entry)) {
            return TeleportResult.FAILED;
        }
        if (isTeleportOnCooldown(player, entry)) {
            return TeleportResult.COOLDOWN;
        }
        if (isKnockedDownTeleportBlocked(player, entry, true)) {
            notifyUnconscious(player, entry);
            return TeleportResult.UNCONSCIOUS;
        }
        MinecraftServer server = MinecraftServer.getServer();
        WorldServer targetWorld = server == null ? null : server.worldServerForDimension(entry.homeDimension);
        if (targetWorld == null) {
            return TeleportResult.FAILED;
        }
        EntityLivingBase pet = teleport(entry, targetWorld, entry.homeX, entry.homeY + 1, entry.homeZ, false);
        if (pet == null) {
            return TeleportResult.FAILED;
        }
        // A pet sent home waits there; one summoned to its owner follows (see summon).
        entry.mode = PetBehaviorMode.SITTING;
        entry.roamDimension = entry.homeDimension;
        entry.roamX = entry.homeX;
        entry.roamY = entry.homeY + 1;
        entry.roamZ = entry.homeZ;
        applyMode(pet, entry.mode);
        if (PetKnockdown.isKnockedDown(pet)) {
            PetKnockdownTimeout.refresh(pet);
        }
        persist(player.worldObj, entry, pet);
        applyTeleportCooldown(player, entry);
        sendTeleportEffect(pet);
        return TeleportResult.SUCCESS;
    }

    /** Return the effective absolute cooldown deadline for roster UI/network sync. */
    public static long getTeleportCooldownUntil(World context, PetRosterEntry entry) {
        if (entry == null || entry.ownerUuid == null || ModConfig.petTeleportCooldownSeconds <= 0) {
            return Long.MIN_VALUE;
        }
        long until = entry.teleportCooldownUntil;
        if (!ModConfig.petTeleportCooldownPerPet) {
            PetRosterData data = PetRosterData.get(context);
            until = data == null ? Long.MIN_VALUE : data.getGlobalTeleportCooldown(entry.ownerUuid);
        }
        long now = getTeleportClock(context);
        return until > now ? until : Long.MIN_VALUE;
    }

    public static int getTeleportCooldownRemainingSeconds(EntityPlayer player, PetRosterEntry entry) {
        if (player == null) {
            return 0;
        }
        long until = getTeleportCooldownUntil(player.worldObj, entry);
        if (until == Long.MIN_VALUE) {
            return 0;
        }
        long remainingTicks = until - getTeleportClock(player.worldObj);
        return remainingTicks <= 0L ? 0 : (int) Math.min(Integer.MAX_VALUE, (remainingTicks + 19L) / 20L);
    }

    private static boolean isTeleportOnCooldown(EntityPlayerMP player, PetRosterEntry entry) {
        return getTeleportCooldownUntil(player.worldObj, entry) != Long.MIN_VALUE;
    }

    private static void applyTeleportCooldown(EntityPlayerMP player, PetRosterEntry entry) {
        int configuredSeconds = ModConfig.petTeleportCooldownSeconds;
        if (configuredSeconds <= 0 || player == null || entry == null || entry.ownerUuid == null) {
            return;
        }
        long until = getTeleportClock(player.worldObj) + (long) configuredSeconds * 20L;
        PetRosterData data = PetRosterData.get(player.worldObj);
        if (ModConfig.petTeleportCooldownPerPet) {
            entry.teleportCooldownUntil = until;
            if (data != null) {
                data.put(entry);
            }
        } else if (data != null) {
            data.setGlobalTeleportCooldown(entry.ownerUuid, until);
        }
    }

    private static long getTeleportClock(World context) {
        MinecraftServer server = MinecraftServer.getServer();
        if (server != null) {
            WorldServer overworld = server.worldServerForDimension(0);
            if (overworld != null) {
                return overworld.getTotalWorldTime();
            }
        }
        return context == null ? 0L : context.getTotalWorldTime();
    }

    private static boolean isKnockedDownTeleportBlocked(
            EntityPlayerMP player,
            PetRosterEntry entry,
        boolean teleportingHome
    ) {
        if (!ModConfig.preventKnockedDownPetTeleport
                || (teleportingHome && ModConfig.allowKnockedDownPetTeleportHome)) {
            return false;
        }
        EntityLivingBase livePet = findEntity(entry, true);
        if (livePet != null) {
            return PetKnockdown.isKnockedDown(livePet);
        }
        if (!ModConfig.enablePetKnockdownSystem
                || entry.entitySnapshot == null
                || !entry.entitySnapshot.hasKey("id")) {
            return false;
        }
        Entity savedPet = EntityList.createEntityFromNBT(
                (NBTTagCompound) entry.entitySnapshot.copy(),
                player.worldObj
        );
        return savedPet instanceof EntityLivingBase
                && PetKnockdown.isKnockedDown((EntityLivingBase) savedPet);
    }

    private static void notifyUnconscious(EntityPlayerMP player, PetRosterEntry entry) {
        player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.s_is_unconscious", entry.name));
    }

    public static void tickBehavior(EntityLivingBase entity, PetRosterEntry entry) {
        if (entity == null || entry == null || entity.worldObj.isRemote) {
            return;
        }
        // setTarget already rejects the owner and out-of-area targets (MixinEntityCreature_PetRosterTarget). Legacy AI
        // also assigns the target field directly, and a target can leave a wandering pet's area mid-fight, so this
        // check still runs, once a second rather than every tick.
        boolean secondTick = (entity.ticksExisted + entity.getEntityId()) % 20 == 0;
        if (secondTick && entity instanceof EntityCreature) {
            Entity target = ((EntityCreature) entity).getEntityToAttack();
            if (target instanceof EntityLivingBase
                    && !canEngageTarget(entity, target)) {
                ((EntityCreature) entity).setTarget(null);
                ((EntityCreature) entity).getNavigator().clearPathEntity();
                target = null;
            }
            // Compare UUID directly. Resolving owner by UUID every pet tick
            // scans the world's player list and was unnecessary here.
            if (target instanceof EntityPlayer
                    && entry.ownerUuid != null
                    && entry.ownerUuid.equals(target.getUniqueID())) {
                ((EntityCreature) entity).setTarget(null);
                ((EntityCreature) entity).getNavigator().clearPathEntity();
            }
        }
        keepAfloat(entity);
        if (PetKnockdown.isKnockedDown(entity)) {
            return;
        }

        if (entry.lastPathMode != entry.mode) {
            entry.lastPathMode = entry.mode;
            entry.lastPathRequestTick = Long.MIN_VALUE;
        }

        if (entity instanceof ISelfSteeringPet) {
            // It follows, sits and wanders on its own (see ISelfSteeringPet).
            return;
        }
        if (entity instanceof EntityBison && entity.riddenByEntity instanceof EntityPlayer) {
            if (entry.mode != PetBehaviorMode.FOLLOWING) {
                entry.mode = PetBehaviorMode.FOLLOWING;
                PetRosterData data = PetRosterData.get(entity.worldObj);
                if (data != null) {
                    data.put(entry);
                }
            }
            if (entity instanceof EntityLiving && !((EntityLiving) entity).getNavigator().noPath()) {
                ((EntityLiving) entity).getNavigator().clearPathEntity();
            }
            entry.lastPathRequestTick = Long.MIN_VALUE;
            return;
        }
        // A pet being ridden is steered by its rider: roster modes (sitting still, pathing back to the roam area or
        // to the owner) must not fight the rider. The mode itself is kept for when the rider gets off.
        if (entity.riddenByEntity instanceof EntityPlayer) {
            entry.lastPathRequestTick = Long.MIN_VALUE;
            return;
        }
        if (entry.mode == PetBehaviorMode.SITTING) {
            // Held by a sit AI task (vanilla EntityAISit, EntityAIPigSit or EntityAIRosterSit), not stopped here.
            entry.lastPathRequestTick = Long.MIN_VALUE;
            return;
        }
        if (entry.mode == PetBehaviorMode.FOLLOWING
                && !(entity instanceof EntityTameable)
                && (!(entity instanceof EntityBison) || entity.onGround)
                && entity instanceof EntityLiving) {
            if ((entity.ticksExisted + entity.getEntityId()) % 10 != 0) {
                return;
            }
            EntityLiving living = (EntityLiving) entity;
            EntityPlayer owner = getCachedOwner(entity, entry);
            double followDistance = getFollowStartDistance(entry);
            if (owner != null
                    && entity.getDistanceSqToEntity(owner) > followDistance * followDistance
                    && shouldRequestPath(entry, living, owner.posX, owner.posY, owner.posZ, false)) {
                living.getNavigator().tryMoveToEntityLiving(owner, 1.0D);
            }
            return;
        }

        // EntityTameable already owns a vanilla EntityAIFollowOwner task. The
        // PetBehavior mixin gates that task by roster mode/radius, so issuing a
        // second manual path request here only duplicated A* work.
        if (entry.mode == PetBehaviorMode.FOLLOWING && entity instanceof EntityTameable) {
            return;
        }
        if (entry.mode != PetBehaviorMode.WANDERING || entity.dimension != entry.roamDimension
                || entity instanceof EntityKimchi) {
            return;
        }
        double roamX = (double) entry.roamX + 0.5D;
        double roamY = (double) entry.roamY;
        double roamZ = (double) entry.roamZ + 0.5D;
        if (entity instanceof EntityLiving && secondTick) {
            double dx = entity.posX - roamX;
            double dz = entity.posZ - roamZ;
            double radius = Math.max(1.0D, entry.wanderRadius);
            if (dx * dx + dz * dz > radius * radius
                    && shouldRequestPath(entry, (EntityLiving) entity, roamX, roamY, roamZ, true)) {
                ((EntityLiving) entity).getNavigator().tryMoveToXYZ(roamX, roamY, roamZ, 1.0D);
            }
        }
    }

    /**
     * Every pet swims: in water or lava it holds jump like vanilla EntityAISwimming, so pets whose own swim task is
     * missing or blocked (a sitting task, other priorities) float instead of sinking and drowning, and any pet with its
     * eyes underwater is lifted toward the air, giving up its target when it is nearly out of breath. Pets that breathe
     * underwater, knocked-down pets and pets with a rider are left alone.
     */
    /** Air (ticks) below which a pet abandons its target and path to surface. */
    private static final int LOW_AIR_TICKS = 100;

    private static void keepAfloat(EntityLivingBase entity) {
        if (!(entity instanceof EntityLiving)
                || entity.canBreatheUnderwater()
                || entity.riddenByEntity != null) {
            return;
        }
        // isInWater is the flag vanilla already worked out this tick. The lava check scans blocks, so it only runs
        // for a burning pet (lava sets non-immune mobs on fire; fire-immune pets cannot drown in it anyway).
        boolean inWater = entity.isInWater();
        boolean inLiquid = inWater || entity.isBurning() && entity.handleLavaMovement();
        boolean eyesUnderwater = inWater && entity.isInsideOfMaterial(net.minecraft.block.material.Material.water);
        if (!inLiquid) {
            return;
        }
        if (PetKnockdown.isKnockedDown(entity)) {
            return;
        }
        if (inLiquid && entity.getRNG().nextFloat() < 0.8F) {
            ((EntityLiving) entity).getJumpHelper().setJumping();
        }
        // A pet that cannot breathe underwater always heads for air while its eyes are under the surface. Vanilla
        // swimming alone is too weak: a pet chasing a target or following a path gets pulled under and drowns, and
        // small pets (a ferret's eyes are 0.36 up, vanilla stops swimming at 0.4) hover with their eyes underwater.
        if (eyesUnderwater) {
            // Kicks like vanilla swimming rather than a fixed speed, so the pet still bobs at the surface. Ferrets
            // kick on their own (EntityFerret).
            if (!(entity instanceof com.voidsrift.riftflux.ferrets.EntityFerret) && entity.getRNG().nextFloat() < 0.8F) {
                entity.motionY += 0.05D;
            }
            if (entity.getAir() < LOW_AIR_TICKS) {
                // Nearly out of air: give up the chase and go straight up.
                EntityLiving living = (EntityLiving) entity;
                living.setAttackTarget(null);
                if (living instanceof EntityCreature) {
                    ((EntityCreature) living).setTarget(null);
                }
                living.getNavigator().clearPathEntity();
            }
        }
    }

    /**
     * Checks whether a roster pet may acquire or keep a living attack target.
     * Following pets defend normally; sitting pets remain passive; wandering
     * pets may defend only inside their configured roam area.
     */
    public static boolean canEngageTarget(EntityLivingBase pet, Entity target) {
        if (!(target instanceof EntityLivingBase)) {
            return true;
        }
        return canEngageTarget(pet, target, getRuntimeEntry(pet));
    }

    /** Checks a target using an already-resolved runtime entry. */
    public static boolean canEngageTarget(EntityLivingBase pet, Entity target, PetRosterEntry entry) {
        if (entry == null || entry.mode == PetBehaviorMode.FOLLOWING
                || !(target instanceof EntityLivingBase)
                || !ModConfig.enablePetRosterSystem
                || pet == null
                || pet.worldObj == null
                || pet.worldObj.isRemote) {
            return true;
        }
        if (entry.mode == PetBehaviorMode.SITTING
                || pet.dimension != entry.roamDimension
                || target.dimension != entry.roamDimension) {
            return false;
        }
        double radius = Math.max(1.0D, Math.min(64.0D, entry.wanderRadius));
        double anchorX = (double) entry.roamX + 0.5D;
        double anchorZ = (double) entry.roamZ + 0.5D;
        double petDx = pet.posX - anchorX;
        double petDz = pet.posZ - anchorZ;
        double targetDx = target.posX - anchorX;
        double targetDz = target.posZ - anchorZ;
        return petDx * petDx + petDz * petDz <= radius * radius
                && targetDx * targetDx + targetDz * targetDz <= radius * radius;
    }

    /**
     * World UUID lookup is relatively expensive and path steering already
     * runs at ten-tick cadence. Cache both hit and miss for that same window.
     */
    public static EntityPlayer getCachedOwner(EntityLivingBase entity, PetRosterEntry entry) {
        if (entity == null || entry == null || entity.worldObj == null || entry.ownerUuid == null) {
            return null;
        }
        long now = entity.worldObj.getTotalWorldTime();
        if (entry.cachedOwnerWorld == entity.worldObj
                && entry.ownerUuid.equals(entry.cachedOwnerUuid)
                && entry.ownerLookupTick != Long.MIN_VALUE
                && now >= entry.ownerLookupTick
                && now - entry.ownerLookupTick < 10L) {
            return entry.cachedOwner;
        }
        entry.cachedOwnerUuid = entry.ownerUuid;
        entry.cachedOwnerWorld = entity.worldObj;
        entry.ownerLookupTick = now;
        entry.cachedOwner = entity.worldObj.func_152378_a(entry.ownerUuid);
        return entry.cachedOwner;
    }

    /**
     * Avoid duplicate navigator requests while a path is still valid. A moving
     * owner may retarget an active path only after moving materially; fixed
     * wander anchors require the current path to finish first.
     */
    private static boolean shouldRequestPath(
            PetRosterEntry entry,
            EntityLiving entity,
            double targetX,
            double targetY,
            double targetZ,
            boolean fixedTarget) {
        if (entry == null || entity == null || entity.getNavigator() == null) {
            return false;
        }

        long now = entity.ticksExisted;
        if (entry.lastPathRequestTick != Long.MIN_VALUE && now - entry.lastPathRequestTick < 10L) {
            return false;
        }

        if (!entity.getNavigator().noPath()) {
            if (fixedTarget) {
                return false;
            }
            double dx = targetX - entry.lastPathTargetX;
            double dy = targetY - entry.lastPathTargetY;
            double dz = targetZ - entry.lastPathTargetZ;
            if (dx * dx + dy * dy + dz * dz < 4.0D) {
                return false;
            }
        }

        entry.lastPathRequestTick = now;
        entry.lastPathTargetX = targetX;
        entry.lastPathTargetY = targetY;
        entry.lastPathTargetZ = targetZ;
        return true;
    }

    private static void setRoamAnchor(PetRosterEntry entry, EntityLivingBase entity) {
        double homeX = entry.homeX + 0.5D;
        double homeZ = entry.homeZ + 0.5D;
        double dx = entity.posX - homeX;
        double dz = entity.posZ - homeZ;
        double radius = Math.max(1.0D, Math.min(64.0D, entry.wanderRadius));
        if (entity.dimension == entry.homeDimension && dx * dx + dz * dz <= radius * radius) {
            entry.roamDimension = entry.homeDimension;
            entry.roamX = entry.homeX;
            entry.roamY = entry.homeY + 1;
            entry.roamZ = entry.homeZ;
            return;
        }
        entry.roamDimension = entity.dimension;
        entry.roamX = MathHelper.floor_double(entity.posX);
        entry.roamY = MathHelper.floor_double(entity.boundingBox.minY);
        entry.roamZ = MathHelper.floor_double(entity.posZ);
    }

    private static void setRoamAnchorAtEntity(PetRosterEntry entry, EntityLivingBase entity) {
        entry.roamDimension = entity.dimension;
        entry.roamX = MathHelper.floor_double(entity.posX);
        entry.roamY = MathHelper.floor_double(entity.boundingBox.minY);
        entry.roamZ = MathHelper.floor_double(entity.posZ);
    }

    public static void rename(EntityPlayerMP player, PetRosterEntry entry, String requestedName) {
        if (!ModConfig.allowPetRosterRenaming || !owns(player, entry) || requestedName == null) {
            return;
        }
        String name = StringUtils.stripControlCodes(requestedName).trim();
        if (name.isEmpty() || name.length() > 32) {
            return;
        }
        String displayName = formatPetName(name, entry.nameColor);
        EntityLivingBase entity = findEntity(entry, true);
        if (entity != null) {
            setEntityName(entity, displayName);
            updateEntryFromEntity(entry, entity);
        } else {
            entry.name = name;
            updateSnapshotName(entry, displayName);
        }
        PetRosterData data = PetRosterData.get(player.worldObj);
        if (data != null) {
            data.put(entry);
        }
        ItemPetOcarina.updateLinkedPetName(player, entry.petUuid, name);
    }

    private static String formatPetName(String name, int color) {
        String plainName = name == null ? "Pet" : StringUtils.stripControlCodes(name);
        return color >= 0 && color <= 15
                ? "\u00a7" + Integer.toHexString(color) + plainName
                : plainName;
    }

    private static void setEntityName(EntityLivingBase entity, String displayName) {
        if (entity instanceof EntityFamiliar) {
            ((EntityFamiliar) entity).setName(displayName);
        } else if (entity instanceof EntityLiving) {
            ((EntityLiving) entity).setCustomNameTag(displayName);
        }
    }

    private static void updateSnapshotName(PetRosterEntry entry, String displayName) {
        if (entry.entitySnapshot == null) {
            return;
        }
        if (isAppa(entry)) {
            entry.entitySnapshot.setString("Name", displayName);
        } else {
            entry.entitySnapshot.setString("CustomName", displayName);
        }
        entry.invalidatePersistedSnapshot();
    }

    /** True while {@link #applyMode} sets a pet's sit command; any other sit change to a tamed pet is ignored. */
    private static boolean applyingMode;

    public static boolean isApplyingMode() {
        return applyingMode;
    }

    public static void applyMode(EntityLivingBase entity, PetBehaviorMode mode) {
        PetLoyalty loyalty = getLoyalty(entity);
        if (loyalty != null && loyalty.riftflux$hasLoyalty()) {
            loyalty.riftflux$setLoyaltySitting(mode == PetBehaviorMode.SITTING);
        }
        if (entity instanceof EntityCreature && mode != PetBehaviorMode.FOLLOWING) {
            ((EntityCreature) entity).setTarget(null);
            ((EntityCreature) entity).getNavigator().clearPathEntity();
        }
        if (entity instanceof EntityTameable) {
            EntityTameable tameable = (EntityTameable) entity;
            boolean sitting = mode == PetBehaviorMode.SITTING;
            applyingMode = true;
            try {
                tameable.func_70907_r().setSitting(sitting);
            } finally {
                applyingMode = false;
            }
            tameable.setSitting(sitting);
        }
        if (mode == PetBehaviorMode.SITTING && entity instanceof EntityLiving) {
            ((EntityLiving) entity).getNavigator().clearPathEntity();
        }
    }

    public static boolean owns(EntityPlayer player, PetRosterEntry entry) {
        return player != null && entry != null
                && (!entry.instilledLoyaltyOnly || ModConfig.petRosterInstilledLoyalty)
                && player.getUniqueID().equals(entry.ownerUuid);
    }

    public static EntityLivingBase findEntity(PetRosterEntry entry, boolean loadRecordedChunk) {
        if (entry == null) {
            return null;
        }
        EntityLivingBase cached = findCachedEntity(entry.petUuid);
        if (cached != null) {
            return cached;
        }
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) {
            return null;
        }
        for (WorldServer world : server.worldServers) {
            EntityLivingBase found = findLoadedEntity(world, entry.petUuid);
            if (found != null) {
                bindRuntime(found, entry);
                return found;
            }
        }
        WorldServer recordedWorld = server.worldServerForDimension(entry.dimension);
        if (loadRecordedChunk && recordedWorld != null) {
            recordedWorld.getChunkFromChunkCoords(entry.x >> 4, entry.z >> 4);
            // Loading the chunk can bind the pet through EntityJoinWorldEvent.
            EntityLivingBase found = findCachedEntity(entry.petUuid);
            if (found == null || found.worldObj != recordedWorld) {
                found = findLoadedEntity(recordedWorld, entry.petUuid);
            }
            bindRuntime(found, entry);
            return found;
        }
        return null;
    }

    private static void bindRuntime(EntityLivingBase entity, PetRosterEntry entry) {
        if (entity == null || entry == null || entry.petUuid == null) {
            return;
        }
        if (entity instanceof PetRosterRuntime) {
            PetRosterRuntime runtime = (PetRosterRuntime) entity;
            runtime.riftflux$setRosterEntry(entry);
            runtime.riftflux$setRosterLookupTick(Long.MIN_VALUE);
        }
        WeakReference<EntityLivingBase> existing = LOADED_PETS.get(entry.petUuid);
        EntityLivingBase existingEntity = existing == null ? null : existing.get();
        if (existing == null || existingEntity != entity) {
            if (existingEntity != null && existingEntity.worldObj != entity.worldObj) {
                removeFromWorldIndex(existingEntity.worldObj, entry.petUuid);
            }
            LOADED_PETS.put(entry.petUuid, new WeakReference<EntityLivingBase>(entity));
        }
        ObjectOpenHashSet<UUID> worldPets = LOADED_PETS_BY_WORLD.get(entity.worldObj);
        if (worldPets == null) {
            worldPets = new ObjectOpenHashSet<UUID>();
            LOADED_PETS_BY_WORLD.put(entity.worldObj, worldPets);
        }
        worldPets.add(entry.petUuid);
    }

    private static void removeFromWorldIndex(World world, UUID petUuid) {
        if (world == null || petUuid == null) {
            return;
        }
        ObjectOpenHashSet<UUID> worldPets = LOADED_PETS_BY_WORLD.get(world);
        if (worldPets != null) {
            worldPets.remove(petUuid);
            if (worldPets.isEmpty()) {
                LOADED_PETS_BY_WORLD.remove(world);
            }
        }
    }

    private static EntityLivingBase findCachedEntity(UUID petUuid) {
        WeakReference<EntityLivingBase> reference = petUuid == null ? null : LOADED_PETS.get(petUuid);
        EntityLivingBase entity = reference == null ? null : reference.get();
        if (entity != null
                && !entity.isDead
                && entity.addedToChunk
                && entity.worldObj != null
                && entity.worldObj.getEntityByID(entity.getEntityId()) == entity) {
            return entity;
        }
        if (petUuid != null && reference != null) {
            LOADED_PETS.remove(petUuid);
        }
        return null;
    }

    private static EntityLivingBase findLoadedEntity(WorldServer world, UUID uuid) {
        if (world == null || uuid == null) {
            return null;
        }
        List loaded = world.loadedEntityList;
        for (Object object : loaded) {
            if (object instanceof EntityLivingBase && !((Entity) object).isDead && uuid.equals(((Entity) object).getUniqueID())) {
                return (EntityLivingBase) object;
            }
        }
        return null;
    }

    private static EntityLivingBase teleport(
            PetRosterEntry entry,
            WorldServer targetWorld,
            int x,
            int y,
            int z,
            boolean descendFromSky
    ) {
        EntityLivingBase oldEntity = findEntity(entry, true);
        if (oldEntity != null && oldEntity.worldObj == targetWorld) {
            boolean useDescent = descendFromSky && oldEntity instanceof EntityBison;
            int[] safe = useDescent
                    ? findSafeDescentPosition(targetWorld, oldEntity, x, y, z)
                    : findSafeStandingPosition(targetWorld, oldEntity, x, y, z);
            if (safe == null && useDescent) {
                safe = findSafeStandingPosition(targetWorld, oldEntity, x, y, z);
                useDescent = false;
            }
            if (safe == null) {
                return null;
            }
            if (oldEntity.ridingEntity != null) {
                oldEntity.mountEntity(null);
            }
            oldEntity.setLocationAndAngles(
                    safe[0] + 0.5D,
                    useDescent ? safe[3] : safe[1],
                    safe[2] + 0.5D,
                    oldEntity.rotationYaw,
                    oldEntity.rotationPitch
            );
            oldEntity.fallDistance = 0.0F;
            if (oldEntity instanceof EntityLiving) {
                ((EntityLiving) oldEntity).getNavigator().clearPathEntity();
            }
            targetWorld.updateEntityWithOptionalForce(oldEntity, false);
            if (useDescent) {
                ((EntityBison) oldEntity).beginWhistleDescent(safe[0] + 0.5D, safe[1], safe[2] + 0.5D);
            }
            return oldEntity;
        }
        NBTTagCompound snapshot = entry.entitySnapshot == null
                ? new NBTTagCompound()
                : (NBTTagCompound) entry.entitySnapshot.copy();
        if (oldEntity != null) {
            NBTTagCompound liveSnapshot = new NBTTagCompound();
            if (oldEntity.writeToNBTOptional(liveSnapshot)) {
                snapshot = liveSnapshot;
            }
        }
        if (!snapshot.hasKey("id")) {
            return null;
        }
        snapshot.removeTag("Pos");
        snapshot.removeTag("Motion");
        snapshot.removeTag("Rotation");
        snapshot.removeTag("Dimension");
        snapshot.removeTag("Riding");
        Entity recreated = EntityList.createEntityFromNBT(snapshot, targetWorld);
        if (!(recreated instanceof EntityLivingBase)) {
            return null;
        }
        EntityLivingBase pet = (EntityLivingBase) recreated;
        boolean useDescent = descendFromSky && pet instanceof EntityBison;
        int[] safe = useDescent
                ? findSafeDescentPosition(targetWorld, pet, x, y, z)
                : findSafeStandingPosition(targetWorld, pet, x, y, z);
        if (safe == null && useDescent) {
            safe = findSafeStandingPosition(targetWorld, pet, x, y, z);
            useDescent = false;
        }
        if (safe == null) {
            return null;
        }
        int nextGeneration = entry.teleportGeneration + 1;
        pet.getEntityData().setInteger(ENTITY_GENERATION_TAG, nextGeneration);
        pet.getEntityData().setBoolean(ENTITY_PROVISIONAL_TELEPORT_TAG, true);
        pet.setLocationAndAngles(
                safe[0] + 0.5D,
                useDescent ? safe[3] : safe[1],
                safe[2] + 0.5D,
                pet.rotationYaw,
                pet.rotationPitch
        );
        pet.fallDistance = 0.0F;
        if (!targetWorld.spawnEntityInWorld(pet)) {
            return null;
        }
        if (useDescent) {
            ((EntityBison) pet).beginWhistleDescent(safe[0] + 0.5D, safe[1], safe[2] + 0.5D);
        }
        pet.getEntityData().removeTag(ENTITY_PROVISIONAL_TELEPORT_TAG);
        entry.teleportGeneration = nextGeneration;
        if (oldEntity != null) {
            if (oldEntity.ridingEntity != null) {
                oldEntity.mountEntity(null);
            }
            oldEntity.setDead();
        }
        return pet;
    }

    private static void persist(World context, PetRosterEntry entry, EntityLivingBase entity) {
        updateEntryFromEntity(entry, entity);
        captureEntitySnapshot(entry, entity);
        bindRuntime(entity, entry);
        PetRosterData data = PetRosterData.get(context);
        if (data != null) {
            data.put(entry);
        }
    }

    private static void sendTeleportEffect(EntityLivingBase entity) {
        if (entity == null || RFNetwork.CH == null || entity.worldObj == null || entity.worldObj.isRemote) {
            return;
        }
        RFNetwork.CH.sendToAllAround(
                new MsgPetTeleportEffect(
                        entity.getEntityId(),
                        entity.dimension,
                        entity.posX,
                        entity.posY,
                        entity.posZ,
                        entity.width,
                        entity.height
                ),
                new NetworkRegistry.TargetPoint(entity.dimension, entity.posX, entity.posY, entity.posZ, EFFECT_RANGE)
        );
    }

    private static int[] findSafeStandingPosition(
            WorldServer world,
            EntityLivingBase pet,
            int baseX,
            int baseY,
            int baseZ
    ) {
        for (int verticalStep = 0; verticalStep <= SAFE_TELEPORT_VERTICAL_RADIUS * 2; ++verticalStep) {
            int vertical = verticalStep == 0
                    ? 0
                    : ((verticalStep + 1) / 2) * (verticalStep % 2 == 1 ? 1 : -1);
            for (int radius = 0; radius <= SAFE_TELEPORT_HORIZONTAL_RADIUS; ++radius) {
                for (int dx = -radius; dx <= radius; ++dx) {
                    for (int dz = -radius; dz <= radius; ++dz) {
                        if (radius > 0 && Math.abs(dx) != radius && Math.abs(dz) != radius) {
                            continue;
                        }
                        int x = baseX + dx;
                        int y = baseY + vertical;
                        int z = baseZ + dz;
                        if (isSafe(world, pet, x, y, z)) {
                            return new int[]{x, y, z};
                        }
                    }
                }
            }
        }
        return findSafeSurfacePosition(world, pet, baseX, baseZ, false);
    }

    private static int[] findSafeDescentPosition(
            WorldServer world,
            EntityLivingBase pet,
            int baseX,
            int baseY,
            int baseZ
    ) {
        int heightLimit = world.getActualHeight() - MathHelper.ceiling_float_int(pet.height) - 1;
        for (int verticalStep = 0; verticalStep <= SAFE_TELEPORT_VERTICAL_RADIUS * 2; ++verticalStep) {
            int vertical = verticalStep == 0
                    ? 0
                    : ((verticalStep + 1) / 2) * (verticalStep % 2 == 1 ? 1 : -1);
            for (int radius = 0; radius <= SAFE_TELEPORT_HORIZONTAL_RADIUS; ++radius) {
                for (int dx = -radius; dx <= radius; ++dx) {
                    for (int dz = -radius; dz <= radius; ++dz) {
                        if (radius > 0 && Math.abs(dx) != radius && Math.abs(dz) != radius) {
                            continue;
                        }
                        int x = baseX + dx;
                        int landingY = baseY + vertical;
                        int spawnY = Math.min(heightLimit, landingY + 18);
                        if (spawnY < landingY + 8 || !isSafe(world, pet, x, landingY, baseZ + dz)) {
                            continue;
                        }
                        if (isDescentClear(world, pet, x, landingY + 1, spawnY, baseZ + dz)) {
                            return new int[]{x, landingY, baseZ + dz, spawnY};
                        }
                    }
                }
            }
        }
        return findSafeSurfacePosition(world, pet, baseX, baseZ, true);
    }

    private static int[] findSafeSurfacePosition(
            WorldServer world,
            EntityLivingBase pet,
            int baseX,
            int baseZ,
            boolean requireDescent
    ) {
        if (world.provider.hasNoSky) {
            return null;
        }
        int heightLimit = world.getActualHeight() - MathHelper.ceiling_float_int(pet.height) - 1;
        for (int radius = 0; radius <= SAFE_TELEPORT_SURFACE_RADIUS; ++radius) {
            for (int dx = -radius; dx <= radius; ++dx) {
                for (int dz = -radius; dz <= radius; ++dz) {
                    if (radius > 0 && Math.abs(dx) != radius && Math.abs(dz) != radius) {
                        continue;
                    }
                    int x = baseX + dx;
                    int z = baseZ + dz;
                    int landingY = world.getHeightValue(x, z);
                    if (!isSafe(world, pet, x, landingY, z)) {
                        continue;
                    }
                    if (!requireDescent) {
                        return new int[]{x, landingY, z};
                    }
                    int spawnY = Math.min(heightLimit, landingY + 18);
                    if (spawnY >= landingY + 8
                            && isDescentClear(world, pet, x, landingY + 1, spawnY, z)) {
                        return new int[]{x, landingY, z, spawnY};
                    }
                }
            }
        }
        return null;
    }

    private static boolean isSafe(World world, EntityLivingBase pet, int x, int y, int z) {
        if (pet == null || pet.boundingBox == null || y <= 0 || y >= world.getActualHeight()) {
            return false;
        }
        // Leaves are ground to stand on; landing inside them fails the collision check.
        return PetTeleportSpots.canStandOn(world, x, y - 1, z)
                && isCollisionFree(world, pet, x, y, z);
    }

    private static boolean isCollisionFree(World world, EntityLivingBase pet, int x, int y, int z) {
        if (pet == null || pet.boundingBox == null || y <= 0 || y >= world.getActualHeight()) {
            return false;
        }
        double targetX = x + 0.5D;
        double targetZ = z + 0.5D;
        AxisAlignedBB targetBox = pet.boundingBox.copy().offset(
                targetX - pet.posX,
                y - pet.posY,
                targetZ - pet.posZ
        );
        return targetBox.minY > 0.0D
                && targetBox.maxY < world.getActualHeight()
                && world.getCollidingBoundingBoxes(pet, targetBox).isEmpty()
                && world.checkNoEntityCollision(targetBox, pet);
    }

    private static boolean isDescentClear(
            World world,
            EntityLivingBase pet,
            int x,
            int minimumY,
            int maximumY,
            int z
    ) {
        if (pet == null || pet.boundingBox == null || minimumY <= 0 || maximumY >= world.getActualHeight()) {
            return false;
        }
        double targetX = x + 0.5D;
        double targetZ = z + 0.5D;
        AxisAlignedBB bottom = pet.boundingBox.copy().offset(
                targetX - pet.posX,
                minimumY - pet.posY,
                targetZ - pet.posZ
        );
        AxisAlignedBB swept = AxisAlignedBB.getBoundingBox(
                bottom.minX,
                bottom.minY,
                bottom.minZ,
                bottom.maxX,
                bottom.maxY + maximumY - minimumY,
                bottom.maxZ
        );
        return swept.minY > 0.0D
                && swept.maxY < world.getActualHeight()
                && world.getCollidingBoundingBoxes(pet, swept).isEmpty()
                && world.checkNoEntityCollision(swept, pet);
    }

    private static PetBehaviorMode resolveInitialMode(EntityLivingBase entity) {
        PetLoyalty loyalty = getLoyalty(entity);
        if (loyalty != null && loyalty.riftflux$hasLoyalty() && loyalty.riftflux$isLoyaltySitting()) {
            return PetBehaviorMode.SITTING;
        }
        return entity instanceof EntityTameable && ((EntityTameable) entity).isSitting()
                ? PetBehaviorMode.SITTING
                : PetBehaviorMode.FOLLOWING;
    }

    private static String getPetDisplayName(EntityLivingBase entity) {
        if (entity instanceof EntityFamiliar) {
            String familiarName = ((EntityFamiliar) entity).getName();
            if (familiarName != null && !familiarName.isEmpty()) {
                return StringUtils.stripControlCodes(familiarName);
            }
        }
        return StringUtils.stripControlCodes(entity.getCommandSenderName());
    }

    private static String modeName(PetBehaviorMode mode) {
        switch (mode) {
            case SITTING:
                return "sitting";
            case WANDERING:
                return "wandering";
            case FOLLOWING:
            default:
                return "following";
        }
    }
}
