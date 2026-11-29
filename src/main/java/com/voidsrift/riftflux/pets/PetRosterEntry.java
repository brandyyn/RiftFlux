package com.voidsrift.riftflux.pets;

import com.voidsrift.riftflux.ModConfig;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public final class PetRosterEntry {
    public UUID petUuid;
    public UUID ownerUuid;
    public String name = "Pet";
    public String entityType = "";
    public int dimension;
    public int x;
    public int y;
    public int z;
    public int homeDimension;
    public int homeX;
    public int homeY;
    public int homeZ;
    public int roamDimension;
    public int roamX;
    public int roamY;
    public int roamZ;
    public int wanderRadius;
    public PetBehaviorMode mode = PetBehaviorMode.FOLLOWING;
    public int teleportGeneration;
    public long tameOrder;
    public boolean pinned;
    /** Ownership exists only through optional Instilled Loyalty support. */
    public boolean instilledLoyaltyOnly;
    /** True while protected pet is at knockdown health. */
    public boolean knockedDown;
    /** Absolute server-world tick when the pet's revive timer expires. */
    public long knockdownTimeoutUntil = Long.MIN_VALUE;
    /** Minecraft chat-colour index (0-f), or -1 for normal pet-name colour. */
    public int nameColor = -1;
    /** Absolute server-world tick when this pet may be teleported again. */
    public long teleportCooldownUntil = Long.MIN_VALUE;
    public NBTTagCompound entitySnapshot = new NBTTagCompound();

    /** Runtime-only path request state; deliberately excluded from roster NBT. */
    public transient long lastPathRequestTick = Long.MIN_VALUE;
    public transient double lastPathTargetX;
    public transient double lastPathTargetY;
    public transient double lastPathTargetZ;
    public transient PetBehaviorMode lastPathMode;

    /** Runtime owner lookup cache. Null owner is cached too for ten ticks. */
    public transient EntityPlayer cachedOwner;
    public transient UUID cachedOwnerUuid;
    public transient World cachedOwnerWorld;
    public transient long ownerLookupTick = Long.MIN_VALUE;

    /** Last world tick whose location was marked dirty for disk persistence. */
    public transient long lastLocationPersistTick = Long.MIN_VALUE;
    private transient NBTTagCompound persistedSnapshotSource;
    private transient NBTTagCompound persistedSnapshot;

    public NBTTagCompound writeToNBT(boolean includeSnapshot) {
        NBTTagCompound tag = new NBTTagCompound();
        writeUuid(tag, "Pet", this.petUuid);
        writeUuid(tag, "Owner", this.ownerUuid);
        tag.setString("Name", this.name == null ? "Pet" : this.name);
        tag.setString("EntityType", this.entityType == null ? "" : this.entityType);
        tag.setInteger("Dimension", this.dimension);
        tag.setInteger("X", this.x);
        tag.setInteger("Y", this.y);
        tag.setInteger("Z", this.z);
        tag.setInteger("HomeDimension", this.homeDimension);
        tag.setInteger("HomeX", this.homeX);
        tag.setInteger("HomeY", this.homeY);
        tag.setInteger("HomeZ", this.homeZ);
        tag.setInteger("RoamDimension", this.roamDimension);
        tag.setInteger("RoamX", this.roamX);
        tag.setInteger("RoamY", this.roamY);
        tag.setInteger("RoamZ", this.roamZ);
        tag.setInteger("WanderRadius", this.wanderRadius);
        tag.setInteger("Mode", this.mode.ordinal());
        tag.setInteger("TeleportGeneration", this.teleportGeneration);
        tag.setLong("TameOrder", this.tameOrder);
        tag.setBoolean("Pinned", this.pinned);
        tag.setBoolean("InstilledLoyaltyOnly", this.instilledLoyaltyOnly);
        tag.setBoolean("KnockedDown", this.knockedDown);
        tag.setLong("KnockdownTimeoutUntil", this.knockdownTimeoutUntil);
        tag.setInteger("NameColor", this.nameColor);
        tag.setLong("TeleportCooldownUntil", this.teleportCooldownUntil);
        if (includeSnapshot && this.entitySnapshot != null) {
            if (this.persistedSnapshotSource != this.entitySnapshot) {
                this.persistedSnapshotSource = this.entitySnapshot;
                this.persistedSnapshot = (NBTTagCompound) this.entitySnapshot.copy();
            }
            // WorldSavedData serializes this tag synchronously. Reuse cached
            // snapshot copy instead of deep-copying every pet on every save.
            tag.setTag("EntitySnapshot", this.persistedSnapshot);
        }
        return tag;
    }

    public void invalidatePersistedSnapshot() {
        this.persistedSnapshotSource = null;
        this.persistedSnapshot = null;
    }

    public static PetRosterEntry readFromNBT(NBTTagCompound tag) {
        UUID petUuid = readUuid(tag, "Pet");
        UUID ownerUuid = readUuid(tag, "Owner");
        if (petUuid == null || ownerUuid == null) {
            return null;
        }
        PetRosterEntry entry = new PetRosterEntry();
        entry.petUuid = petUuid;
        entry.ownerUuid = ownerUuid;
        entry.name = tag.getString("Name");
        entry.entityType = tag.getString("EntityType");
        entry.dimension = tag.getInteger("Dimension");
        entry.x = tag.getInteger("X");
        entry.y = tag.getInteger("Y");
        entry.z = tag.getInteger("Z");
        entry.homeDimension = tag.getInteger("HomeDimension");
        entry.homeX = tag.getInteger("HomeX");
        entry.homeY = tag.getInteger("HomeY");
        entry.homeZ = tag.getInteger("HomeZ");
        if (tag.hasKey("RoamDimension")) {
            entry.roamDimension = tag.getInteger("RoamDimension");
            entry.roamX = tag.getInteger("RoamX");
            entry.roamY = tag.getInteger("RoamY");
            entry.roamZ = tag.getInteger("RoamZ");
        } else {
            entry.roamDimension = entry.homeDimension;
            entry.roamX = entry.homeX;
            entry.roamY = entry.homeY + 1;
            entry.roamZ = entry.homeZ;
        }
        entry.wanderRadius = tag.hasKey("WanderRadius")
                ? tag.getInteger("WanderRadius")
                : ModConfig.petDefaultWanderRadius;
        entry.mode = PetBehaviorMode.fromOrdinal(tag.getInteger("Mode"));
        entry.teleportGeneration = tag.getInteger("TeleportGeneration");
        entry.tameOrder = tag.getLong("TameOrder");
        entry.pinned = tag.getBoolean("Pinned");
        entry.instilledLoyaltyOnly = tag.getBoolean("InstilledLoyaltyOnly");
        entry.knockedDown = tag.getBoolean("KnockedDown");
        entry.knockdownTimeoutUntil = tag.hasKey("KnockdownTimeoutUntil")
                ? tag.getLong("KnockdownTimeoutUntil")
                : Long.MIN_VALUE;
        entry.nameColor = tag.hasKey("NameColor") ? tag.getInteger("NameColor") : -1;
        if (entry.nameColor < -1 || entry.nameColor > 15) {
            entry.nameColor = -1;
        }
        entry.teleportCooldownUntil = tag.hasKey("TeleportCooldownUntil")
                ? tag.getLong("TeleportCooldownUntil")
                : Long.MIN_VALUE;
        if (tag.hasKey("EntitySnapshot", 10)) {
            entry.entitySnapshot = tag.getCompoundTag("EntitySnapshot");
        }
        return entry;
    }

    private static void writeUuid(NBTTagCompound tag, String prefix, UUID uuid) {
        if (uuid != null) {
            tag.setLong(prefix + "Most", uuid.getMostSignificantBits());
            tag.setLong(prefix + "Least", uuid.getLeastSignificantBits());
        }
    }

    private static UUID readUuid(NBTTagCompound tag, String prefix) {
        String most = prefix + "Most";
        String least = prefix + "Least";
        return tag.hasKey(most) && tag.hasKey(least)
                ? new UUID(tag.getLong(most), tag.getLong(least))
                : null;
    }
}
