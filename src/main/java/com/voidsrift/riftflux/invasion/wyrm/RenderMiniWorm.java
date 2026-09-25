package com.voidsrift.riftflux.invasion.wyrm;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.invasion.wyrm.ModelWormSegment;
import com.voidsrift.riftflux.invasion.wyrm.EntityMiniWorm;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

@SideOnly(value=Side.CLIENT)
public class RenderMiniWorm
extends Render {
    private static final ResourceLocation TEXTURE_HEAD = new ResourceLocation("riftflux:textures/entities/void_wyrm/WyrmSegmentHead.png");
    private static final ResourceLocation TEXTURE_HEAD_OVERLAY = new ResourceLocation("riftflux:textures/entities/void_wyrm/WyrmSegmentHead_Overlay.png");
    private static final ResourceLocation TEXTURE_EYE = new ResourceLocation("riftflux:textures/entities/void_wyrm/WyrmSegmentEye.png");
    private static final ResourceLocation TEXTURE_EYE_OVERLAY = new ResourceLocation("riftflux:textures/entities/void_wyrm/WyrmSegmentEye_Overlay.png");
    private static final ResourceLocation TEXTURE_MOUTH = new ResourceLocation("riftflux:textures/entities/void_wyrm/WyrmSegmentMouth.png");
    private final ModelWormSegment model = new ModelWormSegment();

    public RenderMiniWorm() {
        this.shadowSize = 0.25f;
    }

    public void renderMe(Entity entityIn, double x, double y, double z, float entityYaw, float partialTick) {
        boolean isMouth;
        EntityMiniWorm worm = (EntityMiniWorm)entityIn;
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        float previousBrightnessX = OpenGlHelper.lastBrightnessX;
        float previousBrightnessY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef((float)((float)x), (float)((float)y), (float)((float)z));
            GL11.glRotatef((float)(180.0f - MathHelper.wrapAngleTo180_float(entityYaw) + 90.0f), (float)0.0f, (float)1.0f, (float)0.0f);
            float pitch = worm.prevRotationPitch + (worm.rotationPitch - worm.prevRotationPitch) * partialTick;
            GL11.glRotatef((float)(-pitch), (float)0.0f, (float)0.0f, (float)1.0f);
            this.bindTexture(this.getEntityTexture(worm));
            GL11.glScalef((float)worm.width, (float)worm.width, (float)worm.width);
            this.model.render(worm, 0.0f, 0.0f, -0.1f, 0.0f, 0.0f, 0.0625f);
            int n = worm.getSegNumber();
            boolean bl = isMouth = n > 0 && n % 2 == 1;
            if (!isMouth) {
                ResourceLocation overlay = n > 0 && n % 2 == 0 ? TEXTURE_EYE_OVERLAY : TEXTURE_HEAD_OVERLAY;
                this.bindTexture(overlay);
                GL11.glEnable((int)3042);
                GL11.glBlendFunc((int)1, (int)1);
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0f, 240.0f);
                GL11.glColor4f((float)1.5f, (float)1.5f, (float)1.5f, (float)1.0f);
                this.model.render(worm, 0.0f, 0.0f, -0.1f, 0.0f, 0.0f, 0.0625f);
            }
        } finally {
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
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
    public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTick) {
        if (!(entity instanceof EntityMiniWorm)) {
            return;
        }
        this.renderMe(entity, x, y, z, entityYaw, partialTick);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        if (!(entity instanceof EntityMiniWorm)) {
            return TEXTURE_HEAD;
        }
        int n = ((EntityMiniWorm)entity).getSegNumber();
        if (n == 0) {
            return TEXTURE_HEAD;
        }
        if (n % 2 == 0) {
            return TEXTURE_EYE;
        }
        return TEXTURE_MOUTH;
    }
}
