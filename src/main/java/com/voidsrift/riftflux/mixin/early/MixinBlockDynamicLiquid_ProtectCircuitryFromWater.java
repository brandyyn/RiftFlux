package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDynamicLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Water treats redstone parts as blocking, so it flows around them instead of washing them away. Reads the block
 * vanilla func_149807_p (is-flow-blocked) already fetched instead of a second world lookup, and only for answers
 * vanilla left unblocked. Registered only when ProtectCircuitryFromWater is enabled.
 */
@Mixin(BlockDynamicLiquid.class)
public abstract class MixinBlockDynamicLiquid_ProtectCircuitryFromWater {
    @ModifyReturnValue(method = "func_149807_p", at = @At("RETURN"))
    private boolean riftflux$protectCircuitryFromWater(boolean blocked, @Local Block block) {
        if (blocked || block == Blocks.air) return blocked;
        return riftflux$isProtectedCircuit(block) && ((Block) (Object) this).getMaterial() == Material.water;
    }

    private static boolean riftflux$isProtectedCircuit(Block block) {
        return block == Blocks.redstone_wire
                || block == Blocks.redstone_torch
                || block == Blocks.unlit_redstone_torch
                || block == Blocks.unpowered_repeater
                || block == Blocks.powered_repeater
                || block == Blocks.unpowered_comparator
                || block == Blocks.powered_comparator
                || block == Blocks.lever
                || block == Blocks.stone_button
                || block == Blocks.wooden_button
                || block == Blocks.stone_pressure_plate
                || block == Blocks.wooden_pressure_plate
                || block == Blocks.light_weighted_pressure_plate
                || block == Blocks.heavy_weighted_pressure_plate
                || block == Blocks.tripwire
                || block == Blocks.tripwire_hook
                || block == Blocks.rail
                || block == Blocks.golden_rail
                || block == Blocks.detector_rail
                || block == Blocks.activator_rail
                || block == Blocks.daylight_detector;
    }
}
