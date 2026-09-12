package com.voidsrift.riftflux.entity;

import java.util.List;

import com.voidsrift.riftflux.ModConfig;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

/**
 * Restores PushShove's stomp behavior through Forge's living events.
 *
 * Player pushing is injected directly into EntityPlayer's living update so the
 * expensive nearby-entity query runs once per player instead of once per
 * living entity. Keep stomping here because it is event-driven and only runs
 * when fall damage is actually applied.
 */
public final class PlayerPushShoveEvents {
    private static final double COLLISION_RADIUS = 0.20000000298023224D;
    private static final float STOMP_DAMAGE_MULTIPLIER = 3.0F;

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (!ModConfig.restorePlayerStomping
                || event == null
                || event.entityLiving == null
                || event.entityLiving.worldObj == null
                || event.source != DamageSource.fall) {
            return;
        }

        EntityLivingBase faller = event.entityLiving;
        List<EntityLivingBase> nearby = faller.worldObj.getEntitiesWithinAABB(
                EntityLivingBase.class,
                faller.boundingBox.expand(COLLISION_RADIUS, 0.0D, COLLISION_RADIUS));
        if (nearby == null || nearby.isEmpty()) {
            return;
        }

        boolean hitLivingEntity = false;
        for (EntityLivingBase other : nearby) {
            if (other != faller && !other.isDead) {
                hitLivingEntity = true;
                other.attackEntityFrom(
                        DamageSource.causeMobDamage(faller),
                        event.ammount * STOMP_DAMAGE_MULTIPLIER);
            }
        }

        if (hitLivingEntity) {
            event.setCanceled(true);
        }
    }
}
