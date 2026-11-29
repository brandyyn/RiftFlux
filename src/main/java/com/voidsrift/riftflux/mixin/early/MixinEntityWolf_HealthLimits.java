package com.voidsrift.riftflux.mixin.early;

import net.minecraft.entity.passive.EntityWolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EntityWolf.class)
public abstract class MixinEntityWolf_HealthLimits {
    @ModifyConstant(method = "interact", constant = @Constant(floatValue = 20.0F), require = 2)
    private float riftflux$useActualMaximumHealth(float vanillaHealth) {
        // Both the food healing threshold and successful taming heal must follow attribute modifiers.
        return ((EntityWolf) (Object) this).getMaxHealth();
    }
}
