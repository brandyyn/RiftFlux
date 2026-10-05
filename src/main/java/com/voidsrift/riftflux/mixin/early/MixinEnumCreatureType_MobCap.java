package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.EnumCreatureType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnumCreatureType.class)
public abstract class MixinEnumCreatureType_MobCap {
    @Inject(method = "getMaxNumberOfCreature", at = @At("HEAD"), cancellable = true)
    private void riftflux$configuredMobCap(CallbackInfoReturnable<Integer> cir) {
        switch ((EnumCreatureType) (Object) this) {
            case monster:
                cir.setReturnValue(ModConfig.mobCapMonster);
                break;
            case creature:
                cir.setReturnValue(ModConfig.mobCapCreature);
                break;
            case ambient:
                cir.setReturnValue(ModConfig.mobCapAmbient);
                break;
            case waterCreature:
                cir.setReturnValue(ModConfig.mobCapWaterCreature);
                break;
            default:
                break;
        }
    }
}
