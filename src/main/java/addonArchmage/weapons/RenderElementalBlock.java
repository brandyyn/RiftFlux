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
import java.util.Random;
import net.minecraft.block.Block;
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
    private RenderBlocks blockRenderer = new RenderBlocks();

    public void doRender(Entity theEntity, double par2, double par4, double par6, float par8, float par9) {
        this.renderBlockEntity((EntityElementalBlock)theEntity, par2, par4, par6, par8, par9);
    }

    public Color getColor(double d, double e, double f, int phase1, int phase2, int phase3, float g) {
        int center = 128;
        int width = 127;
        int red = (int)(Math.sin(d * (double)g + (double)phase1) * (double)width + (double)center);
        int grn = (int)(Math.sin(e * (double)g + (double)phase2) * (double)width + (double)center);
        int blu = (int)(Math.sin(f * (double)g + (double)phase3) * (double)width + (double)center);
        return new Color(red, grn, blu);
    }

    protected ResourceLocation getEntityTexture(Entity entity) {
        return new ResourceLocation("rpginventorymod:weapons/elementum.png");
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
        Block.getBlockById((int)(new Random().nextInt(2) + 1));
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef((float)((float)par2), (float)((float)par4), (float)((float)par6));
            GL11.glRotatef((float)new Random().nextInt(360), (float)1.0f, (float)1.0f, (float)1.0f);
            int size = theEntity.size;
            GL11.glScalef((float)(0.0f + (float)size * 0.3f), (float)(0.0f + (float)size * 0.3f), (float)(0.0f + (float)size * 0.3f));
            Minecraft.getMinecraft().renderEngine.bindTexture(new ResourceLocation("subaraki:weapons/elementum.png"));
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
            switch (theEntity.type) {
                case 1: {
                    Color clr = this.getColor(2.0, 0.0, 0.0, 3, 0, 0, (float)theEntity.step / 5.0f);
                    ++theEntity.step;
                    GL11.glColor4f((float)((float)(clr.getRed() * 100 / 255) / 100.0f), (float)0.0f, (float)0.0f, (float)0.5f);
                    break;
                }
                case 2: {
                    Color clr = this.getColor(2.0, 0.0, 0.0, 3, 0, 0, (float)theEntity.step / 5.0f);
                    ++theEntity.step;
                    GL11.glColor4f((float)0.0f, (float)0.0f, (float)((float)(clr.getRed() * 100 / 255) / 100.0f), (float)0.5f);
                    break;
                }
                case 3: {
                    Color clr = this.getColor(2.0, 0.0, 0.0, 3, 0, 0, (float)theEntity.step / 5.0f);
                    ++theEntity.step;
                    GL11.glColor4f((float)0.0f, (float)((float)(clr.getRed() * 100 / 255) / 100.0f), (float)0.0f, (float)0.5f);
                    break;
                }
                case 4: {
                    GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)0.5f);
                    break;
                }
                case 5: {
                    Color clr = this.getColor(0.3, 0.2, 0.1, 1, 2, 1, (float)theEntity.step / 2.0f);
                    ++theEntity.step;
                    GL11.glColor4f((float)((float)(clr.getRed() * 100 / 255) / 100.0f), (float)((float)(clr.getGreen() * 100 / 255) / 100.0f), (float)((float)(clr.getBlue() * 100 / 255) / 100.0f), (float)0.5f);
                    break;
                }
            }
            if (theEntity.step > 1000) {
                theEntity.step = 0;
            }
            Render.renderAABB((AxisAlignedBB)AxisAlignedBB.getBoundingBox((double)-0.5, (double)-0.5, (double)-0.5, (double)0.5, (double)0.5, (double)0.5));
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }
}
