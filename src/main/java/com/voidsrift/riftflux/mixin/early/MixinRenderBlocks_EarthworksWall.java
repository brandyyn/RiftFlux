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
    @Shadow public abstract void setOverrideBlockTexture(IIcon icon);
    @Shadow public abstract void clearOverrideBlockTexture();
    @Shadow public IIcon overrideBlockTexture;
    @Shadow public boolean flipTexture;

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

    @Shadow public int brightnessTopLeft;
    @Shadow public int brightnessBottomLeft;
    @Shadow public int brightnessBottomRight;
    @Shadow public int brightnessTopRight;
    @Shadow public float colorRedTopLeft;
    @Shadow public float colorRedBottomLeft;
    @Shadow public float colorRedBottomRight;
    @Shadow public float colorRedTopRight;
    @Shadow public float colorGreenTopLeft;
    @Shadow public float colorGreenBottomLeft;
    @Shadow public float colorGreenBottomRight;
    @Shadow public float colorGreenTopRight;
    @Shadow public float colorBlueTopLeft;
    @Shadow public float colorBlueBottomLeft;
    @Shadow public float colorBlueBottomRight;
    @Shadow public float colorBlueTopRight;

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
    private double riftflux$overlayMinA;
    private double riftflux$overlayMaxA;
    private double riftflux$overlayMinB;
    private double riftflux$overlayMaxB;
    private boolean riftflux$timberBaseOverrideActive;
    private IIcon riftflux$timberPreviousOverride;
    private boolean riftflux$capturingCompositeLighting;
    private boolean riftflux$compositeLightingAvailable;
    private final boolean[] riftflux$compositeFaceCaptured = new boolean[6];
    private final int[] riftflux$compositeBrightness = new int[24];
    private final float[] riftflux$compositeRed = new float[24];
    private final float[] riftflux$compositeGreen = new float[24];
    private final float[] riftflux$compositeBlue = new float[24];
    private int riftflux$compositeOriginX;
    private int riftflux$compositeOriginY;
    private int riftflux$compositeOriginZ;
    private double riftflux$compositeMinX;
    private double riftflux$compositeMinY;
    private double riftflux$compositeMinZ;
    private double riftflux$compositeMaxX;
    private double riftflux$compositeMaxY;
    private double riftflux$compositeMaxZ;

    // Keep overlay one small, stable step above base cap. 0.0005D still
    // z-fights with shader depth precision on this old renderer.
    private static final double RIFTFLUX_TIMBER_CAP_OFFSET = 0.0015D;
    private static final double RIFTFLUX_WALL_CAP_BASE_PIXELS = 7.0D;
    private static final double RIFTFLUX_WALL_CAP_OVERLAY_MARGIN = 0.5D;
    private static final int RIFTFLUX_WALL_CAP_OVERLAY_MIN = 5;
    private static final int RIFTFLUX_WALL_CAP_OVERLAY_MAX = 11;

    @Inject(method = "renderFaceYNeg", at = @At("HEAD"))
    private void riftflux$captureCompositeYNegLighting(Block block, double x, double y, double z,
                                                        IIcon icon, CallbackInfo ci) {
        this.riftflux$captureCompositeFaceLighting(0);
    }

    @Inject(method = "renderFaceYPos", at = @At("HEAD"))
    private void riftflux$captureCompositeYPosLighting(Block block, double x, double y, double z,
                                                        IIcon icon, CallbackInfo ci) {
        this.riftflux$captureCompositeFaceLighting(1);
    }

    @Inject(method = "renderFaceZNeg", at = @At("HEAD"))
    private void riftflux$captureCompositeZNegLighting(Block block, double x, double y, double z,
                                                        IIcon icon, CallbackInfo ci) {
        this.riftflux$captureCompositeFaceLighting(2);
    }

    @Inject(method = "renderFaceZPos", at = @At("HEAD"))
    private void riftflux$captureCompositeZPosLighting(Block block, double x, double y, double z,
                                                        IIcon icon, CallbackInfo ci) {
        this.riftflux$captureCompositeFaceLighting(3);
    }

    @Inject(method = "renderFaceXNeg", at = @At("HEAD"))
    private void riftflux$captureCompositeXNegLighting(Block block, double x, double y, double z,
                                                        IIcon icon, CallbackInfo ci) {
        this.riftflux$captureCompositeFaceLighting(4);
    }

    @Inject(method = "renderFaceXPos", at = @At("HEAD"))
    private void riftflux$captureCompositeXPosLighting(Block block, double x, double y, double z,
                                                        IIcon icon, CallbackInfo ci) {
        this.riftflux$captureCompositeFaceLighting(5);
    }

    private void riftflux$captureCompositeFaceLighting(int face) {
        if (!this.riftflux$capturingCompositeLighting || !this.enableAO) {
            return;
        }

        int offset = face * 4;
        this.riftflux$compositeFaceCaptured[face] = true;
        this.riftflux$compositeBrightness[offset] = this.brightnessTopLeft;
        this.riftflux$compositeBrightness[offset + 1] = this.brightnessBottomLeft;
        this.riftflux$compositeBrightness[offset + 2] = this.brightnessBottomRight;
        this.riftflux$compositeBrightness[offset + 3] = this.brightnessTopRight;
        this.riftflux$compositeRed[offset] = this.colorRedTopLeft;
        this.riftflux$compositeRed[offset + 1] = this.colorRedBottomLeft;
        this.riftflux$compositeRed[offset + 2] = this.colorRedBottomRight;
        this.riftflux$compositeRed[offset + 3] = this.colorRedTopRight;
        this.riftflux$compositeGreen[offset] = this.colorGreenTopLeft;
        this.riftflux$compositeGreen[offset + 1] = this.colorGreenBottomLeft;
        this.riftflux$compositeGreen[offset + 2] = this.colorGreenBottomRight;
        this.riftflux$compositeGreen[offset + 3] = this.colorGreenTopRight;
        this.riftflux$compositeBlue[offset] = this.colorBlueTopLeft;
        this.riftflux$compositeBlue[offset + 1] = this.colorBlueBottomLeft;
        this.riftflux$compositeBlue[offset + 2] = this.colorBlueBottomRight;
        this.riftflux$compositeBlue[offset + 3] = this.colorBlueTopRight;
    }

    private void riftflux$beginCompositeLightingCapture() {
        this.riftflux$capturingCompositeLighting = true;
        this.riftflux$compositeLightingAvailable = false;
        for (int face = 0; face < 6; face++) {
            this.riftflux$compositeFaceCaptured[face] = false;
        }
    }

    private void riftflux$finishCompositeLightingCapture() {
        this.riftflux$capturingCompositeLighting = false;
        for (int face = 0; face < 6; face++) {
            if (this.riftflux$compositeFaceCaptured[face]) {
                this.riftflux$compositeLightingAvailable = true;
                return;
            }
        }
        this.riftflux$compositeLightingAvailable = false;
    }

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
    private void riftflux$renderEarthworksTimberOverlay(Block block, int x, int y, int z,
                                                         CallbackInfoReturnable<Boolean> cir) {
        if (!(block instanceof EarthworksBlockTypes.RotatedBlock)
                || this.blockAccess == null
                || !this.riftflux$timberBaseOverrideActive) {
            return;
        }

        IIcon previousOverride = this.riftflux$timberPreviousOverride;
        this.riftflux$timberPreviousOverride = null;
        this.riftflux$timberBaseOverrideActive = false;
        this.riftflux$finishCompositeLightingCapture();
        if (previousOverride == null) {
            this.clearOverrideBlockTexture();
        } else {
            this.setOverrideBlockTexture(previousOverride);
        }
        if (!cir.getReturnValue()) {
            this.riftflux$compositeLightingAvailable = false;
            return;
        }

        EarthworksBlockTypes.RotatedBlock timber = (EarthworksBlockTypes.RotatedBlock) block;
        if (!timber.usesLiveTexture() || timber.getLiveSideIcon() == null) {
            this.riftflux$compositeLightingAvailable = false;
            return;
        }

        // renderStandardBlock returns while renderBlockLog's axis UV
        // rotations are still active. Live log is already the complete base;
        // restore only lighter original Earthworks pixels over every face.
        this.riftflux$renderTimberOverlay(
                timber, x, y, z, this.blockAccess.getBlockMetadata(x, y, z), false);
        this.riftflux$compositeLightingAvailable = false;
    }

    @Inject(method = "renderStandardBlock", at = @At("HEAD"), cancellable = true)
    private void riftflux$renderEarthworksTimber(Block block, int x, int y, int z,
                                                  CallbackInfoReturnable<Boolean> cir) {
        if (!(block instanceof EarthworksBlockTypes.RotatedBlock)
                || this.blockAccess == null
                || this.hasOverrideBlockTexture()
                || this.riftflux$timberBaseOverrideActive) {
            return;
        }

        EarthworksBlockTypes.RotatedBlock timber = (EarthworksBlockTypes.RotatedBlock) block;
        IIcon live = timber.getLiveSideIcon();
        if (!timber.usesLiveTexture() || live == null) {
            return;
        }

        // Let vanilla renderStandardBlock perform AO and per-vertex light
        // interpolation. Only override the base icon for this invocation;
        // the RETURN hook restores the caller's override before adding the
        // Earthworks overlay.
        this.riftflux$timberPreviousOverride = this.overrideBlockTexture;
        this.riftflux$beginCompositeLightingCapture();
        this.setOverrideBlockTexture(live);
        this.riftflux$timberBaseOverrideActive = true;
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
    private void riftflux$renderEarthworksTimberOverlayItem(Block block, int metadata, float brightness,
                                                              CallbackInfo ci) {
        if (!(block instanceof EarthworksBlockTypes.RotatedBlock)) {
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
            this.riftflux$renderTimberOverlay(timber, 0, 0, 0, metadata, true);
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
        IIcon timberSide = wall.getTimberLogSideIcon();
        try {
            this.setRenderBounds(0.25D, 0.0D, 0.25D, 0.75D, 1.0D, 0.75D);
            this.riftflux$renderInventoryPart(wall, block, metadata, true, timberSide);

            this.setRenderBounds(0.3125D, 0.0D, 0.0D, 0.6875D, 0.8125D, 1.0D);
            this.riftflux$renderInventoryPart(wall, block, metadata, false, timberSide);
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
            IIcon liveTimberSide = wall.getTimberLogSideIcon();
            // Only timber walls need the explicit composite base. All other
            // Earthworks walls keep their normal BlockWall icon/model path.
            boolean rendered = liveTimberSide != null
                    ? this.riftflux$renderBaseFacesWithIcon(block, x, y, z, liveTimberSide)
                    : this.renderStandardBlock(block, x, y, z);
            // Only the central post gets the original wall-cap overlay.  A
            // connection is a continuous log: every part of its top must stay
            // on the live resource-pack log-side sprite.
            if (rendered && post && wall.hasTimberLogTexture()) {
                this.riftflux$renderWallCapOverlay(
                        wall, block, x, y, z, post,
                        minX, minY, minZ, maxX, maxY, maxZ);
            }
            return rendered;
        } finally {
            this.uvRotateEast = oldUVRotateEast;
            this.uvRotateWest = oldUVRotateWest;
            this.uvRotateSouth = oldUVRotateSouth;
            this.uvRotateNorth = oldUVRotateNorth;
            this.uvRotateTop = oldUVRotateTop;
            this.uvRotateBottom = oldUVRotateBottom;
            this.riftflux$compositeLightingAvailable = false;
            wall.endRender();
        }
    }

    private void riftflux$renderInventoryPart(EarthworksBlockTypes.WallBlock wall, Block block,
                                               int metadata, boolean post, IIcon explicitIcon) {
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
                IIcon bottom = explicitIcon != null
                        ? explicitIcon : this.getBlockIconFromSideAndMetadata(block, 0, metadata);
                IIcon top = explicitIcon != null
                        ? explicitIcon : this.getBlockIconFromSideAndMetadata(block, 1, metadata);
                IIcon north = explicitIcon != null
                        ? explicitIcon : this.getBlockIconFromSideAndMetadata(block, 2, metadata);
                IIcon south = explicitIcon != null
                        ? explicitIcon : this.getBlockIconFromSideAndMetadata(block, 3, metadata);
                IIcon west = explicitIcon != null
                        ? explicitIcon : this.getBlockIconFromSideAndMetadata(block, 4, metadata);
                IIcon east = explicitIcon != null
                        ? explicitIcon : this.getBlockIconFromSideAndMetadata(block, 5, metadata);
                this.riftflux$renderInventoryFace(block, bottom, 0, tessellator);
                this.riftflux$renderInventoryFace(block, top, 1, tessellator);
                this.riftflux$renderInventoryFace(block, north, 2, tessellator);
                this.riftflux$renderInventoryFace(block, south, 3, tessellator);
                this.riftflux$renderInventoryFace(block, west, 4, tessellator);
                this.riftflux$renderInventoryFace(block, east, 5, tessellator);
                if (post && wall.hasTimberLogTexture()) {
                    this.riftflux$renderInventoryWallCapOverlay(wall, block, post);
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

    private void riftflux$renderTimberOverlay(EarthworksBlockTypes.RotatedBlock timber,
                                               int x, int y, int z, int metadata,
                                               boolean itemRendering) {
        IIcon icon = timber.getTimberOverlayIcon();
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
        IIcon oldOverride = this.overrideBlockTexture;
        Tessellator tessellator = Tessellator.instance;
        boolean oldCompositeLightingAvailable = this.riftflux$compositeLightingAvailable;
        int oldCompositeOriginX = this.riftflux$compositeOriginX;
        int oldCompositeOriginY = this.riftflux$compositeOriginY;
        int oldCompositeOriginZ = this.riftflux$compositeOriginZ;
        double oldCompositeMinX = this.riftflux$compositeMinX;
        double oldCompositeMinY = this.riftflux$compositeMinY;
        double oldCompositeMinZ = this.riftflux$compositeMinZ;
        double oldCompositeMaxX = this.riftflux$compositeMaxX;
        double oldCompositeMaxY = this.riftflux$compositeMaxY;
        double oldCompositeMaxZ = this.riftflux$compositeMaxZ;
        try {
            this.enableAO = false;
            this.clearOverrideBlockTexture();
            this.riftflux$compositeOriginX = x;
            this.riftflux$compositeOriginY = y;
            this.riftflux$compositeOriginZ = z;
            this.riftflux$compositeMinX = oldMinX;
            this.riftflux$compositeMinY = oldMinY;
            this.riftflux$compositeMinZ = oldMinZ;
            this.riftflux$compositeMaxX = oldMaxX;
            this.riftflux$compositeMaxY = oldMaxY;
            this.riftflux$compositeMaxZ = oldMaxZ;

            if (!itemRendering) {
                this.riftflux$setTimberFaceBrightness(timber, x, y, z, 0);
            }
            float bottomShade = itemRendering ? 1.0F : 0.5F;
            tessellator.setColorOpaque_F(bottomShade, bottomShade, bottomShade);
            this.riftflux$renderTimberOverlayFace(timber, x, y, z, icon,
                    oldMinX, oldMinY, oldMinZ, oldMaxX, oldMaxY, oldMaxZ, 0);
            if (!itemRendering) {
                this.riftflux$setTimberFaceBrightness(timber, x, y, z, 1);
            }
            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            this.riftflux$renderTimberOverlayFace(timber, x, y, z, icon,
                    oldMinX, oldMinY, oldMinZ, oldMaxX, oldMaxY, oldMaxZ, 1);
            if (!itemRendering) {
                this.riftflux$setTimberFaceBrightness(timber, x, y, z, 2);
            }
            float northShade = itemRendering ? 1.0F : 0.8F;
            tessellator.setColorOpaque_F(northShade, northShade, northShade);
            this.riftflux$renderTimberOverlayFace(timber, x, y, z, icon,
                    oldMinX, oldMinY, oldMinZ, oldMaxX, oldMaxY, oldMaxZ, 2);
            if (!itemRendering) {
                this.riftflux$setTimberFaceBrightness(timber, x, y, z, 3);
            }
            float southShade = itemRendering ? 1.0F : 0.8F;
            tessellator.setColorOpaque_F(southShade, southShade, southShade);
            this.riftflux$renderTimberOverlayFace(timber, x, y, z, icon,
                    oldMinX, oldMinY, oldMinZ, oldMaxX, oldMaxY, oldMaxZ, 3);
            if (!itemRendering) {
                this.riftflux$setTimberFaceBrightness(timber, x, y, z, 4);
            }
            float westShade = itemRendering ? 1.0F : 0.6F;
            tessellator.setColorOpaque_F(westShade, westShade, westShade);
            this.riftflux$renderTimberOverlayFace(timber, x, y, z, icon,
                    oldMinX, oldMinY, oldMinZ, oldMaxX, oldMaxY, oldMaxZ, 4);
            if (!itemRendering) {
                this.riftflux$setTimberFaceBrightness(timber, x, y, z, 5);
            }
            float eastShade = itemRendering ? 1.0F : 0.6F;
            tessellator.setColorOpaque_F(eastShade, eastShade, eastShade);
            this.riftflux$renderTimberOverlayFace(timber, x, y, z, icon,
                    oldMinX, oldMinY, oldMinZ, oldMaxX, oldMaxY, oldMaxZ, 5);

        } finally {
            this.enableAO = oldEnableAO;
            if (oldOverride == null) {
                this.clearOverrideBlockTexture();
            } else {
                this.setOverrideBlockTexture(oldOverride);
            }
            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            this.setRenderBounds(oldMinX, oldMinY, oldMinZ, oldMaxX, oldMaxY, oldMaxZ);
            this.riftflux$compositeLightingAvailable = oldCompositeLightingAvailable;
            this.riftflux$compositeOriginX = oldCompositeOriginX;
            this.riftflux$compositeOriginY = oldCompositeOriginY;
            this.riftflux$compositeOriginZ = oldCompositeOriginZ;
            this.riftflux$compositeMinX = oldCompositeMinX;
            this.riftflux$compositeMinY = oldCompositeMinY;
            this.riftflux$compositeMinZ = oldCompositeMinZ;
            this.riftflux$compositeMaxX = oldCompositeMaxX;
            this.riftflux$compositeMaxY = oldCompositeMaxY;
            this.riftflux$compositeMaxZ = oldCompositeMaxZ;
        }
    }

    /**
     * Render one timber face from the original Earthworks mask. The old
     * implementation changed RenderBlocks' bounds and then called a vanilla
     * face method. That lets the vanilla UV code read a different part of the
     * atlas after an axis rotation, which is why placed timbers could turn
     * into black or diagonal faces. Emit each masked run with explicit UVs so
     * the original Earthworks pixels stay in their original positions.
     */
    private void riftflux$renderTimberOverlayFace(EarthworksBlockTypes.RotatedBlock timber,
                                                   int x, int y, int z, IIcon icon,
                                                   double minX, double minY, double minZ,
                                                   double maxX, double maxY, double maxZ,
                                                   int face) {
        if (!this.riftflux$shouldRenderCapFace(timber, x, y, z, face)) {
            return;
        }

        for (int v = 0; v < 16; v++) {
            int u = 0;
            while (u < 16) {
                while (u < 16 && !riftflux$isTimberOverlayPixel(
                        u, v, false, timber)) {
                    u++;
                }
                int runStart = u;
                while (u < 16 && riftflux$isTimberOverlayPixel(
                        u, v, false, timber)) {
                    u++;
                }
                if (runStart == u) {
                    continue;
                }

                this.riftflux$renderTimberOverlayRun(
                        timber, x, y, z, icon,
                        minX, minY, minZ, maxX, maxY, maxZ,
                        runStart, u, v, v + 1, face);
            }
        }
    }

    private void riftflux$renderTimberOverlayRun(EarthworksBlockTypes.RotatedBlock timber,
                                                 int x, int y, int z, IIcon icon,
                                                 double minX, double minY, double minZ,
                                                 double maxX, double maxY, double maxZ,
                                                 double sourceU0, double sourceU1,
                                                 double sourceV0, double sourceV1,
                                                 int face) {
        double u0 = sourceU0 / 16.0D;
        double u1 = sourceU1 / 16.0D;
        double v0 = sourceV0 / 16.0D;
        double v1 = sourceV1 / 16.0D;
        this.riftflux$timberOverlayPlaneBounds(
                face, u0, u1, v0, v1,
                minX, maxX, minY, maxY, minZ, maxZ);

        int rotation = this.riftflux$timberOverlayRotation(face);
        double mappedU0;
        double mappedU1;
        double mappedV0;
        double mappedV1;
        boolean firstPlaneCoordinateFollowsU;

        if (face == 0 || face == 1) {
            if ((face == 1 && rotation == 1) || (face == 0 && rotation == 2)) {
                // plane A = 1 - V, plane B = U
                firstPlaneCoordinateFollowsU = false;
                mappedU0 = u0;
                mappedU1 = u1;
                mappedV0 = v1;
                mappedV1 = v0;
            } else if ((face == 1 && rotation == 2) || (face == 0 && rotation == 1)) {
                // plane A = V, plane B = 1 - U
                firstPlaneCoordinateFollowsU = false;
                mappedU0 = u1;
                mappedU1 = u0;
                mappedV0 = v0;
                mappedV1 = v1;
            } else if (rotation == 3) {
                // plane A = 1 - U, plane B = 1 - V
                firstPlaneCoordinateFollowsU = true;
                mappedU0 = u1;
                mappedU1 = u0;
                mappedV0 = v1;
                mappedV1 = v0;
            } else {
                // plane A = U, plane B = V
                firstPlaneCoordinateFollowsU = true;
                mappedU0 = u0;
                mappedU1 = u1;
                mappedV0 = v0;
                mappedV1 = v1;
            }
            this.riftflux$renderYFace(timber, x, y, z, icon,
                    this.riftflux$overlayMinA, this.riftflux$overlayMaxA,
                    face == 1
                            ? maxY + RIFTFLUX_TIMBER_CAP_OFFSET
                            : minY - RIFTFLUX_TIMBER_CAP_OFFSET,
                    this.riftflux$overlayMinB, this.riftflux$overlayMaxB,
                    face == 1, mappedU0 * 16.0D, mappedU1 * 16.0D,
                    mappedV0 * 16.0D, mappedV1 * 16.0D,
                    firstPlaneCoordinateFollowsU);
            return;
        }

        if (face == 2 || face == 3) {
            if ((face == 2 && rotation == 1) || (face == 3 && rotation == 2)) {
                // plane A = V, plane B = 1 - U
                firstPlaneCoordinateFollowsU = false;
                mappedU0 = u1;
                mappedU1 = u0;
                mappedV0 = v0;
                mappedV1 = v1;
            } else if ((face == 2 && rotation == 2) || (face == 3 && rotation == 1)) {
                // plane A = 1 - V, plane B = U
                firstPlaneCoordinateFollowsU = false;
                mappedU0 = u0;
                mappedU1 = u1;
                mappedV0 = v1;
                mappedV1 = v0;
            } else if (rotation == 3) {
                // plane A = 1 - U, plane B = V
                firstPlaneCoordinateFollowsU = true;
                mappedU0 = u1;
                mappedU1 = u0;
                mappedV0 = v0;
                mappedV1 = v1;
            } else {
                // plane A = U, plane B = 1 - V
                firstPlaneCoordinateFollowsU = true;
                mappedU0 = u0;
                mappedU1 = u1;
                mappedV0 = v1;
                mappedV1 = v0;
            }
            this.riftflux$renderZFace(timber, x, y, z, icon,
                    this.riftflux$overlayMinA, this.riftflux$overlayMaxA,
                    this.riftflux$overlayMinB, this.riftflux$overlayMaxB,
                    face == 3
                            ? maxZ + RIFTFLUX_TIMBER_CAP_OFFSET
                            : minZ - RIFTFLUX_TIMBER_CAP_OFFSET,
                    face == 3, mappedU0 * 16.0D, mappedU1 * 16.0D,
                    mappedV0 * 16.0D, mappedV1 * 16.0D,
                    firstPlaneCoordinateFollowsU);
            return;
        }

        if ((face == 4 && rotation == 1) || (face == 5 && rotation == 2)) {
            // plane A = 1 - V, plane B = U
            firstPlaneCoordinateFollowsU = true;
            mappedU0 = u0;
            mappedU1 = u1;
            mappedV0 = v1;
            mappedV1 = v0;
        } else if ((face == 4 && rotation == 2) || (face == 5 && rotation == 1)) {
            // plane A = V, plane B = 1 - U
            firstPlaneCoordinateFollowsU = true;
            mappedU0 = u1;
            mappedU1 = u0;
            mappedV0 = v0;
            mappedV1 = v1;
        } else if (rotation == 3) {
            // plane A = 1 - U, plane B = V
            firstPlaneCoordinateFollowsU = false;
            mappedU0 = u1;
            mappedU1 = u0;
            mappedV0 = v0;
            mappedV1 = v1;
        } else {
            // plane A = U, plane B = 1 - V
            firstPlaneCoordinateFollowsU = false;
            mappedU0 = u0;
            mappedU1 = u1;
            mappedV0 = v1;
            mappedV1 = v0;
        }
        this.riftflux$renderXFace(timber, x, y, z, icon,
                face == 5
                        ? maxX + RIFTFLUX_TIMBER_CAP_OFFSET
                        : minX - RIFTFLUX_TIMBER_CAP_OFFSET,
                this.riftflux$overlayMinB, this.riftflux$overlayMaxB,
                this.riftflux$overlayMinA, this.riftflux$overlayMaxA,
                face == 5, mappedU0 * 16.0D, mappedU1 * 16.0D,
                mappedV0 * 16.0D, mappedV1 * 16.0D,
                firstPlaneCoordinateFollowsU);
    }

    private int riftflux$timberOverlayRotation(int face) {
        if (face == 0) {
            return this.uvRotateBottom;
        } else if (face == 1) {
            return this.uvRotateTop;
        } else if (face == 2) {
            return this.uvRotateEast;
        } else if (face == 3) {
            return this.uvRotateWest;
        } else if (face == 4) {
            return this.uvRotateNorth;
        }
        return this.uvRotateSouth;
    }

    private void riftflux$setTimberOverlayBounds(
            double minX, double minY, double minZ,
            double maxX, double maxY, double maxZ,
            double sourceU0, double sourceU1,
            double sourceV0, double sourceV1,
            int face) {
        double u0 = sourceU0 / 16.0D;
        double u1 = sourceU1 / 16.0D;
        double v0 = sourceV0 / 16.0D;
        double v1 = sourceV1 / 16.0D;
        this.riftflux$timberOverlayPlaneBounds(
                face, u0, u1, v0, v1, minX, maxX, minY, maxY, minZ, maxZ);
        if (face == 0 || face == 1) {
            this.setRenderBounds(this.riftflux$overlayMinA, minY,
                    this.riftflux$overlayMinB, this.riftflux$overlayMaxA, maxY,
                    this.riftflux$overlayMaxB);
        } else if (face == 2 || face == 3) {
            this.setRenderBounds(this.riftflux$overlayMinA, this.riftflux$overlayMinB, minZ,
                    this.riftflux$overlayMaxA, this.riftflux$overlayMaxB, maxZ);
        } else {
            this.setRenderBounds(minX, this.riftflux$overlayMinB, this.riftflux$overlayMinA,
                    maxX, this.riftflux$overlayMaxB, this.riftflux$overlayMaxA);
        }
    }

    /** Store min/max plane coordinates after vanilla's face UV rotation. */
    private void riftflux$timberOverlayPlaneBounds(
            int face, double u0, double u1, double v0, double v1,
            double minX, double maxX, double minY, double maxY,
            double minZ, double maxZ) {
        double a0;
        double a1;
        double b0;
        double b1;
        int rotation;
        if (face == 0) {
            rotation = this.uvRotateBottom;
        } else if (face == 1) {
            rotation = this.uvRotateTop;
        } else if (face == 2) {
            rotation = this.uvRotateEast;
        } else if (face == 3) {
            rotation = this.uvRotateWest;
        } else if (face == 4) {
            rotation = this.uvRotateNorth;
        } else {
            rotation = this.uvRotateSouth;
        }

        if (face == 0 || face == 1) {
            if ((face == 1 && rotation == 1) || (face == 0 && rotation == 2)) {
                a0 = 1.0D - v1;
                a1 = 1.0D - v0;
                b0 = u0;
                b1 = u1;
            } else if ((face == 1 && rotation == 2) || (face == 0 && rotation == 1)) {
                a0 = v0;
                a1 = v1;
                b0 = 1.0D - u1;
                b1 = 1.0D - u0;
            } else if (rotation == 3) {
                a0 = 1.0D - u1;
                a1 = 1.0D - u0;
                b0 = 1.0D - v1;
                b1 = 1.0D - v0;
            } else {
                a0 = u0;
                a1 = u1;
                b0 = v0;
                b1 = v1;
            }
            this.riftflux$overlayMinA = minX + a0 * (maxX - minX);
            this.riftflux$overlayMaxA = minX + a1 * (maxX - minX);
            this.riftflux$overlayMinB = minZ + b0 * (maxZ - minZ);
            this.riftflux$overlayMaxB = minZ + b1 * (maxZ - minZ);
            return;
        }

        if (face == 2 || face == 3) {
            if ((face == 2 && rotation == 1) || (face == 3 && rotation == 2)) {
                a0 = v0;
                a1 = v1;
                b0 = 1.0D - u1;
                b1 = 1.0D - u0;
            } else if ((face == 2 && rotation == 2) || (face == 3 && rotation == 1)) {
                a0 = 1.0D - v1;
                a1 = 1.0D - v0;
                b0 = u0;
                b1 = u1;
            } else if (rotation == 3) {
                a0 = 1.0D - u1;
                a1 = 1.0D - u0;
                b0 = v0;
                b1 = v1;
            } else {
                a0 = u0;
                a1 = u1;
                b0 = 1.0D - v1;
                b1 = 1.0D - v0;
            }
            this.riftflux$overlayMinA = minX + a0 * (maxX - minX);
            this.riftflux$overlayMaxA = minX + a1 * (maxX - minX);
            this.riftflux$overlayMinB = minY + b0 * (maxY - minY);
            this.riftflux$overlayMaxB = minY + b1 * (maxY - minY);
            return;
        }

        if ((face == 4 && rotation == 1) || (face == 5 && rotation == 2)) {
            a0 = 1.0D - v1;
            a1 = 1.0D - v0;
            b0 = u0;
            b1 = u1;
        } else if ((face == 4 && rotation == 2) || (face == 5 && rotation == 1)) {
            a0 = v0;
            a1 = v1;
            b0 = 1.0D - u1;
            b1 = 1.0D - u0;
        } else if (rotation == 3) {
            a0 = 1.0D - u1;
            a1 = 1.0D - u0;
            b0 = v0;
            b1 = v1;
        } else {
            a0 = u0;
            a1 = u1;
            b0 = 1.0D - v1;
            b1 = 1.0D - v0;
        }
        this.riftflux$overlayMinA = minZ + a0 * (maxZ - minZ);
        this.riftflux$overlayMaxA = minZ + a1 * (maxZ - minZ);
        this.riftflux$overlayMinB = minY + b0 * (maxY - minY);
        this.riftflux$overlayMaxB = minY + b1 * (maxY - minY);
    }

    private void riftflux$renderWallCapOverlay(EarthworksBlockTypes.WallBlock wall, Block block,
                                                   int x, int y, int z,
                                                   boolean post,
                                                   double minX, double minY, double minZ,
                                                   double maxX, double maxY, double maxZ) {
        if (!post) {
            return;
        }
        IIcon icon = wall.getTimberCapOverlayIcon();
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
        IIcon oldOverride = this.overrideBlockTexture;
        boolean oldCompositeLightingAvailable = this.riftflux$compositeLightingAvailable;
        int oldCompositeOriginX = this.riftflux$compositeOriginX;
        int oldCompositeOriginY = this.riftflux$compositeOriginY;
        int oldCompositeOriginZ = this.riftflux$compositeOriginZ;
        double oldCompositeMinX = this.riftflux$compositeMinX;
        double oldCompositeMinY = this.riftflux$compositeMinY;
        double oldCompositeMinZ = this.riftflux$compositeMinZ;
        double oldCompositeMaxX = this.riftflux$compositeMaxX;
        double oldCompositeMaxY = this.riftflux$compositeMaxY;
        double oldCompositeMaxZ = this.riftflux$compositeMaxZ;
        Tessellator tessellator = Tessellator.instance;
        try {
            this.enableAO = false;
            this.clearOverrideBlockTexture();
            this.riftflux$compositeOriginX = x;
            this.riftflux$compositeOriginY = y;
            this.riftflux$compositeOriginZ = z;
            this.riftflux$compositeMinX = minX;
            this.riftflux$compositeMinY = minY;
            this.riftflux$compositeMinZ = minZ;
            this.riftflux$compositeMaxX = maxX;
            this.riftflux$compositeMaxY = maxY;
            this.riftflux$compositeMaxZ = maxZ;
            this.riftflux$setTimberFaceBrightness(block, x, y, z, 0);
            tessellator.setColorOpaque_F(0.5F, 0.5F, 0.5F);
            this.riftflux$renderYCapMask(block, x, y, z, icon,
                    minX, minY, minZ, maxX, maxY, maxZ, false, true, post);
            this.riftflux$setTimberFaceBrightness(block, x, y, z, 1);
            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            this.riftflux$renderYCapMask(block, x, y, z, icon,
                    minX, minY, minZ, maxX, maxY, maxZ, true, true, post);
        } finally {
            this.enableAO = oldEnableAO;
            if (oldOverride == null) {
                this.clearOverrideBlockTexture();
            } else {
                this.setOverrideBlockTexture(oldOverride);
            }
            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            this.setRenderBounds(oldMinX, oldMinY, oldMinZ, oldMaxX, oldMaxY, oldMaxZ);
            this.riftflux$compositeLightingAvailable = oldCompositeLightingAvailable;
            this.riftflux$compositeOriginX = oldCompositeOriginX;
            this.riftflux$compositeOriginY = oldCompositeOriginY;
            this.riftflux$compositeOriginZ = oldCompositeOriginZ;
            this.riftflux$compositeMinX = oldCompositeMinX;
            this.riftflux$compositeMinY = oldCompositeMinY;
            this.riftflux$compositeMinZ = oldCompositeMinZ;
            this.riftflux$compositeMaxX = oldCompositeMaxX;
            this.riftflux$compositeMaxY = oldCompositeMaxY;
            this.riftflux$compositeMaxZ = oldCompositeMaxZ;
        }
    }

    /**
     * Emit a complete world base using one explicit sprite. This mirrors the
     * six face portion of RenderBlocks' standard renderer, while preserving
     * the normal face culling and the log-axis UV rotations set by the caller.
     */
    private void riftflux$setTimberFaceBrightness(Block block, int x, int y, int z, int face) {
        if (this.blockAccess == null) {
            return;
        }

        int centerBrightness = block.getMixedBrightnessForBlock(this.blockAccess, x, y, z);
        int brightness;
        switch (face) {
            case 0:
                brightness = this.renderMinY > 0.0D
                        ? centerBrightness
                        : block.getMixedBrightnessForBlock(this.blockAccess, x, y - 1, z);
                break;
            case 1:
                brightness = this.renderMaxY < 1.0D
                        ? centerBrightness
                        : block.getMixedBrightnessForBlock(this.blockAccess, x, y + 1, z);
                break;
            case 2:
                brightness = this.renderMinZ > 0.0D
                        ? centerBrightness
                        : block.getMixedBrightnessForBlock(this.blockAccess, x, y, z - 1);
                break;
            case 3:
                brightness = this.renderMaxZ < 1.0D
                        ? centerBrightness
                        : block.getMixedBrightnessForBlock(this.blockAccess, x, y, z + 1);
                break;
            case 4:
                brightness = this.renderMinX > 0.0D
                        ? centerBrightness
                        : block.getMixedBrightnessForBlock(this.blockAccess, x - 1, y, z);
                break;
            default:
                brightness = this.renderMaxX < 1.0D
                        ? centerBrightness
                        : block.getMixedBrightnessForBlock(this.blockAccess, x + 1, y, z);
                break;
        }
        Tessellator.instance.setBrightness(brightness);
    }

    /**
     * Reuse the exact smooth-light corner data vanilla calculated for the
     * live-log base. The Earthworks mask is emitted as smaller quads, so using
     * one hard-coded shade for each entire face made those quads visibly
     * disagree with the base texture and with adjacent blocks.
     */
    private void riftflux$applyCompositeLighting(int face, double worldX, double worldY, double worldZ) {
        if (!this.riftflux$compositeLightingAvailable
                || !this.riftflux$compositeFaceCaptured[face]) {
            return;
        }

        double u;
        double v;
        if (face == 0 || face == 1) {
            double sizeX = this.riftflux$compositeMaxX - this.riftflux$compositeMinX;
            double sizeZ = this.riftflux$compositeMaxZ - this.riftflux$compositeMinZ;
            if (sizeX <= 0.0D || sizeZ <= 0.0D) {
                return;
            }
            u = (worldX - (this.riftflux$compositeOriginX + this.riftflux$compositeMinX)) / sizeX;
            v = (worldZ - (this.riftflux$compositeOriginZ + this.riftflux$compositeMinZ)) / sizeZ;
        } else if (face == 2 || face == 3) {
            double sizeX = this.riftflux$compositeMaxX - this.riftflux$compositeMinX;
            double sizeY = this.riftflux$compositeMaxY - this.riftflux$compositeMinY;
            if (sizeX <= 0.0D || sizeY <= 0.0D) {
                return;
            }
            u = (worldX - (this.riftflux$compositeOriginX + this.riftflux$compositeMinX)) / sizeX;
            v = (worldY - (this.riftflux$compositeOriginY + this.riftflux$compositeMinY)) / sizeY;
        } else {
            double sizeZ = this.riftflux$compositeMaxZ - this.riftflux$compositeMinZ;
            double sizeY = this.riftflux$compositeMaxY - this.riftflux$compositeMinY;
            if (sizeZ <= 0.0D || sizeY <= 0.0D) {
                return;
            }
            u = (worldZ - (this.riftflux$compositeOriginZ + this.riftflux$compositeMinZ)) / sizeZ;
            v = (worldY - (this.riftflux$compositeOriginY + this.riftflux$compositeMinY)) / sizeY;
        }
        u = Math.max(0.0D, Math.min(1.0D, u));
        v = Math.max(0.0D, Math.min(1.0D, v));

        double wBottomLeft = (1.0D - u) * (1.0D - v);
        double wBottomRight = u * (1.0D - v);
        double wTopRight = u * v;
        double wTopLeft = (1.0D - u) * v;
        double weightTopLeft;
        double weightBottomLeft;
        double weightBottomRight;
        double weightTopRight;
        switch (face) {
            case 0:
                weightTopLeft = wTopLeft;
                weightBottomLeft = wBottomLeft;
                weightBottomRight = wBottomRight;
                weightTopRight = wTopRight;
                break;
            case 1:
                weightTopLeft = wTopRight;
                weightBottomLeft = wBottomRight;
                weightBottomRight = wBottomLeft;
                weightTopRight = wTopLeft;
                break;
            case 2:
                weightTopLeft = wTopLeft;
                weightBottomLeft = wTopRight;
                weightBottomRight = wBottomRight;
                weightTopRight = wBottomLeft;
                break;
            case 3:
                weightTopLeft = wTopLeft;
                weightBottomLeft = wBottomLeft;
                weightBottomRight = wBottomRight;
                weightTopRight = wTopRight;
                break;
            case 4:
                weightTopLeft = wTopRight;
                weightBottomLeft = wTopLeft;
                weightBottomRight = wBottomLeft;
                weightTopRight = wBottomRight;
                break;
            default:
                weightTopLeft = wBottomLeft;
                weightBottomLeft = wBottomRight;
                weightBottomRight = wTopLeft;
                weightTopRight = wTopRight;
                break;
        }

        int offset = face * 4;
        Tessellator tessellator = Tessellator.instance;
        tessellator.setColorOpaque_F(
                (float) (this.riftflux$compositeRed[offset] * weightTopLeft
                        + this.riftflux$compositeRed[offset + 1] * weightBottomLeft
                        + this.riftflux$compositeRed[offset + 2] * weightBottomRight
                        + this.riftflux$compositeRed[offset + 3] * weightTopRight),
                (float) (this.riftflux$compositeGreen[offset] * weightTopLeft
                        + this.riftflux$compositeGreen[offset + 1] * weightBottomLeft
                        + this.riftflux$compositeGreen[offset + 2] * weightBottomRight
                        + this.riftflux$compositeGreen[offset + 3] * weightTopRight),
                (float) (this.riftflux$compositeBlue[offset] * weightTopLeft
                        + this.riftflux$compositeBlue[offset + 1] * weightBottomLeft
                        + this.riftflux$compositeBlue[offset + 2] * weightBottomRight
                        + this.riftflux$compositeBlue[offset + 3] * weightTopRight));

        double low = (this.riftflux$compositeBrightness[offset] & 0xFFFF) * weightTopLeft
                + (this.riftflux$compositeBrightness[offset + 1] & 0xFFFF) * weightBottomLeft
                + (this.riftflux$compositeBrightness[offset + 2] & 0xFFFF) * weightBottomRight
                + (this.riftflux$compositeBrightness[offset + 3] & 0xFFFF) * weightTopRight;
        double high = ((this.riftflux$compositeBrightness[offset] >>> 16) & 0xFFFF) * weightTopLeft
                + ((this.riftflux$compositeBrightness[offset + 1] >>> 16) & 0xFFFF) * weightBottomLeft
                + ((this.riftflux$compositeBrightness[offset + 2] >>> 16) & 0xFFFF) * weightBottomRight
                + ((this.riftflux$compositeBrightness[offset + 3] >>> 16) & 0xFFFF) * weightTopRight;
        int lowValue = Math.max(0, Math.min(0xFFFF, (int) Math.round(low)));
        int highValue = Math.max(0, Math.min(0xFFFF, (int) Math.round(high)));
        tessellator.setBrightness((highValue << 16) | lowValue);
    }

    private void riftflux$addCompositeVertex(int face, double x, double y, double z,
                                              IIcon icon, double u, double v) {
        this.riftflux$applyCompositeLighting(face, x, y, z);
        Tessellator.instance.addVertexWithUV(
                x, y, z, icon.getInterpolatedU(u), icon.getInterpolatedV(v));
    }

    private boolean riftflux$renderBaseFacesWithIcon(Block block, int x, int y, int z, IIcon icon) {
        return this.riftflux$renderBaseFacesWithIcon(block, x, y, z, icon, false);
    }

    private boolean riftflux$renderBaseFacesWithIcon(Block block, int x, int y, int z,
                                                     IIcon icon, boolean uniformLighting) {
        if (icon == null || this.blockAccess == null) {
            return false;
        }

        IIcon oldOverride = this.overrideBlockTexture;
        this.riftflux$beginCompositeLightingCapture();
        try {
            this.setOverrideBlockTexture(icon);
            // Keep RenderBlocks' normal AO, brightness interpolation, face
            // culling, and partial-bound handling. The old hand-written
            // six-face path forced flat 0.5/0.8/0.6 shades and caused the
            // visible seams between Earthworks wall parts.
            boolean rendered = this.renderStandardBlock(block, x, y, z);
            this.riftflux$finishCompositeLightingCapture();
            return rendered;
        } finally {
            this.riftflux$capturingCompositeLighting = false;
            if (oldOverride == null) {
                this.clearOverrideBlockTexture();
            } else {
                this.setOverrideBlockTexture(oldOverride);
            }
        }
    }

    private void riftflux$renderInventoryWallCapOverlay(EarthworksBlockTypes.WallBlock wall, Block block,
                                                         boolean post) {
        IIcon icon = wall.getTimberCapOverlayIcon();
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
            // Item rendering already supplies the model brightness through
            // GL color. Keep this overlay neutral instead of applying a
            // second face-shade multiplier to the inventory icon.
            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            this.riftflux$renderYCapMask(block, 0, 0, 0, icon,
                    minX, minY, minZ, maxX, maxY, maxZ, false, true, post);
            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            this.riftflux$renderYCapMask(block, 0, 0, 0, icon,
                    minX, minY, minZ, maxX, maxY, maxZ, true, true, post);
            tessellator.draw();
        } finally {
            this.enableAO = oldEnableAO;
            this.setRenderBounds(minX, minY, minZ, maxX, maxY, maxZ);
        }
    }

    private void riftflux$renderInventoryFacesWithIcon(Block block, IIcon icon) {
        Tessellator tessellator = Tessellator.instance;
        IIcon oldOverride = this.overrideBlockTexture;
        try {
            this.setOverrideBlockTexture(icon);
            tessellator.startDrawingQuads();
            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            tessellator.setNormal(0.0F, -1.0F, 0.0F);
            this.renderFaceYNeg(block, 0.0D, 0.0D, 0.0D, icon);
            tessellator.setNormal(0.0F, 1.0F, 0.0F);
            this.renderFaceYPos(block, 0.0D, 0.0D, 0.0D, icon);
            tessellator.setNormal(0.0F, 0.0F, -1.0F);
            this.renderFaceZNeg(block, 0.0D, 0.0D, 0.0D, icon);
            tessellator.setNormal(0.0F, 0.0F, 1.0F);
            this.renderFaceZPos(block, 0.0D, 0.0D, 0.0D, icon);
            tessellator.setNormal(-1.0F, 0.0F, 0.0F);
            this.renderFaceXNeg(block, 0.0D, 0.0D, 0.0D, icon);
            tessellator.setNormal(1.0F, 0.0F, 0.0F);
            this.renderFaceXPos(block, 0.0D, 0.0D, 0.0D, icon);
            tessellator.draw();
        } finally {
            if (oldOverride == null) {
                this.clearOverrideBlockTexture();
            } else {
                this.setOverrideBlockTexture(oldOverride);
            }
            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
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
     * Render only the original Earthworks overlay pixels over a live log-side
     * base. Timber blocks keep the light interior columns. A timber wall's
     * post cap keeps the original 6x6 wall panel at its natural pixel size,
     * centered inside the 7x7 cap area backed by the live log sprite. Side
     * connection caps retain their existing wall-panel mapping.
     */
    private void riftflux$renderYCapMask(Block block, int x, int y, int z, IIcon icon,
                                          double minX, double minY, double minZ,
                                          double maxX, double maxY, double maxZ,
                                          boolean top, boolean wallCap, boolean wallPostCap) {
        this.riftflux$renderYCapMask(block, x, y, z, icon,
                minX, minY, minZ, maxX, maxY, maxZ,
                top, wallCap, wallPostCap, null);
    }

    private void riftflux$renderYCapMask(Block block, int x, int y, int z, IIcon icon,
                                          double minX, double minY, double minZ,
                                          double maxX, double maxY, double maxZ,
                                          boolean top, boolean wallCap, boolean wallPostCap,
                                          EarthworksBlockTypes.RotatedBlock timber) {
        if (!this.riftflux$shouldRenderCapFace(block, x, y, z, top ? 1 : 0)) {
            return;
        }

        Tessellator.instance.setNormal(0.0F, top ? 1.0F : -1.0F, 0.0F);
        if (wallPostCap) {
            // The post cap is an 8x8 part. The live log side supplies the
            // centered 7x7 base; emit the original wall sprite's center 6x6
            // as one explicit quad over it. One quad prevents the panel from
            // being lost to pixel-mask/culling seams between 36 tiny quads.
            double baseMinX = (minX + maxX) * 0.5D
                    - (RIFTFLUX_WALL_CAP_BASE_PIXELS / 32.0D);
            double baseMinZ = (minZ + maxZ) * 0.5D
                    - (RIFTFLUX_WALL_CAP_BASE_PIXELS / 32.0D);
            double overlayMinX = baseMinX
                    + (RIFTFLUX_WALL_CAP_OVERLAY_MARGIN / 16.0D);
            double overlayMinZ = baseMinZ
                    + (RIFTFLUX_WALL_CAP_OVERLAY_MARGIN / 16.0D);
            this.riftflux$renderYFace(block, x, y, z, icon,
                    overlayMinX, overlayMinX + 6.0D / 16.0D,
                    top ? maxY + RIFTFLUX_TIMBER_CAP_OFFSET : minY - RIFTFLUX_TIMBER_CAP_OFFSET,
                    overlayMinZ, overlayMinZ + 6.0D / 16.0D, top,
                    RIFTFLUX_WALL_CAP_OVERLAY_MIN,
                    RIFTFLUX_WALL_CAP_OVERLAY_MAX,
                    RIFTFLUX_WALL_CAP_OVERLAY_MIN,
                    RIFTFLUX_WALL_CAP_OVERLAY_MAX,
                    true);
            return;
        }

        for (int v = 0; v < 16; v++) {
            int u = 0;
            while (u < 16) {
                while (u < 16 && !riftflux$isTimberOverlayPixel(u, v, wallCap, timber)) {
                    u++;
                }
                int runStart = u;
                while (u < 16 && riftflux$isTimberOverlayPixel(u, v, wallCap, timber)) {
                    u++;
                }
                if (runStart == u) {
                    continue;
                }
                double sourceU0 = runStart;
                double sourceU1 = u;
                double sourceV0 = v;
                double sourceV1 = v + 1.0D;
                double quadMinX;
                double quadMaxX;
                double quadMinZ;
                double quadMaxZ;
                quadMinX = minX + (sourceU0 / 16.0D) * (maxX - minX);
                quadMaxX = minX + (sourceU1 / 16.0D) * (maxX - minX);
                quadMinZ = minZ + (sourceV0 / 16.0D) * (maxZ - minZ);
                quadMaxZ = minZ + (sourceV1 / 16.0D) * (maxZ - minZ);
                this.riftflux$renderYFace(block, x, y, z, icon,
                        quadMinX, quadMaxX,
                        top ? maxY + RIFTFLUX_TIMBER_CAP_OFFSET : minY - RIFTFLUX_TIMBER_CAP_OFFSET,
                        quadMinZ, quadMaxZ, top,
                        sourceU0, sourceU1, sourceV0, sourceV1, true);
            }
        }
    }

    private void riftflux$renderXCapMask(Block block, int x, int y, int z, IIcon icon,
                                          double minX, double minY, double minZ,
                                          double maxX, double maxY, double maxZ,
                                          boolean positive, boolean wallCap) {
        this.riftflux$renderXCapMask(block, x, y, z, icon,
                minX, minY, minZ, maxX, maxY, maxZ, positive, wallCap, null);
    }

    private void riftflux$renderXCapMask(Block block, int x, int y, int z, IIcon icon,
                                          double minX, double minY, double minZ,
                                          double maxX, double maxY, double maxZ,
                                          boolean positive, boolean wallCap,
                                          EarthworksBlockTypes.RotatedBlock timber) {
        if (!this.riftflux$shouldRenderCapFace(block, x, y, z, positive ? 5 : 4)) {
            return;
        }

        Tessellator.instance.setNormal(positive ? 1.0F : -1.0F, 0.0F, 0.0F);
        for (int v = 0; v < 16; v++) {
            int u = 0;
            while (u < 16) {
                while (u < 16 && !riftflux$isTimberOverlayPixel(u, v, wallCap, timber)) {
                    u++;
                }
                int runStart = u;
                while (u < 16 && riftflux$isTimberOverlayPixel(u, v, wallCap, timber)) {
                    u++;
                }
                if (runStart == u) {
                    continue;
                }
                double sourceU0 = runStart;
                double sourceU1 = u;
                double sourceV0 = v;
                double sourceV1 = v + 1.0D;
                double quadMinZ = minZ + (sourceU0 / 16.0D) * (maxZ - minZ);
                double quadMaxZ = minZ + (sourceU1 / 16.0D) * (maxZ - minZ);
                double quadMinY = minY + (sourceV0 / 16.0D) * (maxY - minY);
                double quadMaxY = minY + (sourceV1 / 16.0D) * (maxY - minY);
                this.riftflux$renderXFace(block, x, y, z, icon,
                        positive ? maxX + RIFTFLUX_TIMBER_CAP_OFFSET : minX - RIFTFLUX_TIMBER_CAP_OFFSET,
                        quadMinY, quadMaxY, quadMinZ, quadMaxZ, positive,
                        sourceU0, sourceU1, sourceV0, sourceV1, false);
            }
        }
    }

    private void riftflux$renderZCapMask(Block block, int x, int y, int z, IIcon icon,
                                          double minX, double minY, double minZ,
                                          double maxX, double maxY, double maxZ,
                                          boolean positive, boolean wallCap) {
        this.riftflux$renderZCapMask(block, x, y, z, icon,
                minX, minY, minZ, maxX, maxY, maxZ, positive, wallCap, null);
    }

    private void riftflux$renderZCapMask(Block block, int x, int y, int z, IIcon icon,
                                          double minX, double minY, double minZ,
                                          double maxX, double maxY, double maxZ,
                                          boolean positive, boolean wallCap,
                                          EarthworksBlockTypes.RotatedBlock timber) {
        if (!this.riftflux$shouldRenderCapFace(block, x, y, z, positive ? 3 : 2)) {
            return;
        }

        Tessellator.instance.setNormal(0.0F, 0.0F, positive ? 1.0F : -1.0F);
        for (int v = 0; v < 16; v++) {
            int u = 0;
            while (u < 16) {
                while (u < 16 && !riftflux$isTimberOverlayPixel(u, v, wallCap, timber)) {
                    u++;
                }
                int runStart = u;
                while (u < 16 && riftflux$isTimberOverlayPixel(u, v, wallCap, timber)) {
                    u++;
                }
                if (runStart == u) {
                    continue;
                }
                double sourceU0 = runStart;
                double sourceU1 = u;
                double sourceV0 = v;
                double sourceV1 = v + 1.0D;
                double quadMinX = minX + (sourceU0 / 16.0D) * (maxX - minX);
                double quadMaxX = minX + (sourceU1 / 16.0D) * (maxX - minX);
                double quadMinY = minY + (sourceV0 / 16.0D) * (maxY - minY);
                double quadMaxY = minY + (sourceV1 / 16.0D) * (maxY - minY);
                this.riftflux$renderZFace(block, x, y, z, icon,
                        quadMinX, quadMaxX, quadMinY, quadMaxY,
                        positive ? maxZ + RIFTFLUX_TIMBER_CAP_OFFSET : minZ - RIFTFLUX_TIMBER_CAP_OFFSET,
                        positive, sourceU0, sourceU1, sourceV0, sourceV1, true);
            }
        }
    }

    private static boolean riftflux$isTimberOverlayPixel(
            int u,
            int v,
            boolean wallCap,
            EarthworksBlockTypes.RotatedBlock timber
    ) {
        if (wallCap) {
            return u >= RIFTFLUX_WALL_CAP_OVERLAY_MIN
                    && u < RIFTFLUX_WALL_CAP_OVERLAY_MAX
                    && v >= RIFTFLUX_WALL_CAP_OVERLAY_MIN
                    && v < RIFTFLUX_WALL_CAP_OVERLAY_MAX;
        }
        // A null timber means the live-log edge pass. Timber overlays no
        // longer replace the whole face; only the two original dark border
        // columns are sampled from the resource-pack log.
        return timber == null
                ? u == 0 || u == 15
                : (timber.getTimberOverlayMaskRow(v) & (1 << u)) != 0;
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
            // Match RenderBlocks.renderFaceYPos winding. Custom quads are
            // back-face culled by some clients/shaders, so winding must agree
            // with the vanilla +Y face instead of only setting the normal.
            this.riftflux$addCompositeVertex(1, x1, py, z1, icon, uMaxXMaxZ, vMaxXMaxZ);
            this.riftflux$addCompositeVertex(1, x1, py, z0, icon, uMaxXMinZ, vMaxXMinZ);
            this.riftflux$addCompositeVertex(1, x0, py, z0, icon, uMinXMinZ, vMinXMinZ);
            this.riftflux$addCompositeVertex(1, x0, py, z1, icon, uMinXMaxZ, vMinXMaxZ);
        } else {
            this.riftflux$addCompositeVertex(0, x0, py, z1, icon, uMinXMaxZ, vMinXMaxZ);
            this.riftflux$addCompositeVertex(0, x1, py, z1, icon, uMaxXMaxZ, vMaxXMaxZ);
            this.riftflux$addCompositeVertex(0, x1, py, z0, icon, uMaxXMinZ, vMaxXMinZ);
            this.riftflux$addCompositeVertex(0, x0, py, z0, icon, uMinXMinZ, vMinXMinZ);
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
            this.riftflux$addCompositeVertex(5, px, y0, z1, icon, uMinYMaxZ, vMinYMaxZ);
            this.riftflux$addCompositeVertex(5, px, y0, z0, icon, uMinYMinZ, vMinYMinZ);
            this.riftflux$addCompositeVertex(5, px, y1, z0, icon, uMaxYMinZ, vMaxYMinZ);
            this.riftflux$addCompositeVertex(5, px, y1, z1, icon, uMaxYMaxZ, vMaxYMaxZ);
        } else {
            this.riftflux$addCompositeVertex(4, px, y1, z1, icon, uMaxYMaxZ, vMaxYMaxZ);
            this.riftflux$addCompositeVertex(4, px, y1, z0, icon, uMaxYMinZ, vMaxYMinZ);
            this.riftflux$addCompositeVertex(4, px, y0, z0, icon, uMinYMinZ, vMinYMinZ);
            this.riftflux$addCompositeVertex(4, px, y0, z1, icon, uMinYMaxZ, vMinYMaxZ);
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
            this.riftflux$addCompositeVertex(3, x0, y0, pz, icon, uMinXMinY, vMinXMinY);
            this.riftflux$addCompositeVertex(3, x1, y0, pz, icon, uMaxXMinY, vMaxXMinY);
            this.riftflux$addCompositeVertex(3, x1, y1, pz, icon, uMaxXMaxY, vMaxXMaxY);
            this.riftflux$addCompositeVertex(3, x0, y1, pz, icon, uMinXMaxY, vMinXMaxY);
        } else {
            this.riftflux$addCompositeVertex(2, x1, y0, pz, icon, uMaxXMinY, vMaxXMinY);
            this.riftflux$addCompositeVertex(2, x0, y0, pz, icon, uMinXMinY, vMinXMinY);
            this.riftflux$addCompositeVertex(2, x0, y1, pz, icon, uMinXMaxY, vMinXMaxY);
            this.riftflux$addCompositeVertex(2, x1, y1, pz, icon, uMaxXMaxY, vMaxXMaxY);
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
