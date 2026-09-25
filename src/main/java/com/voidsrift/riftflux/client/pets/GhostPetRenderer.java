package com.voidsrift.riftflux.client.pets;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.pets.GhostPetState;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import gravestone.config.GraveStoneConfig;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public final class GhostPetRenderer {
    private static final float SHELL_SCALE = 1.10F;
    private static final float SHELL_ALPHA = 0.18F;
    private static final float MODEL_GROUND_Y = 1.5078125F;
    private static final float[] DEFAULT_GLOW_COLOR = new float[]{0.0F, 0.88F, 1.0F};
    private static final float[][] RUNE_GLOW_COLORS = createRuneGlowColors();
    private static int shellRenderDepth;
    private static int shellModelPartDepth;
    private static int depthWritingPreviewDepth;
    private static float shellCenterY;
    private static final Deque<PendingInnerRender> PENDING_INNER_RENDERS = new ArrayDeque<PendingInnerRender>();

    private GhostPetRenderer() {
    }

    public static void render(ModelBase model, Entity entity, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        if (!(entity instanceof EntityLivingBase) || !GhostPetState.isGhost((EntityLivingBase) entity)) {
            model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
            return;
        }

        PENDING_INNER_RENDERS.push(new PendingInnerRender(
                (EntityLivingBase)entity,
                model,
                GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D),
                limbSwing,
                limbSwingAmount,
                ageInTicks,
                netHeadYaw,
                headPitch,
                scale
        ));
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        EntityLivingBase living = (EntityLivingBase)entity;
        float centerY = MODEL_GROUND_Y - living.height * 0.5F;
        GL11.glTranslatef(0.0F, centerY, 0.0F);
        GL11.glScalef(SHELL_SCALE, SHELL_SCALE, SHELL_SCALE);
        GL11.glTranslatef(0.0F, -centerY, 0.0F);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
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
        int previousShellModelPartDepth = shellModelPartDepth;
        boolean shellRenderCompleted = false;
        ++shellRenderDepth;
        try {
            model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
            shellRenderCompleted = true;
        } finally {
            --shellRenderDepth;
            shellModelPartDepth = previousShellModelPartDepth;
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousTexture);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
            if (!shellRenderCompleted && !PENDING_INNER_RENDERS.isEmpty()
                    && PENDING_INNER_RENDERS.peek().entity == entity) {
                PENDING_INNER_RENDERS.pop();
            }
        }
    }

    public static boolean hasPendingInnerRender(EntityLivingBase entity) {
        return !PENDING_INNER_RENDERS.isEmpty() && PENDING_INNER_RENDERS.peek().entity == entity;
    }

    public static void renderPendingInner(EntityLivingBase entity) {
        if (!hasPendingInnerRender(entity)) {
            return;
        }
        PendingInnerRender pending = PENDING_INNER_RENDERS.pop();
        int tint = GraveStoneConfig.ghostPetInnerTint;
        int runeColor = GhostPetState.getGlowColor(entity);
        float red = (float)(tint >> 16 & 255) / 255.0F;
        float green = (float)(tint >> 8 & 255) / 255.0F;
        float blue = (float)(tint & 255) / 255.0F;
        if (GraveStoneConfig.ghostPetInnerTintMatchesGlowColor
                && runeColor >= 0 && runeColor < RUNE_GLOW_COLORS.length) {
            red = RUNE_GLOW_COLORS[runeColor][0];
            green = RUNE_GLOW_COLORS[runeColor][1];
            blue = RUNE_GLOW_COLORS[runeColor][2];
        }

        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GlTextureStateCompat.bind(pending.textureId);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDepthMask(depthWritingPreviewDepth > 0);
            GL11.glAlphaFunc(GL11.GL_GREATER, 1.0F / 255.0F);
            GL11.glColor4f(red, green, blue, (float)GraveStoneConfig.ghostPetInnerOpacity);
            pending.model.render(
                    entity,
                    pending.limbSwing,
                    pending.limbSwingAmount,
                    pending.ageInTicks,
                    pending.netHeadYaw,
                    pending.headPitch,
                    pending.scale
            );
        } finally {
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousTexture);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    public static void beginDepthWritingPreview() {
        depthWritingPreviewDepth++;
    }

    public static void endDepthWritingPreview() {
        depthWritingPreviewDepth--;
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
            colors[metadata][0] = GlintRuneColors.getRed(metadata);
            colors[metadata][1] = GlintRuneColors.getGreen(metadata);
            colors[metadata][2] = GlintRuneColors.getBlue(metadata);
        }
        return colors;
    }

    private static final class PendingInnerRender {
        private final EntityLivingBase entity;
        private final ModelBase model;
        private final int textureId;
        private final float limbSwing;
        private final float limbSwingAmount;
        private final float ageInTicks;
        private final float netHeadYaw;
        private final float headPitch;
        private final float scale;

        private PendingInnerRender(EntityLivingBase entity, ModelBase model, int textureId, float limbSwing,
                float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
            this.entity = entity;
            this.model = model;
            this.textureId = textureId;
            this.limbSwing = limbSwing;
            this.limbSwingAmount = limbSwingAmount;
            this.ageInTicks = ageInTicks;
            this.netHeadYaw = netHeadYaw;
            this.headPitch = headPitch;
            this.scale = scale;
        }
    }
}
