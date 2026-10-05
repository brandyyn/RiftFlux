package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.waterbreath.SuffocationBreath;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Suffocation breath (suffocation breath config): a mob stuck inside a solid block holds its breath before vanilla's
 * per-tick in-wall damage applies, and the breath refills once it is out.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_SuffocationBreath {
    /** Ticks spent inside a block in a row; 0 when free. */
    @Unique
    private int riftflux$ticksInWall;

    /** Counts from vanilla's own once-per-tick in-wall check, so tracking the time costs no extra block lookups. */
    @Redirect(
            method = "onEntityUpdate()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;isEntityInsideOpaqueBlock()Z")
    )
    private boolean riftflux$countTicksInWall(EntityLivingBase self) {
        boolean inWall = self.isEntityInsideOpaqueBlock();
        riftflux$ticksInWall = inWall ? riftflux$ticksInWall + 1 : 0;
        return inWall;
    }

    @Inject(method = "attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z", at = @At("HEAD"), cancellable = true)
    private void riftflux$holdBreathInWall(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (source != DamageSource.inWall) {
            return;
        }
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        if (self instanceof net.minecraft.entity.boss.IBossDisplayData && com.voidsrift.riftflux.waterbreath.SuffocationConfig.bossesImmune
                || riftflux$ticksInWall <= SuffocationBreath.getBreathTicks(self)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
