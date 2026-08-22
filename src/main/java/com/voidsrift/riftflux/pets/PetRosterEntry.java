package com.voidsrift.riftflux.pets;

import com.voidsrift.riftflux.ModConfig;
import java.util.UUID;
import net.minecraft.nbt.NBTTagCompound;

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
    /** Minecraft chat-colour index (0-f), or -1 for normal pet-name colour. */
    public int nameColor = -1;
    public NBTTagCompound entitySnapshot = new NBTTagCompound();

    /** Runtime-only path request state; deliberately excluded from roster NBT. */
    public transient long lastPathRequestTick = Long.MIN_VALUE;
    public transient double lastPathTargetX;
    public transient double lastPathTargetY;
    public transient double lastPathTargetZ;
    public transient PetBehaviorMode lastPathMode;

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
        tag.setInteger("NameColor", this.nameColor);
        if (includeSnapshot && this.entitySnapshot != null) {
            tag.setTag("EntitySnapshot", this.entitySnapshot.copy());
        }
        return tag;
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
        entry.nameColor = tag.hasKey("NameColor") ? tag.getInteger("NameColor") : -1;
        if (entry.nameColor < -1 || entry.nameColor > 15) {
            entry.nameColor = -1;
        }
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
