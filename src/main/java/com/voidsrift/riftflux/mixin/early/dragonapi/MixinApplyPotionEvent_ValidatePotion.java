package com.voidsrift.riftflux.mixin.early.dragonapi;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps DragonAPI's potion event hook from dereferencing an independently
 * unresolved effect.  Extended IDs are repaired while reading PotionEffect
 * NBT by MixinPotionEffect_ReadExtendedIds, so valid effects still reach the
 * event unchanged.
 *
 * DragonAPI's add-potion patch treats a null result from ApplyPotionEvent.fire as
 * a cancelled effect.  This remains only as the boundary for stale or truncated
 * IDs that cannot be resolved by the registry after deserialization.
 */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Event.ApplyPotionEvent", remap = false)
public abstract class MixinApplyPotionEvent_ValidatePotion {

    @Inject(method = "fire", at = @At("HEAD"), cancellable = true, require = 0)
    private static void riftflux$rejectUnresolvablePotion(
            EntityLivingBase entity,
            PotionEffect effect,
            CallbackInfoReturnable<PotionEffect> cir
    ) {
        if (effect == null) {
            cir.setReturnValue(null);
            return;
        }

        int potionId = effect.getPotionID();
        Potion[] potionTypes = Potion.potionTypes;
        if (potionId < 0 || potionId >= potionTypes.length || potionTypes[potionId] == null) {
            cir.setReturnValue(null);
        }
    }
}
