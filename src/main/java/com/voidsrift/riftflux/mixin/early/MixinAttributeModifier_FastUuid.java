package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.FastUuidGenerator;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.UUID;

@Mixin(AttributeModifier.class)
public abstract class MixinAttributeModifier_FastUuid {
    @Redirect(
            method = "<init>",
            at = @At(value = "INVOKE", target = "Ljava/util/UUID;randomUUID()Ljava/util/UUID;"),
            require = 0
    )
    private static UUID riftflux$fastAttributeUuid() {
        return FastUuidGenerator.randomUuid();
    }
}
