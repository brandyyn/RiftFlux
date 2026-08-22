/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler
 *  net.minecraft.block.Block
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.RenderBlocks
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Blocks
 *  net.minecraft.world.IBlockAccess
 */
package terraWorld.terraArts.Client.Render;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import terraWorld.terraArts.Common.Block.BlockTAChest;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;
import terraWorld.terraArts.Utils.TAConfig;

public class ChestRenderer
implements ISimpleBlockRenderingHandler {
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
    }

    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
        if (block instanceof BlockTAChest) {
            BlockTAChest taChest = (BlockTAChest)block;
            TileEntityTAChest chest = (TileEntityTAChest)world.getTileEntity(x, y, z);
            if (chest.textureIndex < 0) chest.initChest();
            int metadata = world.getBlockMetadata(x, y, z);
            int type = taChest.type;
            renderer.setOverrideBlockTexture(taChest.allOverlays[0]);
            renderer.setRenderBounds(-0.001, 0.999, -0.001, 1.001, 1.001, 1.001);
            renderer.renderStandardBlock(Blocks.glass, x, y, z);
            renderer.setRenderBounds(-0.001, -0.001, -0.001, 1.001, 0.001, 1.001);
            renderer.renderStandardBlock(Blocks.glass, x, y, z);
            renderer.setOverrideBlockTexture(taChest.allOverlays[1]);
            renderer.setRenderBounds(-0.001, 0.001, -0.001, 1.001, 0.999, 1.001);
            renderer.renderStandardBlock(Blocks.glass, x, y, z);
            renderer.setRenderBounds(0.5, 0.5, 0.5, 0.5, 0.5, 0.5);
            switch (metadata) {
                case 2: {
                    renderer.setRenderBounds(0.001, 0.001, -0.002, 0.999, 0.999, 0.999);
                    break;
                }
                case 3: {
                    renderer.setRenderBounds(0.001, 0.001, 0.001, 0.999, 0.999, 1.002);
                    break;
                }
                case 4: {
                    renderer.setRenderBounds(-0.002, 0.001, 0.001, 0.999, 0.999, 0.999);
                    break;
                }
                case 5: {
                    renderer.setRenderBounds(0.001, 0.001, 0.001, 1.002, 0.999, 0.999);
                }
            }
            float rC = 1.0f;
            float gC = 1.0f;
            float bC = 1.0f;
            switch (type) {
                case 0: {
                    break;
                }
                case 1: {
                    bC = 0.0f;
                    break;
                }
                case 2: {
                    rC = 0.0f;
                    break;
                }
                case 3: {
                    gC = 0.0f;
                    bC = 0.0f;
                    break;
                }
                case 4: {
                    gC = 0.0f;
                    rC = 0.6f;
                }
            }
            renderer.setOverrideBlockTexture(taChest.allOverlays[2]);
            renderer.renderStandardBlockWithColorMultiplier(Blocks.glass, x, y, z, rC, gC, bC);
            renderer.setOverrideBlockTexture(taChest.allOverlays[4 + chest.textureIndex]);
            renderer.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            renderer.renderStandardBlock(Blocks.glass, x, y, z);
            renderer.clearOverrideBlockTexture();
            return true;
        }
        return false;
    }

    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }

    public int getRenderId() {
        return TAConfig.chestRendererID;
    }
}
