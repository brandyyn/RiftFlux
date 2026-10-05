package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.enemies.EnemyScaling;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Enemy defense multiplier and mob armor cap, applied to the armor value a mob's damage reduction uses.
 * getTotalArmorValue is each mob's own total (worn armor plus innate armor such as a zombie's +2, or a modded mob's
 * override), so every source is covered. Players use Forge's calculation instead (MixinArmorProperties_ArmorCap).
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_EnemyArmor {
    @Redirect(
            method = "applyArmorCalculations(Lnet/minecraft/util/DamageSource;F)F",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;getTotalArmorValue()I")
    )
    private int riftflux$multiplyEnemyArmor(EntityLivingBase self) {
        return EnemyScaling.getArmorValue(self, self.getTotalArmorValue());
    }
}
