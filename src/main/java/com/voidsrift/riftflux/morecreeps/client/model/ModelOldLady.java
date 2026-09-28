package com.voidsrift.riftflux.morecreeps.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/** 1.2.5 Old Lady model: hunched body, cane, glasses and hair bun. All animation derives from the render arguments. */
@SideOnly(Side.CLIENT)
public class ModelOldLady extends ModelBase {
    private static final float BODY_TILT = 0.5576792F;

    public ModelRenderer headLady;
    public ModelRenderer body;
    public ModelRenderer rightArm;
    public ModelRenderer leftArm;
    public ModelRenderer rightLeg;
    public ModelRenderer leftLeg;
    public ModelRenderer cane;
    public ModelRenderer glasses;
    public ModelRenderer bun;

    public ModelOldLady() {
        headLady = new ModelRenderer(this, 0, 0);
        headLady.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8);
        headLady.setRotationPoint(0.0F, 8.0F, -4.0F);

        body = new ModelRenderer(this, 16, 16);
        body.addBox(-3.0F, 0.0F, -2.0F, 6, 10, 4, 0.75F);
        body.setRotationPoint(0.0F, 8.0F, -5.0F);
        body.rotateAngleX = BODY_TILT;

        rightArm = new ModelRenderer(this, 40, 16);
        rightArm.addBox(-3.0F, -2.0F, -2.0F, 3, 10, 3);
        rightArm.setRotationPoint(-3.9F, 10.0F, -3.0F);

        leftArm = new ModelRenderer(this, 40, 16);
        leftArm.addBox(0.0F, -1.0F, -2.0F, 3, 10, 3);
        leftArm.setRotationPoint(3.9F, 9.0F, -3.0F);
        leftArm.rotateAngleX = -BODY_TILT;

        rightLeg = new ModelRenderer(this, 0, 16);
        rightLeg.addBox(-2.0F, 0.0F, -2.0F, 3, 9, 4);
        rightLeg.setRotationPoint(-1.0F, 15.0F, 0.0F);

        leftLeg = new ModelRenderer(this, 0, 16);
        leftLeg.addBox(-2.0F, 0.0F, -2.0F, 3, 9, 4);
        leftLeg.setRotationPoint(2.0F, 15.0F, 0.0F);

        cane = new ModelRenderer(this, 54, 16);
        cane.addBox(1.0F, 5.0F, -5.0F, 1, 10, 1);
        cane.setRotationPoint(3.9F, 9.0F, -3.0F);

        glasses = new ModelRenderer(this, 32, 0);
        glasses.addBox(-4.0F, -5.5F, -5.0F, 8, 3, 1, 0.15F);
        glasses.setRotationPoint(0.0F, 8.0F, -4.0F);

        bun = new ModelRenderer(this, 32, 4);
        bun.addBox(-2.5F, -7.0F, 4.0F, 5, 4, 2);
        bun.setRotationPoint(0.0F, 8.0F, -4.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        headLady.render(scale);
        body.render(scale);
        rightArm.render(scale);
        leftArm.render(scale);
        rightLeg.render(scale);
        leftLeg.render(scale);
        cane.render(scale);
        glasses.render(scale);
        bun.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale, Entity entity) {
        float yaw = netHeadYaw / 57.29578F;
        float pitch = headPitch / 57.29578F;
        headLady.rotateAngleY = yaw;
        glasses.rotateAngleY = yaw;
        bun.rotateAngleY = yaw;
        headLady.rotateAngleX = pitch;
        glasses.rotateAngleX = pitch;
        bun.rotateAngleX = pitch;

        float swing = MathHelper.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
        rightArm.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 2.0F * limbSwingAmount * 0.5F;
        leftArm.rotateAngleX = swing - BODY_TILT;
        cane.rotateAngleX = swing;
        rightLeg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        leftLeg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        rightLeg.rotateAngleY = 0.0F;
        leftLeg.rotateAngleY = 0.0F;
        rightArm.rotateAngleY = 0.0F;
        leftArm.rotateAngleY = 0.0F;

        // Idle arm sway.
        float sway = MathHelper.cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
        float bob = MathHelper.sin(ageInTicks * 0.067F) * 0.05F;
        rightArm.rotateAngleZ = sway;
        leftArm.rotateAngleZ = -sway;
        cane.rotateAngleZ = -sway;
        rightArm.rotateAngleX += bob;
        leftArm.rotateAngleX -= bob;
        cane.rotateAngleX -= bob;

        if (isRiding) {
            rightLeg.rotateAngleX = -1.4707963F;
            leftLeg.rotateAngleX = -1.4707963F;
        }
    }
}
