/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.client.IItemRenderer$ItemRenderType
 *  org.lwjgl.opengl.GL11
 */
package addonMasters.render;

import addonMasters.models.Axe;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import rpgInventory.renderer.RpgItemRenderer;

public class AxeRender
extends RpgItemRenderer {
    Axe axe = new Axe();

    @Override
    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object ... data) {
        switch (type) {
            case EQUIPPED: {
                GL11.glPushMatrix();
                float f = 0.8f;
                GL11.glScalef((float)f, (float)f, (float)f);
                AxeRender.mc.renderEngine.bindTexture(new ResourceLocation("subaraki:weapons/axe.png"));
                GL11.glTranslatef((float)0.2f, (float)1.35f, (float)0.0f);
                GL11.glRotatef((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)140.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                this.axe.render((Entity)data[1], 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case EQUIPPED_FIRST_PERSON: {
                GL11.glPushMatrix();
                this.scale = 0.8f;
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                AxeRender.mc.renderEngine.bindTexture(new ResourceLocation("subaraki:weapons/axe.png"));
                GL11.glTranslatef((float)0.2f, (float)1.35f, (float)0.0f);
                GL11.glRotatef((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)140.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glTranslatef((float)0.0f, (float)0.2f, (float)0.0f);
                this.axe.render((Entity)data[1], 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case ENTITY: {
                GL11.glPushMatrix();
                this.scale = 1.5f;
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                AxeRender.mc.renderEngine.bindTexture(new ResourceLocation("subaraki:weapons/axe.png"));
                GL11.glRotatef((float)90.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)0.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glTranslatef((float)0.0f, (float)0.0f, (float)0.0f);
                this.axe.render((Entity)data[1], 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case INVENTORY: {
                GL11.glPushMatrix();
                AxeRender.mc.renderEngine.bindTexture(new ResourceLocation("subaraki:weapons/axe.png"));
                this.scale = 1.0f;
                GL11.glScalef((float)this.scale, (float)(this.scale - 0.1f), (float)this.scale);
                GL11.glRotatef((float)200.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)-10.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glTranslatef((float)-0.1f, (float)-0.4f, (float)-0.1f);
                this.axe.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
        }
    }
}

