package com.voidsrift.riftflux.mixin.late.smartmoving;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.tweaks.ladder.HangingVines;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockVine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.smart.moving.Orientation", remap = false)
public abstract class MixinOrientation_RiftFluxLadderContact {
    @Inject(method = "isLadder", at = @At("HEAD"), cancellable = true, remap = false)
    private static void riftflux$skipManagedLadder(Block block, CallbackInfoReturnable<Boolean> result) {
        // Smart Moving's identity check bypasses Block.isLadder. RiftFlux owns
        // player movement for these blocks when contact climbing is enabled.
        if ((block instanceof BlockLadder && ModConfig.enableHangingLadders && ModConfig.useVanillaHangingLadders
                && ModConfig.ladderContactClimbing)
                || (block instanceof BlockVine && HangingVines.usesContactClimbing())) {
            result.setReturnValue(false);
        }
    }
}
