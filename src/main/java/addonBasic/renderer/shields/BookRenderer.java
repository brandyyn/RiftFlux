/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  org.lwjgl.opengl.GL11
 */
package addonBasic.renderer.shields;

import net.minecraft.client.model.ModelBase;
import org.lwjgl.opengl.GL11;
import rpgInventory.renderer.ShieldRenderer;

public class BookRenderer
extends ShieldRenderer {
    public BookRenderer(ModelBase model, String texture) {
        super(model, texture);
    }

    @Override
    public void renderEntity() {
        GL11.glTranslatef((float)-0.9f, (float)0.0f, (float)0.6f);
        GL11.glRotatef((float)-90.0f, (float)1.0f, (float)0.0f, (float)0.0f);
        GL11.glScalef((float)1.5f, (float)1.5f, (float)1.5f);
    }

    @Override
    public void renderEquipped() {
        GL11.glRotatef((float)-50.0f, (float)0.0f, (float)1.0f, (float)0.0f);
        GL11.glRotatef((float)-50.0f, (float)1.0f, (float)0.0f, (float)0.0f);
        GL11.glTranslatef((float)-1.2f, (float)-0.2f, (float)-1.0f);
        GL11.glScalef((float)2.0f, (float)2.0f, (float)2.0f);
    }

    @Override
    public void renderEquippedFP() {
        GL11.glTranslatef((float)0.0f, (float)-1.5f, (float)-1.0f);
        GL11.glScalef((float)1.0f, (float)1.5f, (float)1.0f);
        GL11.glRotatef((float)-50.0f, (float)0.0f, (float)1.0f, (float)0.0f);
    }

    @Override
    public void renderInventory() {
        // ModelMageBook is a complete 10x8 model now (rather than the old
        // single-part preview).  Face its shield plane toward the inventory
        // camera and use the same proportions as the equipped model.
        GL11.glRotatef((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
        // Keep the nearly-correct preview size and offset its model midpoint
        // onto the item-frame midpoint for both Archmage Aura and Mage's Guard.
        float scale = 1.05f;
        GL11.glScalef((float)scale, (float)scale, (float)scale);
        GL11.glTranslatef((float)-0.4f, (float)-0.4f, (float)-0.0f);
    }

    @Override
    public void renderScale() {
        GL11.glRotatef((float)180.0f, (float)1.0f, (float)0.0f, (float)0.0f);
        GL11.glScalef((float)1.0f, (float)1.0f, (float)1.0f);
    }
}
