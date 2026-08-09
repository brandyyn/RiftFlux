/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.item.ItemStack
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.util.Color
 */
package addonArchmage;

import addonArchmage.weapons.ItemElementalStaff;
import addonBasic.renderer.weapons.StaffRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.Color;

public class RenderElementStaff
extends StaffRenderer {
    @Override
    public void blockLoop(Entity p, float repeat, ItemStack item) {
        RenderElementStaff.mc.renderEngine.bindTexture(texture);
        if (item != null) {
            try {
                if (item.getItem() instanceof ItemElementalStaff) {
                    switch (((ItemElementalStaff)item.getItem()).type) {
                        case 1: {
                            Color clr = this.getColor(2.0, 0.0, 0.0, 3, 0, 0, (float)this.step / 50.0f);
                            ++this.step;
                            GL11.glColor4f((float)((float)(clr.getRed() * 100 / 255) / 100.0f), (float)0.0f, (float)0.0f, (float)1.0f);
                            break;
                        }
                        case 2: {
                            Color clr = this.getColor(2.0, 0.0, 0.0, 3, 0, 0, (float)this.step / 50.0f);
                            ++this.step;
                            GL11.glColor4f((float)0.0f, (float)0.0f, (float)((float)(clr.getRed() * 100 / 255) / 100.0f), (float)1.0f);
                            break;
                        }
                        case 3: {
                            Color clr = this.getColor(2.0, 0.0, 0.0, 3, 0, 0, (float)this.step / 50.0f);
                            ++this.step;
                            GL11.glColor4f((float)0.0f, (float)((float)(clr.getRed() * 100 / 255) / 100.0f), (float)0.0f, (float)1.0f);
                            break;
                        }
                        case 4: {
                            Color clr = this.getColor(2.0, 0.0, 0.0, 3, 0, 0, (float)this.step / 50.0f);
                            ++this.step;
                            GL11.glColor4f((float)((float)(clr.getRed() * 100 / 255) / 100.0f), (float)((float)(clr.getRed() * 100 / 255) / 100.0f), (float)((float)(clr.getRed() * 100 / 255) / 100.0f), (float)1.0f);
                            break;
                        }
                        case 5: {
                            Color clr = this.getColor(0.1, 0.2, 0.3, 0, 0, 0, (float)this.step / 10.0f);
                            ++this.step;
                            GL11.glColor4f((float)((float)(clr.getRed() * 100 / 255) / 100.0f), (float)((float)(clr.getGreen() * 100 / 255) / 100.0f), (float)((float)(clr.getBlue() * 100 / 255) / 100.0f), (float)1.0f);
                            break;
                        }
                        default: {
                            GL11.glColor4f((float)0.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                            break;
                        }
                    }
                } else {
                    GL11.glColor4f((float)0.0f, (float)0.2f, (float)0.7f, (float)1.0f);
                }
            }
            catch (Exception e) {
                // empty catch block
            }
        }
        if (this.step > 1000) {
            this.step = 0;
        }
        this.rotate += 3.0E-4f;
        GL11.glScalef((float)2.0f, (float)2.0f, (float)2.0f);
        GL11.glTranslatef((float)0.0f, (float)0.355f, (float)-0.015f);
        for (float var1 = 0.0f; var1 < 0.5f; var1 += 0.1f) {
            this.staffModel.sphere(p, var1 + this.rotate, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
        }
    }
}

