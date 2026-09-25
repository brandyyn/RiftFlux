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

public class BerserkerShield
extends ShieldRenderer {
    public BerserkerShield(ModelBase model, String texture) {
        super(model, texture);
    }

    @Override
    public void renderEntity() {
        GL11.glTranslatef((float)-0.5f, (float)-1.2f, (float)0.0f);
    }

    @Override
    public void renderEquipped() {
        GL11.glRotatef((float)-50.0f, (float)0.0f, (float)1.0f, (float)0.0f);
        GL11.glRotatef((float)-50.0f, (float)1.0f, (float)0.0f, (float)0.0f);
        GL11.glTranslatef((float)-0.5f, (float)-0.8f, (float)-0.5f);
        GL11.glScalef((float)1.15f, (float)1.15f, (float)1.15f);
    }

    @Override
    public void renderEquippedFP() {
        GL11.glTranslatef((float)0.0f, (float)-1.2f, (float)-0.6f);
        GL11.glScalef((float)1.0f, (float)1.0f, (float)1.0f);
    }

    @Override
    public void renderInventory() {
        GL11.glRotatef((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
        GL11.glScalef((float)0.85f, (float)0.85f, (float)0.85f);
        GL11.glTranslatef((float)-0.5f, (float)-0.5f, (float)0.0f);
    }

    @Override
    public void renderScale() {
        GL11.glRotatef((float)180.0f, (float)1.0f, (float)0.0f, (float)0.0f);
        GL11.glScalef((float)1.0f, (float)1.0f, (float)1.0f);
    }
}
