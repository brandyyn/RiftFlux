package com.voidsrift.riftflux.morecreeps.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * 1.2.5 {@code CREEPSModelPonyGirl}: a small biped with a pony tail and feet that follow her legs. All motion comes
 * from limb swing, swing progress and {@code ageInTicks}.
 */
@SideOnly(Side.CLIENT)
public class ModelPonyGirl extends ModelBase {
    public ModelRenderer bipedHead;
    public ModelRenderer bipedBody;
    public ModelRenderer bipedRightArm;
    public ModelRenderer bipedLeftArm;
    public ModelRenderer bipedRightLeg;
    public ModelRenderer bipedLeftLeg;
    public ModelRenderer hair1;
    public ModelRenderer hair2;
    public ModelRenderer rightfoot;
    public ModelRenderer leftfoot;

    public boolean isSneak;
    public boolean heldItemLeft;
    public boolean heldItemRight;

    public ModelPonyGirl() {
        bipedHead = new ModelRenderer(this, 0, 0);
        bipedHead.addBox(-3.0F, -4.0F, -3.0F, 6, 6, 6, 0.0F);
        bipedHead.setRotationPoint(0.0F, 2.0F, 0.0F);

        bipedBody = new ModelRenderer(this, 16, 16);
        bipedBody.addBox(-3.5F, 0.0F, -2.0F, 7, 10, 4, 0.0F);
        bipedBody.setRotationPoint(0.0F, 2.0F, 0.0F);

        bipedRightArm = new ModelRenderer(this, 40, 16);
        bipedRightArm.addBox(-2.0F, -2.0F, -1.5F, 3, 10, 3, 0.0F);
        bipedRightArm.setRotationPoint(-4.5F, 4.0F, 0.0F);

        bipedLeftArm = new ModelRenderer(this, 40, 16);
        bipedLeftArm.addBox(-1.0F, -2.0F, -1.5F, 3, 10, 3, 0.0F);
        bipedLeftArm.setRotationPoint(4.5F, 4.0F, 0.0F);

        bipedRightLeg = new ModelRenderer(this, 0, 16);
        bipedRightLeg.addBox(-1.5F, 0.0F, -1.5F, 3, 12, 3, 0.0F);
        bipedRightLeg.setRotationPoint(-2.0F, 12.0F, 0.0F);

        bipedLeftLeg = new ModelRenderer(this, 0, 16);
        bipedLeftLeg.addBox(-1.5F, 0.0F, -1.5F, 3, 12, 3, 0.0F);
        bipedLeftLeg.setRotationPoint(2.0F, 12.0F, 0.0F);

        hair1 = new ModelRenderer(this, 24, 0);
        hair1.addBox(-1.0F, -5.0F, 3.0F, 2, 2, 1, 0.0F);
        hair1.setRotationPoint(0.0F, 2.0F, 0.0F);

        hair2 = new ModelRenderer(this, 24, 3);
        hair2.addBox(-1.5F, -4.5F, 4.0F, 3, 6, 2, 0.0F);
        hair2.setRotationPoint(0.0F, 2.0F, 0.0F);

        rightfoot = new ModelRenderer(this, 34, 0);
        rightfoot.addBox(-1.5F, 11.0F, -3.5F, 3, 1, 2, 0.0F);
        rightfoot.setRotationPoint(-2.0F, 12.0F, 0.0F);

        leftfoot = new ModelRenderer(this, 34, 0);
        leftfoot.addBox(-1.5F, 11.0F, -3.5F, 3, 1, 2, 0.0F);
        leftfoot.setRotationPoint(2.0F, 12.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        bipedHead.render(f5);
        bipedBody.render(f5);
        bipedRightArm.render(f5);
        bipedLeftArm.render(f5);
        bipedRightLeg.render(f5);
        bipedLeftLeg.render(f5);
        hair1.render(f5);
        hair2.render(f5);
        rightfoot.render(f5);
        leftfoot.render(f5);
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        bipedHead.rotateAngleY = f3 / 57.29578F;
        bipedHead.rotateAngleX = f4 / 57.29578F;
        hair1.rotateAngleY = hair2.rotateAngleY = bipedHead.rotateAngleY;
        hair1.rotateAngleX = hair2.rotateAngleX = bipedHead.rotateAngleX;

        bipedRightArm.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 2.0F * f1 * 0.5F;
        bipedLeftArm.rotateAngleX = MathHelper.cos(f * 0.6662F) * 2.0F * f1 * 0.5F;
        bipedRightArm.rotateAngleZ = 0.0F;
        bipedLeftArm.rotateAngleZ = 0.0F;

        rightfoot.rotateAngleX = bipedRightLeg.rotateAngleX = MathHelper.cos(f * 0.6662F) * 1.4F * f1;
        leftfoot.rotateAngleX = bipedLeftLeg.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * f1;
        rightfoot.rotateAngleY = bipedRightLeg.rotateAngleY = 0.0F;
        leftfoot.rotateAngleY = bipedLeftLeg.rotateAngleY = 0.0F;

        if (isRiding) {
            bipedRightArm.rotateAngleX += -0.6283185F;
            bipedLeftArm.rotateAngleX += -0.6283185F;
            rightfoot.rotateAngleX = bipedRightLeg.rotateAngleX = -1.256637F;
            leftfoot.rotateAngleX = bipedLeftLeg.rotateAngleX = -1.256637F;
            rightfoot.rotateAngleY = bipedRightLeg.rotateAngleY = 0.3141593F;
            leftfoot.rotateAngleY = bipedLeftLeg.rotateAngleY = -0.3141593F;
        }

        if (heldItemLeft) {
            bipedLeftArm.rotateAngleX = bipedLeftArm.rotateAngleX * 0.5F - 0.3141593F;
        }
        if (heldItemRight) {
            bipedRightArm.rotateAngleX = bipedRightArm.rotateAngleX * 0.5F - 0.3141593F;
        }

        bipedRightArm.rotateAngleY = 0.0F;
        bipedLeftArm.rotateAngleY = 0.0F;
        bipedBody.rotateAngleY = 0.0F;
        bipedRightArm.rotationPointX = -4.5F;
        bipedRightArm.rotationPointZ = 0.0F;
        bipedLeftArm.rotationPointX = 4.5F;
        bipedLeftArm.rotationPointZ = 0.0F;

        // 1.7.10 ModelBase.onGround is the swing progress.
        if (onGround > -9990.0F) {
            float f6 = onGround;
            bipedBody.rotateAngleY = MathHelper.sin(MathHelper.sqrt_float(f6) * (float) Math.PI * 2.0F) * 0.2F;
            bipedRightArm.rotationPointZ = MathHelper.sin(bipedBody.rotateAngleY) * 5.0F;
            bipedRightArm.rotationPointX = -MathHelper.cos(bipedBody.rotateAngleY) * 5.0F;
            bipedLeftArm.rotationPointZ = -MathHelper.sin(bipedBody.rotateAngleY) * 5.0F;
            bipedLeftArm.rotationPointX = MathHelper.cos(bipedBody.rotateAngleY) * 5.0F;
            bipedRightArm.rotateAngleY += bipedBody.rotateAngleY;
            bipedLeftArm.rotateAngleY += bipedBody.rotateAngleY;
            bipedLeftArm.rotateAngleX += bipedBody.rotateAngleY;
            f6 = 1.0F - onGround;
            f6 *= f6;
            f6 *= f6;
            f6 = 1.0F - f6;
            float f7 = MathHelper.sin(f6 * (float) Math.PI);
            float f8 = MathHelper.sin(onGround * (float) Math.PI) * -(bipedHead.rotateAngleX - 0.7F) * 0.75F;
            bipedRightArm.rotateAngleX = (float) (bipedRightArm.rotateAngleX - (f7 * 1.2D + f8));
            bipedRightArm.rotateAngleY += bipedBody.rotateAngleY * 2.0F;
            bipedRightArm.rotateAngleZ = MathHelper.sin(onGround * (float) Math.PI) * -0.4F;
        }

        if (isSneak) {
            bipedBody.rotateAngleX = 0.5F;
            rightfoot.rotateAngleX -= bipedRightLeg.rotateAngleX;
            leftfoot.rotateAngleX -= bipedLeftLeg.rotateAngleX;
            bipedRightArm.rotateAngleX += 0.4F;
            bipedLeftArm.rotateAngleX += 0.4F;
            rightfoot.rotationPointZ = bipedRightLeg.rotationPointZ = 4.0F;
            leftfoot.rotationPointZ = bipedLeftLeg.rotationPointZ = 4.0F;
            rightfoot.rotationPointY = bipedRightLeg.rotationPointY = 9.0F;
            leftfoot.rotationPointY = bipedLeftLeg.rotationPointY = 9.0F;
            bipedHead.rotationPointY = 1.0F;
        } else {
            bipedBody.rotateAngleX = 0.0F;
            rightfoot.rotationPointZ = bipedRightLeg.rotationPointZ = 0.0F;
            leftfoot.rotationPointZ = bipedLeftLeg.rotationPointZ = 0.0F;
            rightfoot.rotationPointY = bipedRightLeg.rotationPointY = 12.0F;
            leftfoot.rotationPointY = bipedLeftLeg.rotationPointY = 12.0F;
            bipedHead.rotationPointY = 0.0F;
        }

        bipedRightArm.rotateAngleZ += MathHelper.cos(f2 * 0.09F) * 0.05F + 0.05F;
        bipedLeftArm.rotateAngleZ -= MathHelper.cos(f2 * 0.09F) * 0.05F + 0.05F;
        bipedRightArm.rotateAngleX += MathHelper.sin(f2 * 0.067F) * 0.05F;
        bipedLeftArm.rotateAngleX -= MathHelper.sin(f2 * 0.067F) * 0.05F;
    }
}
