/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.block.Block
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.RenderBlocks
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.entity.Render
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.util.Color
 */
package addonArchmage.weapons;

import addonArchmage.EntityElementalBlock;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.Color;

@SideOnly(value=Side.CLIENT)
public class RenderElementalBlock
extends Render {
    private static final ResourceLocation ELEMENTUM_TEXTURE = new ResourceLocation("rpginventorymod:weapons/elementum.png");
    private static final AxisAlignedBB UNIT_RENDER_BOX =
            AxisAlignedBB.getBoundingBox(-0.5D, -0.5D, -0.5D, 0.5D, 0.5D, 0.5D);
    private RenderBlocks blockRenderer = new RenderBlocks();

    public void doRender(Entity theEntity, double par2, double par4, double par6, float par8, float par9) {
        this.renderBlockEntity((EntityElementalBlock)theEntity, par2, par4, par6, par8, par9);
    }

    public Color getColor(double d, double e, double f, int phase1, int phase2, int phase3, float g) {
        int center = 128;
        int width = 127;
        int red = colorComponent(d, phase1, g, width, center);
        int grn = colorComponent(e, phase2, g, width, center);
        int blu = colorComponent(f, phase3, g, width, center);
        return new Color(red, grn, blu);
    }

    private static int colorComponent(double value, int phase, float scale, int width, int center) {
        return (int) (Math.sin(value * (double) scale + (double) phase) * (double) width + (double) center);
    }

    private static float colorPercent(int value) {
        return (float) (value * 100 / 255) / 100.0F;
    }

    protected ResourceLocation getEntityTexture(Entity entity) {
        return ELEMENTUM_TEXTURE;
    }

    public void renderAABBwithUV(AxisAlignedBB par0AxisAlignedBB) {
        Tessellator tess = Tessellator.instance;
        tess.startDrawingQuads();
        tess.addVertexWithUV(par0AxisAlignedBB.minX, par0AxisAlignedBB.maxY, par0AxisAlignedBB.minZ, 0.0, 1.0);
        tess.addVertexWithUV(par0AxisAlignedBB.maxX, par0AxisAlignedBB.maxY, par0AxisAlignedBB.minZ, 1.0, 1.0);
        tess.addVertexWithUV(par0AxisAlignedBB.maxX, par0AxisAlignedBB.minY, par0AxisAlignedBB.minZ, 1.0, 0.0);
        tess.addVertexWithUV(par0AxisAlignedBB.minX, par0AxisAlignedBB.minY, par0AxisAlignedBB.minZ, 1.0, 1.0);
        tess.addVertexWithUV(par0AxisAlignedBB.minX, par0AxisAlignedBB.minY, par0AxisAlignedBB.maxZ, 1.0, 0.0);
        tess.addVertexWithUV(par0AxisAlignedBB.maxX, par0AxisAlignedBB.minY, par0AxisAlignedBB.maxZ, 1.0, 0.0);
        tess.addVertexWithUV(par0AxisAlignedBB.maxX, par0AxisAlignedBB.maxY, par0AxisAlignedBB.maxZ, 1.0, 1.0);
        tess.addVertexWithUV(par0AxisAlignedBB.minX, par0AxisAlignedBB.maxY, par0AxisAlignedBB.maxZ, 0.0, 1.0);
        tess.addVertexWithUV(par0AxisAlignedBB.minX, par0AxisAlignedBB.minY, par0AxisAlignedBB.minZ, 0.0, 0.0);
        tess.addVertexWithUV(par0AxisAlignedBB.maxX, par0AxisAlignedBB.minY, par0AxisAlignedBB.minZ, 1.0, 0.0);
        tess.addVertexWithUV(par0AxisAlignedBB.maxX, par0AxisAlignedBB.minY, par0AxisAlignedBB.maxZ, 1.0, 0.0);
        tess.addVertexWithUV(par0AxisAlignedBB.minX, par0AxisAlignedBB.minY, par0AxisAlignedBB.maxZ, 0.0, 0.0);
        tess.addVertexWithUV(par0AxisAlignedBB.minX, par0AxisAlignedBB.maxY, par0AxisAlignedBB.maxZ, 0.0, 1.0);
        tess.addVertexWithUV(par0AxisAlignedBB.maxX, par0AxisAlignedBB.maxY, par0AxisAlignedBB.maxZ, 1.0, 1.0);
        tess.addVertexWithUV(par0AxisAlignedBB.maxX, par0AxisAlignedBB.maxY, par0AxisAlignedBB.minZ, 1.0, 1.0);
        tess.addVertexWithUV(par0AxisAlignedBB.minX, par0AxisAlignedBB.maxY, par0AxisAlignedBB.minZ, 0.0, 1.0);
        tess.addVertexWithUV(par0AxisAlignedBB.minX, par0AxisAlignedBB.minY, par0AxisAlignedBB.maxZ, 0.0, 0.0);
        tess.addVertexWithUV(par0AxisAlignedBB.minX, par0AxisAlignedBB.maxY, par0AxisAlignedBB.maxZ, 0.0, 1.0);
        tess.addVertexWithUV(par0AxisAlignedBB.minX, par0AxisAlignedBB.maxY, par0AxisAlignedBB.minZ, 0.0, 1.0);
        tess.addVertexWithUV(par0AxisAlignedBB.minX, par0AxisAlignedBB.minY, par0AxisAlignedBB.minZ, 0.0, 0.0);
        tess.addVertexWithUV(par0AxisAlignedBB.maxX, par0AxisAlignedBB.minY, par0AxisAlignedBB.minZ, 1.0, 0.0);
        tess.addVertexWithUV(par0AxisAlignedBB.maxX, par0AxisAlignedBB.maxY, par0AxisAlignedBB.minZ, 1.0, 1.0);
        tess.addVertexWithUV(par0AxisAlignedBB.maxX, par0AxisAlignedBB.maxY, par0AxisAlignedBB.maxZ, 1.0, 1.0);
        tess.addVertexWithUV(par0AxisAlignedBB.maxX, par0AxisAlignedBB.minY, par0AxisAlignedBB.maxZ, 1.0, 0.0);
        tess.draw();
    }

    public void renderBlockEntity(EntityElementalBlock theEntity, double par2, double par4, double par6, float par8, float par9) {
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef((float)((float)par2), (float)((float)par4), (float)((float)par6));
            GL11.glRotatef((float)ThreadLocalRandom.current().nextInt(360), (float)1.0f, (float)1.0f, (float)1.0f);
            int size = theEntity.size;
            GL11.glScalef((float)(0.0f + (float)size * 0.3f), (float)(0.0f + (float)size * 0.3f), (float)(0.0f + (float)size * 0.3f));
            Minecraft.getMinecraft().renderEngine.bindTexture(ELEMENTUM_TEXTURE);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
            switch (theEntity.type) {
                case 1: {
                    int red = colorComponent(2.0, 3, (float) theEntity.step / 5.0F, 127, 128);
                    ++theEntity.step;
                    GL11.glColor4f(colorPercent(red), 0.0F, 0.0F, 0.5F);
                    break;
                }
                case 2: {
                    int red = colorComponent(2.0, 3, (float) theEntity.step / 5.0F, 127, 128);
                    ++theEntity.step;
                    GL11.glColor4f(0.0F, 0.0F, colorPercent(red), 0.5F);
                    break;
                }
                case 3: {
                    int red = colorComponent(2.0, 3, (float) theEntity.step / 5.0F, 127, 128);
                    ++theEntity.step;
                    GL11.glColor4f(0.0F, colorPercent(red), 0.0F, 0.5F);
                    break;
                }
                case 4: {
                    GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)0.5f);
                    break;
                }
                case 5: {
                    float scale = (float) theEntity.step / 2.0F;
                    int red = colorComponent(0.3, 1, scale, 127, 128);
                    int green = colorComponent(0.2, 2, scale, 127, 128);
                    int blue = colorComponent(0.1, 1, scale, 127, 128);
                    ++theEntity.step;
                    GL11.glColor4f(colorPercent(red), colorPercent(green), colorPercent(blue), 0.5F);
                    break;
                }
            }
            if (theEntity.step > 1000) {
                theEntity.step = 0;
            }
            Render.renderAABB(UNIT_RENDER_BOX);
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }
}
