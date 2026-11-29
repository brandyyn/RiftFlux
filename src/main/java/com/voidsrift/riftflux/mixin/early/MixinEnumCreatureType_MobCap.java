package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.EnumCreatureType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnumCreatureType.class)
public abstract class MixinEnumCreatureType_MobCap {
    /**
     * Identity comparisons rather than a switch: a switch on an enum reads a lookup table sized when it is first
     * used, and mods add creature types at runtime (EnumHelper), whose ordinals fall past the end of it.
     */
    @Inject(method = "getMaxNumberOfCreature", at = @At("HEAD"), cancellable = true)
    private void riftflux$configuredMobCap(CallbackInfoReturnable<Integer> cir) {
        EnumCreatureType type = (EnumCreatureType) (Object) this;
        if (type == EnumCreatureType.monster) {
            cir.setReturnValue(ModConfig.mobCapMonster);
        } else if (type == EnumCreatureType.creature) {
            cir.setReturnValue(ModConfig.mobCapCreature);
        } else if (type == EnumCreatureType.ambient) {
            cir.setReturnValue(ModConfig.mobCapAmbient);
        } else if (type == EnumCreatureType.waterCreature) {
            cir.setReturnValue(ModConfig.mobCapWaterCreature);
        }
    }
}
