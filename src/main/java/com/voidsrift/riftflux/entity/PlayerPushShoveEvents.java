package com.voidsrift.riftflux.entity;

import java.util.List;

import com.voidsrift.riftflux.ModConfig;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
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
    private static final String STOMP_DAMAGE_TYPE = "riftflux.stomp";

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (!ModConfig.playerStomping
                || event == null
                || event.entityLiving == null
                || event.entityLiving.worldObj == null
                || event.source != DamageSource.fall) {
            return;
        }

        EntityLivingBase faller = event.entityLiving;
        if (ModConfig.playerStompingOnlyPlayers && !(faller instanceof EntityPlayer)) {
            return;
        }

        boolean playerStomper = faller instanceof EntityPlayer;
        float stompDamageMultiplier = playerStomper
                ? ModConfig.playerStompingDamageMultiplier
                : ModConfig.mobStompingDamageMultiplier;
        float fallDamageMultiplier = playerStomper
                ? ModConfig.playerStompingFallDamageMultiplier
                : ModConfig.mobStompingFallDamageMultiplier;
        DamageSource stompDamageSource = playerStomper
                ? DamageSource.causeMobDamage(faller)
                : new EntityDamageSource(STOMP_DAMAGE_TYPE, faller);

        List<EntityLivingBase> nearby = faller.worldObj.getEntitiesWithinAABB(
                EntityLivingBase.class,
                faller.boundingBox.expand(COLLISION_RADIUS, 0.0D, COLLISION_RADIUS));
        if (nearby == null || nearby.isEmpty()) {
            return;
        }

        boolean hitLivingEntity = false;
        for (EntityLivingBase other : nearby) {
            // Not what the faller is carrying (a pet on its head, a Titan Band lift): it lands with the faller.
            if (other != faller && other != faller.riddenByEntity && !other.isDead) {
                hitLivingEntity = true;
                other.attackEntityFrom(
                        stompDamageSource,
                        event.ammount * stompDamageMultiplier);
            }
        }

        if (hitLivingEntity) {
            if (fallDamageMultiplier <= 0.0F) {
                event.setCanceled(true);
            } else {
                event.ammount *= fallDamageMultiplier;
            }
        }
    }
}
