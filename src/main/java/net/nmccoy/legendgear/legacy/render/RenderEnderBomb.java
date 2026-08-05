package net.nmccoy.legendgear.legacy.render;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.nmccoy.legendgear.legacy.entities.EntityEnderBomb;
import org.lwjgl.opengl.GL11;

import java.util.Random;

public class RenderEnderBomb extends Render {
    private final Random rand = new Random();

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityEnderBomb bomb = (EntityEnderBomb) entity;
        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y, (float) z);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_TEXTURE_2D);

        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawing(3);
        tessellator.setBrightness(240);
        tessellator.setColorOpaque_I(1969461);
        this.ringVertices(bomb, tessellator);
        tessellator.draw();

        tessellator.startDrawing(3);
        tessellator.setBrightness(240);
        tessellator.setColorOpaque_I(5120618);
        this.ringVertices(bomb, tessellator);
        tessellator.draw();

        tessellator.startDrawing(3);
        tessellator.setBrightness(240);
        tessellator.setColorOpaque_I(9453567);
        this.ringVertices(bomb, tessellator);
        tessellator.draw();

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }

    private void ringVertices(EntityEnderBomb bomb, Tessellator tessellator) {
        int segments = 12;
        double fuzz = 0.05D * bomb.radius;
        double firstX = 0.0D;
        double firstY = 0.0D;
        double firstZ = 0.0D;

        for (int i = 0; i < segments; ++i) {
            double theta = Math.PI * 2.0D * i / segments + bomb.radius;
            double ringX = Math.cos(theta) * bomb.radius + this.rand.nextGaussian() * fuzz;
            double ringY = this.rand.nextGaussian() * fuzz;
            double ringZ = Math.sin(theta) * bomb.radius + this.rand.nextGaussian() * fuzz;
            if (i == 0) {
                firstX = ringX;
                firstY = ringY;
                firstZ = ringZ;
            }
            tessellator.addVertex(ringX, ringY, ringZ);
        }

        tessellator.addVertex(firstX, firstY, firstZ);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return null;
    }
}
