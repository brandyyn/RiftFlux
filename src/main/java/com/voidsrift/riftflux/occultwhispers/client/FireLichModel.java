package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

public class FireLichModel
extends ModelBiped {
    ModelRenderer cloak;
    boolean renderPass = false;

    public FireLichModel() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.bipedBody = new ModelRenderer(this, 8, 16);
        this.bipedBody.addBox(-4.0f, 0.0f, -2.0f, 8, 24, 4);
        this.bipedBody.setRotationPoint(0.0f, -4.0f, 0.0f);
        this.bipedBody.setTextureSize(64, 64);
        this.bipedRightArm = new ModelRenderer(this, 0, 16);
        this.bipedRightArm.addBox(-2.0f, -2.0f, -1.0f, 2, 12, 2);
        this.bipedRightArm.setTextureSize(64, 64);
        this.bipedRightArm.setRotationPoint(-5.0f, -2.0f, 0.0f);
        this.bipedLeftArm = new ModelRenderer(this, 0, 16);
        this.bipedLeftArm.mirror = true;
        this.bipedLeftArm.addBox(-2.0f, -2.0f, -1.0f, 2, 12, 2);
        this.bipedLeftArm.setRotationPoint(5.0f, -2.0f, 0.0f);
        this.bipedLeftArm.setTextureSize(64, 64);
        this.bipedHeadwear = new ModelRenderer(this, 32, 0);
        this.bipedHeadwear.addBox(-4.0f, -12.0f, -4.0f, 8, 8, 8, 0.5f);
        this.bipedHeadwear.setRotationPoint(0.0f, -4.0f, 0.0f);
        this.bipedHeadwear.setTextureSize(64, 64);
        this.bipedHead = new ModelRenderer(this, 0, 0);
        this.bipedHead.addBox(-4.0f, -8.0f, -4.0f, 8, 8, 8);
        this.bipedHead.setRotationPoint(0.0f, -4.0f, 0.0f);
        this.bipedHead.setTextureSize(64, 64);
        this.bipedRightLeg = new ModelRenderer(this, 0, 16);
        this.bipedRightLeg.addBox(-1.0f, 0.0f, -1.0f, 2, 12, 2);
        this.bipedRightLeg.setRotationPoint(-2.0f, 9.5f, 0.0f);
        this.bipedRightLeg.setTextureSize(64, 64);
        this.bipedLeftLeg = new ModelRenderer(this, 0, 16);
        this.bipedLeftLeg.addBox(-1.0f, 0.0f, -1.0f, 2, 12, 2);
        this.bipedLeftLeg.setRotationPoint(2.0f, 9.5f, 0.0f);
        this.bipedLeftLeg.setTextureSize(64, 64);
        this.bipedLeftLeg.mirror = true;
        this.cloak = new ModelRenderer(this, 0, 44);
        this.cloak.addBox(-6.0f, 0.0f, 0.0f, 12, 19, 1);
        this.cloak.setRotationPoint(0.0f, -4.0f, 2.5f);
        this.cloak.setTextureSize(64, 64);
        this.setRotation(this.cloak, 0.0f, 0.0f, 0.0f);
    }

    public FireLichModel(boolean specialRenderModel) {
        this();
        this.renderPass = specialRenderModel;
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.bipedBody.render(f5);
        this.bipedRightArm.render(f5);
        this.bipedLeftArm.render(f5);
        this.bipedHeadwear.render(f5);
        this.bipedHead.render(f5);
        this.bipedRightLeg.render(f5);
        this.bipedLeftLeg.render(f5);
        this.cloak.render(f5);
    }

    @Override
    public void setLivingAnimations(EntityLivingBase par1EntityLiving, float par2, float par3, float time) {
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        this.aimedBow = false;
        super.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        float ogSin = MathHelper.sin(this.onGround * 3.141593f);
        float otherSin = MathHelper.sin((1.0f - (1.0f - this.onGround) * (1.0f - this.onGround)) * 3.141593f);
        this.bipedRightArm.rotateAngleZ = 0.0f;
        this.bipedLeftArm.rotateAngleZ = 0.5f;
        this.bipedRightArm.rotateAngleY = -(0.1f - ogSin * 0.6f);
        this.bipedLeftArm.rotateAngleY = 0.1f - ogSin * 0.6f;
        this.bipedRightArm.rotateAngleX = -1.570796f;
        this.bipedLeftArm.rotateAngleX = -3.141593f;
        this.bipedRightArm.rotateAngleX -= ogSin * 1.2f - otherSin * 0.4f;
        this.bipedLeftArm.rotateAngleX -= ogSin * 1.2f - otherSin * 0.4f;
        this.bipedRightArm.rotateAngleZ += MathHelper.cos(f2 * 0.26f) * 0.15f + 0.05f;
        this.bipedLeftArm.rotateAngleZ -= MathHelper.cos(f2 * 0.26f) * 0.15f + 0.05f;
        this.bipedRightArm.rotateAngleX += MathHelper.sin(f2 * 0.167f) * 0.15f;
        this.bipedLeftArm.rotateAngleX -= MathHelper.sin(f2 * 0.167f) * 0.15f;
        this.bipedHead.rotationPointY = -4.0f;
        this.bipedHeadwear.rotationPointY = -4.0f;
        this.bipedRightLeg.rotationPointY = 9.5f;
        this.bipedLeftLeg.rotationPointY = 9.5f;
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }
}

