package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.waterbreath.PlayerAirConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Player air (player air config): configurable underwater drain and a gradual refill out of water instead of vanilla's
 * instant {@code setAir(300)}. Only registered when enabled. Other mobs keep vanilla behaviour, since water mobs cache
 * their air around this method.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_PlayerAir {
    @Shadow
    protected abstract int decreaseAirSupply(int air);

    @Redirect(method = "onEntityUpdate()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;decreaseAirSupply(I)I"))
    private int riftflux$drainAir(EntityLivingBase self, int air) {
        if (!(self instanceof EntityPlayer)) {
            return decreaseAirSupply(air);
        }
        int result = air;
        for (int steps = PlayerAirConfig.stepsForTick(self.ticksExisted, PlayerAirConfig.drainRate); steps > 0; steps--) {
            result = decreaseAirSupply(result);
        }
        // Vanilla drowns only when air equals exactly -20; never step past it.
        return air > -20 ? Math.max(result, -20) : result;
    }

    @Redirect(method = "onEntityUpdate()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;setAir(I)V"))
    private void riftflux$refillAir(EntityLivingBase self, int air) {
        // The out-of-water branch is vanilla's only setAir(300); the drain branch can pass 300 only when already full.
        if (air == 300 && self instanceof EntityPlayer) {
            int current = self.getAir();
            if (current >= 300) {
                return;
            }
            air = Math.min(300, Math.max(current, 0)
                    + PlayerAirConfig.stepsForTick(self.ticksExisted, PlayerAirConfig.refillRate));
        }
        self.setAir(air);
    }
}
