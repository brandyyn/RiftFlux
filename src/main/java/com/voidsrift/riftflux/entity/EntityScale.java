package com.voidsrift.riftflux.entity;

import com.voidsrift.riftflux.morecreeps.util.ICreepsScalable;
import com.voidsrift.riftflux.net.MsgEntityScale;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Size scale of living entities, shared by the shrink/grow rays and mob sizes. The scale lives on every
 * {@code EntityLivingBase} ({@code MixinEntityLivingBase_CreepsScale}): it scales the hitbox, is saved with the
 * entity and drawn by {@code MixinRendererLivingEntity_CreepsScale}. This class sends it to clients.
 */
public final class EntityScale {
    private static final double SYNC_RANGE = 160.0D;

    private EntityScale() {
    }

    public static float get(Entity entity) {
        return entity instanceof ICreepsScalable ? ((ICreepsScalable) entity).riftflux$getCreepsScale() : 1.0F;
    }

    /** Server side: sets the scale and sends it to nearby players when the entity is already in the world. */
    public static void set(Entity entity, float scale) {
        if (!(entity instanceof ICreepsScalable)) {
            return;
        }
        ((ICreepsScalable) entity).riftflux$setCreepsScale(scale);
        if (RFNetwork.CH != null && entity.worldObj != null && !entity.worldObj.isRemote
                && entity.worldObj.getEntityByID(entity.getEntityId()) == entity) {
            RFNetwork.CH.sendToAllAround(new MsgEntityScale(entity.getEntityId(), scale),
                    new NetworkRegistry.TargetPoint(entity.dimension, entity.posX, entity.posY, entity.posZ, SYNC_RANGE));
        }
    }

    /** Sends a resized entity's scale to a player who starts tracking it. */
    public static void syncTo(Entity entity, EntityPlayerMP player) {
        float scale = get(entity);
        if (scale != 1.0F && RFNetwork.CH != null) {
            RFNetwork.CH.sendTo(new MsgEntityScale(entity.getEntityId(), scale), player);
        }
    }

    /** Registered on the Forge bus at start-up. */
    public static final class Events {
        @SubscribeEvent
        public void onStartTracking(PlayerEvent.StartTracking event) {
            if (event.entityPlayer instanceof EntityPlayerMP) {
                syncTo(event.target, (EntityPlayerMP) event.entityPlayer);
            }
        }
    }
}
