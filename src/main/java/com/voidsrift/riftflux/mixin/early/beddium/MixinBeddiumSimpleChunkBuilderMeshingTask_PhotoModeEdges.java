package com.voidsrift.riftflux.mixin.early.beddium;

import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import com.voidsrift.riftflux.client.photomode.PhotoModeBlockRenderContext;
import com.voidsrift.riftflux.client.photomode.BeddiumPhotoModeAccess;
import org.embeddedt.embeddium.impl.render.chunk.RenderSection;
import org.embeddedt.embeddium.impl.render.chunk.RenderSectionManager;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.ventooth.beddium.api.task.SimpleChunkBuilderMeshingTask", remap = false)
public abstract class MixinBeddiumSimpleChunkBuilderMeshingTask_PhotoModeEdges {

    @Unique
    private boolean riftflux$startedPhotoModeBlockContext;

    @Unique
    private boolean riftflux$computedMissingHorizontalSectionSides;

    @Unique
    private int riftflux$missingHorizontalSectionSideMask;

    @Unique
    private boolean riftflux$computedRegionBounds;

    @Unique
    private int riftflux$regionMinX;

    @Unique
    private int riftflux$regionMaxX;

    @Unique
    private int riftflux$regionMinZ;

    @Unique
    private int riftflux$regionMaxZ;

    @Inject(method = "tryRenderBlock", at = @At("HEAD"), require = 0)
    private void riftflux$beginPhotoModeEdgeBlockContext(
            Tessellator tessellator,
            RenderBlocks renderer,
            int pass,
            Block block,
            int x,
            int y,
            int z,
            CallbackInfo ci
    ) {
        this.riftflux$startedPhotoModeBlockContext = false;
        if (this.riftflux$beginPhotoModeEdgeBlockContext(x, y, z)) {
            this.riftflux$startedPhotoModeBlockContext = true;
        }
    }

    @Inject(method = "tryRenderBlock", at = @At("RETURN"), require = 0)
    private void riftflux$endPhotoModeEdgeBlockContext(
            Tessellator tessellator,
            RenderBlocks renderer,
            int pass,
            Block block,
            int x,
            int y,
            int z,
            CallbackInfo ci
    ) {
        if (this.riftflux$startedPhotoModeBlockContext) {
            PhotoModeBlockRenderContext.end();
            this.riftflux$startedPhotoModeBlockContext = false;
        }
    }

    @Unique
    private boolean riftflux$beginPhotoModeEdgeBlockContext(int x, int y, int z) {
        try {
            if (!IsometricPhotoModeController.instance().isActive() || this.riftflux$isNetherWorld()) {
                return false;
            }

            int sideMask = this.riftflux$getForcedHorizontalSideMask(x, z);
            if (sideMask == 0) {
                return false;
            }

            PhotoModeBlockRenderContext.beginForcedSides(x, y, z, sideMask);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Unique
    private int riftflux$getForcedHorizontalSideMask(int x, int z) {
        if (!this.riftflux$ensureRegionBounds()) {
            return 0;
        }

        int sideMask = this.riftflux$getMissingHorizontalSectionSideMask();
        int forcedSideMask = 0;
        if ((sideMask & 1 << 4) != 0 && x == this.riftflux$regionMinX) {
            forcedSideMask |= 1 << 4;
        }
        if ((sideMask & 1 << 5) != 0 && x == this.riftflux$regionMaxX - 1) {
            forcedSideMask |= 1 << 5;
        }
        if ((sideMask & 1 << 2) != 0 && z == this.riftflux$regionMinZ) {
            forcedSideMask |= 1 << 2;
        }
        if ((sideMask & 1 << 3) != 0 && z == this.riftflux$regionMaxZ - 1) {
            forcedSideMask |= 1 << 3;
        }

        return forcedSideMask;
    }

    @Unique
    private int riftflux$getMissingHorizontalSectionSideMask() {
        if (!this.riftflux$computedMissingHorizontalSectionSides) {
            this.riftflux$missingHorizontalSectionSideMask = this.riftflux$computeMissingHorizontalSectionSideMask();
            this.riftflux$computedMissingHorizontalSectionSides = true;
        }

        return this.riftflux$missingHorizontalSectionSideMask;
    }

    @Unique
    private int riftflux$computeMissingHorizontalSectionSideMask() {
        RenderSection section = BeddiumPhotoModeAccess.section(this);
        RenderSectionManager manager = BeddiumPhotoModeAccess.manager();
        if (section == null || manager == null) return 0;
        RenderSectionLookupInvoker lookup = (RenderSectionLookupInvoker) manager;
        int x = section.getChunkX(), y = section.getChunkY(), z = section.getChunkZ();
        int mask = 0;
        if (lookup.riftflux$getRenderSection(x - 1, y, z) == null) mask |= 1 << 4;
        if (lookup.riftflux$getRenderSection(x + 1, y, z) == null) mask |= 1 << 5;
        if (lookup.riftflux$getRenderSection(x, y, z - 1) == null) mask |= 1 << 2;
        if (lookup.riftflux$getRenderSection(x, y, z + 1) == null) mask |= 1 << 3;
        return mask;
    }

    @Unique
    private boolean riftflux$ensureRegionBounds() {
        if (!this.riftflux$computedRegionBounds) {
            Object region = BeddiumPhotoModeAccess.region(this);
            this.riftflux$regionMinX = BeddiumPhotoModeAccess.bound(region, 4);
            this.riftflux$regionMaxX = BeddiumPhotoModeAccess.bound(region, 5);
            this.riftflux$regionMinZ = BeddiumPhotoModeAccess.bound(region, 2);
            this.riftflux$regionMaxZ = BeddiumPhotoModeAccess.bound(region, 3);
            this.riftflux$computedRegionBounds = true;
        }
        return this.riftflux$regionMaxX > this.riftflux$regionMinX && this.riftflux$regionMaxZ > this.riftflux$regionMinZ;
    }
    @Unique
    private boolean riftflux$isNetherWorld() {
        Minecraft minecraft = Minecraft.getMinecraft();
        World world = minecraft == null ? null : minecraft.theWorld;
        return world != null
                && world.provider != null
                && (world.provider.isHellWorld || world.provider.dimensionId == -1);
    }
}
