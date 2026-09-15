package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.earthworks.EarthworksBlockTypes;
import net.minecraft.block.Block;
import net.minecraft.block.BlockWall;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocks_EarthworksWall {
    @Shadow public IBlockAccess blockAccess;
    @Shadow public boolean renderAllFaces;
    @Shadow public boolean enableAO;

    @Shadow public abstract void setRenderBounds(double minX, double minY, double minZ,
                                                  double maxX, double maxY, double maxZ);

    @Shadow public abstract boolean renderStandardBlock(Block block, int x, int y, int z);
    @Shadow public abstract IIcon getBlockIconFromSideAndMetadata(Block block, int side, int metadata);

    @Shadow public double renderMinX;
    @Shadow public double renderMinY;
    @Shadow public double renderMinZ;
    @Shadow public double renderMaxX;
    @Shadow public double renderMaxY;
    @Shadow public double renderMaxZ;

    @Shadow public abstract void renderFaceYNeg(Block block, double x, double y, double z, IIcon icon);
    @Shadow public abstract void renderFaceYPos(Block block, double x, double y, double z, IIcon icon);
    @Shadow public abstract void renderFaceZNeg(Block block, double x, double y, double z, IIcon icon);
    @Shadow public abstract void renderFaceZPos(Block block, double x, double y, double z, IIcon icon);
    @Shadow public abstract void renderFaceXNeg(Block block, double x, double y, double z, IIcon icon);
    @Shadow public abstract void renderFaceXPos(Block block, double x, double y, double z, IIcon icon);
    @Shadow public abstract boolean hasOverrideBlockTexture();

    @Shadow public int uvRotateEast;
    @Shadow public int uvRotateWest;
    @Shadow public int uvRotateSouth;
    @Shadow public int uvRotateNorth;
    @Shadow public int uvRotateTop;
    @Shadow public int uvRotateBottom;

    private int riftflux$oldUVRotateEast;
    private int riftflux$oldUVRotateWest;
    private int riftflux$oldUVRotateSouth;
    private int riftflux$oldUVRotateNorth;
    private int riftflux$oldUVRotateTop;
    private int riftflux$oldUVRotateBottom;
    private boolean riftflux$patternUVActive;

    private static final double RIFTFLUX_TIMBER_CAP_OFFSET = 0.0005D;

    @Inject(method = "renderStandardBlock", at = @At("HEAD"))
    private void riftflux$prepareEarthworksPattern(Block block, int x, int y, int z,
                                                     CallbackInfoReturnable<Boolean> cir) {
        if (!(block instanceof EarthworksBlockTypes.PatternBlock)) {
            return;
        }

        EarthworksBlockTypes.PatternBlock pattern = (EarthworksBlockTypes.PatternBlock) block;
        this.riftflux$oldUVRotateEast = this.uvRotateEast;
        this.riftflux$oldUVRotateWest = this.uvRotateWest;
        this.riftflux$oldUVRotateSouth = this.uvRotateSouth;
        this.riftflux$oldUVRotateNorth = this.uvRotateNorth;
        this.riftflux$oldUVRotateTop = this.uvRotateTop;
        this.riftflux$oldUVRotateBottom = this.uvRotateBottom;

        int metadata = this.blockAccess.getBlockMetadata(x, y, z);
        this.uvRotateEast = pattern.getTextureRotation(2, metadata);
        this.uvRotateWest = pattern.getTextureRotation(3, metadata);
        this.uvRotateNorth = pattern.getTextureRotation(4, metadata);
        this.uvRotateSouth = pattern.getTextureRotation(5, metadata);
        this.uvRotateTop = pattern.getModelRotation(metadata);
        this.uvRotateBottom = pattern.getModelRotation(metadata);
        this.riftflux$patternUVActive = true;
    }

    @Inject(method = "renderStandardBlock", at = @At("RETURN"))
    private void riftflux$restoreEarthworksPattern(Block block, int x, int y, int z,
                                                     CallbackInfoReturnable<Boolean> cir) {
        if (!this.riftflux$patternUVActive) {
            return;
        }
        this.uvRotateEast = this.riftflux$oldUVRotateEast;
        this.uvRotateWest = this.riftflux$oldUVRotateWest;
        this.uvRotateSouth = this.riftflux$oldUVRotateSouth;
        this.uvRotateNorth = this.riftflux$oldUVRotateNorth;
        this.uvRotateTop = this.riftflux$oldUVRotateTop;
        this.uvRotateBottom = this.riftflux$oldUVRotateBottom;
        this.riftflux$patternUVActive = false;
    }

    @Inject(method = "renderStandardBlock", at = @At("RETURN"))
    private void riftflux$renderEarthworksTimberCapEdges(Block block, int x, int y, int z,
                                                          CallbackInfoReturnable<Boolean> cir) {
        if (!(block instanceof EarthworksBlockTypes.RotatedBlock)
                || !cir.getReturnValue()
                || this.blockAccess == null
                || this.hasOverrideBlockTexture()) {
            return;
        }

        EarthworksBlockTypes.RotatedBlock timber = (EarthworksBlockTypes.RotatedBlock) block;
        if (!timber.usesLiveTexture() || timber.getLiveSideIcon() == null) {
            return;
        }

        this.riftflux$renderTimberCapEdges(
                timber, x, y, z, this.blockAccess.getBlockMetadata(x, y, z), false);
    }

    @Inject(method = "renderBlockAsItem", at = @At("HEAD"))
    private void riftflux$prepareEarthworksPatternItem(Block block, int metadata, float brightness,
                                                         CallbackInfo ci) {
        if (!(block instanceof EarthworksBlockTypes.PatternBlock)) {
            return;
        }

        EarthworksBlockTypes.PatternBlock pattern = (EarthworksBlockTypes.PatternBlock) block;
        this.riftflux$oldUVRotateEast = this.uvRotateEast;
        this.riftflux$oldUVRotateWest = this.uvRotateWest;
        this.riftflux$oldUVRotateSouth = this.uvRotateSouth;
        this.riftflux$oldUVRotateNorth = this.uvRotateNorth;
        this.riftflux$oldUVRotateTop = this.uvRotateTop;
        this.riftflux$oldUVRotateBottom = this.uvRotateBottom;
        this.uvRotateEast = pattern.getTextureRotation(2, metadata);
        this.uvRotateWest = pattern.getTextureRotation(3, metadata);
        this.uvRotateNorth = pattern.getTextureRotation(4, metadata);
        this.uvRotateSouth = pattern.getTextureRotation(5, metadata);
        this.uvRotateTop = pattern.getModelRotation(metadata);
        this.uvRotateBottom = pattern.getModelRotation(metadata);
        this.riftflux$patternUVActive = true;
    }

    @Inject(method = "renderBlockAsItem", at = @At("RETURN"))
    private void riftflux$restoreEarthworksPatternItem(Block block, int metadata, float brightness,
                                                         CallbackInfo ci) {
        if (!this.riftflux$patternUVActive) {
            return;
        }
        this.uvRotateEast = this.riftflux$oldUVRotateEast;
        this.uvRotateWest = this.riftflux$oldUVRotateWest;
        this.uvRotateSouth = this.riftflux$oldUVRotateSouth;
        this.uvRotateNorth = this.riftflux$oldUVRotateNorth;
        this.uvRotateTop = this.riftflux$oldUVRotateTop;
        this.uvRotateBottom = this.riftflux$oldUVRotateBottom;
        this.riftflux$patternUVActive = false;
    }

    @Inject(method = "renderBlockAsItem", at = @At("RETURN"))
    private void riftflux$renderEarthworksTimberCapEdgesItem(Block block, int metadata, float brightness,
                                                               CallbackInfo ci) {
        if (!(block instanceof EarthworksBlockTypes.RotatedBlock)
                || this.hasOverrideBlockTexture()) {
            return;
        }

        EarthworksBlockTypes.RotatedBlock timber = (EarthworksBlockTypes.RotatedBlock) block;
        if (!timber.usesLiveTexture() || timber.getLiveSideIcon() == null) {
            return;
        }

        int oldUVRotateEast = this.uvRotateEast;
        int oldUVRotateWest = this.uvRotateWest;
        int oldUVRotateSouth = this.uvRotateSouth;
        int oldUVRotateNorth = this.uvRotateNorth;
        int oldUVRotateTop = this.uvRotateTop;
        int oldUVRotateBottom = this.uvRotateBottom;
        boolean oldEnableAO = this.enableAO;
        try {
            this.uvRotateEast = 0;
            this.uvRotateWest = 0;
            this.uvRotateSouth = 0;
            this.uvRotateNorth = 0;
            this.uvRotateTop = 0;
            this.uvRotateBottom = 0;
            this.enableAO = false;
            this.setRenderBounds(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
            Tessellator.instance.startDrawingQuads();
            this.riftflux$renderTimberCapEdges(
                    timber, 0, 0, 0, metadata, true);
            Tessellator.instance.draw();
        } finally {
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
            this.enableAO = oldEnableAO;
            this.uvRotateEast = oldUVRotateEast;
            this.uvRotateWest = oldUVRotateWest;
            this.uvRotateSouth = oldUVRotateSouth;
            this.uvRotateNorth = oldUVRotateNorth;
            this.uvRotateTop = oldUVRotateTop;
            this.uvRotateBottom = oldUVRotateBottom;
            this.setRenderBounds(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
        }
    }

    @Inject(method = "renderBlockWall", at = @At("HEAD"), cancellable = true)
    private void riftflux$renderEarthworksWall(BlockWall block, int x, int y, int z,
                                                CallbackInfoReturnable<Boolean> cir) {
        if (!(block instanceof EarthworksBlockTypes.WallBlock)) {
            return;
        }

        EarthworksBlockTypes.WallBlock wall = (EarthworksBlockTypes.WallBlock) block;
        boolean west = wall.canConnectWallTo(this.blockAccess, x - 1, y, z);
        boolean east = wall.canConnectWallTo(this.blockAccess, x + 1, y, z);
        boolean north = wall.canConnectWallTo(this.blockAccess, x, y, z - 1);
        boolean south = wall.canConnectWallTo(this.blockAccess, x, y, z + 1);
        boolean straightNorthSouth = north && south && !west && !east;
        boolean straightEastWest = west && east && !north && !south;
        boolean rendered = false;

        if ((straightNorthSouth || straightEastWest)
                && this.blockAccess.isAirBlock(x, y + 1, z)) {
            if (straightNorthSouth) {
                rendered = this.riftflux$renderWorldPart(
                        wall, block, x, y, z, false,
                        0.3125D, 0.0D, 0.0D, 0.6875D, 0.875D, 1.0D);
            } else {
                rendered = this.riftflux$renderWorldPart(
                        wall, block, x, y, z, false,
                        0.0D, 0.0D, 0.3125D, 1.0D, 0.875D, 0.6875D);
            }
        } else {
            rendered = this.riftflux$renderWorldPart(
                    wall, block, x, y, z, true,
                    0.25D, 0.0D, 0.25D, 0.75D, 1.0D, 0.75D);

            if (west) {
                rendered |= this.riftflux$renderWorldPart(
                        wall, block, x, y, z, false,
                        0.0D, 0.0D, 0.3125D, 0.5D, 0.875D, 0.6875D);
            }
            if (east) {
                rendered |= this.riftflux$renderWorldPart(
                        wall, block, x, y, z, false,
                        0.5D, 0.0D, 0.3125D, 1.0D, 0.875D, 0.6875D);
            }
            if (north) {
                rendered |= this.riftflux$renderWorldPart(
                        wall, block, x, y, z, false,
                        0.3125D, 0.0D, 0.0D, 0.6875D, 0.875D, 0.5D);
            }
            if (south) {
                rendered |= this.riftflux$renderWorldPart(
                        wall, block, x, y, z, false,
                        0.3125D, 0.0D, 0.5D, 0.6875D, 0.875D, 1.0D);
            }
        }

        wall.setBlockBoundsBasedOnState(this.blockAccess, x, y, z);
        cir.setReturnValue(true);
    }

    @Inject(method = "renderBlockAsItem", at = @At("HEAD"), cancellable = true)
    private void riftflux$renderEarthworksWallItem(Block block, int metadata, float brightness, CallbackInfo ci) {
        if (!(block instanceof EarthworksBlockTypes.WallBlock)) {
            return;
        }

        EarthworksBlockTypes.WallBlock wall = (EarthworksBlockTypes.WallBlock) block;
        GL11.glColor4f(brightness, brightness, brightness, 1.0F);
        try {
            this.setRenderBounds(0.25D, 0.0D, 0.25D, 0.75D, 1.0D, 0.75D);
            this.riftflux$renderInventoryPart(wall, block, metadata, true);

            this.setRenderBounds(0.3125D, 0.0D, 0.0D, 0.6875D, 0.8125D, 1.0D);
            this.riftflux$renderInventoryPart(wall, block, metadata, false);
        } finally {
            wall.endRender();
            this.setRenderBounds(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
        ci.cancel();
    }

    private boolean riftflux$renderWorldPart(EarthworksBlockTypes.WallBlock wall, Block block,
                                              int x, int y, int z, boolean post,
                                              double minX, double minY, double minZ,
                                              double maxX, double maxY, double maxZ) {
        int oldUVRotateEast = this.uvRotateEast;
        int oldUVRotateWest = this.uvRotateWest;
        int oldUVRotateSouth = this.uvRotateSouth;
        int oldUVRotateNorth = this.uvRotateNorth;
        int oldUVRotateTop = this.uvRotateTop;
        int oldUVRotateBottom = this.uvRotateBottom;
        if (post) {
            wall.beginPostRender();
        } else {
            wall.beginSideRender();
        }
        try {
            this.uvRotateEast = 0;
            this.uvRotateWest = 0;
            this.uvRotateSouth = 0;
            this.uvRotateNorth = 0;
            this.uvRotateTop = 0;
            this.uvRotateBottom = 0;
            this.setRenderBounds(minX, minY, minZ, maxX, maxY, maxZ);
            boolean rendered = this.renderStandardBlock(block, x, y, z);
            if (rendered && wall.hasTimberLogTexture()) {
                this.riftflux$renderWallCapEdges(
                        wall, block, x, y, z, minX, minY, minZ, maxX, maxY, maxZ);
            }
            return rendered;
        } finally {
            this.uvRotateEast = oldUVRotateEast;
            this.uvRotateWest = oldUVRotateWest;
            this.uvRotateSouth = oldUVRotateSouth;
            this.uvRotateNorth = oldUVRotateNorth;
            this.uvRotateTop = oldUVRotateTop;
            this.uvRotateBottom = oldUVRotateBottom;
            wall.endRender();
        }
    }

    private void riftflux$renderInventoryPart(EarthworksBlockTypes.WallBlock wall, Block block,
                                               int metadata, boolean post) {
        Tessellator tessellator = Tessellator.instance;
        int oldUVRotateEast = this.uvRotateEast;
        int oldUVRotateWest = this.uvRotateWest;
        int oldUVRotateSouth = this.uvRotateSouth;
        int oldUVRotateNorth = this.uvRotateNorth;
        int oldUVRotateTop = this.uvRotateTop;
        int oldUVRotateBottom = this.uvRotateBottom;
        if (post) {
            wall.beginItemPostRender();
        } else {
            wall.beginItemSideRender();
        }
        try {
            this.uvRotateEast = 0;
            this.uvRotateWest = 0;
            this.uvRotateSouth = 0;
            this.uvRotateNorth = 0;
            this.uvRotateTop = 0;
            this.uvRotateBottom = 0;
            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        } finally {
            try {
                this.riftflux$renderInventoryFace(block, this.getBlockIconFromSideAndMetadata(block, 0, metadata), 0, tessellator);
                this.riftflux$renderInventoryFace(block, this.getBlockIconFromSideAndMetadata(block, 1, metadata), 1, tessellator);
                this.riftflux$renderInventoryFace(block, this.getBlockIconFromSideAndMetadata(block, 2, metadata), 2, tessellator);
                this.riftflux$renderInventoryFace(block, this.getBlockIconFromSideAndMetadata(block, 3, metadata), 3, tessellator);
                this.riftflux$renderInventoryFace(block, this.getBlockIconFromSideAndMetadata(block, 4, metadata), 4, tessellator);
                this.riftflux$renderInventoryFace(block, this.getBlockIconFromSideAndMetadata(block, 5, metadata), 5, tessellator);
                if (wall.hasTimberLogTexture()) {
                    this.riftflux$renderInventoryWallCapEdges(wall, block);
                }
            } finally {
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                this.uvRotateEast = oldUVRotateEast;
                this.uvRotateWest = oldUVRotateWest;
                this.uvRotateSouth = oldUVRotateSouth;
                this.uvRotateNorth = oldUVRotateNorth;
                this.uvRotateTop = oldUVRotateTop;
                this.uvRotateBottom = oldUVRotateBottom;
                wall.endRender();
            }
        }
    }

    private void riftflux$renderTimberCapEdges(EarthworksBlockTypes.RotatedBlock timber,
                                                int x, int y, int z, int metadata,
                                                boolean itemRendering) {
        IIcon icon = timber.getLiveSideIcon();
        if (icon == null) {
            return;
        }

        double oldMinX = this.renderMinX;
        double oldMinY = this.renderMinY;
        double oldMinZ = this.renderMinZ;
        double oldMaxX = this.renderMaxX;
        double oldMaxY = this.renderMaxY;
        double oldMaxZ = this.renderMaxZ;
        boolean oldEnableAO = this.enableAO;
        Tessellator tessellator = Tessellator.instance;
        try {
            this.enableAO = false;
            if (!itemRendering) {
                tessellator.setBrightness(timber.getMixedBrightnessForBlock(this.blockAccess, x, y, z));
            }

            switch (metadata & 12) {
                case 4:
                    tessellator.setColorOpaque_F(0.6F, 0.6F, 0.6F);
                    this.riftflux$renderXCapMask(timber, x, y, z, icon,
                            oldMinX, oldMinY, oldMinZ, oldMaxX, oldMaxY, oldMaxZ, false, false);
                    this.riftflux$renderXCapMask(timber, x, y, z, icon,
                            oldMinX, oldMinY, oldMinZ, oldMaxX, oldMaxY, oldMaxZ, true, false);
                    break;
                case 8:
                    tessellator.setColorOpaque_F(0.8F, 0.8F, 0.8F);
                    this.riftflux$renderZCapMask(timber, x, y, z, icon,
                            oldMinX, oldMinY, oldMinZ, oldMaxX, oldMaxY, oldMaxZ, false, false);
                    this.riftflux$renderZCapMask(timber, x, y, z, icon,
                            oldMinX, oldMinY, oldMinZ, oldMaxX, oldMaxY, oldMaxZ, true, false);
                    break;
                default:
                    tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
                    this.riftflux$renderYCapMask(timber, x, y, z, icon,
                            oldMinX, oldMinY, oldMinZ, oldMaxX, oldMaxY, oldMaxZ, false, false);
                    this.riftflux$renderYCapMask(timber, x, y, z, icon,
                            oldMinX, oldMinY, oldMinZ, oldMaxX, oldMaxY, oldMaxZ, true, false);
                    break;
            }

        } finally {
            this.enableAO = oldEnableAO;
            this.setRenderBounds(oldMinX, oldMinY, oldMinZ, oldMaxX, oldMaxY, oldMaxZ);
        }
    }

    private void riftflux$renderWallCapEdges(EarthworksBlockTypes.WallBlock wall, Block block,
                                                  int x, int y, int z,
                                                  double minX, double minY, double minZ,
                                                  double maxX, double maxY, double maxZ) {
        IIcon icon = wall.getTimberLogSideIcon();
        if (icon == null
                || (!this.riftflux$shouldRenderCapFace(block, x, y, z, 1)
                && !this.riftflux$shouldRenderCapFace(block, x, y, z, 0))) {
            return;
        }

        double oldMinX = this.renderMinX;
        double oldMinY = this.renderMinY;
        double oldMinZ = this.renderMinZ;
        double oldMaxX = this.renderMaxX;
        double oldMaxY = this.renderMaxY;
        double oldMaxZ = this.renderMaxZ;
        boolean oldEnableAO = this.enableAO;
        Tessellator tessellator = Tessellator.instance;
        try {
            this.enableAO = false;
            tessellator.setBrightness(block.getMixedBrightnessForBlock(this.blockAccess, x, y, z));
            tessellator.setColorOpaque_F(0.5F, 0.5F, 0.5F);
            this.riftflux$renderYCapMask(block, x, y, z, icon,
                    minX, minY, minZ, maxX, maxY, maxZ, false, true);
            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            this.riftflux$renderYCapMask(block, x, y, z, icon,
                    minX, minY, minZ, maxX, maxY, maxZ, true, true);
        } finally {
            this.enableAO = oldEnableAO;
            this.setRenderBounds(oldMinX, oldMinY, oldMinZ, oldMaxX, oldMaxY, oldMaxZ);
        }
    }

    private void riftflux$renderInventoryWallCapEdges(EarthworksBlockTypes.WallBlock wall, Block block) {
        IIcon icon = wall.getTimberLogSideIcon();
        if (icon == null) {
            return;
        }

        double minX = this.renderMinX;
        double minY = this.renderMinY;
        double minZ = this.renderMinZ;
        double maxX = this.renderMaxX;
        double maxY = this.renderMaxY;
        double maxZ = this.renderMaxZ;
        boolean oldEnableAO = this.enableAO;
        Tessellator tessellator = Tessellator.instance;
        try {
            this.enableAO = false;
            tessellator.startDrawingQuads();
            tessellator.setColorOpaque_F(0.5F, 0.5F, 0.5F);
            this.riftflux$renderYCapMask(block, 0, 0, 0, icon,
                    minX, minY, minZ, maxX, maxY, maxZ, false, true);
            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            this.riftflux$renderYCapMask(block, 0, 0, 0, icon,
                    minX, minY, minZ, maxX, maxY, maxZ, true, true);
            tessellator.draw();
        } finally {
            this.enableAO = oldEnableAO;
            this.setRenderBounds(minX, minY, minZ, maxX, maxY, maxZ);
        }
    }

    private boolean riftflux$shouldRenderCapFace(Block block, int x, int y, int z, int face) {
        if (this.blockAccess == null || this.renderAllFaces) {
            return true;
        }

        switch (face) {
            case 0:
                return block.shouldSideBeRendered(this.blockAccess, x, y - 1, z, 0);
            case 1:
                return block.shouldSideBeRendered(this.blockAccess, x, y + 1, z, 1);
            case 2:
                return block.shouldSideBeRendered(this.blockAccess, x, y, z - 1, 2);
            case 3:
                return block.shouldSideBeRendered(this.blockAccess, x, y, z + 1, 3);
            case 4:
                return block.shouldSideBeRendered(this.blockAccess, x - 1, y, z, 4);
            default:
                return block.shouldSideBeRendered(this.blockAccess, x + 1, y, z, 5);
        }
    }

    /**
     * Replace only the log pixels already present in the Earthworks source
     * texture. The base face remains the original Earthworks artwork; these
     * quads sample the live vanilla log side icon at the same texture pixels.
     */
    private void riftflux$renderYCapMask(Block block, int x, int y, int z, IIcon icon,
                                          double minX, double minY, double minZ,
                                          double maxX, double maxY, double maxZ,
                                          boolean top, boolean wallMask) {
        if (!this.riftflux$shouldRenderCapFace(block, x, y, z, top ? 1 : 0)) {
            return;
        }

        Tessellator.instance.setNormal(0.0F, top ? 1.0F : -1.0F, 0.0F);
        double uMin = minX * 16.0D;
        double uMax = maxX * 16.0D;
        double vMin = minZ * 16.0D;
        double vMax = maxZ * 16.0D;
        for (int u = 0; u < 16; u++) {
            for (int v = 0; v < 16; v++) {
                if (!riftflux$isLogMaskPixel(u, v, wallMask)) {
                    continue;
                }
                double sourceU0 = Math.max(uMin, u);
                double sourceU1 = Math.min(uMax, u + 1.0D);
                double sourceV0 = Math.max(vMin, v);
                double sourceV1 = Math.min(vMax, v + 1.0D);
                if (sourceU0 >= sourceU1 || sourceV0 >= sourceV1) {
                    continue;
                }
                this.riftflux$renderYFace(block, x, y, z, icon,
                        sourceU0 / 16.0D, sourceU1 / 16.0D,
                        top ? maxY + RIFTFLUX_TIMBER_CAP_OFFSET : minY - RIFTFLUX_TIMBER_CAP_OFFSET,
                        sourceV0 / 16.0D, sourceV1 / 16.0D, top,
                        sourceU0, sourceU1, sourceV0, sourceV1, true);
            }
        }
    }

    private void riftflux$renderXCapMask(Block block, int x, int y, int z, IIcon icon,
                                          double minX, double minY, double minZ,
                                          double maxX, double maxY, double maxZ,
                                          boolean positive, boolean wallMask) {
        if (!this.riftflux$shouldRenderCapFace(block, x, y, z, positive ? 5 : 4)) {
            return;
        }

        Tessellator.instance.setNormal(positive ? 1.0F : -1.0F, 0.0F, 0.0F);
        double uMin = minZ * 16.0D;
        double uMax = maxZ * 16.0D;
        double vMin = minY * 16.0D;
        double vMax = maxY * 16.0D;
        for (int u = 0; u < 16; u++) {
            for (int v = 0; v < 16; v++) {
                if (!riftflux$isLogMaskPixel(u, v, wallMask)) {
                    continue;
                }
                double sourceU0 = Math.max(uMin, u);
                double sourceU1 = Math.min(uMax, u + 1.0D);
                double sourceV0 = Math.max(vMin, v);
                double sourceV1 = Math.min(vMax, v + 1.0D);
                if (sourceU0 >= sourceU1 || sourceV0 >= sourceV1) {
                    continue;
                }
                this.riftflux$renderXFace(block, x, y, z, icon,
                        positive ? maxX + RIFTFLUX_TIMBER_CAP_OFFSET : minX - RIFTFLUX_TIMBER_CAP_OFFSET,
                        sourceV0 / 16.0D, sourceV1 / 16.0D,
                        sourceU0 / 16.0D, sourceU1 / 16.0D, positive,
                        sourceU0, sourceU1, sourceV0, sourceV1, false);
            }
        }
    }

    private void riftflux$renderZCapMask(Block block, int x, int y, int z, IIcon icon,
                                          double minX, double minY, double minZ,
                                          double maxX, double maxY, double maxZ,
                                          boolean positive, boolean wallMask) {
        if (!this.riftflux$shouldRenderCapFace(block, x, y, z, positive ? 3 : 2)) {
            return;
        }

        Tessellator.instance.setNormal(0.0F, 0.0F, positive ? 1.0F : -1.0F);
        double uMin = minX * 16.0D;
        double uMax = maxX * 16.0D;
        double vMin = minY * 16.0D;
        double vMax = maxY * 16.0D;
        for (int u = 0; u < 16; u++) {
            for (int v = 0; v < 16; v++) {
                if (!riftflux$isLogMaskPixel(u, v, wallMask)) {
                    continue;
                }
                double sourceU0 = Math.max(uMin, u);
                double sourceU1 = Math.min(uMax, u + 1.0D);
                double sourceV0 = Math.max(vMin, v);
                double sourceV1 = Math.min(vMax, v + 1.0D);
                if (sourceU0 >= sourceU1 || sourceV0 >= sourceV1) {
                    continue;
                }
                this.riftflux$renderZFace(block, x, y, z, icon,
                        sourceU0 / 16.0D, sourceU1 / 16.0D,
                        sourceV0 / 16.0D, sourceV1 / 16.0D,
                        positive ? maxZ + RIFTFLUX_TIMBER_CAP_OFFSET : minZ - RIFTFLUX_TIMBER_CAP_OFFSET,
                        positive, sourceU0, sourceU1, sourceV0, sourceV1, true);
            }
        }
    }

    private static boolean riftflux$isLogMaskPixel(int u, int v, boolean wallMask) {
        return wallMask ? u < 5 || u >= 11 || v < 5 || v >= 11 : u == 0 || u == 15;
    }

    private void riftflux$renderYFace(Block block, int x, int y, int z, IIcon icon,
                                      double minX, double maxX, double planeY,
                                      double minZ, double maxZ, boolean top,
                                      double u0, double u1, double v0, double v1,
                                      boolean uAlongX) {
        Tessellator tessellator = Tessellator.instance;
        double x0 = x + minX;
        double x1 = x + maxX;
        double z0 = z + minZ;
        double z1 = z + maxZ;
        double py = y + planeY;
        double uMinXMinZ = u0;
        double vMinXMinZ = v0;
        double uMaxXMinZ = uAlongX ? u1 : u0;
        double vMaxXMinZ = uAlongX ? v0 : v1;
        double uMaxXMaxZ = u1;
        double vMaxXMaxZ = v1;
        double uMinXMaxZ = uAlongX ? u0 : u1;
        double vMinXMaxZ = uAlongX ? v1 : v0;
        tessellator.setNormal(0.0F, top ? 1.0F : -1.0F, 0.0F);
        if (top) {
            tessellator.addVertexWithUV(x0, py, z0,
                    icon.getInterpolatedU(uMinXMinZ), icon.getInterpolatedV(vMinXMinZ));
            tessellator.addVertexWithUV(x1, py, z0,
                    icon.getInterpolatedU(uMaxXMinZ), icon.getInterpolatedV(vMaxXMinZ));
            tessellator.addVertexWithUV(x1, py, z1,
                    icon.getInterpolatedU(uMaxXMaxZ), icon.getInterpolatedV(vMaxXMaxZ));
            tessellator.addVertexWithUV(x0, py, z1,
                    icon.getInterpolatedU(uMinXMaxZ), icon.getInterpolatedV(vMinXMaxZ));
        } else {
            tessellator.addVertexWithUV(x0, py, z1,
                    icon.getInterpolatedU(uMinXMaxZ), icon.getInterpolatedV(vMinXMaxZ));
            tessellator.addVertexWithUV(x1, py, z1,
                    icon.getInterpolatedU(uMaxXMaxZ), icon.getInterpolatedV(vMaxXMaxZ));
            tessellator.addVertexWithUV(x1, py, z0,
                    icon.getInterpolatedU(uMaxXMinZ), icon.getInterpolatedV(vMaxXMinZ));
            tessellator.addVertexWithUV(x0, py, z0,
                    icon.getInterpolatedU(uMinXMinZ), icon.getInterpolatedV(vMinXMinZ));
        }
    }

    private void riftflux$renderXFace(Block block, int x, int y, int z, IIcon icon,
                                      double planeX, double minY, double maxY,
                                      double minZ, double maxZ, boolean positive,
                                      double u0, double u1, double v0, double v1,
                                      boolean uAlongY) {
        Tessellator tessellator = Tessellator.instance;
        double px = x + planeX;
        double y0 = y + minY;
        double y1 = y + maxY;
        double z0 = z + minZ;
        double z1 = z + maxZ;
        double uMinYMinZ = u0;
        double vMinYMinZ = v0;
        double uMinYMaxZ = uAlongY ? u0 : u1;
        double vMinYMaxZ = uAlongY ? v1 : v0;
        double uMaxYMaxZ = u1;
        double vMaxYMaxZ = v1;
        double uMaxYMinZ = uAlongY ? u1 : u0;
        double vMaxYMinZ = uAlongY ? v0 : v1;
        tessellator.setNormal(positive ? 1.0F : -1.0F, 0.0F, 0.0F);
        if (positive) {
            tessellator.addVertexWithUV(px, y0, z0,
                    icon.getInterpolatedU(uMinYMinZ), icon.getInterpolatedV(vMinYMinZ));
            tessellator.addVertexWithUV(px, y0, z1,
                    icon.getInterpolatedU(uMinYMaxZ), icon.getInterpolatedV(vMinYMaxZ));
            tessellator.addVertexWithUV(px, y1, z1,
                    icon.getInterpolatedU(uMaxYMaxZ), icon.getInterpolatedV(vMaxYMaxZ));
            tessellator.addVertexWithUV(px, y1, z0,
                    icon.getInterpolatedU(uMaxYMinZ), icon.getInterpolatedV(vMaxYMinZ));
        } else {
            tessellator.addVertexWithUV(px, y0, z1,
                    icon.getInterpolatedU(uMinYMaxZ), icon.getInterpolatedV(vMinYMaxZ));
            tessellator.addVertexWithUV(px, y0, z0,
                    icon.getInterpolatedU(uMinYMinZ), icon.getInterpolatedV(vMinYMinZ));
            tessellator.addVertexWithUV(px, y1, z0,
                    icon.getInterpolatedU(uMaxYMinZ), icon.getInterpolatedV(vMaxYMinZ));
            tessellator.addVertexWithUV(px, y1, z1,
                    icon.getInterpolatedU(uMaxYMaxZ), icon.getInterpolatedV(vMaxYMaxZ));
        }
    }

    private void riftflux$renderZFace(Block block, int x, int y, int z, IIcon icon,
                                      double minX, double maxX, double minY, double maxY,
                                      double planeZ, boolean positive,
                                      double u0, double u1, double v0, double v1,
                                      boolean uAlongX) {
        Tessellator tessellator = Tessellator.instance;
        double x0 = x + minX;
        double x1 = x + maxX;
        double y0 = y + minY;
        double y1 = y + maxY;
        double pz = z + planeZ;
        double uMinXMinY = u0;
        double vMinXMinY = v0;
        double uMaxXMinY = uAlongX ? u1 : u0;
        double vMaxXMinY = uAlongX ? v0 : v1;
        double uMaxXMaxY = u1;
        double vMaxXMaxY = v1;
        double uMinXMaxY = uAlongX ? u0 : u1;
        double vMinXMaxY = uAlongX ? v1 : v0;
        tessellator.setNormal(0.0F, 0.0F, positive ? 1.0F : -1.0F);
        if (positive) {
            tessellator.addVertexWithUV(x0, y0, pz,
                    icon.getInterpolatedU(uMinXMinY), icon.getInterpolatedV(vMinXMinY));
            tessellator.addVertexWithUV(x1, y0, pz,
                    icon.getInterpolatedU(uMaxXMinY), icon.getInterpolatedV(vMaxXMinY));
            tessellator.addVertexWithUV(x1, y1, pz,
                    icon.getInterpolatedU(uMaxXMaxY), icon.getInterpolatedV(vMaxXMaxY));
            tessellator.addVertexWithUV(x0, y1, pz,
                    icon.getInterpolatedU(uMinXMaxY), icon.getInterpolatedV(vMinXMaxY));
        } else {
            tessellator.addVertexWithUV(x1, y0, pz,
                    icon.getInterpolatedU(uMaxXMinY), icon.getInterpolatedV(vMaxXMinY));
            tessellator.addVertexWithUV(x0, y0, pz,
                    icon.getInterpolatedU(uMinXMinY), icon.getInterpolatedV(vMinXMinY));
            tessellator.addVertexWithUV(x0, y1, pz,
                    icon.getInterpolatedU(uMinXMaxY), icon.getInterpolatedV(vMinXMaxY));
            tessellator.addVertexWithUV(x1, y1, pz,
                    icon.getInterpolatedU(uMaxXMaxY), icon.getInterpolatedV(vMaxXMaxY));
        }
    }

    private void riftflux$renderInventoryFace(Block block, IIcon icon, int face, Tessellator tessellator) {
        tessellator.startDrawingQuads();
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        switch (face) {
            case 0:
                tessellator.setNormal(0.0F, -1.0F, 0.0F);
                this.renderFaceYNeg(block, 0.0D, 0.0D, 0.0D, icon);
                break;
            case 1:
                tessellator.setNormal(0.0F, 1.0F, 0.0F);
                this.renderFaceYPos(block, 0.0D, 0.0D, 0.0D, icon);
                break;
            case 2:
                tessellator.setNormal(0.0F, 0.0F, -1.0F);
                this.renderFaceZNeg(block, 0.0D, 0.0D, 0.0D, icon);
                break;
            case 3:
                tessellator.setNormal(0.0F, 0.0F, 1.0F);
                this.renderFaceZPos(block, 0.0D, 0.0D, 0.0D, icon);
                break;
            case 4:
                tessellator.setNormal(-1.0F, 0.0F, 0.0F);
                this.renderFaceXNeg(block, 0.0D, 0.0D, 0.0D, icon);
                break;
            default:
                tessellator.setNormal(1.0F, 0.0F, 0.0F);
                this.renderFaceXPos(block, 0.0D, 0.0D, 0.0D, icon);
                break;
        }
        tessellator.draw();
    }
}
