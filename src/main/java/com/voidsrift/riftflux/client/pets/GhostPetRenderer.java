package com.voidsrift.riftflux.client.pets;

import com.voidsrift.riftflux.pets.GhostPetState;
import com.voidsrift.riftflux.vortex.lib.helper.EnchantHelper;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

public final class GhostPetRenderer {
    private static final float SHELL_SCALE = 1.10F;
    private static final float BODY_ALPHA = 0.30F;
    private static final float SHELL_ALPHA = 0.18F;
    private static final float MODEL_GROUND_Y = 1.5078125F;
    private static final float[] DEFAULT_GLOW_COLOR = new float[]{0.0F, 0.88F, 1.0F};
    private static final float[][] RUNE_GLOW_COLORS = createRuneGlowColors();
    private static int shellRenderDepth;
    private static int shellModelPartDepth;
    private static float shellCenterY;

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
        int runeColor = GhostPetState.getGlowColor(living);
        float[] glowColor = runeColor >= 0 && runeColor < RUNE_GLOW_COLORS.length
                ? RUNE_GLOW_COLORS[runeColor]
                : DEFAULT_GLOW_COLOR;
        GL11.glColor4f(glowColor[0], glowColor[1], glowColor[2], SHELL_ALPHA);
        shellCenterY = centerY;
        ++shellRenderDepth;
        try {
            model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        } finally {
            --shellRenderDepth;
        }
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    public static boolean beginShellModelPart() {
        if (!isRenderingShell()) {
            return false;
        }
        ++shellModelPartDepth;
        return true;
    }

    public static void endShellModelPart() {
        --shellModelPartDepth;
    }

    public static float compensateRotationPoint(float value, boolean yAxis, float modelScale) {
        if (shellModelPartDepth == 1 && yAxis) {
            float centerInModelUnits = shellCenterY / modelScale;
            return centerInModelUnits + (value - centerInModelUnits) / SHELL_SCALE;
        }
        return value / SHELL_SCALE;
    }

    private static boolean isRenderingShell() {
        return shellRenderDepth > 0;
    }

    private static float[][] createRuneGlowColors() {
        float[][] colors = new float[16][3];
        for (int metadata = 0; metadata < colors.length; ++metadata) {
            EnchantHelper.GlintColor color = EnchantHelper.resolveGlintColor(metadata);
            colors[metadata][0] = color.red;
            colors[metadata][1] = color.green;
            colors[metadata][2] = color.blue;
        }
        return colors;
    }
}
