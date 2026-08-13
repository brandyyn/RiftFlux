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
        entity.getEntityData().removeTag(ENTITY_DATA_TAG);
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
        if (entity.getEntityData().getBoolean(ENTITY_DATA_TAG)) {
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
        if (entity.getEntityData().hasKey(GLOW_COLOR_TAG, 3)) {
            return entity.getEntityData().getInteger(GLOW_COLOR_TAG);
        }
        return entity.worldObj != null && entity.worldObj.isRemote
                ? CLIENT_GHOST_COLORS.get(entity.getEntityId())
                : -1;
    }

    public static void setGlowColor(EntityLivingBase entity, int runeMetadata) {
        if (runeMetadata < 0) {
            entity.getEntityData().removeTag(GLOW_COLOR_TAG);
        } else {
            entity.getEntityData().setInteger(GLOW_COLOR_TAG, runeMetadata);
        }
    }

    public static void removeGhost(EntityLivingBase entity) {
        entity.getEntityData().removeTag(ENTITY_DATA_TAG);
        entity.getEntityData().removeTag(GLOW_COLOR_TAG);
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

    public static void clearClientTracking() {
        CLIENT_GHOST_ENTITY_IDS.clear();
        CLIENT_GHOST_COLORS.clear();
    }
}
