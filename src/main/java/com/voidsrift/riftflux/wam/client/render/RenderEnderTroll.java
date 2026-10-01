package com.voidsrift.riftflux.wam.client.render;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.mist.MistRenderer;
import com.voidsrift.riftflux.wam.client.model.ModelEnderTroll;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class RenderEnderTroll extends RenderLiving {
    private boolean mistEyesFog;
    private final ModelEnderTroll model;

    public RenderEnderTroll() {
        super(new ModelEnderTroll(), 0.5F);
        model = (ModelEnderTroll) mainModel;
        setRenderPassModel(model);
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        float previousBrightnessX = OpenGlHelper.lastBrightnessX;
        float previousBrightnessY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
            super.doRender(entity, x, y, z, yaw, partialTicks);
        } finally {
            if (mistEyesFog) {
                MistRenderer.endAdditiveObjectFog();
                mistEyesFog = false;
            }
            GL11.glPopAttrib();
            OpenGlHelper.setLightmapTextureCoords(
                    OpenGlHelper.lightmapTexUnit,
                    previousBrightnessX,
                    previousBrightnessY);
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return WAMTextures.ENDER_TROLL;
    }

    @Override
    protected void rotateCorpse(EntityLivingBase entity, float animationPosition, float rotationYaw, float partialTicks) {
        super.rotateCorpse(entity, animationPosition, rotationYaw, partialTicks);
        applyWalkSway(entity, partialTicks);
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTickTime) {
        if (mistEyesFog) {
            MistRenderer.endAdditiveObjectFog();
            mistEyesFog = false;
        }
        if (pass != 0) {
            return -1;
        }

        bindTexture(WAMTextures.ENDER_TROLL_EYES);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mistEyesFog = MistRenderer.beginAdditiveObjectFog();
        return 1;
    }

    private static void applyWalkSway(EntityLivingBase entity, float partialTicks) {
        if (entity.limbSwingAmount < 0.01F) {
            return;
        }

        float period = 13.0F;
        float swing = entity.limbSwing - entity.limbSwingAmount * (1.0F - partialTicks) + 6.0F;
        float offset = (Math.abs(swing % period - period * 0.5F) - period * 0.25F) / (period * 0.25F);
        GL11.glRotatef(6.5F * offset, 0.0F, 0.0F, 1.0F);
    }
}
