package com.voidsrift.riftflux.mixin.early;

import net.minecraft.entity.passive.EntityWolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Vanilla raises a tamed wolf's tail by (0.55 - (20 - health) * 0.02) * pi, assuming 20 max health. Pet health
 * modifiers lift health above 20, which made the term grow past vertical. The tail now follows the share of the
 * wolf's actual max health: the vanilla pose at full health, the same low pose near death. Client only, like the
 * method itself.
 */
@Mixin(EntityWolf.class)
public abstract class MixinEntityWolf_TailHealthScale {
    @ModifyConstant(method = "getTailRotation", constant = @Constant(floatValue = 20.0F))
    private float riftflux$fullHealth(float vanillaMaxHealth) {
        return ((EntityWolf) (Object) this).getMaxHealth();
    }

    @ModifyConstant(method = "getTailRotation", constant = @Constant(floatValue = 0.02F))
    private float riftflux$perHealthDrop(float vanillaStep) {
        return vanillaStep * 20.0F / ((EntityWolf) (Object) this).getMaxHealth();
    }
}
