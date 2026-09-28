package com.voidsrift.riftflux.morecreeps.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * 1.2.5 Floob: tall green head, short body, thin arms and long legs, with the ray-gun arm held straight out. The
 * 1.12.2 port had replaced this with a different biped layout and repainted texture; both are restored to 1.2.5.
 */
@SideOnly(Side.CLIENT)
public class ModelFloob extends ModelBase {
    public ModelRenderer bipedHead;
    public ModelRenderer bipedBody;
    public ModelRenderer bipedRightArm;
    public ModelRenderer bipedLeftArm;
    public ModelRenderer bipedRightLeg;
    public ModelRenderer bipedLeftLeg;
    public ModelRenderer leftEye;
    public ModelRenderer rightEye;
    public boolean heldItemLeft;
    public boolean heldItemRight;
    public boolean isSneak;

    public ModelFloob() {
        bipedHead = new ModelRenderer(this, 0, 0);
        bipedHead.addBox(-3.0F, -12.0F, -3.0F, 6, 12, 6);
        bipedHead.setRotationPoint(0.0F, 0.0F, 0.0F);
        bipedBody = new ModelRenderer(this, 8, 19);
        bipedBody.addBox(-4.0F, 0.0F, -2.0F, 8, 8, 4);
        bipedBody.setRotationPoint(0.0F, 0.0F, 0.0F);
        bipedLeftArm = new ModelRenderer(this, 36, 0);
        bipedLeftArm.addBox(0.0F, 0.0F, -1.5F, 3, 12, 3, -0.4F);
        bipedLeftArm.setRotationPoint(3.5F, 0.0F, 0.0F);
        bipedRightLeg = new ModelRenderer(this, 24, 0);
        bipedRightLeg.addBox(-1.5F, 0.0F, -1.5F, 3, 16, 3);
        bipedRightLeg.setRotationPoint(-2.5F, 8.0F, 0.0F);
        bipedLeftLeg = new ModelRenderer(this, 24, 0);
        bipedLeftLeg.addBox(-1.5F, 0.0F, -1.5F, 3, 16, 3);
        bipedLeftLeg.setRotationPoint(2.5F, 8.0F, 0.0F);
        bipedRightArm = new ModelRenderer(this, 36, 0);
        bipedRightArm.addBox(-3.0F, 0.0F, -1.5F, 3, 12, 3, -0.4F);
        bipedRightArm.setRotationPoint(-3.5F, 0.0F, 0.0F);
        leftEye = new ModelRenderer(this, 0, 18);
        leftEye.addBox(0.5F, -9.0F, -5.0F, 2, 2, 2, -0.3F);
        leftEye.setRotationPoint(0.0F, 0.0F, 0.0F);
        rightEye = new ModelRenderer(this, 0, 18);
        rightEye.addBox(-2.2F, -9.0F, -5.0F, 2, 2, 2, -0.3F);
        rightEye.setRotationPoint(0.0F, 0.0F, 0.0F);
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
        leftEye.render(f5);
        rightEye.render(f5);
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        bipedHead.rotateAngleY = f3 / 57.29578F;
        bipedHead.rotateAngleX = f4 / 57.29578F;
        leftEye.rotateAngleY = bipedHead.rotateAngleY;
        leftEye.rotateAngleX = bipedHead.rotateAngleX;
        rightEye.rotateAngleY = bipedHead.rotateAngleY;
        rightEye.rotateAngleX = bipedHead.rotateAngleX;
        bipedRightArm.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 2.0F * f1 * 0.5F;
        bipedLeftArm.rotateAngleX = MathHelper.cos(f * 0.6662F) * 2.0F * f1 * 0.5F;
        bipedRightArm.rotateAngleZ = 0.0F;
        bipedLeftArm.rotateAngleZ = 0.0F;
        bipedRightLeg.rotateAngleX = MathHelper.cos(f * 0.6662F) * 1.4F * f1;
        bipedLeftLeg.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * f1;
        bipedRightLeg.rotateAngleY = 0.0F;
        bipedLeftLeg.rotateAngleY = 0.0F;

        if (isRiding) {
            bipedRightArm.rotateAngleX += -0.6283185F;
            bipedLeftArm.rotateAngleX += -0.6283185F;
            bipedRightLeg.rotateAngleX = -1.256637F;
            bipedLeftLeg.rotateAngleX = -1.256637F;
            bipedRightLeg.rotateAngleY = 0.3141593F;
            bipedLeftLeg.rotateAngleY = -0.3141593F;
        }

        if (heldItemLeft) {
            bipedLeftArm.rotateAngleX = bipedLeftArm.rotateAngleX * 0.5F - 0.3141593F;
        }

        if (heldItemRight) {
            bipedRightArm.rotateAngleX = bipedRightArm.rotateAngleX * 0.5F - 0.3141593F;
        }

        bipedRightArm.rotateAngleY = 0.0F;
        bipedLeftArm.rotateAngleY = 0.0F;

        // Attack swing; 1.7.10 ModelBase names the swing progress "onGround".
        float swing = onGround;
        bipedBody.rotateAngleY = MathHelper.sin(MathHelper.sqrt_float(swing) * (float) Math.PI * 2.0F) * 0.2F;
        bipedRightArm.rotateAngleY += bipedBody.rotateAngleY;
        bipedLeftArm.rotateAngleY += bipedBody.rotateAngleY;
        bipedLeftArm.rotateAngleX += bipedBody.rotateAngleY;
        float swingEase = 1.0F - swing;
        swingEase *= swingEase;
        swingEase *= swingEase;
        swingEase = 1.0F - swingEase;
        float lift = MathHelper.sin(swingEase * (float) Math.PI);
        float chop = MathHelper.sin(swing * (float) Math.PI) * -(bipedHead.rotateAngleX - 0.7F) * 0.75F;
        bipedRightArm.rotateAngleX -= lift * 1.2F + chop;
        bipedRightArm.rotateAngleY += bipedBody.rotateAngleY * 2.0F;
        bipedRightArm.rotateAngleZ = MathHelper.sin(swing * (float) Math.PI) * -0.4F;

        if (isSneak) {
            bipedBody.rotateAngleX = 0.5F;
            bipedRightArm.rotateAngleX += 0.4F;
            bipedLeftArm.rotateAngleX += 0.4F;
        } else {
            bipedBody.rotateAngleX = 0.0F;
        }

        bipedRightArm.rotateAngleZ += MathHelper.cos(f2 * 0.09F) * 0.05F + 0.05F;
        bipedLeftArm.rotateAngleZ -= MathHelper.cos(f2 * 0.09F) * 0.05F + 0.05F;
        bipedLeftArm.rotateAngleX -= MathHelper.sin(f2 * 0.067F) * 0.05F;
        // 1.2.5: the ray-gun arm is always held out in front (55 rad, i.e. about -90 degrees).
        bipedRightArm.rotateAngleX = 55.0F;
    }
}
