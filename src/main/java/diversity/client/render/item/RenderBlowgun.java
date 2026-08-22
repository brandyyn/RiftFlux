/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.ItemRenderer
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.entity.RenderManager
 *  net.minecraft.client.renderer.texture.TextureManager
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.IIcon
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.client.IItemRenderer
 *  net.minecraftforge.client.IItemRenderer$ItemRenderType
 *  net.minecraftforge.client.IItemRenderer$ItemRendererHelper
 *  org.lwjgl.opengl.GL11
 */
package diversity.client.render.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import diversity.item.ItemBlowgun;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

@SideOnly(value=Side.CLIENT)
public class RenderBlowgun
implements IItemRenderer {
    private static final ResourceLocation ITEM_GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");
    private RenderManager renderManager = RenderManager.instance;
    private Minecraft mc = Minecraft.getMinecraft();

    public boolean handleRenderType(ItemStack item, IItemRenderer.ItemRenderType type) {
        return type == IItemRenderer.ItemRenderType.EQUIPPED || type == IItemRenderer.ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    public boolean shouldUseRenderHelper(IItemRenderer.ItemRenderType type, ItemStack stack, IItemRenderer.ItemRendererHelper helper) {
        return false;
    }

    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack stack, Object ... data) {
        EntityPlayer player = null;
        EntityLivingBase baseEntity = (EntityLivingBase)data[1];
        if (data[1] instanceof EntityPlayer) {
            player = (EntityPlayer)data[1];
        }
        GL11.glPopMatrix();
        if (type == IItemRenderer.ItemRenderType.EQUIPPED_FIRST_PERSON) {
            int count = 0;
            if (player != null) {
                count = player.getItemInUseCount();
            }
            if (count > 0) {
                GL11.glPopMatrix();
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                float f13 = 0.8f;
                float f5 = baseEntity.getSwingProgress(0.0f);
                float f6 = MathHelper.sin((float)(f5 * (float)Math.PI));
                float f7 = MathHelper.sin((float)(MathHelper.sqrt_float((float)f5) * (float)Math.PI));
                GL11.glTranslatef((float)(-f7 * 0.4f), (float)(MathHelper.sin((float)(MathHelper.sqrt_float((float)f5) * (float)Math.PI * 2.0f)) * 0.2f), (float)(-f6 * 0.2f));
                GL11.glTranslatef((float)(0.7f * f13), (float)(-0.65f * f13 - 0.0f), (float)(-0.9f * f13));
                GL11.glRotatef((float)45.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glEnable((int)32826);
                GL11.glRotatef((float)(-f6 * 20.0f), (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)(-f7 * 20.0f), (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glRotatef((float)(-f7 * 80.0f), (float)1.0f, (float)0.0f, (float)0.0f);
                float f8 = 0.4f;
                GL11.glScalef((float)f8, (float)f8, (float)f8);
                GL11.glRotatef((float)-18.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glRotatef((float)-12.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)-8.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glTranslatef((float)-0.9f, (float)0.2f, (float)0.0f);
                ItemBlowgun blowgun = (ItemBlowgun)stack.getItem();
                float f10 = (float)blowgun.getMaxItemUseDuration(stack) - ((float)count + 1.0f);
                float f11 = f10 / 8.0f;
                f11 = (f11 * f11 + f11 * 2.0f) / 3.0f;
                if (f11 > 1.0f) {
                    f11 = 1.0f;
                }
                if (f11 > 0.1f) {
                    GL11.glTranslatef((float)0.0f, (float)(MathHelper.sin((float)((f10 - 0.1f) * 1.3f)) * 0.01f * (f11 - 0.1f)), (float)0.0f);
                }
                GL11.glTranslatef((float)0.0f, (float)0.0f, (float)(f11 * 0.1f));
                GL11.glRotatef((float)-335.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glRotatef((float)-50.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glTranslatef((float)0.0f, (float)0.5f, (float)0.0f);
                float f12 = 1.0f + f11 * 0.2f;
                GL11.glScalef((float)1.0f, (float)1.0f, (float)f12);
                GL11.glTranslatef((float)0.0f, (float)-0.5f, (float)0.0f);
                GL11.glRotatef((float)50.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)335.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                this.renderItem(baseEntity, stack, 0);
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                GL11.glPushMatrix();
            } else {
                this.renderItem(baseEntity, stack, 0);
            }
        } else {
            GL11.glPushMatrix();
            float f2 = 2.6666667f;
            GL11.glRotatef((float)-20.0f, (float)0.0f, (float)0.0f, (float)1.0f);
            GL11.glRotatef((float)90.0f, (float)1.0f, (float)0.0f, (float)0.0f);
            GL11.glRotatef((float)-60.0f, (float)0.0f, (float)0.0f, (float)1.0f);
            GL11.glScalef((float)f2, (float)f2, (float)f2);
            GL11.glTranslatef((float)-0.25f, (float)-0.1875f, (float)0.1875f);
            float f3 = 0.625f;
            GL11.glTranslatef((float)0.0f, (float)0.125f, (float)0.3125f);
            GL11.glRotatef((float)-20.0f, (float)0.0f, (float)1.0f, (float)0.0f);
            GL11.glScalef((float)f3, (float)(-f3), (float)f3);
            GL11.glRotatef((float)-100.0f, (float)1.0f, (float)0.0f, (float)0.0f);
            GL11.glRotatef((float)45.0f, (float)0.0f, (float)1.0f, (float)0.0f);
            this.renderItem(baseEntity, stack, 0);
            GL11.glPopMatrix();
        }
        GL11.glPushMatrix();
    }

    private void renderItem(EntityLivingBase entity, ItemStack stack, int pass) {
        TextureManager texturemanager = this.mc.getTextureManager();
        IIcon iicon = entity.getItemIcon(stack, pass);
        if (iicon == null || texturemanager == null) {
            System.err.println("Um... there was no texture. This should never happen.");
            GL11.glPopMatrix();
            return;
        }
        texturemanager.bindTexture(texturemanager.getResourceLocation(stack.getItemSpriteNumber()));
        TextureUtil.func_152777_a((boolean)false, (boolean)false, (float)1.0f);
        Tessellator tessellator = Tessellator.instance;
        float f = iicon.getMinU();
        float f1 = iicon.getMaxU();
        float f2 = iicon.getMinV();
        float f3 = iicon.getMaxV();
        float f4 = 0.0f;
        float f5 = 0.3f;
        GL11.glEnable((int)32826);
        GL11.glTranslatef((float)(-f4), (float)(-f5), (float)0.0f);
        float f6 = 1.5f;
        GL11.glScalef((float)f6, (float)f6, (float)f6);
        GL11.glRotatef((float)50.0f, (float)0.0f, (float)1.0f, (float)0.0f);
        GL11.glRotatef((float)335.0f, (float)0.0f, (float)0.0f, (float)1.0f);
        GL11.glTranslatef((float)-0.9375f, (float)-0.0625f, (float)0.0f);
        ItemRenderer.renderItemIn2D((Tessellator)tessellator, (float)f1, (float)f2, (float)f, (float)f3, (int)iicon.getIconWidth(), (int)iicon.getIconHeight(), (float)0.0625f);
        if (stack.hasEffect(pass)) {
            GL11.glDepthFunc((int)514);
            GL11.glDisable((int)2896);
            texturemanager.bindTexture(ITEM_GLINT);
            GL11.glEnable((int)3042);
            OpenGlHelper.glBlendFunc((int)768, (int)1, (int)1, (int)0);
            float f7 = 0.76f;
            GL11.glColor4f((float)(0.5f * f7), (float)(0.25f * f7), (float)(0.8f * f7), (float)1.0f);
            GL11.glMatrixMode((int)5890);
            GL11.glPushMatrix();
            float f8 = 0.125f;
            GL11.glScalef((float)f8, (float)f8, (float)f8);
            float f9 = (float)(Minecraft.getSystemTime() % 3000L) / 3000.0f * 8.0f;
            GL11.glTranslatef((float)f9, (float)0.0f, (float)0.0f);
            GL11.glRotatef((float)-50.0f, (float)0.0f, (float)0.0f, (float)1.0f);
            ItemRenderer.renderItemIn2D((Tessellator)tessellator, (float)0.0f, (float)0.0f, (float)1.0f, (float)1.0f, (int)256, (int)256, (float)0.0625f);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glScalef((float)f8, (float)f8, (float)f8);
            f9 = (float)(Minecraft.getSystemTime() % 4873L) / 4873.0f * 8.0f;
            GL11.glTranslatef((float)(-f9), (float)0.0f, (float)0.0f);
            GL11.glRotatef((float)10.0f, (float)0.0f, (float)0.0f, (float)1.0f);
            ItemRenderer.renderItemIn2D((Tessellator)tessellator, (float)0.0f, (float)0.0f, (float)1.0f, (float)1.0f, (int)256, (int)256, (float)0.0625f);
            GL11.glPopMatrix();
            GL11.glMatrixMode((int)5888);
            GL11.glDisable((int)3042);
            GL11.glEnable((int)2896);
            GL11.glDepthFunc((int)515);
        }
        GL11.glDisable((int)32826);
        texturemanager.bindTexture(texturemanager.getResourceLocation(stack.getItemSpriteNumber()));
        TextureUtil.func_147945_b();
    }
}
