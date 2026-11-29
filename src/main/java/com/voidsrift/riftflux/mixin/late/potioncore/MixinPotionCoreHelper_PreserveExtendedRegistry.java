package com.voidsrift.riftflux.mixin.late.potioncore;

import net.minecraft.potion.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.tmtravlr.potioncore.PotionCoreHelper", remap = false)
public abstract class MixinPotionCoreHelper_PreserveExtendedRegistry {
    @Inject(method = "increasePotionTypesSize()V", at = @At("HEAD"), cancellable = true)
    private static void riftflux$onlyGrowPotionRegistry(CallbackInfo ci) {
        // Potion Core unconditionally replaces the registry with 256 entries,
        // truncating EndlessIDs' table and discarding any registered high IDs.
        // Its extension is needed only when the live table is smaller than 256.
        if (Potion.potionTypes.length >= 256) {
            ci.cancel();
        }
    }
}
