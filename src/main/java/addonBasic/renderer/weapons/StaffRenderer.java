/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.entity.Entity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.client.IItemRenderer$ItemRenderType
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.util.Color
 */
package addonBasic.renderer.weapons;

import addonBasic.models.weapons.ModelStaf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.Color;
import rpgInventory.renderer.RpgItemRenderer;

public class StaffRenderer
extends RpgItemRenderer {
    protected ModelStaf staffModel = new ModelStaf();
    public int step;
    protected float rotate = 0.0f;
    protected static final ResourceLocation texture = new ResourceLocation("subaraki:weapons/ElementalStaff.png");
    protected static final ResourceLocation staff = new ResourceLocation("subaraki:weapons/Staff.png");
    protected static final Minecraft mc = Minecraft.getMinecraft();

    public void blockLoop(Entity p, float repeat, ItemStack item) {
        StaffRenderer.mc.renderEngine.bindTexture(texture);
        this.rotate += 3.0E-4f;
        GL11.glScalef((float)2.0f, (float)2.0f, (float)2.0f);
        GL11.glTranslatef((float)0.0f, (float)0.355f, (float)-0.015f);
        for (float var1 = 0.0f; var1 < 0.5f; var1 += 0.1f) {
            this.staffModel.sphere(p, var1 + this.rotate, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
        }
    }

    public Color getColor(double d, double e, double f, int phase1, int phase2, int phase3, float i) {
        int center = 128;
        int width = 127;
        int red = (int)(Math.sin(d * (double)i + (double)phase1) * (double)width + (double)center);
        int grn = (int)(Math.sin(e * (double)i + (double)phase2) * (double)width + (double)center);
        int blu = (int)(Math.sin(f * (double)i + (double)phase3) * (double)width + (double)center);
        return new Color(red, grn, blu);
    }

    @Override
    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object ... data) {
        switch (type) {
            case EQUIPPED: {
                GL11.glPushMatrix();
                StaffRenderer.mc.renderEngine.bindTexture(staff);
                this.scale = 0.8f;
                GL11.glTranslatef((float)0.3f, (float)0.8f, (float)0.05f);
                GL11.glRotatef((float)-90.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)-130.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)90.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                this.staffModel.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                this.blockLoop(null, 15.0f, item);
                GL11.glPopMatrix();
                break;
            }
            case EQUIPPED_FIRST_PERSON: {
                GL11.glPushMatrix();
                StaffRenderer.mc.renderEngine.bindTexture(staff);
                this.scale = 0.8f;
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                GL11.glRotatef((float)180.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)-80.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)-7.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glTranslatef((float)0.3f, (float)-0.2f, (float)-0.4f);
                this.staffModel.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                this.blockLoop(null, 15.0f, item);
                GL11.glPopMatrix();
                break;
            }
            case ENTITY: {
                GL11.glPushMatrix();
                StaffRenderer.mc.renderEngine.bindTexture(staff);
                this.scale = 1.5f;
                GL11.glRotatef((float)90.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)0.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glTranslatef((float)0.2f, (float)0.0f, (float)0.0f);
                this.staffModel.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                this.blockLoop(null, 0.0f, item);
                GL11.glPopMatrix();
                break;
            }
            case INVENTORY: {
                GL11.glPushMatrix();
                StaffRenderer.mc.renderEngine.bindTexture(staff);
                this.scale = 1.0f;
                GL11.glScalef((float)this.scale, (float)(this.scale - 0.2f), (float)this.scale);
                GL11.glRotatef((float)200.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)-10.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glTranslatef((float)0.0f, (float)0.1f, (float)0.0f);
                this.staffModel.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                this.blockLoop(null, 0.0f, item);
                GL11.glPopMatrix();
                break;
            }
        }
    }
}

