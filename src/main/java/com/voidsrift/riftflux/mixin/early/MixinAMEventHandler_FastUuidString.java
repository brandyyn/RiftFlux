package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.FastUuidGenerator;
import java.util.UUID;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Removes UUID.toString()'s intermediate formatting allocations from Ars
 * Magica 2's accelerated-entity scan while preserving its String map keys.
 */
@Mixin(targets = "am2.AMEventHandler", remap = false)
public abstract class MixinAMEventHandler_FastUuidString {
    @Redirect(
            method = "onEntityLiving",
            at = @At(value = "INVOKE", target = "Ljava/util/UUID;toString()Ljava/lang/String;"),
            require = 0
    )
    private static String riftflux$fastUuidString(UUID uuid) {
        return FastUuidGenerator.format(uuid);
    }
}
