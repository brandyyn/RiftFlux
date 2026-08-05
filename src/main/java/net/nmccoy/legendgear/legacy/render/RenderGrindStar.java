package net.nmccoy.legendgear.legacy.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.nmccoy.legendgear.legacy.entities.EntityGrindStar;
import org.lwjgl.opengl.GL11;

public class RenderGrindStar extends Render {
    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityGrindStar star = (EntityGrindStar) entity;
        double interpX = star.lastTickPosX + (star.posX - star.lastTickPosX) * partialTicks;
        double interpY = star.lastTickPosY + (star.posY - star.lastTickPosY) * partialTicks;
        double interpZ = star.lastTickPosZ + (star.posZ - star.lastTickPosZ) * partialTicks;
        float intensity = 255.0F;
        float time = (Minecraft.getSystemTime() % 1000000L) / 50.0F;
        float phase = time * 0.4F;
        float r = (MathHelper.sin(phase) + 1.0F) * 0.5F;
        float g = (MathHelper.sin(phase + 2.1F) + 1.0F) * 0.5F;
        float b = (MathHelper.sin(phase + 4.2F) + 1.0F) * 0.5F;
        float desat = Math.min(r, Math.min(g, b));
        r -= desat;
        g -= desat;
        b -= desat;
        float scale = 1.0F / Math.max(r, Math.max(g, b));
        r = Math.min(scale * r * 0.5F + 0.5F, 1.0F);
        g = Math.min(scale * g * 0.5F + 0.5F, 1.0F);
        b = Math.min(scale * b * 0.5F + 0.5F, 1.0F);
        int color = ((int) (r * intensity) << 16) | ((int) (g * intensity) << 8) | (int) (b * intensity);

        Tessellator tessellator = Tessellator.instance;
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        tessellator.startDrawing(3);
        tessellator.setBrightness(240);
        tessellator.setColorOpaque_I(color);
        tessellator.addVertex(x + star.fromX - interpX, y + star.fromY - interpY, z + star.fromZ - interpZ);
        tessellator.addVertex(x + star.toX - interpX, y + star.toY - interpY, z + star.toZ - interpZ);
        tessellator.draw();
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return null;
    }
}
