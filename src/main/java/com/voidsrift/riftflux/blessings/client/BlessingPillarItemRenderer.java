package com.voidsrift.riftflux.blessings.client;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class BlessingPillarItemRenderer implements IItemRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("riftflux", "textures/blocks/blessing_pillar.png");

    private final ModelBlessingPillar model = new ModelBlessingPillar();

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        switch (type) {
            case ENTITY:
            case EQUIPPED:
            case EQUIPPED_FIRST_PERSON:
            case INVENTORY:
                return true;
            default:
                return false;
        }
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return true;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            if (type == ItemRenderType.INVENTORY) {
                GL11.glTranslatef(0.0f, -0.35f, 0.0f);
                GL11.glScalef(0.65f, 0.65f, 0.65f);
            } else if (type == ItemRenderType.ENTITY) {
                GL11.glTranslatef(0.0f, 0.5f, 0.0f);
                GL11.glScalef(0.6f, 0.6f, 0.6f);
            } else {
                GL11.glTranslatef(0.5f, 0.55f, 0.5f);
                GL11.glScalef(0.6f, 0.6f, 0.6f);
            }

            GL11.glRotatef(180.0f, 1.0f, 0.0f, 0.0f);
            GL11.glTranslatef(0.5f, -1.5f, -0.5f);

            Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
            model.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
        } finally {
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }
}
