package com.voidsrift.riftflux.morecreeps.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/** 1.2.5 severed Army Guy limb: one arm box lying on the ground. */
@SideOnly(Side.CLIENT)
public class ModelArmyGuyArm extends ModelBase {
    public ModelRenderer bipedRightArm;

    public ModelArmyGuyArm() {
        bipedRightArm = new ModelRenderer(this, 40, 16);
        bipedRightArm.addBox(-2.0F, -6.0F, -2.0F, 4, 12, 4, 0.0F);
        bipedRightArm.setRotationPoint(0.0F, 20.0F, 0.0F);
        bipedRightArm.rotateAngleX = -1.57079F;
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        bipedRightArm.render(f5);
    }
}
