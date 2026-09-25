package net.nmccoy.legendgear.legacy.render;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.entities.EntityShotHook;
import net.nmccoy.legendgear.legacy.items.ItemHookshot;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;

public class RenderHookshot extends Render {
    private static final ResourceLocation TEXTURE = TextureMap.locationItemsTexture;

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityShotHook hook = (EntityShotHook) entity;
        if (hook.anchored) {
            x = hook.getAnchorExactX() - this.renderManager.renderPosX;
            y = hook.getAnchorExactY() - this.renderManager.renderPosY;
            z = hook.getAnchorExactZ() - this.renderManager.renderPosZ;
        }

        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
        GL11.glTranslatef((float) x, (float) y, (float) z);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.bindTexture(TEXTURE);
        Tessellator tessellator = Tessellator.instance;
        ItemHookshot hookshot = LegendGear.itemHookshot instanceof ItemHookshot ? (ItemHookshot) LegendGear.itemHookshot : null;
        if (hookshot != null && hookshot.iconBarb != null) {
            this.renderBillboardIcon(tessellator, hookshot.iconBarb);
        }
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopAttrib();
        GL11.glPopMatrix();

        if (hook.shooter == null) {
            return;
        }

        float swing = hook.shooter.getSwingProgress(partialTicks);
        float swingOffset = MathHelper.sin(MathHelper.sqrt_float(swing) * (float) Math.PI);
        Vec3 lineStart = Vec3.createVectorHelper(-0.5D, 0.03D, 0.8D);
        lineStart.rotateAroundX(-(hook.shooter.prevRotationPitch + (hook.shooter.rotationPitch - hook.shooter.prevRotationPitch) * partialTicks) * (float) Math.PI / 180.0F);
        lineStart.rotateAroundY(-(hook.shooter.prevRotationYaw + (hook.shooter.rotationYaw - hook.shooter.prevRotationYaw) * partialTicks) * (float) Math.PI / 180.0F);
        lineStart.rotateAroundY(swingOffset * 0.5F);
        lineStart.rotateAroundX(-swingOffset * 0.7F);

        double startX = hook.shooter.prevPosX + (hook.shooter.posX - hook.shooter.prevPosX) * partialTicks + lineStart.xCoord;
        double startY = hook.shooter.prevPosY + (hook.shooter.posY - hook.shooter.prevPosY) * partialTicks + lineStart.yCoord;
        double startZ = hook.shooter.prevPosZ + (hook.shooter.posZ - hook.shooter.prevPosZ) * partialTicks + lineStart.zCoord;
        double eyeHeight = hook.shooter != Minecraft.getMinecraft().thePlayer ? hook.shooter.getEyeHeight() : 0.0D;

        if (this.renderManager.options.thirdPersonView > 0 || hook.shooter != Minecraft.getMinecraft().thePlayer) {
            float renderYaw = (hook.shooter.prevRenderYawOffset + (hook.shooter.renderYawOffset - hook.shooter.prevRenderYawOffset) * partialTicks) * (float) Math.PI / 180.0F;
            double sinYaw = MathHelper.sin(renderYaw);
            double cosYaw = MathHelper.cos(renderYaw);
            startX = hook.shooter.prevPosX + (hook.shooter.posX - hook.shooter.prevPosX) * partialTicks - cosYaw * 0.35D - sinYaw * 0.85D;
            startY = hook.shooter.prevPosY + eyeHeight + (hook.shooter.posY - hook.shooter.prevPosY) * partialTicks - 0.45D;
            startZ = hook.shooter.prevPosZ + (hook.shooter.posZ - hook.shooter.prevPosZ) * partialTicks - sinYaw * 0.35D + cosYaw * 0.85D;
        }

        double hookX = hook.anchored ? hook.getAnchorExactX() : hook.prevPosX + (hook.posX - hook.prevPosX) * partialTicks;
        double hookY = hook.anchored ? hook.getAnchorExactY() : hook.prevPosY + (hook.posY - hook.prevPosY) * partialTicks;
        double hookZ = hook.anchored ? hook.getAnchorExactZ() : hook.prevPosZ + (hook.posZ - hook.prevPosZ) * partialTicks;
        double dx = startX - hookX;
        double dy = startY - hookY;
        double dz = startZ - hookZ;

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        tessellator.startDrawing(3);
        tessellator.setColorOpaque_I(0);

        int segments = 16;
        for (int i = 0; i <= segments; ++i) {
            float progress = i / (float) segments;
            tessellator.addVertex(x + dx * progress, y + dy * (progress * progress + progress) * 0.5D, z + dz * progress);
        }

        tessellator.draw();
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        } finally {
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    private void renderBillboardIcon(Tessellator tessellator, IIcon icon) {
        float minU = icon.getMinU();
        float maxU = icon.getMaxU();
        float minV = icon.getMinV();
        float maxV = icon.getMaxV();
        float width = 1.0F;
        float halfWidth = 0.5F;
        float halfHeight = 0.5F;
        GL11.glRotatef(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
        this.drawCenteredIcon(tessellator, minU, maxU, minV, maxV);
    }

    private void renderAnchoredIcon(Tessellator tessellator, IIcon icon, int sideHit) {
        float minU = icon.getMinU();
        float maxU = icon.getMaxU();
        float minV = icon.getMinV();
        float maxV = icon.getMaxV();
        this.translateSlightlyOffFace(sideHit);
        switch (sideHit) {
            case 0:
                GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
                break;
            case 1:
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                break;
            case 4:
                GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
                break;
            case 5:
                GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                break;
            case 2:
            case 3:
            default:
                break;
        }
        this.drawCenteredIcon(tessellator, minU, maxU, minV, maxV);
    }

    private void translateSlightlyOffFace(int sideHit) {
        float offset = 0.004F;
        switch (sideHit) {
            case 0:
                GL11.glTranslatef(0.0F, -offset, 0.0F);
                break;
            case 1:
                GL11.glTranslatef(0.0F, offset, 0.0F);
                break;
            case 2:
                GL11.glTranslatef(0.0F, 0.0F, -offset);
                break;
            case 3:
                GL11.glTranslatef(0.0F, 0.0F, offset);
                break;
            case 4:
                GL11.glTranslatef(-offset, 0.0F, 0.0F);
                break;
            case 5:
                GL11.glTranslatef(offset, 0.0F, 0.0F);
                break;
            default:
                break;
        }
    }

    private void drawCenteredIcon(Tessellator tessellator, float minU, float maxU, float minV, float maxV) {
        float width = 1.0F;
        float halfWidth = 0.5F;
        float halfHeight = 0.5F;
        tessellator.startDrawingQuads();
        tessellator.setNormal(0.0F, 1.0F, 0.0F);
        tessellator.addVertexWithUV(0.0F - halfWidth, 0.0F - halfHeight, 0.0D, minU, maxV);
        tessellator.addVertexWithUV(width - halfWidth, 0.0F - halfHeight, 0.0D, maxU, maxV);
        tessellator.addVertexWithUV(width - halfWidth, width - halfHeight, 0.0D, maxU, minV);
        tessellator.addVertexWithUV(0.0F - halfWidth, width - halfHeight, 0.0D, minU, minV);
        tessellator.draw();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
