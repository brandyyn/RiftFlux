package com.voidsrift.riftflux.mixin.late.etfuturum;

import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Skips Et Futurum ModEnchantments.onLivingUpdate's WeakHashMap.remove(entity) and
 * expungeStaleEntries() overhead on every server living-entity tick when prevMoveCache is empty.
 */
@Pseudo
@Mixin(targets = "ganymedes01.etfuturum.ModEnchantments", remap = false)
public abstract class MixinEtFuturumModEnchantments_FastEmptyCache {

    @Redirect(
            method = "onLivingUpdate(Lnet/minecraft/entity/EntityLivingBase;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Map;remove(Ljava/lang/Object;)Ljava/lang/Object;",
                    remap = false
            ),
            require = 1
    )
    private static Object riftflux$skipRemoveWhenEmpty(Map<?, ?> map, Object key) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        return map.remove(key);
    }
}
