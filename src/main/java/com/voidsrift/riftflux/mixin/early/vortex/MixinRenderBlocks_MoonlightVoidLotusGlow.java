package com.voidsrift.riftflux.mixin.early.vortex;

import com.voidsrift.riftflux.util.RFBlockAccessWorldResolver;
import com.voidsrift.riftflux.util.RFTessellatorCompat;
import com.voidsrift.riftflux.vortex.hexxitgear.block.BlockMoonlightVoidLotus;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Renders the Moonlight Void Lotus texture as an emissive overlay at night.
 * This is deliberately a render-only pass: the flower does not add block light
 * to the world, matching the requested source-mod appearance.
 */
@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocks_MoonlightVoidLotusGlow {

    @Shadow
    public IBlockAccess blockAccess;

    @Inject(method = "renderCrossedSquares", at = @At("RETURN"))
    private void riftflux$renderMoonlightVoidLotusGlow(
            Block block,
            int x,
            int y,
            int z,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!(block instanceof BlockMoonlightVoidLotus) || this.blockAccess == null) {
            return;
        }

        World world = RFBlockAccessWorldResolver.resolve(this.blockAccess);
        if (world == null || world.isDaytime()) {
            return;
        }

        IIcon icon = block.getIcon(0, this.blockAccess.getBlockMetadata(x, y, z));
        if (icon == null) {
            return;
        }

        Tessellator tessellator = RFTessellatorCompat.current();
        tessellator.setBrightness(240);
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        ((RenderBlocks) (Object) this).drawCrossedSquares(icon, x, y, z, 1.0F);

        // Leave RenderBlocks in the same state vanilla expects for the next block.
        tessellator.setBrightness(block.getMixedBrightnessForBlock(this.blockAccess, x, y, z));
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
    }
}
