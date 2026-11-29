package com.voidsrift.riftflux.pets;

import com.voidsrift.riftflux.net.MsgSyncGhostPet;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.common.network.NetworkRegistry;
import gravestone.config.GraveStoneConfig;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** Persistent server state and entity-ID client tracking for revived ghost pets. */
public final class GhostPetState {
    public static final String ENTITY_DATA_TAG = "RiftFluxGhostPet";
    public static final String GLOW_COLOR_TAG = "RiftFluxGhostPetGlowColor";
    private static final IntOpenHashSet CLIENT_GHOST_ENTITY_IDS = new IntOpenHashSet();
    private static final Int2IntOpenHashMap CLIENT_GHOST_COLORS = new Int2IntOpenHashMap();

    static {
        CLIENT_GHOST_COLORS.defaultReturnValue(-1);
    }

    private GhostPetState() {
    }

    public static void rollForRevival(EntityLivingBase entity, World world) {
        removeTag(entity, ENTITY_DATA_TAG);
        if (entity instanceof EntityVillager) {
            return;
        }
        double chance = GraveStoneConfig.ghostPetRevivalChance;
        if (chance > 0.0D && (chance >= 100.0D || world.rand.nextDouble() * 100.0D < chance)) {
            entity.getEntityData().setBoolean(ENTITY_DATA_TAG, true);
        }
    }

    public static boolean isGhost(EntityLivingBase entity) {
        if (entity == null) {
            return false;
        }
        // Peeked: checked for any rendered or dying mob, and most never have Forge data.
        NBTTagCompound data = PetRosterService.peekForgeData(entity);
        if (data != null && data.getBoolean(ENTITY_DATA_TAG)) {
            return true;
        }
        return entity.worldObj != null
                && entity.worldObj.isRemote
                && CLIENT_GHOST_ENTITY_IDS.contains(entity.getEntityId());
    }

    public static int getGlowColor(EntityLivingBase entity) {
        if (entity == null) {
            return -1;
        }
        NBTTagCompound data = PetRosterService.peekForgeData(entity);
        if (data != null && data.hasKey(GLOW_COLOR_TAG, 3)) {
            return data.getInteger(GLOW_COLOR_TAG);
        }
        return entity.worldObj != null && entity.worldObj.isRemote
                ? CLIENT_GHOST_COLORS.get(entity.getEntityId())
                : -1;
    }

    public static void setGlowColor(EntityLivingBase entity, int runeMetadata) {
        if (runeMetadata < 0) {
            removeTag(entity, GLOW_COLOR_TAG);
        } else {
            entity.getEntityData().setInteger(GLOW_COLOR_TAG, runeMetadata);
        }
    }

    public static void removeGhost(EntityLivingBase entity) {
        removeTag(entity, ENTITY_DATA_TAG);
        removeTag(entity, GLOW_COLOR_TAG);
    }

    /** Removes a tag without creating Forge data on an entity that has none. */
    private static void removeTag(EntityLivingBase entity, String tag) {
        NBTTagCompound data = PetRosterService.peekForgeData(entity);
        if (data != null) {
            data.removeTag(tag);
        }
    }

    public static void syncTo(EntityLivingBase entity, EntityPlayerMP player) {
        RFNetwork.CH.sendTo(new MsgSyncGhostPet(entity.getEntityId(), isGhost(entity), getGlowColor(entity)), player);
    }

    public static void syncAround(EntityLivingBase entity) {
        RFNetwork.CH.sendToAllAround(
                new MsgSyncGhostPet(entity.getEntityId(), isGhost(entity), getGlowColor(entity)),
                new NetworkRegistry.TargetPoint(
                        entity.dimension,
                        entity.posX,
                        entity.posY,
                        entity.posZ,
                        128.0D
                )
        );
    }

    public static void applyClientSync(int entityId, boolean ghost, int glowColor) {
        if (ghost) {
            CLIENT_GHOST_ENTITY_IDS.add(entityId);
            CLIENT_GHOST_COLORS.put(entityId, glowColor);
        } else {
            CLIENT_GHOST_ENTITY_IDS.remove(entityId);
            CLIENT_GHOST_COLORS.remove(entityId);
        }
    }

    /** Client: whether the entity with this id was last synced as a ghost (any entity, not only living ones). */
    public static boolean isClientGhost(int entityId) {
        return CLIENT_GHOST_ENTITY_IDS.contains(entityId);
    }

    /** Client: the glint rune colour last synced for this id, or -1. */
    public static int getClientGlowColor(int entityId) {
        return CLIENT_GHOST_COLORS.get(entityId);
    }

    public static void clearClientTracking() {
        CLIENT_GHOST_ENTITY_IDS.clear();
        CLIENT_GHOST_COLORS.clear();
    }
}
