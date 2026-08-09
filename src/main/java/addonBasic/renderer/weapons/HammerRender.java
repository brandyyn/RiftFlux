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

import addonBasic.models.weapons.ModelHammer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import rpgInventory.renderer.RpgItemRenderer;

public class HammerRender
extends RpgItemRenderer {
    ModelHammer swordmodel = new ModelHammer();
    double pulse = 0.0;
    private static final ResourceLocation hammer = new ResourceLocation("subaraki:weapons/Hammer.png");

    @Override
    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object ... data) {
        super.renderItem(type, item, data);
        this.scale = 1.0f;
        switch (type) {
            case EQUIPPED: {
                GL11.glPushMatrix();
                HammerRender.mc.renderEngine.bindTexture(hammer);
                if ((Entity)data[1] instanceof EntityPlayer && ((EntityPlayer)data[1]).getFoodStats().getFoodLevel() < 4 || (Entity)data[1] instanceof EntityPlayer && ((EntityPlayer)data[1]).getHealth() < 4.0f) {
                    this.pulse += 0.01;
                    GL11.glColor3f((float)1.0f, (float)((float)Math.sin(this.pulse)), (float)((float)Math.sin(this.pulse)));
                }
                this.scale = 1.5f;
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                GL11.glRotatef((float)-180.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glRotatef((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)-50.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glTranslatef((float)-0.05f, (float)0.5f, (float)-0.43f);
                this.swordmodel.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case EQUIPPED_FIRST_PERSON: {
                GL11.glPushMatrix();
                HammerRender.mc.renderEngine.bindTexture(hammer);
                if (((EntityPlayer)data[1]).getFoodStats().getFoodLevel() < 4 || ((EntityPlayer)data[1]).getHealth() < 4.0f) {
                    this.pulse += 0.01;
                    GL11.glColor3f((float)1.0f, (float)((float)Math.sin(this.pulse)), (float)((float)Math.sin(this.pulse)));
                }
                this.scale = 1.5f;
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                GL11.glRotatef((float)-180.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glRotatef((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)-50.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)20.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)-10.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)0.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glTranslatef((float)-0.1f, (float)0.5f, (float)-0.5f);
                this.swordmodel.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case ENTITY: {
                GL11.glPushMatrix();
                HammerRender.mc.renderEngine.bindTexture(hammer);
                this.scale = 1.8f;
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                GL11.glRotatef((float)90.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)5.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glTranslatef((float)0.0f, (float)0.55f, (float)0.0f);
                this.swordmodel.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case INVENTORY: {
                GL11.glPushMatrix();
                HammerRender.mc.renderEngine.bindTexture(hammer);
                this.scale = 1.4f;
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                GL11.glRotatef((float)200.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)-10.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glTranslatef((float)0.0f, (float)0.55f, (float)0.0f);
                this.swordmodel.render(0.0625f);
                GL11.glPopMatrix();
                break;
            }
        }
    }
}

