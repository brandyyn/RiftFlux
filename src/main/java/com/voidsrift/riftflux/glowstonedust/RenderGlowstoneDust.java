package com.voidsrift.riftflux.glowstonedust;

import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;
import com.voidsrift.riftflux.tweaks.ladder.client.RFRenderIds;
import com.voidsrift.riftflux.util.RFTessellatorCompat;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

@ThreadSafeISBRH(perThread = false)
public class RenderGlowstoneDust implements ISimpleBlockRenderingHandler {

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
        if (modelId != RFRenderIds.glowstoneDustRenderId) {
            return false;
        }

        Tessellator tessellator = RFTessellatorCompat.current();
        int meta = world.getBlockMetadata(x, y, z);
        IIcon cross = BlockGlowstoneDust.getCrossIcon();
        IIcon line = BlockGlowstoneDust.getLineIcon();
        IIcon crossOverlay = BlockGlowstoneDust.getCrossOverlayIcon();
        IIcon lineOverlay = BlockGlowstoneDust.getLineOverlayIcon();
        tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));

        float red = 1.0F;
        float green = 1.0F;
        float blue = 1.0F;
        if (meta > 0) {
            float litAmount = (float) meta / 7.0F;
            red = litAmount * 0.7F + 0.3F;
            green = litAmount * litAmount * 0.4F + 0.3F;
            blue = 0.3F;
            if (green < 0.0F) {
                green = 0.0F;
            }
        }
        tessellator.setColorOpaque_F(red, green, blue);

        Block westBlock = world.getBlock(x - 1, y, z);
        Block eastBlock = world.getBlock(x + 1, y, z);
        Block northBlock = world.getBlock(x, y, z - 1);
        Block southBlock = world.getBlock(x, y, z + 1);
        Block upBlock = world.getBlock(x, y + 1, z);
        Block westUpBlock = null;
        Block eastUpBlock = null;
        Block northUpBlock = null;
        Block southUpBlock = null;

        boolean west = westBlock == BlockGlowstoneDust.instance
                || !westBlock.isBlockNormalCube()
                && BlockGlowstoneDust.canConnect(world, x - 1, y - 1, z, -1);
        boolean east = eastBlock == BlockGlowstoneDust.instance
                || !eastBlock.isBlockNormalCube()
                && BlockGlowstoneDust.canConnect(world, x + 1, y - 1, z, -1);
        boolean north = northBlock == BlockGlowstoneDust.instance
                || !northBlock.isBlockNormalCube()
                && BlockGlowstoneDust.canConnect(world, x, y - 1, z - 1, -1);
        boolean south = southBlock == BlockGlowstoneDust.instance
                || !southBlock.isBlockNormalCube()
                && BlockGlowstoneDust.canConnect(world, x, y - 1, z + 1, -1);

        if (!upBlock.isBlockNormalCube()) {
            westUpBlock = world.getBlock(x - 1, y + 1, z);
            eastUpBlock = world.getBlock(x + 1, y + 1, z);
            northUpBlock = world.getBlock(x, y + 1, z - 1);
            southUpBlock = world.getBlock(x, y + 1, z + 1);
            if (westBlock.isBlockNormalCube() && westUpBlock == BlockGlowstoneDust.instance) {
                west = true;
            }
            if (eastBlock.isBlockNormalCube() && eastUpBlock == BlockGlowstoneDust.instance) {
                east = true;
            }
            if (northBlock.isBlockNormalCube() && northUpBlock == BlockGlowstoneDust.instance) {
                north = true;
            }
            if (southBlock.isBlockNormalCube() && southUpBlock == BlockGlowstoneDust.instance) {
                south = true;
            }
        }

        float minX = x;
        float maxX = x + 1;
        float minZ = z;
        float maxZ = z + 1;
        int shape = 0;
        if ((west || east) && !north && !south) {
            shape = 1;
        }
        if ((north || south) && !east && !west) {
            shape = 2;
        }

        if (shape == 0) {
            int uMin = 0;
            int vMin = 0;
            int uMax = 16;
            int vMax = 16;
            if (!west) {
                minX += 0.3125F;
                uMin += 5;
            }
            if (!east) {
                maxX -= 0.3125F;
                uMax -= 5;
            }
            if (!north) {
                minZ += 0.3125F;
                vMin += 5;
            }
            if (!south) {
                maxZ -= 0.3125F;
                vMax -= 5;
            }

            tessellator.addVertexWithUV(maxX, y + 0.015625D, maxZ, cross.getInterpolatedU(uMax), cross.getInterpolatedV(vMax));
            tessellator.addVertexWithUV(maxX, y + 0.015625D, minZ, cross.getInterpolatedU(uMax), cross.getInterpolatedV(vMin));
            tessellator.addVertexWithUV(minX, y + 0.015625D, minZ, cross.getInterpolatedU(uMin), cross.getInterpolatedV(vMin));
            tessellator.addVertexWithUV(minX, y + 0.015625D, maxZ, cross.getInterpolatedU(uMin), cross.getInterpolatedV(vMax));

            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            tessellator.addVertexWithUV(maxX, y + 0.015625D, maxZ, crossOverlay.getInterpolatedU(uMax), crossOverlay.getInterpolatedV(vMax));
            tessellator.addVertexWithUV(maxX, y + 0.015625D, minZ, crossOverlay.getInterpolatedU(uMax), crossOverlay.getInterpolatedV(vMin));
            tessellator.addVertexWithUV(minX, y + 0.015625D, minZ, crossOverlay.getInterpolatedU(uMin), crossOverlay.getInterpolatedV(vMin));
            tessellator.addVertexWithUV(minX, y + 0.015625D, maxZ, crossOverlay.getInterpolatedU(uMin), crossOverlay.getInterpolatedV(vMax));
        } else if (shape == 1) {
            tessellator.addVertexWithUV(maxX, y + 0.015625D, maxZ, line.getMaxU(), line.getMaxV());
            tessellator.addVertexWithUV(maxX, y + 0.015625D, minZ, line.getMaxU(), line.getMinV());
            tessellator.addVertexWithUV(minX, y + 0.015625D, minZ, line.getMinU(), line.getMinV());
            tessellator.addVertexWithUV(minX, y + 0.015625D, maxZ, line.getMinU(), line.getMaxV());

            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            tessellator.addVertexWithUV(maxX, y + 0.015625D, maxZ, lineOverlay.getMaxU(), lineOverlay.getMaxV());
            tessellator.addVertexWithUV(maxX, y + 0.015625D, minZ, lineOverlay.getMaxU(), lineOverlay.getMinV());
            tessellator.addVertexWithUV(minX, y + 0.015625D, minZ, lineOverlay.getMinU(), lineOverlay.getMinV());
            tessellator.addVertexWithUV(minX, y + 0.015625D, maxZ, lineOverlay.getMinU(), lineOverlay.getMaxV());
        } else {
            tessellator.addVertexWithUV(maxX, y + 0.015625D, maxZ, line.getMaxU(), line.getMaxV());
            tessellator.addVertexWithUV(maxX, y + 0.015625D, minZ, line.getMinU(), line.getMaxV());
            tessellator.addVertexWithUV(minX, y + 0.015625D, minZ, line.getMinU(), line.getMinV());
            tessellator.addVertexWithUV(minX, y + 0.015625D, maxZ, line.getMaxU(), line.getMinV());

            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            tessellator.addVertexWithUV(maxX, y + 0.015625D, maxZ, lineOverlay.getMaxU(), lineOverlay.getMaxV());
            tessellator.addVertexWithUV(maxX, y + 0.015625D, minZ, lineOverlay.getMinU(), lineOverlay.getMaxV());
            tessellator.addVertexWithUV(minX, y + 0.015625D, minZ, lineOverlay.getMinU(), lineOverlay.getMinV());
            tessellator.addVertexWithUV(minX, y + 0.015625D, maxZ, lineOverlay.getMaxU(), lineOverlay.getMinV());
        }

        if (!upBlock.isBlockNormalCube()) {
            if (westBlock.isBlockNormalCube() && westUpBlock == BlockGlowstoneDust.instance) {
                tessellator.setColorOpaque_F(red, green, blue);
                tessellator.addVertexWithUV(x + 0.015625D, y + 1.021875D, z + 1, line.getMaxU(), line.getMinV());
                tessellator.addVertexWithUV(x + 0.015625D, y, z + 1, line.getMinU(), line.getMinV());
                tessellator.addVertexWithUV(x + 0.015625D, y, z, line.getMinU(), line.getMaxV());
                tessellator.addVertexWithUV(x + 0.015625D, y + 1.021875D, z, line.getMaxU(), line.getMaxV());

                tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
                tessellator.addVertexWithUV(x + 0.015625D, y + 1.021875D, z + 1, lineOverlay.getMaxU(), lineOverlay.getMinV());
                tessellator.addVertexWithUV(x + 0.015625D, y, z + 1, lineOverlay.getMinU(), lineOverlay.getMinV());
                tessellator.addVertexWithUV(x + 0.015625D, y, z, lineOverlay.getMinU(), lineOverlay.getMaxV());
                tessellator.addVertexWithUV(x + 0.015625D, y + 1.021875D, z, lineOverlay.getMaxU(), lineOverlay.getMaxV());
            }
            if (eastBlock.isBlockNormalCube() && eastUpBlock == BlockGlowstoneDust.instance) {
                tessellator.setColorOpaque_F(red, green, blue);
                tessellator.addVertexWithUV(x + 0.984375D, y, z + 1, line.getMinU(), line.getMaxV());
                tessellator.addVertexWithUV(x + 0.984375D, y + 1.021875D, z + 1, line.getMaxU(), line.getMaxV());
                tessellator.addVertexWithUV(x + 0.984375D, y + 1.021875D, z, line.getMaxU(), line.getMinV());
                tessellator.addVertexWithUV(x + 0.984375D, y, z, line.getMinU(), line.getMinV());

                tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
                tessellator.addVertexWithUV(x + 0.984375D, y, z + 1, lineOverlay.getMinU(), lineOverlay.getMaxV());
                tessellator.addVertexWithUV(x + 0.984375D, y + 1.021875D, z + 1, lineOverlay.getMaxU(), lineOverlay.getMaxV());
                tessellator.addVertexWithUV(x + 0.984375D, y + 1.021875D, z, lineOverlay.getMaxU(), lineOverlay.getMinV());
                tessellator.addVertexWithUV(x + 0.984375D, y, z, lineOverlay.getMinU(), lineOverlay.getMinV());
            }
            if (northBlock.isBlockNormalCube() && northUpBlock == BlockGlowstoneDust.instance) {
                tessellator.setColorOpaque_F(red, green, blue);
                tessellator.addVertexWithUV(x + 1, y, z + 0.015625D, line.getMinU(), line.getMaxV());
                tessellator.addVertexWithUV(x + 1, y + 1.021875D, z + 0.015625D, line.getMaxU(), line.getMaxV());
                tessellator.addVertexWithUV(x, y + 1.021875D, z + 0.015625D, line.getMaxU(), line.getMinV());
                tessellator.addVertexWithUV(x, y, z + 0.015625D, line.getMinU(), line.getMinV());

                tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
                tessellator.addVertexWithUV(x + 1, y, z + 0.015625D, lineOverlay.getMinU(), lineOverlay.getMaxV());
                tessellator.addVertexWithUV(x + 1, y + 1.021875D, z + 0.015625D, lineOverlay.getMaxU(), lineOverlay.getMaxV());
                tessellator.addVertexWithUV(x, y + 1.021875D, z + 0.015625D, lineOverlay.getMaxU(), lineOverlay.getMinV());
                tessellator.addVertexWithUV(x, y, z + 0.015625D, lineOverlay.getMinU(), lineOverlay.getMinV());
            }
            if (southBlock.isBlockNormalCube() && southUpBlock == BlockGlowstoneDust.instance) {
                tessellator.setColorOpaque_F(red, green, blue);
                tessellator.addVertexWithUV(x + 1, y + 1.021875D, z + 0.984375D, line.getMaxU(), line.getMinV());
                tessellator.addVertexWithUV(x + 1, y, z + 0.984375D, line.getMinU(), line.getMinV());
                tessellator.addVertexWithUV(x, y, z + 0.984375D, line.getMinU(), line.getMaxV());
                tessellator.addVertexWithUV(x, y + 1.021875D, z + 0.984375D, line.getMaxU(), line.getMaxV());

                tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
                tessellator.addVertexWithUV(x + 1, y + 1.021875D, z + 0.984375D, lineOverlay.getMaxU(), lineOverlay.getMinV());
                tessellator.addVertexWithUV(x + 1, y, z + 0.984375D, lineOverlay.getMinU(), lineOverlay.getMinV());
                tessellator.addVertexWithUV(x, y, z + 0.984375D, lineOverlay.getMinU(), lineOverlay.getMaxV());
                tessellator.addVertexWithUV(x, y + 1.021875D, z + 0.984375D, lineOverlay.getMaxU(), lineOverlay.getMaxV());
            }
        }

        return true;
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return false;
    }

    @Override
    public int getRenderId() {
        return RFRenderIds.glowstoneDustRenderId;
    }
}
