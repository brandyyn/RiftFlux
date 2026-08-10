package com.voidsrift.riftflux.pets;

import com.voidsrift.riftflux.net.MsgSyncGhostPet;
import com.voidsrift.riftflux.net.RFNetwork;
import gravestone.config.GraveStoneConfig;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

/** Persistent server state and entity-ID client tracking for revived ghost pets. */
public final class GhostPetState {
    public static final String ENTITY_DATA_TAG = "RiftFluxGhostPet";
    private static final IntOpenHashSet CLIENT_GHOST_ENTITY_IDS = new IntOpenHashSet();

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

    public static void syncTo(EntityLivingBase entity, EntityPlayerMP player) {
        RFNetwork.CH.sendTo(new MsgSyncGhostPet(entity.getEntityId(), isGhost(entity)), player);
    }

    public static void applyClientSync(int entityId, boolean ghost) {
        if (ghost) {
            CLIENT_GHOST_ENTITY_IDS.add(entityId);
        } else {
            CLIENT_GHOST_ENTITY_IDS.remove(entityId);
        }
    }

    public static void clearClientTracking() {
        CLIENT_GHOST_ENTITY_IDS.clear();
    }
}
