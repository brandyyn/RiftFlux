package tk.nukeduck.hearts.renderer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import tk.nukeduck.hearts.HeartColorData;
import tk.nukeduck.hearts.item.ItemHeartLantern;

@SideOnly(Side.CLIENT)
public final class HeartItemRenderer implements IItemRenderer {
    private static final ResourceLocation ENCHANTED_ITEM_GLINT =
            new ResourceLocation("textures/misc/enchanted_item_glint.png");
    @Override
    public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
        return stack != null && (type == ItemRenderType.ENTITY
                || type == ItemRenderType.EQUIPPED
                || type == ItemRenderType.EQUIPPED_FIRST_PERSON
                || type == ItemRenderType.INVENTORY);
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        return type == ItemRenderType.ENTITY
                && (helper == ItemRendererHelper.ENTITY_ROTATION
                || helper == ItemRendererHelper.ENTITY_BOBBING);
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        if (stack == null || stack.getItem() == null) {
            return;
        }

        TextureManager textureManager = Minecraft.getMinecraft().getTextureManager();
        IIcon icon = stack.getItem().getIcon(stack, 0);
        ResourceLocation itemTexture;
        if (stack.getItem() instanceof ItemBlock) {
            Block block = Block.getBlockFromItem(stack.getItem());
            if (block != null) {
                icon = block.getIcon(1, stack.getItemDamage());
            }
            itemTexture = TextureMap.locationBlocksTexture;
        } else {
            itemTexture = textureManager.getResourceLocation(stack.getItemSpriteNumber());
            if (itemTexture == null) {
                itemTexture = TextureMap.locationItemsTexture;
            }
        }
        if (icon == null) {
            return;
        }

        int color = HeartColorData.getColor(stack);
        boolean tintHeartOnly = stack.getItem() instanceof ItemHeartLantern;
        if (type == ItemRenderType.INVENTORY) {
            GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
            try {
                GL11.glDisable(GL11.GL_LIGHTING);
                GL11.glEnable(GL11.GL_ALPHA_TEST);
                GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                if (color == HeartColorData.NO_TINT) {
                    HeartTintRenderer.renderFlatIcon(textureManager, itemTexture, icon, 0.0F, 0.0F, 16.0F, 16.0F);
                } else {
                    HeartTintRenderer.renderTintedFlatIcon(
                            textureManager, itemTexture, icon, color, 0.0F, 0.0F, 16.0F, 16.0F,
                            tintHeartOnly
                    );
                }
            } finally {
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glPopAttrib();
            }
            return;
        }

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        TextureUtil.func_152777_a(false, false, 1.0F);
        try {
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (color == HeartColorData.NO_TINT) {
                textureManager.bindTexture(itemTexture);
                ItemRenderer.renderItemIn2D(
                        Tessellator.instance,
                        icon.getMaxU(),
                        icon.getMinV(),
                        icon.getMinU(),
                        icon.getMaxV(),
                        icon.getIconWidth(),
                        icon.getIconHeight(),
                        0.0625F
                );
            } else {
                HeartTintRenderer.renderTintedItemIn2D(
                        textureManager, itemTexture, icon, color, 0.0625F, tintHeartOnly
                );
            }
            if (stack.hasEffect(0)) {
                this.renderGlint(textureManager, 0.0F, 0.0F, 1.0F, 1.0F);
            }
        } finally {
            TextureUtil.func_147945_b();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopAttrib();
        }
    }

    private void renderGlint(TextureManager textureManager, float minX, float minY, float maxX, float maxY) {
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glDepthFunc(GL11.GL_EQUAL);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_CULL_FACE);
        OpenGlHelper.glBlendFunc(768, 1, 1, 0);
        GL11.glColor4f(0.38F, 0.19F, 0.61F, 1.0F);
        textureManager.bindTexture(ENCHANTED_ITEM_GLINT);
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPushMatrix();
        GL11.glScalef(0.125F, 0.125F, 0.125F);
        GL11.glTranslatef((float)(Minecraft.getSystemTime() % 3000L) / 3000.0F * 8.0F, 0.0F, 0.0F);
        GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
        this.drawFullQuad(minX, minY, maxX, maxY);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        GL11.glScalef(0.125F, 0.125F, 0.125F);
        GL11.glTranslatef((float)(-(Minecraft.getSystemTime() % 4873L)) / 4873.0F * 8.0F, 0.0F, 0.0F);
        GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
        this.drawFullQuad(minX, minY, maxX, maxY);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopAttrib();
    }

    private void drawFullQuad(float minX, float minY, float maxX, float maxY) {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glNormal3f(0.0F, 0.0F, 1.0F);
        GL11.glTexCoord2f(0.0F, 1.0F);
        GL11.glVertex3f(minX, minY, 0.0F);
        GL11.glTexCoord2f(1.0F, 1.0F);
        GL11.glVertex3f(maxX, minY, 0.0F);
        GL11.glTexCoord2f(1.0F, 0.0F);
        GL11.glVertex3f(maxX, maxY, 0.0F);
        GL11.glTexCoord2f(0.0F, 0.0F);
        GL11.glVertex3f(minX, maxY, 0.0F);
        GL11.glEnd();
    }

}
