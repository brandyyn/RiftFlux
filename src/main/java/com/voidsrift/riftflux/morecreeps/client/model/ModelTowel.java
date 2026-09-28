package com.voidsrift.riftflux.morecreeps.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/**
 * 1.2.5 Towel: one flat 18 x 1 x 25 box on the ground. The towel textures lay this box out at 1:1 on a 128 x 64
 * sheet, so the texture size is declared as such (1.2.5 assumed 64 x 32 and sampled the pattern wrapped).
 */
@SideOnly(Side.CLIENT)
public class ModelTowel extends ModelBase {
    public ModelRenderer body;

    public ModelTowel() {
        textureWidth = 128;
        textureHeight = 64;
        body = new ModelRenderer(this, 0, 0);
        body.addBox(-9.0F, 0.0F, -13.0F, 18, 1, 25, 0.0F);
        body.setRotationPoint(0.0F, 23.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        body.render(f5);
    }
}
