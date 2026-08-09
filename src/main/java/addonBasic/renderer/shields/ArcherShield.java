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

public class ArcherShield
extends ShieldRenderer {
    public ArcherShield(ModelBase model, String texture) {
        super(model, texture);
    }

    @Override
    public void renderEntity() {
        GL11.glTranslatef((float)-0.55f, (float)0.0f, (float)0.0f);
    }

    @Override
    public void renderEquipped() {
        GL11.glScalef((float)1.5f, (float)1.5f, (float)1.5f);
        GL11.glRotatef((float)50.0f, (float)0.0f, (float)1.0f, (float)0.0f);
        GL11.glRotatef((float)-50.0f, (float)1.0f, (float)0.0f, (float)0.0f);
        GL11.glTranslatef((float)-0.7f, (float)-0.7f, (float)0.2f);
        GL11.glScalef((float)1.15f, (float)1.15f, (float)1.15f);
    }

    @Override
    public void renderEquippedFP() {
        GL11.glTranslatef((float)1.0f, (float)-0.2f, (float)0.6f);
        float scale = 1.5f;
        GL11.glScalef((float)scale, (float)scale, (float)scale);
        GL11.glRotatef((float)180.0f, (float)0.0f, (float)1.0f, (float)0.0f);
    }

    @Override
    public void renderInventory() {
        GL11.glRotatef((float)-90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
        GL11.glTranslatef((float)-0.6f, (float)-0.45f, (float)0.0f);
    }

    @Override
    public void renderScale() {
        GL11.glScalef((float)2.0f, (float)2.0f, (float)2.0f);
    }
}

