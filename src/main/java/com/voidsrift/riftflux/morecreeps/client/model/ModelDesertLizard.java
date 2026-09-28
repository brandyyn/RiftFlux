package com.voidsrift.riftflux.morecreeps.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

@SideOnly(Side.CLIENT)
public class ModelDesertLizard extends ModelBase {
    public ModelRenderer headDesertlizard;
    public ModelRenderer fin;
    public ModelRenderer body;
    public ModelRenderer mouth;
    public ModelRenderer tail0;
    public ModelRenderer tail1;
    public ModelRenderer leg1;
    public ModelRenderer leg2;
    public ModelRenderer leg3;
    public ModelRenderer leg4;

    public ModelDesertLizard() {
        this(6, 0.0F);
    }

    public ModelDesertLizard(float f) {
        this(6, f);
    }

    public ModelDesertLizard(int i, float f) {
        fin = new ModelRenderer(this, 16, 9);
        fin.addBox(0.0F, -8.0F, -2.0F, 1, 16, 7, f);
        fin.setRotationPoint(0.0F, (float) (17 - i), 2.0F);
        tail0 = new ModelRenderer(this, 32, 64);
        tail0.addBox(-4.0F, 12.0F, -7.0F, 8, 12, 3, f);
        tail0.setRotationPoint(0.0F, (float) (15 - i), 2.0F);
        tail1 = new ModelRenderer(this, 30, 64);
        tail1.addBox(-3.0F, 24.0F, -7.0F, 6, 10, 2, f);
        tail1.setRotationPoint(0.0F, (float) (14 - i), 2.0F);
        mouth = new ModelRenderer(this, 16, 0);
        mouth.addBox(-2.0F, 4.0F, -14.0F, 4, 2, 6, f);
        mouth.setRotationPoint(0.0F, (float) (18 - i), -6.0F);
        headDesertlizard = new ModelRenderer(this, 0, 0);
        headDesertlizard.addBox(-3.0F, 2.0F, -9.0F, 6, 3, 8, f);
        headDesertlizard.setRotationPoint(0.0F, (float) (18 - i), -6.0F);
        body = new ModelRenderer(this, 32, 64);
        body.addBox(-5.0F, -10.0F, -7.0F, 10, 22, 5, f);
        body.setRotationPoint(0.0F, (float) (17 - i), 2.0F);
        leg1 = new ModelRenderer(this, 0, 16);
        leg1.addBox(-2.0F, 0.0F, -2.0F, 4, i, 4, f);
        leg1.setRotationPoint(-3.0F, (float) (24 - i), 11.0F);
        leg2 = new ModelRenderer(this, 0, 16);
        leg2.addBox(-2.0F, 0.0F, -2.0F, 4, i, 4, f);
        leg2.setRotationPoint(3.0F, (float) (24 - i), 11.0F);
        leg3 = new ModelRenderer(this, 0, 16);
        leg3.addBox(-2.0F, 0.0F, -2.0F, 4, i, 4, f);
        leg3.setRotationPoint(-3.0F, (float) (24 - i), -5.0F);
        leg4 = new ModelRenderer(this, 0, 16);
        leg4.addBox(-2.0F, 0.0F, -2.0F, 4, i, 4, f);
        leg4.setRotationPoint(3.0F, (float) (24 - i), -5.0F);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        headDesertlizard.render(f5);
        fin.render(f5);
        body.render(f5);
        mouth.render(f5);
        tail0.render(f5);
        tail1.render(f5);
        leg1.render(f5);
        leg2.render(f5);
        leg3.render(f5);
        leg4.render(f5);
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        headDesertlizard.rotateAngleX = -(f4 / 57.29578F);
        headDesertlizard.rotateAngleY = f3 / 57.29578F;
        mouth.rotateAngleX = -(f4 / 57.29578F);
        mouth.rotateAngleY = f3 / 57.29578F;
        fin.rotateAngleX = 1.570796F;
        body.rotateAngleX = 1.570796F;
        // 1.2.5 swept tailwag by 0.0008 per frame between -0.2 and 0.18.
        float tailwag = CreepsModelAnim.pingPong(f2, 8.0E-4F, -0.2F, 0.18F, 0.0F);

        tail0.rotateAngleY = MathHelper.cos(f * 0.6662F) * tailwag;
        tail1.rotateAngleY = MathHelper.cos(f * 0.6662F) * tailwag;
        tail0.rotateAngleX = 1.440796F;
        tail1.rotateAngleX = 1.380796F;
        leg1.rotateAngleX = MathHelper.cos(f * 0.6662F) * 1.4F * f1;
        leg2.rotateAngleX = MathHelper.cos(f * 0.6662F + 3.141593F) * 1.4F * f1;
        leg3.rotateAngleX = MathHelper.cos(f * 0.6662F + 3.141593F) * 1.4F * f1;
        leg4.rotateAngleX = MathHelper.cos(f * 0.6662F) * 1.4F * f1;
    }
}
