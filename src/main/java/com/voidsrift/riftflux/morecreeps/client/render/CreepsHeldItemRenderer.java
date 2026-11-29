package com.voidsrift.riftflux.morecreeps.client.render;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.model.ModelRenderer;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import org.lwjgl.opengl.GL11;

/**
 * Draws a creature's held item attached to one of its model parts, using the vanilla 1.7.10
 * {@code RenderBiped.renderEquippedItems} transforms. Replaces the 1.12.2 {@code LayerHeldItem}; call it from
 * a renderer's {@code renderEquippedItems} override.
 */
@SideOnly(Side.CLIENT)
public final class CreepsHeldItemRenderer {
    private CreepsHeldItemRenderer() {
    }

    /**
     * @param arm         model part the item is attached to (the right arm for biped-like models)
     * @param offsetX     extra translation after {@code arm.postRender}, in model units (blocks)
     * @param offsetY     see {@code offsetX}
     * @param offsetZ     see {@code offsetX}
     */
    public static void renderHeldItem(RenderManager renderManager, EntityLivingBase entity, ModelRenderer arm,
                                      float offsetX, float offsetY, float offsetZ) {
        ItemStack stack = entity.getHeldItem();
        if (stack == null || stack.getItem() == null) {
            return;
        }

        Item item = stack.getItem();
        GL11.glPushMatrix();
        arm.postRender(0.0625F);
        GL11.glTranslatef(-0.0625F + offsetX, 0.4375F + offsetY, 0.0625F + offsetZ);

        IItemRenderer customRenderer = MinecraftForgeClient.getItemRenderer(stack, IItemRenderer.ItemRenderType.EQUIPPED);
        boolean is3D = customRenderer != null && customRenderer.shouldUseRenderHelper(
                IItemRenderer.ItemRenderType.EQUIPPED, stack, IItemRenderer.ItemRendererHelper.BLOCK_3D);

        float scale;
        if (item instanceof ItemBlock && (is3D || RenderBlocks.renderItemIn3d(Block.getBlockFromItem(item).getRenderType()))) {
            scale = 0.5F * 0.75F;
            GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
            GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(-scale, -scale, scale);
        } else if (item == Items.bow) {
            scale = 0.625F;
            GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
            GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(scale, -scale, scale);
            GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
        } else if (item.isFull3D()) {
            scale = 0.625F;
            if (item.shouldRotateAroundWhenRendering()) {
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                GL11.glTranslatef(0.0F, -0.125F, 0.0F);
            }
            GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
            GL11.glScalef(scale, -scale, scale);
            GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
        } else {
            scale = 0.375F;
            GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
            GL11.glScalef(scale, scale, scale);
            GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
        }

        int passes = item.requiresMultipleRenderPasses() ? item.getRenderPasses(stack.getItemDamage()) : 1;
        for (int pass = 0; pass < passes; pass++) {
            int color = item.getColorFromItemStack(stack, pass);
            GL11.glColor4f((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, 1.0F);
            renderManager.itemRenderer.renderItem(entity, stack, pass);
        }

        GL11.glPopMatrix();
    }

    /** Items a dog carries in its mouth instead of a hand (the fetched frisbee). */
    public static boolean isMouthItem(ItemStack stack) {
        return stack != null && stack.getItem() == CreepsItems.frisbee;
    }

    /**
     * Draws a carried mouth item lying flat between the jaws, gripped by its back edge, like newer foxes hold items.
     * Call from {@code renderEquippedItems}, where the matrix is the model's own (scaling included).
     *
     * @param head    the model part the jaws belong to; its pose (look, tilt, shake) carries the item
     * @param mouthX  jaw position in the head part's model units (1/16 block)
     * @param mouthY  see {@code mouthX}
     * @param mouthZ  see {@code mouthX}; the item extends forward (towards -z) from here
     * @param size    item width in blocks
     */
    public static void renderInMouth(RenderManager renderManager, EntityLivingBase entity, ModelRenderer head,
                                     float mouthX, float mouthY, float mouthZ, float size) {
        ItemStack stack = entity.getHeldItem();
        if (!isMouthItem(stack)) {
            return;
        }
        IIcon icon = stack.getIconIndex();
        if (icon == null) {
            return;
        }
        renderManager.renderEngine.bindTexture(renderManager.renderEngine.getResourceLocation(stack.getItemSpriteNumber()));
        GL11.glPushMatrix();
        head.postRender(0.0625F);
        GL11.glTranslatef(mouthX * 0.0625F, mouthY * 0.0625F, mouthZ * 0.0625F - size * 0.4F);
        GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
        GL11.glScalef(size, size, size);
        GL11.glTranslatef(-0.5F, -0.5F, 0.03125F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        ItemRenderer.renderItemIn2D(Tessellator.instance, icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(),
                icon.getIconWidth(), icon.getIconHeight(), 0.0625F);
        GL11.glPopMatrix();
    }

    public static void renderHeldItem(RenderManager renderManager, EntityLivingBase entity, ModelRenderer arm) {
        renderHeldItem(renderManager, entity, arm, 0.0F, 0.0F, 0.0F);
    }
}
