package com.voidsrift.riftflux.mixin.early.foxes;

import com.voidsrift.riftflux.foxes.EntityFox;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Vanilla only applies the killer's looting level when the killer is a player. A fox's looting (from its held
 * weapon or its intrinsic looting ability) applies to what it kills. Runs once per death.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_FoxLooting {
    @ModifyVariable(method = "onDeath", at = @At(value = "STORE", ordinal = 0), ordinal = 0)
    private int riftflux$foxLooting(int looting, DamageSource source) {
        return source != null && source.getEntity() instanceof EntityFox ? ((EntityFox) source.getEntity()).getLootingLevel() : looting;
    }
}
