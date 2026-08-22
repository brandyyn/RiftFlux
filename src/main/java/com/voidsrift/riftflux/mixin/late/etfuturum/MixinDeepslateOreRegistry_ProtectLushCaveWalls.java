package com.voidsrift.riftflux.mixin.late.etfuturum;

import com.voidsrift.riftflux.lushcaves.LushTreeCaveWorldGenerator;
import net.minecraft.block.Block;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keeps configured lush-cave wall decorations intact when Et Futurum processes a neighboring chunk later. */
@Pseudo
@Mixin(targets = "ganymedes01.etfuturum.api.DeepslateOreRegistry", remap = false)
public abstract class MixinDeepslateOreRegistry_ProtectLushCaveWalls {

    @Inject(method = "setBlockDeepslate", at = @At("HEAD"), cancellable = true, remap = false)
    private static void riftflux$protectLushCaveWallBlocks(
            Chunk chunk,
            int x,
            int y,
            int z,
            Block input,
            int inputMeta,
            CallbackInfoReturnable<Boolean> cir) {
        Block current = chunk.getBlock(x, y, z);
        if (LushTreeCaveWorldGenerator.isConfiguredWallBlock(current, chunk.getBlockMetadata(x, y, z))) {
            cir.setReturnValue(false);
        }
    }
}
