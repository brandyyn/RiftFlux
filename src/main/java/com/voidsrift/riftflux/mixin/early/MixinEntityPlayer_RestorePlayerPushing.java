package com.voidsrift.riftflux.mixin.early;

import java.util.List;

import com.voidsrift.riftflux.ModConfig;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restores PushShove's player-pushing path with one typed lookup per player.
 * The entity on the left side of applyEntityCollision must be the mob, just
 * like in PushShove, so the mob's collision reduction is used.
 */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_RestorePlayerPushing {
    private static final double COLLISION_RADIUS = 0.20000000298023224D;

    @Inject(method = "onLivingUpdate()V", at = @At("TAIL"))
    private void riftflux$restorePlayerPushing(CallbackInfo ci) {
        if (!ModConfig.restoreEntityPushingPlayer) {
            return;
        }

        EntityPlayer player = (EntityPlayer) (Object) this;
        if (player.isDead) {
            return;
        }

        List<EntityLivingBase> nearby = player.worldObj.getEntitiesWithinAABB(
                EntityLivingBase.class,
                player.boundingBox.expand(COLLISION_RADIUS, 0.0D, COLLISION_RADIUS));
        if (nearby == null || nearby.isEmpty()) {
            return;
        }

        for (EntityLivingBase other : nearby) {
            if (other != player && !other.isDead) {
                // Same direction as PushShove: the nearby entity pushes the
                // player, rather than the player pushing the nearby entity.
                other.applyEntityCollision(player);
            }
        }
    }
}
