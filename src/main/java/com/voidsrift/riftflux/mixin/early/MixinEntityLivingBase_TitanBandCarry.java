package com.voidsrift.riftflux.mixin.early;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.nmccoy.legendgear.legacy.items.ItemTitanBand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Living entities interpolate normal server movement packets on the client.
 * A Titan Band passenger is positioned from its carrier by the same
 * updateRiderPosition hook used for TNT, so applying those packets would pull
 * it back toward the pre-pickup position.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_TitanBandCarry {

    @Shadow
    protected int newPosRotationIncrements;

    /**
     * Stop vanilla living-entity interpolation from applying a stale movement
     * packet. The carrier hook below still supplies the actual position; this
     * method only clears the interpolation counter and does not write a second
     * position during the tick.
     */
    @Inject(method = "onLivingUpdate()V", at = @At("HEAD"))
    private void riftflux$clearTitanBandInterpolation(CallbackInfo ci) {
        EntityLivingBase passenger = (EntityLivingBase) (Object) this;
        if (this.riftflux$isTitanBandPassenger(passenger)) {
            this.newPosRotationIncrements = 0;
        }
    }

    @Inject(
            method = "setPositionAndRotation2(DDDFFI)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void riftflux$ignoreTitanBandMovementPacket(
            double x,
            double y,
            double z,
            float yaw,
            float pitch,
            int increments,
            CallbackInfo ci
    ) {
        EntityLivingBase passenger = (EntityLivingBase) (Object) this;
        if (!this.riftflux$isTitanBandPassenger(passenger)) {
            return;
        }

        this.newPosRotationIncrements = 0;
        ci.cancel();
    }

    private boolean riftflux$isTitanBandPassenger(EntityLivingBase passenger) {
        return passenger.ridingEntity instanceof EntityPlayer
                && ItemTitanBand.isTitanBandPassenger(
                        (EntityPlayer) passenger.ridingEntity,
                        passenger
                );
    }
}
