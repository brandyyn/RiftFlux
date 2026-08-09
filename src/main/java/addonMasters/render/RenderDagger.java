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

import addonMasters.models.ModelDaggerR;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import rpgInventory.renderer.RpgItemRenderer;

public class RenderDagger
extends RpgItemRenderer {
    ModelDaggerR daggerModel = new ModelDaggerR();

    @Override
    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object ... data) {
        switch (type) {
            case EQUIPPED: {
                GL11.glPushMatrix();
                this.scale = 0.9f;
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                if (((Entity)data[1]).worldObj.isDaytime()) {
                    RenderDagger.mc.renderEngine.bindTexture(new ResourceLocation("subaraki:weapons/dagger.png"));
                } else {
                    RenderDagger.mc.renderEngine.bindTexture(new ResourceLocation("subaraki:weapons/daggerNight.png"));
                }
                GL11.glRotatef((float)-150.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)-100.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)160.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glTranslatef((float)0.2f, (float)-0.2f, (float)-0.45f);
                this.daggerModel.render((Entity)data[1], 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case EQUIPPED_FIRST_PERSON: {
                GL11.glPushMatrix();
                float scale = 0.6f;
                GL11.glScalef((float)scale, (float)scale, (float)scale);
                if ((Entity)data[1] != null && ((Entity)data[1]).worldObj.isDaytime()) {
                    RenderDagger.mc.renderEngine.bindTexture(new ResourceLocation("subaraki:weapons/dagger.png"));
                } else {
                    RenderDagger.mc.renderEngine.bindTexture(new ResourceLocation("subaraki:weapons/daggerNight.png"));
                }
                GL11.glRotatef((float)180.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)0.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)-70.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glTranslatef((float)0.6f, (float)0.8f, (float)0.2f);
                this.daggerModel.render((Entity)data[1], 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case ENTITY: {
                GL11.glPushMatrix();
                float scale = 1.0f;
                GL11.glScalef((float)scale, (float)scale, (float)scale);
                if (((Entity)data[1]).worldObj.isDaytime()) {
                    RenderDagger.mc.renderEngine.bindTexture(new ResourceLocation("subaraki:weapons/dagger.png"));
                } else {
                    RenderDagger.mc.renderEngine.bindTexture(new ResourceLocation("subaraki:weapons/daggerNight.png"));
                }
                GL11.glRotatef((float)90.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)0.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)0.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glTranslatef((float)0.0f, (float)0.0f, (float)0.0f);
                this.daggerModel.render((Entity)data[1], 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case INVENTORY: {
                GL11.glPushMatrix();
                RenderDagger.mc.renderEngine.bindTexture(new ResourceLocation("subaraki:weapons/dagger.png"));
                float scale = 0.8f;
                GL11.glScalef((float)scale, (float)scale, (float)scale);
                GL11.glRotatef((float)160.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)0.0f, (float)0.0f, (float)1.0f, (float)1.0f);
                GL11.glTranslatef((float)-0.5f, (float)0.4f, (float)-0.1f);
                this.daggerModel.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
        }
    }
}

