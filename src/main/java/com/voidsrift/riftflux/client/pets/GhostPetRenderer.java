package com.voidsrift.riftflux.client.pets;

import com.voidsrift.riftflux.pets.GhostPetState;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

public final class GhostPetRenderer {
    private static final float SHELL_SCALE = 1.10F;
    private static final float BODY_ALPHA = 0.30F;
    private static final float SHELL_ALPHA = 0.18F;
    private static final float MODEL_GROUND_Y = 1.5078125F;

    private GhostPetRenderer() {
    }

    public static void render(ModelBase model, Entity entity, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        if (!(entity instanceof EntityLivingBase) || !GhostPetState.isGhost((EntityLivingBase) entity)) {
            model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
            return;
        }

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        // Keep depth writes for the textured body. Without them, rear limbs and faces
        // blend through the front and appear to move as the camera angle changes.
        GL11.glDepthMask(true);
        GL11.glAlphaFunc(GL11.GL_GREATER, 1.0F / 255.0F);
        GL11.glColor4f(0.52F, 0.88F, 1.0F, BODY_ALPHA);
        model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);

        GL11.glPushMatrix();
        EntityLivingBase living = (EntityLivingBase)entity;
        float centerY = MODEL_GROUND_Y - living.height * 0.5F;
        GL11.glTranslatef(0.0F, centerY, 0.0F);
        GL11.glScalef(SHELL_SCALE, SHELL_SCALE, SHELL_SCALE);
        GL11.glTranslatef(0.0F, -centerY, 0.0F);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glCullFace(GL11.GL_FRONT);
        GL11.glDepthMask(false);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glColor4f(0.0F, 0.88F, 1.0F, SHELL_ALPHA);
        model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }
}
