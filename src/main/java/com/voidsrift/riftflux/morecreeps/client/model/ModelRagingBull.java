package com.voidsrift.riftflux.morecreeps.client.model;

import com.voidsrift.riftflux.morecreeps.entity.EntityRagingBull;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * 1.2.5 Raging Bull model. The head lowers while the rendered bull rages. (1.2.5 also advanced an unused per-model
 * tail-wag counter every frame; it never moved a part and is gone.)
 */
@SideOnly(Side.CLIENT)
public class ModelRagingBull extends ModelBase {
    private static final float HEAD_CALM = 0.1745329F;
    private static final float HEAD_RAGING = 0.5235988F;
    private static final float HORN_CALM = 0.5061455F;
    private static final float HORN_RAGING = 0.8552113F;

    public ModelRenderer bullHead;
    public ModelRenderer bullButt;
    public ModelRenderer bullBody;
    public ModelRenderer leg2;
    public ModelRenderer leg1;
    public ModelRenderer leg3;
    public ModelRenderer leg4;
    public ModelRenderer tail;
    public ModelRenderer earR;
    public ModelRenderer earL;
    public ModelRenderer nose;
    public ModelRenderer bullNeck;
    public ModelRenderer tail2;
    public ModelRenderer horn2L;
    public ModelRenderer horn2R;
    public ModelRenderer nostrilL;
    public ModelRenderer nostrilR;
    public ModelRenderer horn1R;
    public ModelRenderer horn1L;
    public ModelRenderer headTop;

    public ModelRagingBull() {
        bullHead = new ModelRenderer(this, 0, 0);
        bullHead.addBox(-3.0F, -3.0F, -9.0F, 6, 6, 6);
        bullHead.setRotationPoint(-1.0F, 11.0F, -8.0F);
        bullHead.rotateAngleX = HEAD_CALM;

        bullButt = new ModelRenderer(this, 40, 19);
        bullButt.addBox(-4.0F, -2.0F, -3.0F, 6, 7, 6);
        bullButt.setRotationPoint(0.0F, 14.0F, 5.0F);
        bullButt.rotateAngleX = 1.308997F;

        bullBody = new ModelRenderer(this, 28, 0);
        bullBody.addBox(-4.0F, -3.0F, -3.0F, 10, 11, 8);
        bullBody.setRotationPoint(-2.0F, 13.0F, -4.0F);
        bullBody.rotateAngleX = 1.396263F;

        leg2 = new ModelRenderer(this, 0, 18);
        leg2.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2);
        leg2.setRotationPoint(0.5F, 16.0F, 7.0F);

        leg1 = new ModelRenderer(this, 0, 18);
        leg1.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2);
        leg1.setRotationPoint(-2.5F, 16.0F, 7.0F);

        leg3 = new ModelRenderer(this, 0, 18);
        leg3.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, 0.3F);
        leg3.setRotationPoint(-4.5F, 16.0F, -4.0F);

        leg4 = new ModelRenderer(this, 0, 18);
        leg4.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, 0.3F);
        leg4.setRotationPoint(2.5F, 16.0F, -4.0F);

        tail = new ModelRenderer(this, 9, 18);
        tail.addBox(-0.5F, 0.0F, -0.5F, 1, 6, 1);
        tail.setRotationPoint(-1.5F, 13.5F, 10.0F);
        tail.rotateAngleX = 0.4363323F;

        earR = new ModelRenderer(this, 0, 12);
        earR.addBox(-4.0F, -3.0F, -8.0F, 2, 1, 2);
        earR.setRotationPoint(-1.0F, 11.0F, -6.0F);
        earR.rotateAngleX = HEAD_CALM;
        earR.rotateAngleZ = -0.5235988F;

        earL = new ModelRenderer(this, 0, 12);
        earL.addBox(2.0F, -3.0F, -6.0F, 2, 1, 2);
        earL.setRotationPoint(-1.0F, 11.0F, -8.0F);
        earL.rotateAngleX = HEAD_CALM;
        earL.rotateAngleZ = 0.5235988F;

        nose = new ModelRenderer(this, 13, 12);
        nose.addBox(-2.0F, -1.5F, -12.0F, 4, 3, 3);
        nose.setRotationPoint(-1.0F, 11.0F, -8.0F);
        nose.rotateAngleX = HEAD_CALM;

        bullNeck = new ModelRenderer(this, 20, 19);
        bullNeck.addBox(-2.0F, -2.5F, -3.0F, 4, 6, 6);
        bullNeck.setRotationPoint(-1.0F, 11.0F, -8.0F);
        bullNeck.rotateAngleX = HEAD_CALM;

        tail2 = new ModelRenderer(this, 13, 19);
        tail2.addBox(0.0F, 0.0F, 0.0F, 2, 4, 2);
        tail2.setRotationPoint(-2.5F, 18.5F, 11.0F);
        tail2.rotateAngleX = 0.4363323F;

        nostrilL = new ModelRenderer(this, 0, 0);
        nostrilL.addBox(1.0F, -2.0F, -11.5F, 1, 1, 1, -0.05F);
        nostrilL.setRotationPoint(-1.0F, 11.0F, -8.0F);
        nostrilL.rotateAngleX = HEAD_CALM;

        nostrilR = new ModelRenderer(this, 0, 0);
        nostrilR.addBox(-2.0F, -2.0F, -11.5F, 1, 1, 1, -0.05F);
        nostrilR.setRotationPoint(-1.0F, 11.0F, -8.0F);
        nostrilR.rotateAngleX = HEAD_CALM;

        horn1R = new ModelRenderer(this, 28, 0);
        horn1R.addBox(-5.0F, -4.0F, -6.5F, 3, 1, 1, 0.33F);
        horn1R.setRotationPoint(-1.0F, 11.0F, -8.0F);
        horn1R.rotateAngleX = HEAD_CALM;

        horn1L = new ModelRenderer(this, 28, 0);
        horn1L.addBox(2.0F, -4.0F, -6.5F, 3, 1, 1, 0.33F);
        horn1L.setRotationPoint(-1.0F, 11.0F, -8.0F);
        horn1L.rotateAngleX = HEAD_CALM;

        horn2L = new ModelRenderer(this, 24, 0);
        horn2L.addBox(3.3F, -9.5F, -4.9F, 1, 4, 1, 0.1F);
        horn2L.setRotationPoint(-1.0F, 11.0F, -8.0F);
        horn2L.rotateAngleX = HORN_CALM;
        horn2L.rotateAngleY = -0.0349066F;
        horn2L.rotateAngleZ = 0.19198622F;

        horn2R = new ModelRenderer(this, 24, 0);
        horn2R.addBox(-4.3F, -9.5F, -4.9F, 1, 4, 1, 0.1F);
        horn2R.setRotationPoint(-1.0F, 11.0F, -8.0F);
        horn2R.rotateAngleX = HORN_CALM;
        horn2R.rotateAngleY = 0.0349066F;
        horn2R.rotateAngleZ = -0.19198622F;

        headTop = new ModelRenderer(this, 35, 9);
        headTop.addBox(-2.0F, -4.0F, -7.0F, 4, 2, 2);
        headTop.setRotationPoint(-1.0F, 10.5F, -8.0F);
        headTop.rotateAngleX = HEAD_CALM;
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        bullHead.render(scale);
        bullButt.render(scale);
        bullBody.render(scale);
        leg2.render(scale);
        leg1.render(scale);
        leg3.render(scale);
        leg4.render(scale);
        tail.render(scale);
        earR.render(scale);
        earL.render(scale);
        nose.render(scale);
        bullNeck.render(scale);
        tail2.render(scale);
        horn2L.render(scale);
        horn2R.render(scale);
        nostrilL.render(scale);
        nostrilR.render(scale);
        horn1R.render(scale);
        horn1L.render(scale);
        headTop.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale, Entity entity) {
        leg1.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        leg2.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        leg3.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        leg4.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;

        boolean raging = entity instanceof EntityRagingBull && ((EntityRagingBull) entity).isRaging();
        float head = raging ? HEAD_RAGING : HEAD_CALM;
        headTop.rotateAngleX = head;
        horn1L.rotateAngleX = head;
        horn1R.rotateAngleX = head;
        nostrilR.rotateAngleX = head;
        nostrilL.rotateAngleX = head;
        bullNeck.rotateAngleX = head;
        nose.rotateAngleX = head;
        earL.rotateAngleX = head;
        earR.rotateAngleX = head;
        bullHead.rotateAngleX = head;
        float horn = raging ? HORN_RAGING : HORN_CALM;
        horn2R.rotateAngleX = horn;
        horn2L.rotateAngleX = horn;
    }
}
