package com.voidsrift.riftflux.mixin.late.climatecontrol;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.cardinal.CardinalBiomesConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Climate Control only intervenes in world types it knows by name. Its first name comparison in ignore() is the
 * Biomes O' Plenty check (honouring alterBoPWorlds), so the CARDINAL world type answers it the same way.
 */
@Pseudo
@Mixin(targets = "climateControl.DimensionManager", remap = false)
public abstract class MixinDimensionManager_CardinalWorldType {
    @WrapOperation(method = "ignore", at = @At(value = "INVOKE",
            target = "Ljava/lang/String;equalsIgnoreCase(Ljava/lang/String;)Z", ordinal = 0), require = 1)
    private boolean riftflux$cardinalAsBiomesOPlenty(String worldTypeName, String bopName, Operation<Boolean> original) {
        return original.call(worldTypeName, bopName) || CardinalBiomesConfig.WORLD_TYPE_NAME.equalsIgnoreCase(worldTypeName);
    }
}
