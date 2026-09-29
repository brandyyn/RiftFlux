package com.voidsrift.riftflux.aquaticabyss.client;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

/** Shared helpers for the Aquatic Abyss models. */
@SideOnly(Side.CLIENT)
public abstract class ModelAquatic extends ModelBase {
    /** Partial tick of the frame being drawn; set by {@link RenderAquaticCreature} before each render. */
    public float partialTick;

    protected static void resetAngles(ModelRenderer... models) {
        for (ModelRenderer model : models) {
            setRotation(model, 0.0F, 0.0F, 0.0F);
        }
    }

    protected static void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }
}
