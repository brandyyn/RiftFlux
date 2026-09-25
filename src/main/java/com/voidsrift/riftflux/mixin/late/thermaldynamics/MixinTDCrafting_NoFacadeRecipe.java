package com.voidsrift.riftflux.mixin.late.thermaldynamics;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Prevents Thermal Dynamics from registering its facade conversion recipe. */
@Mixin(targets = "cofh.thermaldynamics.util.crafting.TDCrafting", remap = false)
@Pseudo
public abstract class MixinTDCrafting_NoFacadeRecipe {

    @Redirect(
            method = "loadRecipes()V",
            at = @At(
                    value = "FIELD",
                    target = "Lcofh/thermaldynamics/util/crafting/TDCrafting;enableCoverRecipes:Z",
                    opcode = Opcodes.GETSTATIC,
                    remap = false
            ),
            remap = false
    )
    private static boolean riftflux$disableFacadeRecipe() {
        return false;
    }
}
