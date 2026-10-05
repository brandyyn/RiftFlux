package com.voidsrift.riftflux.mixin.late.buildcraft;

import java.util.Collection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * BuildCraft Compat's NEI handlers build a display entry for every recipe that passes isValid before checking whether
 * it involves the looked-up item. isValid only rejects null inputs, so a recipe whose ore dictionary input has no
 * items (an empty list) crashed NEI with an ArrayIndexOutOfBoundsException for any usage lookup. Such a recipe can
 * never be crafted, so an empty input is treated like a null one and the recipe is skipped.
 */
@Mixin(targets = "buildcraft.compat.nei.NEIIntegrationBC", remap = false)
public abstract class MixinNEIIntegrationBC_EmptyOreInputs {

    @ModifyVariable(method = "isValid", at = @At("STORE"), ordinal = 0)
    private static Object riftflux$rejectEmptyInput(Object input) {
        return input instanceof Collection && ((Collection<?>) input).isEmpty() ? null : input;
    }
}
