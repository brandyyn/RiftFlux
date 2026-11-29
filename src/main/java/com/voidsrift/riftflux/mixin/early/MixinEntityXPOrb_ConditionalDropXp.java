package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.drops.ConditionalDrops;
import net.minecraft.entity.item.EntityXPOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Scales orbs created while a mob with a mode=xp multiplier is dying. Orbs loaded from saves use the
 * World-only constructor and keep their value. Registered only when a rule uses mode=xp.
 */
@Mixin(EntityXPOrb.class)
public abstract class MixinEntityXPOrb_ConditionalDropXp {
    @Inject(method = "<init>(Lnet/minecraft/world/World;DDDI)V", at = @At("RETURN"))
    private void riftflux$scaleDeathOrb(CallbackInfo ci) {
        EntityXPOrb orb = (EntityXPOrb) (Object) this;
        int scaled = ConditionalDrops.scaleNewOrb(orb.xpValue, orb.worldObj.rand);
        if (scaled != orb.xpValue) {
            orb.xpValue = scaled;
            if (scaled <= 0) {
                orb.setDead();
            }
        }
    }
}
