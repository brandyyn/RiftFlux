package com.voidsrift.riftflux.mixin.early.legendgear;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.voidsrift.riftflux.legendgear.client.ClientStarryBlockState;
import com.voidsrift.riftflux.legendgear.client.StarryOverlayRenderer;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocks_StarryOverlay {
    @Unique
    private int riftflux$starryRenderDepth;
    @Unique
    private boolean riftflux$starryGeometryRendered;
    @Unique
    private IIcon riftflux$previousWorldOverlayTexture;
    @Unique
    private boolean riftflux$forcedWorldOverlay;

    @ModifyVariable(method = "renderBlockByRenderType", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private Block riftflux$beginStarryBlockRender(Block block) {
        if (!ClientStarryBlockState.hasAnyBlocks() && this.riftflux$starryRenderDepth == 0) {
            return block;
        }
        RenderBlocks renderer = (RenderBlocks) (Object) this;
        boolean outer = this.riftflux$starryRenderDepth++ == 0;
        if (outer) {
            this.riftflux$starryGeometryRendered = false;
            this.riftflux$previousWorldOverlayTexture = renderer.overrideBlockTexture;
            this.riftflux$forcedWorldOverlay = StarryOverlayRenderer.beginForcedWorldOverlay(renderer);
        }
        return block;
    }

    @ModifyReturnValue(method = "renderBlockByRenderType", at = @At("RETURN"))
    private boolean riftflux$endStarryBlockRender(boolean original, Block block, int x, int y, int z) {
        if (this.riftflux$starryRenderDepth == 0) {
            return original;
        }
        if (--this.riftflux$starryRenderDepth == 0) {
            RenderBlocks renderer = (RenderBlocks) (Object) this;
            if (this.riftflux$forcedWorldOverlay) {
                if (this.riftflux$previousWorldOverlayTexture == null) renderer.clearOverrideBlockTexture();
                else renderer.setOverrideBlockTexture(this.riftflux$previousWorldOverlayTexture);
                this.riftflux$forcedWorldOverlay = false;
            }
            if (!this.riftflux$starryGeometryRendered) {
                renderer.setRenderBoundsFromBlock(block);
                StarryOverlayRenderer.renderCuboid(renderer, block, x, y, z);
            }
            StarryOverlayRenderer.endForcedWorldOverlay();
        }
        return original;
    }

    @ModifyReturnValue(method = "renderStandardBlock", at = @At("RETURN"))
    private boolean riftflux$renderStarryStandardBlock(boolean result, Block block, int x, int y, int z) {
        if (!ClientStarryBlockState.hasAnyBlocks()) {
            return result;
        }
        RenderBlocks renderer = (RenderBlocks) (Object) this;
        if (StarryOverlayRenderer.isAutomaticOverlaySuppressed()) {
            this.riftflux$starryGeometryRendered = true;
            return result;
        }
        if (this.riftflux$forcedWorldOverlay) renderer.clearOverrideBlockTexture();
        this.riftflux$starryGeometryRendered |=
                StarryOverlayRenderer.renderCuboid(renderer, block, x, y, z);
        if (this.riftflux$forcedWorldOverlay) StarryOverlayRenderer.beginForcedWorldOverlay(renderer);
        return result;
    }

    @ModifyReturnValue(method = "renderCrossedSquares", at = @At("RETURN"))
    private boolean riftflux$renderStarryCrossedSquares(boolean result, Block block, int x, int y, int z) {
        if (!ClientStarryBlockState.hasAnyBlocks()) {
            return result;
        }
        RenderBlocks renderer = (RenderBlocks) (Object) this;
        if (this.riftflux$forcedWorldOverlay) renderer.clearOverrideBlockTexture();
        this.riftflux$starryGeometryRendered |=
                StarryOverlayRenderer.renderCrossed(renderer, block, x, y, z);
        if (this.riftflux$forcedWorldOverlay) StarryOverlayRenderer.beginForcedWorldOverlay(renderer);
        return result;
    }
}
