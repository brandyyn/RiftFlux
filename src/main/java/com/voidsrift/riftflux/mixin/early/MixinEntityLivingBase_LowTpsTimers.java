package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.LowTpsCompensator;
import com.voidsrift.riftflux.mixin.accessor.PotionEffectAccessor;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_LowTpsTimers {
    @Inject(
            method = "onEntityUpdate()V",
            at = @At("RETURN")
    )
    private void riftflux$compensatePotionTimers(CallbackInfo ci) {
        EntityLivingBase entity = (EntityLivingBase) (Object) this;
        if (!ModConfig.lowTpsPotionTimers || entity.worldObj.isRemote) {
            return;
        }

        int extra = LowTpsCompensator.extraTicks();
        if (extra <= 0) {
            return;
        }

        IntArrayList expiredPotionIds = null;
        for (Object value : entity.getActivePotionEffects()) {
            PotionEffect effect = (PotionEffect) value;
            PotionEffectAccessor accessor = (PotionEffectAccessor) (Object) effect;
            for (int i = 0; i < extra && effect.getDuration() > 0; i++) {
                // Advance duration only. Do not run Potion.performEffect again.
                accessor.riftflux$decrementDuration();
            }
            if (effect.getDuration() <= 0) {
                if (expiredPotionIds == null) {
                    expiredPotionIds = new IntArrayList();
                }
                expiredPotionIds.add(effect.getPotionID());
            }
        }

        if (expiredPotionIds != null) {
            for (int i = 0; i < expiredPotionIds.size(); i++) {
                entity.removePotionEffect(expiredPotionIds.getInt(i));
            }
        }
    }
}
