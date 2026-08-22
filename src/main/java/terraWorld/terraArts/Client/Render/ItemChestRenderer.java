/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.client.renderer.RenderBlocks
 *  net.minecraft.client.renderer.RenderHelper
 *  net.minecraft.init.Blocks
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.client.IItemRenderer
 *  net.minecraftforge.client.IItemRenderer$ItemRenderType
 *  net.minecraftforge.client.IItemRenderer$ItemRendererHelper
 *  org.lwjgl.opengl.GL11
 */
package terraWorld.terraArts.Client.Render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import terraWorld.terraArts.Common.Block.BlockTAChest;

public class ItemChestRenderer
implements IItemRenderer {
    public boolean handleRenderType(ItemStack item, IItemRenderer.ItemRenderType type) {
        return true;
    }

    public boolean shouldUseRenderHelper(IItemRenderer.ItemRenderType type, ItemStack item, IItemRenderer.ItemRendererHelper helper) {
        return true;
    }

    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object ... data) {
        BlockTAChest taChest = (BlockTAChest)Block.getBlockFromItem((Item)item.getItem());
        int type1 = taChest.type;
        boolean x = false;
        boolean y = false;
        boolean z = false;
        RenderBlocks renderer = (RenderBlocks)data[0];
        RenderHelper.enableStandardItemLighting();
        renderer.setOverrideBlockTexture(taChest.allOverlays[0]);
        GL11.glPushMatrix();
        GL11.glScalef((float)1.001f, (float)0.001f, (float)1.001f);
        GL11.glTranslatef((float)0.0f, (float)500.0f, (float)0.0f);
        renderer.renderBlockAsItem(Blocks.glass, 1, 1.0f);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        GL11.glScalef((float)1.001f, (float)0.001f, (float)1.001f);
        GL11.glTranslatef((float)0.0f, (float)-500.0f, (float)0.0f);
        renderer.renderBlockAsItem(Blocks.glass, 1, 1.0f);
        GL11.glPopMatrix();
        renderer.setOverrideBlockTexture(taChest.allOverlays[1]);
        GL11.glPushMatrix();
        GL11.glScalef((float)1.001f, (float)0.999f, (float)1.001f);
        renderer.renderBlockAsItem(Blocks.glass, 1, 1.0f);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        float rC = 1.0f;
        float gC = 1.0f;
        float bC = 1.0f;
        switch (type1) {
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
        renderer.useInventoryTint = false;
        GL11.glColor4f((float)rC, (float)gC, (float)bC, (float)1.0f);
        GL11.glScalef((float)1.0f, (float)1.0f, (float)0.001f);
        GL11.glTranslatef((float)0.0f, (float)0.0f, (float)500.0f);
        renderer.renderBlockAsItem(Blocks.glass, 1, 1.0f);
        renderer.useInventoryTint = true;
        GL11.glPopMatrix();
        renderer.setOverrideBlockTexture(taChest.allOverlays[4 + (item.getTagCompound() == null ? 0 : item.getTagCompound().getInteger("textureIndex"))]);
        renderer.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        renderer.renderBlockAsItem(Blocks.glass, 1, 1.0f);
        RenderHelper.disableStandardItemLighting();
        RenderHelper.enableGUIStandardItemLighting();
        renderer.clearOverrideBlockTexture();
    }
}

