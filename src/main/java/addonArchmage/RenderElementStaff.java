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
                            int red = colorComponent(2.0, 3, (float) this.step / 50.0F);
                            ++this.step;
                            GL11.glColor4f(colorPercent(red), 0.0F, 0.0F, 1.0F);
                            break;
                        }
                        case 2: {
                            int red = colorComponent(2.0, 3, (float) this.step / 50.0F);
                            ++this.step;
                            GL11.glColor4f(0.0F, 0.0F, colorPercent(red), 1.0F);
                            break;
                        }
                        case 3: {
                            int red = colorComponent(2.0, 3, (float) this.step / 50.0F);
                            ++this.step;
                            GL11.glColor4f(0.0F, colorPercent(red), 0.0F, 1.0F);
                            break;
                        }
                        case 4: {
                            int red = colorComponent(2.0, 3, (float) this.step / 50.0F);
                            ++this.step;
                            float component = colorPercent(red);
                            GL11.glColor4f(component, component, component, 1.0F);
                            break;
                        }
                        case 5: {
                            float scale = (float) this.step / 10.0F;
                            int red = colorComponent(0.1, 0, scale);
                            int green = colorComponent(0.2, 0, scale);
                            int blue = colorComponent(0.3, 0, scale);
                            ++this.step;
                            GL11.glColor4f(colorPercent(red), colorPercent(green), colorPercent(blue), 1.0F);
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
