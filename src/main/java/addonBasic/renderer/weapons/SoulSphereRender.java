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

import addonBasic.RpgBaseAddon;
import addonBasic.models.weapons.ModelSoulSphere;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.renderer.RpgItemRenderer;

public class SoulSphereRender
extends RpgItemRenderer {
    ModelSoulSphere swordmodel;
    public float hoverStart;
    Random random = new Random();
    float turn = 0.0f;
    private static final ResourceLocation texture = new ResourceLocation("subaraki:weapons/SoulSphere.png");

    public SoulSphereRender() {
        this.swordmodel = new ModelSoulSphere();
        this.hoverStart = (float)(Math.random() * Math.PI * 2.0);
    }

    @Override
    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object ... data) {
        switch (type) {
            case EQUIPPED: {
                GL11.glPushMatrix();
                SoulSphereRender.mc.renderEngine.bindTexture(texture);
                this.scale = 0.45f;
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                GL11.glTranslatef((float)1.2f, (float)1.0f, (float)-0.2f);
                this.turn += 0.01f;
                if (data[1] != null && data[1] instanceof EntityPlayer) {
                    EntityPlayer p = (EntityPlayer)data[1];
                    PlayerRpgInventory.get(p);
                    if (RpgInventoryMod.playerHasClass(p, "archMage") || RpgInventoryMod.playerHasClass(p, RpgBaseAddon.CLASSALCHEMIST)) {
                        this.swordmodel.renderFloatingShpere((Entity)data[1], this.turn, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                        this.swordmodel.renderFloatingShpere((Entity)data[1], -this.turn + 100.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                        this.swordmodel.renderFloatingShpere((Entity)data[1], -this.turn / 2.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                    }
                }
                this.swordmodel.render((Entity)data[1], 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case EQUIPPED_FIRST_PERSON: {
                GL11.glPushMatrix();
                SoulSphereRender.mc.renderEngine.bindTexture(texture);
                this.scale = 0.45f;
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                GL11.glTranslatef((float)0.8f, (float)1.2f, (float)-0.2f);
                this.turn += 0.01f;
                if (data[1] != null && data[1] instanceof EntityPlayer) {
                    EntityPlayer p = (EntityPlayer)data[1];
                    PlayerRpgInventory.get(p);
                    if (RpgInventoryMod.playerHasClass(p, "archMage") || RpgInventoryMod.playerHasClass(p, RpgBaseAddon.CLASSALCHEMIST)) {
                        this.swordmodel.renderFloatingShpere((Entity)data[1], this.turn, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                        this.swordmodel.renderFloatingShpere((Entity)data[1], -this.turn + 100.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                        this.swordmodel.renderFloatingShpere((Entity)data[1], -this.turn / 2.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                    }
                }
                this.swordmodel.render((Entity)data[1], 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case ENTITY: {
                GL11.glPushMatrix();
                SoulSphereRender.mc.renderEngine.bindTexture(texture);
                float scale = 0.8f;
                GL11.glScalef((float)scale, (float)scale, (float)scale);
                GL11.glRotatef((float)0.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)0.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)0.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glTranslatef((float)0.0f, (float)0.3f, (float)0.0f);
                this.turn += 0.01f;
                this.swordmodel.render((Entity)data[1], 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case INVENTORY: {
                GL11.glPushMatrix();
                SoulSphereRender.mc.renderEngine.bindTexture(texture);
                float scale = 1.9f;
                GL11.glScalef((float)scale, (float)scale, (float)scale);
                GL11.glTranslatef((float)0.0f, (float)0.2f, (float)0.0f);
                this.swordmodel.render(0.0625f);
                GL11.glPopMatrix();
                break;
            }
        }
    }
}
