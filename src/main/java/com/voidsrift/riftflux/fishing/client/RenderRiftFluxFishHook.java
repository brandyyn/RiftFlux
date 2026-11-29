package com.voidsrift.riftflux.fishing.client;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.client.render.CenteredProjectileRenderHelper;
import com.voidsrift.riftflux.mixin.early.InvokerEntityRenderer_FishingLineFov;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/** Renders configured rod bobbers while preserving vanilla line geometry. */
public final class RenderRiftFluxFishHook extends Render {
    private static final ResourceLocation VANILLA_HOOK_TEXTURE =
            new ResourceLocation("textures/particle/particles.png");

    @Override
    public void doRender(
            Entity entity,
            double x,
            double y,
            double z,
            float entityYaw,
            float partialTicks
    ) {
        EntityFishHook hook = (EntityFishHook) entity;
        if (CenteredProjectileRenderHelper.shouldHide(
                hook.field_146042_b,
                true,
                ModConfig.fishingHookRenderDistance,
                x,
                y,
                z
        )) {
            return;
        }
        ResourceLocation texture = getEntityTexture(hook);
        boolean customTexture = texture != VANILLA_HOOK_TEXTURE;

        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GlTextureStateCompat.activate(net.minecraft.client.renderer.OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(net.minecraft.client.renderer.OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        try {
        GL11.glPushMatrix();
            try {
                GL11.glTranslatef((float) x, (float) y, (float) z);
                GL11.glEnable(32826);
                GL11.glScalef(0.5F, 0.5F, 0.5F);
                this.bindTexture(texture);

                Tessellator tessellator = Tessellator.instance;
                float minU = customTexture ? 0.0F : 8.0F / 128.0F;
                float maxU = customTexture ? 1.0F : 16.0F / 128.0F;
                float minV = customTexture ? 0.0F : 16.0F / 128.0F;
                float maxV = customTexture ? 1.0F : 24.0F / 128.0F;
                GL11.glRotatef(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(-this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
                tessellator.startDrawingQuads();
                tessellator.setNormal(0.0F, 1.0F, 0.0F);
                tessellator.addVertexWithUV(-0.5D, -0.5D, 0.0D, minU, maxV);
                tessellator.addVertexWithUV(0.5D, -0.5D, 0.0D, maxU, maxV);
                tessellator.addVertexWithUV(0.5D, 0.5D, 0.0D, maxU, minV);
                tessellator.addVertexWithUV(-0.5D, 0.5D, 0.0D, minU, minV);
                tessellator.draw();
            } finally {
                GL11.glDisable(32826);
                GL11.glMatrixMode(GL11.GL_MODELVIEW);
                GL11.glPopMatrix();
            }

            renderLine(hook, x, y, z, partialTicks);
        } finally {
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(net.minecraft.client.renderer.OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    private void renderLine(
            EntityFishHook hook,
            double hookX,
            double hookY,
            double hookZ,
            float partialTicks
    ) {
        EntityPlayer owner = hook.field_146042_b;
        if (owner == null) {
            return;
        }

        float swingProgress = owner.getSwingProgress(partialTicks);
        float swing = MathHelper.sin(MathHelper.sqrt_float(swingProgress) * (float) Math.PI);
        Vec3 handOffset = Vec3.createVectorHelper(-0.5D, 0.03D, 0.8D);
        Minecraft minecraft = Minecraft.getMinecraft();
        if (owner == minecraft.thePlayer && this.renderManager.options.thirdPersonView == 0) {
            // Vanilla's offset lands on the rod tip only when the world FOV
            // equals the hand's fixed FOV. The hand is drawn with its own
            // projection, so scale the lateral offset at the same depth to
            // keep the tip's screen position under the world projection.
            InvokerEntityRenderer_FishingLineFov renderer =
                    (InvokerEntityRenderer_FishingLineFov) minecraft.entityRenderer;
            double worldTan = Math.tan(Math.toRadians(
                    renderer.riftflux$getFOVModifier(partialTicks, true) * 0.5D));
            double handTan = Math.tan(Math.toRadians(
                    renderer.riftflux$getFOVModifier(partialTicks, false) * 0.5D));
            if (handTan > 0.0D) {
                double scale = worldTan / handTan;
                handOffset.xCoord *= scale;
                handOffset.yCoord *= scale;
            }
        }
        handOffset.rotateAroundX(
                -(owner.prevRotationPitch
                        + (owner.rotationPitch - owner.prevRotationPitch) * partialTicks)
                        * (float) Math.PI / 180.0F
        );
        handOffset.rotateAroundY(
                -(owner.prevRotationYaw
                        + (owner.rotationYaw - owner.prevRotationYaw) * partialTicks)
                        * (float) Math.PI / 180.0F
        );
        handOffset.rotateAroundY(swing * 0.5F);
        handOffset.rotateAroundX(-swing * 0.7F);

        double ownerX = owner.prevPosX + (owner.posX - owner.prevPosX) * partialTicks + handOffset.xCoord;
        double ownerY = owner.prevPosY + (owner.posY - owner.prevPosY) * partialTicks + handOffset.yCoord;
        double ownerZ = owner.prevPosZ + (owner.posZ - owner.prevPosZ) * partialTicks + handOffset.zCoord;
        double eyeHeight = owner == Minecraft.getMinecraft().thePlayer ? 0.0D : owner.getEyeHeight();
        if (this.renderManager.options.thirdPersonView > 0
                || owner != Minecraft.getMinecraft().thePlayer) {
            float renderYaw = (owner.prevRenderYawOffset
                    + (owner.renderYawOffset - owner.prevRenderYawOffset) * partialTicks)
                    * (float) Math.PI / 180.0F;
            double sin = MathHelper.sin(renderYaw);
            double cos = MathHelper.cos(renderYaw);
            ownerX = owner.prevPosX + (owner.posX - owner.prevPosX) * partialTicks - cos * 0.35D - sin * 0.85D;
            ownerY = owner.prevPosY + eyeHeight
                    + (owner.posY - owner.prevPosY) * partialTicks - 0.45D;
            ownerZ = owner.prevPosZ + (owner.posZ - owner.prevPosZ) * partialTicks - sin * 0.35D + cos * 0.85D;
        }

        double lineX = ownerX - (hook.prevPosX + (hook.posX - hook.prevPosX) * partialTicks);
        double lineY = ownerY - (hook.prevPosY + (hook.posY - hook.prevPosY) * partialTicks + 0.25D);
        double lineZ = ownerZ - (hook.prevPosZ + (hook.posZ - hook.prevPosZ) * partialTicks);
        GL11.glDisable(3553);
        GL11.glDisable(2896);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawing(3);
        tessellator.setColorOpaque_I(0);
        for (int segment = 0; segment <= 16; segment++) {
            float progress = segment / 16.0F;
            tessellator.addVertex(
                    hookX + lineX * progress,
                    hookY + lineY * (progress * progress + progress) * 0.5D + 0.25D,
                    hookZ + lineZ * progress
            );
        }
        tessellator.draw();
        GL11.glEnable(2896);
        GL11.glEnable(3553);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        ResourceLocation configured = FishingClientController.getHookTexture((EntityFishHook) entity);
        return configured == null ? VANILLA_HOOK_TEXTURE : configured;
    }
}
