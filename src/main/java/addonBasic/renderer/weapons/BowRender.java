/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.client.IItemRenderer$ItemRenderType
 *  org.lwjgl.opengl.GL11
 */
package addonBasic.renderer.weapons;

import addonBasic.items.weapons.ItemArcherBow;
import addonBasic.models.weapons.ModelBow;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import rpgInventory.renderer.RpgItemRenderer;

public class BowRender
extends RpgItemRenderer {
    ModelBow model;
    private ResourceLocation bow_pull_1 = new ResourceLocation("subaraki:weapons/bow.png");
    private ResourceLocation bow_pull_2 = new ResourceLocation("subaraki:weapons/bow2.png");
    private ResourceLocation bow_pull_3 = new ResourceLocation("subaraki:weapons/bow3.png");

    public BowRender() {
        this.model = new ModelBow();
    }

    @Override
    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object ... data) {
        int usingItem = 72000 - ((ItemArcherBow)item.getItem()).usingItem;
        switch (type) {
            case EQUIPPED: {
                GL11.glPushMatrix();
                if ((Entity)data[1] instanceof EntityPlayer && ((EntityPlayer)data[1]).getCurrentEquippedItem() != null) {
                    if (usingItem < 5) {
                        BowRender.mc.renderEngine.bindTexture(this.bow_pull_1);
                    } else if (usingItem >= 5 && usingItem < 25) {
                        BowRender.mc.renderEngine.bindTexture(this.bow_pull_2);
                    } else if (usingItem >= 25) {
                        BowRender.mc.renderEngine.bindTexture(this.bow_pull_3);
                    }
                } else {
                    BowRender.mc.renderEngine.bindTexture(this.bow_pull_1);
                }
                GL11.glRotatef((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)150.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glTranslatef((float)0.0f, (float)0.65f, (float)-0.7f);
                GL11.glRotatef((float)180.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                this.model.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case EQUIPPED_FIRST_PERSON: {
                GL11.glPushMatrix();
                if (((EntityPlayer)data[1]).getCurrentEquippedItem() != null) {
                    if (usingItem < 5) {
                        BowRender.mc.renderEngine.bindTexture(this.bow_pull_1);
                    } else if (usingItem >= 5 && usingItem < 25) {
                        BowRender.mc.renderEngine.bindTexture(this.bow_pull_2);
                    } else if (usingItem >= 25) {
                        BowRender.mc.renderEngine.bindTexture(this.bow_pull_3);
                    }
                } else {
                    BowRender.mc.renderEngine.bindTexture(this.bow_pull_1);
                }
                GL11.glRotatef((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)140.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glTranslatef((float)0.0f, (float)-0.6f, (float)-0.8f);
                this.model.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case ENTITY: {
                GL11.glPushMatrix();
                this.scale = 1.5f;
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                BowRender.mc.renderEngine.bindTexture(this.bow_pull_1);
                GL11.glRotatef((float)0.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)0.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)90.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glTranslatef((float)0.0f, (float)-0.4f, (float)0.0f);
                this.model.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case INVENTORY: {
                GL11.glPushMatrix();
                BowRender.mc.renderEngine.bindTexture(this.bow_pull_1);
                this.scale = 1.0f;
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                GL11.glRotatef((float)200.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glTranslatef((float)0.0f, (float)-0.4f, (float)0.0f);
                this.model.render(0.0625f);
                GL11.glPopMatrix();
                break;
            }
        }
    }
}

