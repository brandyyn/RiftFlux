/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.texture.TextureManager
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.client.IItemRenderer
 *  net.minecraftforge.client.IItemRenderer$ItemRenderType
 *  net.minecraftforge.client.IItemRenderer$ItemRendererHelper
 *  org.lwjgl.opengl.GL11
 */
package rpgInventory.renderer;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public abstract class RpgItemRenderer
implements IItemRenderer {
    public static final Minecraft mc = Minecraft.getMinecraft();
    TextureManager texturemanager;
    public float scale;
    public static final ResourceLocation glint = new ResourceLocation("textures/misc/enchanted_item_glint.png");

    public RpgItemRenderer() {
        this.texturemanager = RpgItemRenderer.mc.renderEngine;
        this.scale = 1.0f;
    }

    public boolean handleRenderType(ItemStack item, IItemRenderer.ItemRenderType type) {
        return true;
    }

    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object ... data) {
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            if (item.hasEffect(item.getItemDamage())) {
                GL11.glPushAttrib(GL11.GL_ENABLE_BIT
                        | GL11.GL_COLOR_BUFFER_BIT
                        | GL11.GL_DEPTH_BUFFER_BIT
                        | GL11.GL_TEXTURE_BIT
                        | GL11.GL_CURRENT_BIT);
                try {
                    GL11.glDepthFunc((int)514);
                    GL11.glDisable((int)2896);
                    this.texturemanager.bindTexture(glint);
                    GL11.glEnable((int)3042);
                    GL11.glBlendFunc((int)768, (int)1);
                    float f7 = 0.76f;
                    GL11.glColor4f((float)(0.5f * f7), (float)(0.25f * f7), (float)(0.8f * f7), (float)1.0f);
                    GL11.glMatrixMode((int)5890);
                    GL11.glPushMatrix();
                    float f8 = 0.125f;
                    GL11.glScalef((float)f8, (float)f8, (float)f8);
                    float f9 = (float)(Minecraft.getSystemTime() % 3000L) / 3000.0f * 8.0f;
                    GL11.glTranslatef((float)f9, (float)0.0f, (float)0.0f);
                    GL11.glRotatef((float)-50.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                    GL11.glPopMatrix();
                    GL11.glPushMatrix();
                    GL11.glScalef((float)f8, (float)f8, (float)f8);
                    f9 = (float)(Minecraft.getSystemTime() % 4873L) / 4873.0f * 8.0f;
                    GL11.glTranslatef((float)(-f9), (float)0.0f, (float)0.0f);
                    GL11.glRotatef((float)10.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                    GL11.glPopMatrix();
                    GL11.glMatrixMode((int)5888);
                } finally {
                    GL11.glPopAttrib();
                }
            }
        } finally {
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    public boolean shouldUseRenderHelper(IItemRenderer.ItemRenderType type, ItemStack item, IItemRenderer.ItemRendererHelper helper) {
        switch (type) {
            case INVENTORY: {
                return true;
            }
        }
        return false;
    }
}
