package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.init.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Match the brighter north/south shade on all horizontal vanilla pumpkin faces. */
@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocks_PumpkinBrightness {
    @ModifyExpressionValue(method = {
            "renderStandardBlockWithAmbientOcclusion",
            "renderStandardBlockWithAmbientOcclusionPartial",
            "renderStandardBlockWithColorMultiplier"
    }, at = @At(value = "CONSTANT", args = "floatValue=0.6"), require = 1)
    private float riftflux$brightPumpkinSides(float shade, Block block, int x, int y, int z,
                                            float red, float green, float blue) {
        // Preserve Angelica's flat shader shading when it has already replaced the shade.
        return shade == 0.6F && (block == Blocks.pumpkin || block == Blocks.lit_pumpkin) ? 0.8F : shade;
    }
}
