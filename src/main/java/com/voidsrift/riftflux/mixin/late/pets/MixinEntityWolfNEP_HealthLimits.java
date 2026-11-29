package com.voidsrift.riftflux.mixin.late.pets;

import net.minecraft.entity.passive.EntityWolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "astrotibs.notenoughpets.entity.EntityWolfNEP", remap = false)
public abstract class MixinEntityWolfNEP_HealthLimits {
    @ModifyConstant(method = "func_70085_c", constant = @Constant(floatValue = 20.0F), require = 1)
    private float riftflux$healTamedWolfToActualMaximum(float vanillaHealth) {
        // NotEnoughPets overrides taming; its feeding path already checks getMaxHealth().
        return ((EntityWolf) (Object) this).getMaxHealth();
    }
}
