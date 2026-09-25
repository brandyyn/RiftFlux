/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.client.IItemRenderer
 *  net.minecraftforge.client.IItemRenderer$ItemRenderType
 *  net.minecraftforge.client.IItemRenderer$ItemRendererHelper
 */
package rpgInventory.renderer;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.model.ModelBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import rpgInventory.models.MainShield;

public abstract class ShieldRenderer
implements IItemRenderer {
    ModelBase model;
    ResourceLocation texture;

    public ShieldRenderer(ModelBase model, String texture) {
        this.model = model;
        this.texture = new ResourceLocation(texture);
    }

    public boolean handleRenderType(ItemStack item, IItemRenderer.ItemRenderType type) {
        return type != IItemRenderer.ItemRenderType.EQUIPPED || type != IItemRenderer.ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    public abstract void renderEntity();

    public abstract void renderEquipped();

    public abstract void renderEquippedFP();

    public abstract void renderInventory();

    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object ... data) {
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int matrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            Minecraft.getMinecraft().renderEngine.bindTexture(this.texture);
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
            this.renderScale();
            if (type == IItemRenderer.ItemRenderType.INVENTORY) {
                this.renderInventory();
                this.renderModel();
            }
            if (type == IItemRenderer.ItemRenderType.ENTITY) {
                this.renderEntity();
                this.renderModel();
            }
            if (type == IItemRenderer.ItemRenderType.EQUIPPED) {
                this.renderEquipped();
                this.renderModel();
            }
            if (type == IItemRenderer.ItemRenderType.EQUIPPED_FIRST_PERSON) {
                this.renderEquippedFP();
                this.renderModel();
            }
        } finally {
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
            GL11.glPopAttrib();
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(matrixMode);
        }
    }

    private void renderModel() {
        if (this.model instanceof MainShield) {
            ((MainShield)this.model).renderItemModel(0.0625f);
        } else {
            this.model.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
        }
    }

    public abstract void renderScale();

    public boolean shouldUseRenderHelper(IItemRenderer.ItemRenderType type, ItemStack item, IItemRenderer.ItemRendererHelper helper) {
        return true;
    }
}
