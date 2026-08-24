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

    @Shadow public abstract void setRenderBounds(double minX, double minY, double minZ,
                                                  double maxX, double maxY, double maxZ);

    @Shadow public abstract boolean renderStandardBlock(Block block, int x, int y, int z);

    @Shadow public abstract void renderFaceYNeg(Block block, double x, double y, double z, IIcon icon);
    @Shadow public abstract void renderFaceYPos(Block block, double x, double y, double z, IIcon icon);
    @Shadow public abstract void renderFaceZNeg(Block block, double x, double y, double z, IIcon icon);
    @Shadow public abstract void renderFaceZPos(Block block, double x, double y, double z, IIcon icon);
    @Shadow public abstract void renderFaceXNeg(Block block, double x, double y, double z, IIcon icon);
    @Shadow public abstract void renderFaceXPos(Block block, double x, double y, double z, IIcon icon);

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
            this.riftflux$renderInventoryPart(wall, block, metadata);

            this.setRenderBounds(0.3125D, 0.0D, 0.0D, 0.6875D, 0.8125D, 1.0D);
            this.riftflux$renderInventoryPart(wall, block, metadata);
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
        if (post) {
            wall.beginPostRender();
        } else {
            wall.beginSideRender();
        }
        try {
            this.setRenderBounds(minX, minY, minZ, maxX, maxY, maxZ);
            return this.renderStandardBlock(block, x, y, z);
        } finally {
            wall.endRender();
        }
    }

    private void riftflux$renderInventoryPart(EarthworksBlockTypes.WallBlock wall, Block block, int metadata) {
        Tessellator tessellator = Tessellator.instance;
        wall.beginItemRender();
        try {
            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        } finally {
            try {
                this.riftflux$renderInventoryFace(block, wall.getIcon(0, metadata), 0, tessellator);
                this.riftflux$renderInventoryFace(block, wall.getIcon(1, metadata), 1, tessellator);
                this.riftflux$renderInventoryFace(block, wall.getIcon(2, metadata), 2, tessellator);
                this.riftflux$renderInventoryFace(block, wall.getIcon(3, metadata), 3, tessellator);
                this.riftflux$renderInventoryFace(block, wall.getIcon(4, metadata), 4, tessellator);
                this.riftflux$renderInventoryFace(block, wall.getIcon(5, metadata), 5, tessellator);
            } finally {
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                wall.endRender();
            }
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
