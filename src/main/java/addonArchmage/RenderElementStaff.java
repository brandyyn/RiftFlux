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
                            GL11.glColor4f(1.0F, 0.18F, 0.03F, 1.0F);
                            break;
                        }
                        case 2: {
                            GL11.glColor4f(0.08F, 0.35F, 1.0F, 1.0F);
                            break;
                        }
                        case 3: {
                            GL11.glColor4f(0.18F, 1.0F, 0.12F, 1.0F);
                            break;
                        }
                        case 4: {
                            GL11.glColor4f(0.85F, 0.95F, 1.0F, 1.0F);
                            break;
                        }
                        case 5: {
                            GL11.glColor4f(0.72F, 0.12F, 1.0F, 1.0F);
                            break;
                        }
                        default: {
                            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                            break;
                        }
                    }
                } else {
                    GL11.glColor4f((float)0.0f, (float)0.2f, (float)0.7f, (float)1.0f);
                }
            }
            catch (Exception e) {
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            }
        } else {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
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
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
