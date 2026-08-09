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
package addonDread.render;

import addonDread.models.NecroSkull;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import rpgInventory.renderer.RpgItemRenderer;

public class NecroRenderer
extends RpgItemRenderer {
    NecroSkull skull = new NecroSkull();
    private static final ResourceLocation loc = new ResourceLocation("subaraki:weapons/Skull.png");

    @Override
    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object ... data) {
        switch (type) {
            case EQUIPPED: {
                GL11.glPushMatrix();
                this.scale = 0.5f;
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                NecroRenderer.mc.renderEngine.bindTexture(loc);
                GL11.glRotatef((float)90.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)5.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)-80.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glTranslatef((float)0.3f, (float)2.2f, (float)-0.8f);
                this.skull.render((Entity)data[1], 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case EQUIPPED_FIRST_PERSON: {
                GL11.glPushMatrix();
                this.scale = 0.5f;
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                NecroRenderer.mc.renderEngine.bindTexture(loc);
                GL11.glRotatef((float)90.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)5.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)-80.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                float scale2 = 1.0f;
                GL11.glScalef((float)scale2, (float)scale2, (float)scale2);
                GL11.glRotatef((float)60.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)0.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)0.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glTranslatef((float)0.6f, (float)0.0f, (float)-1.0f);
                this.skull.render((Entity)data[1], 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case ENTITY: {
                GL11.glPushMatrix();
                NecroRenderer.mc.renderEngine.bindTexture(loc);
                GL11.glRotatef((float)0.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)0.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)180.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glTranslatef((float)0.0f, (float)0.0f, (float)0.0f);
                this.skull.render((Entity)data[1], 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case INVENTORY: {
                GL11.glPushMatrix();
                NecroRenderer.mc.renderEngine.bindTexture(loc);
                this.scale = 1.0f;
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                GL11.glRotatef((float)200.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)-10.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glTranslatef((float)-0.1f, (float)0.55f, (float)-0.1f);
                this.skull.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
        }
    }
}


