package com.voidsrift.riftflux.mixin.early.legendgear;

import com.voidsrift.riftflux.legendgear.client.StarryOverlayRenderer;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocks_StarryOverlay {
    @Unique
    private int riftflux$starryRenderDepth;
    @Unique
    private boolean riftflux$starryGeometryRendered;
    @Unique
    private double riftflux$starryMinX;
    @Unique
    private double riftflux$starryMinY;
    @Unique
    private double riftflux$starryMinZ;
    @Unique
    private double riftflux$starryMaxX;
    @Unique
    private double riftflux$starryMaxY;
    @Unique
    private double riftflux$starryMaxZ;
    @Unique
    private IIcon riftflux$previousWorldOverlayTexture;
    @Unique
    private boolean riftflux$forcedWorldOverlay;

    @Inject(method = "renderBlockByRenderType", at = @At("HEAD"))
    private void riftflux$beginStarryBlockRender(
            Block block,
            int x,
            int y,
            int z,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (this.riftflux$starryRenderDepth++ == 0) {
            this.riftflux$starryGeometryRendered = false;
            RenderBlocks renderer = (RenderBlocks) (Object) this;
            this.riftflux$previousWorldOverlayTexture = renderer.overrideBlockTexture;
            this.riftflux$forcedWorldOverlay = StarryOverlayRenderer.beginForcedWorldOverlay(renderer);
        }
    }

    @Inject(
            method = "renderBlockByRenderType",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/RenderBlocks;setRenderBoundsFromBlock(Lnet/minecraft/block/Block;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void riftflux$captureStarryBlockBounds(
            Block block,
            int x,
            int y,
            int z,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (this.riftflux$starryRenderDepth != 1) {
            return;
        }
        RenderBlocks renderer = (RenderBlocks) (Object) this;
        this.riftflux$starryMinX = renderer.renderMinX;
        this.riftflux$starryMinY = renderer.renderMinY;
        this.riftflux$starryMinZ = renderer.renderMinZ;
        this.riftflux$starryMaxX = renderer.renderMaxX;
        this.riftflux$starryMaxY = renderer.renderMaxY;
        this.riftflux$starryMaxZ = renderer.renderMaxZ;
    }

    @Inject(method = "renderStandardBlock", at = @At("RETURN"))
    private void riftflux$renderStarryCuboid(
            Block block,
            int x,
            int y,
            int z,
            CallbackInfoReturnable<Boolean> cir
    ) {
        RenderBlocks renderer = (RenderBlocks) (Object) this;
        if (StarryOverlayRenderer.isAutomaticOverlaySuppressed()) {
            // A custom ISBRH submits the overlay immediately after its
            // partial cuboid, while RenderBlocks still has those bounds.
            // Mark this geometry handled so the outer fallback cannot submit
            // a duplicate overlay with the final rail's bounds.
            this.riftflux$starryGeometryRendered = true;
            return;
        }
        if (this.riftflux$forcedWorldOverlay) renderer.clearOverrideBlockTexture();
        this.riftflux$starryGeometryRendered |=
                StarryOverlayRenderer.renderCuboid(renderer, block, x, y, z);
        if (this.riftflux$forcedWorldOverlay) StarryOverlayRenderer.beginForcedWorldOverlay(renderer);
    }

    @Inject(method = "renderCrossedSquares", at = @At("RETURN"))
    private void riftflux$renderStarryCrossed(
            Block block,
            int x,
            int y,
            int z,
            CallbackInfoReturnable<Boolean> cir
    ) {
        RenderBlocks renderer = (RenderBlocks) (Object) this;
        if (this.riftflux$forcedWorldOverlay) renderer.clearOverrideBlockTexture();
        this.riftflux$starryGeometryRendered |=
                StarryOverlayRenderer.renderCrossed(renderer, block, x, y, z);
        if (this.riftflux$forcedWorldOverlay) StarryOverlayRenderer.beginForcedWorldOverlay(renderer);
    }

    @Inject(method = "renderBlockByRenderType", at = @At("RETURN"))
    private void riftflux$finishStarryBlockRender(
            Block block,
            int x,
            int y,
            int z,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (--this.riftflux$starryRenderDepth != 0) {
            return;
        }
        RenderBlocks renderer = (RenderBlocks) (Object) this;
        if (this.riftflux$forcedWorldOverlay) {
            if (this.riftflux$previousWorldOverlayTexture == null) renderer.clearOverrideBlockTexture();
            else renderer.setOverrideBlockTexture(this.riftflux$previousWorldOverlayTexture);
            this.riftflux$forcedWorldOverlay = false;
        }
        if (this.riftflux$starryGeometryRendered) {
            StarryOverlayRenderer.endForcedWorldOverlay();
            return;
        }
        renderer.setRenderBounds(
                this.riftflux$starryMinX,
                this.riftflux$starryMinY,
                this.riftflux$starryMinZ,
                this.riftflux$starryMaxX,
                this.riftflux$starryMaxY,
                this.riftflux$starryMaxZ
        );
        StarryOverlayRenderer.renderCuboid(renderer, block, x, y, z);
        StarryOverlayRenderer.endForcedWorldOverlay();
    }
}
