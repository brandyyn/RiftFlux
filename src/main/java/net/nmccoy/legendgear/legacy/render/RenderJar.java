package net.nmccoy.legendgear.legacy.render;

import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;
import net.nmccoy.legendgear.legacy.client.ClientProxy;

@ThreadSafeISBRH(perThread = false)
public class RenderJar implements ISimpleBlockRenderingHandler {
    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
        int height = 0;
        for (int i = 0; i < 8; ++i) {
            byte radius = 0;
            byte segmentHeight = 1;
            if (i == 0) {
                radius = 4;
            }
            if (i == 1) {
                radius = 3;
            }
            if (i == 2) {
                radius = 4;
            }
            if (i == 3) {
                radius = 5;
                segmentHeight = 2;
            }
            if (i == 4) {
                radius = 6;
                segmentHeight = 3;
            }
            if (i == 5) {
                radius = 7;
                segmentHeight = 5;
            }
            if (i == 6) {
                radius = 6;
                segmentHeight = 2;
            }
            if (i == 7) {
                radius = 4;
            }

            float halfWidth = radius / 16.0F;
            float maxY = 1.0F - height / 16.0F;
            float minY = 1.0F - (height + segmentHeight) / 16.0F;
            height += segmentHeight;
            renderer.setRenderBounds(0.5F - halfWidth, minY, 0.5F - halfWidth, 0.5F + halfWidth, maxY, 0.5F + halfWidth);
            renderer.renderStandardBlock(block, x, y, z);
        }

        renderer.setRenderBounds(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
        return true;
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return false;
    }

    @Override
    public int getRenderId() {
        return ClientProxy.jarRenderID;
    }
}
