package com.voidsrift.riftflux.mixin.late.thermaldynamics;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Prevents Thermal Dynamics from constructing its facade creative tab when
 * RiftFlux disables facades. The tab must not be removed from the global
 * CreativeTabs array after construction because NEI iterates that array
 * without checking for null entries.
 */
@Mixin(targets = "cofh.thermaldynamics.ThermalDynamics", remap = false)
@Pseudo
public abstract class MixinThermalDynamics_NoFacadeCreativeTab {

    @Redirect(
            method = "configOptions()V",
            at = @At(
                    value = "FIELD",
                    target = "Lcofh/thermaldynamics/item/ItemCover;enableCreativeTab:Z",
                    opcode = Opcodes.GETSTATIC,
                    remap = false
            ),
            remap = false
    )
    private static boolean riftflux$disableFacadeCreativeTab() {
        return false;
    }
}
