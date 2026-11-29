package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

final class ModelFrog extends ModelBase {
    private final ModelRenderer body;
    private final ModelRenderer frontRightLeg;
    private final ModelRenderer frontLeftLeg;
    private final ModelRenderer rightThigh;
    private final ModelRenderer leftThigh;
    private final ModelRenderer rightFoot;
    private final ModelRenderer leftFoot;
    private final ModelRenderer rightEye;
    private final ModelRenderer leftEye;

    public ModelFrog() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-3.0f, -5.0f, -5.0f, 6, 5, 10);
        this.body.setRotationPoint(0.0f, 21.0f, 0.0f);
        this.body.setTextureSize(64, 64);
        this.body.mirror = true;
        this.setRotation(this.body, -0.5235988f, 0.0f, 0.0f);
        this.frontRightLeg = new ModelRenderer(this, 8, 15);
        this.frontRightLeg.addBox(-2.0f, -0.5f, -1.0f, 2, 8, 2);
        this.frontRightLeg.setRotationPoint(-3.0f, -3.5f, -2.5f);
        this.frontRightLeg.setTextureSize(64, 64);
        this.frontRightLeg.mirror = true;
        this.setRotation(this.frontRightLeg, 0.5235988f, 0.0f, 0.0f);
        this.frontLeftLeg = new ModelRenderer(this, 0, 15);
        this.frontLeftLeg.addBox(0.0f, -0.5f, -1.0f, 2, 8, 2);
        this.frontLeftLeg.setRotationPoint(3.0f, -3.5f, -2.5f);
        this.frontLeftLeg.setTextureSize(64, 64);
        this.frontLeftLeg.mirror = true;
        this.setRotation(this.frontLeftLeg, 0.5235988f, 0.0f, 0.0f);
        this.rightThigh = new ModelRenderer(this, 14, 25);
        this.rightThigh.addBox(-2.0f, -1.0f, -1.0f, 2, 3, 5);
        this.rightThigh.setRotationPoint(-3.0f, -4.0f, 3.0f);
        this.rightThigh.setTextureSize(64, 64);
        this.rightThigh.mirror = true;
        this.setRotation(this.rightThigh, -0.6235988f, 0.0f, 0.0f);
        this.leftThigh = new ModelRenderer(this, 0, 25);
        this.leftThigh.addBox(0.0f, -1.0f, -1.0f, 2, 3, 5);
        this.leftThigh.setRotationPoint(3.0f, -4.0f, 3.0f);
        this.leftThigh.setTextureSize(64, 64);
        this.leftThigh.mirror = true;
        this.setRotation(this.leftThigh, -0.6235988f, 0.0f, 0.0f);
        this.rightFoot = new ModelRenderer(this, 18, 33);
        this.rightFoot.addBox(-1.0f, 0.0f, -7.0f, 2, 1, 7);
        this.rightFoot.setRotationPoint(-1.0f, -1.0f, 4.0f);
        this.rightFoot.setTextureSize(64, 64);
        this.rightFoot.mirror = true;
        this.setRotation(this.rightFoot, 1.235988f, 0.0f, 0.0f);
        this.leftFoot = new ModelRenderer(this, 0, 33);
        this.leftFoot.addBox(-1.0f, 0.0f, -7.0f, 2, 1, 7);
        this.leftFoot.setRotationPoint(1.0f, -1.0f, 4.0f);
        this.leftFoot.setTextureSize(64, 64);
        this.leftFoot.mirror = true;
        this.setRotation(this.leftFoot, 1.235988f, 0.0f, 0.0f);
        this.rightEye = new ModelRenderer(this, 3, 0);
        this.rightEye.addBox(-2.7f, -7.0f, -2.5f, 2, 1, 1);
        this.rightEye.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.rightEye.setTextureSize(64, 64);
        this.rightEye.mirror = true;
        this.setRotation(this.rightEye, 0.65f, 0.0f, 0.0f);
        this.leftEye = new ModelRenderer(this, 23, 0);
        this.leftEye.addBox(0.7f, -7.0f, -2.5f, 2, 1, 1);
        this.leftEye.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.leftEye.setTextureSize(64, 64);
        this.leftEye.mirror = true;
        this.setRotation(this.leftEye, 0.65f, 0.0f, 0.0f);
        this.body.addChild(this.frontRightLeg);
        this.body.addChild(this.frontLeftLeg);
        this.body.addChild(this.rightThigh);
        this.body.addChild(this.leftThigh);
        this.rightThigh.addChild(this.rightFoot);
        this.leftThigh.addChild(this.leftFoot);
        this.body.addChild(this.rightEye);
        this.body.addChild(this.leftEye);
    }

    @Override
    public void render(Entity entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
        setRotationAngles(swing, amount, age, yaw, pitch, scale, entity);
        if (isChild) {
            GL11.glPushMatrix();
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            GL11.glTranslatef(0.0F, 24.0F * scale, 0.0F);
            try {
                body.render(scale);
            } finally {
                GL11.glPopMatrix();
            }
            return;
        }
        body.render(scale);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    @Override
    public void setRotationAngles(float swing, float amount, float age, float yaw, float pitch, float scale, Entity entity) {
        if (!entity.onGround) {
            this.body.rotateAngleX = -0.25f;
            this.frontRightLeg.rotateAngleX = -0.7f;
            this.frontLeftLeg.rotateAngleX = -0.7f;
            this.rightThigh.rotateAngleX = 0.7f;
            this.leftThigh.rotateAngleX = 0.7f;
        } else {
            this.body.rotateAngleX = -0.5235988f;
            float right = MathHelper.cos(swing * 0.6662F) * 0.9F * amount;
            float left = MathHelper.cos(swing * 0.6662F + (float) Math.PI) * 0.9F * amount;
            frontRightLeg.rotateAngleX = right + 0.5F;
            frontLeftLeg.rotateAngleX = left + 0.5F;
            rightThigh.rotateAngleX = right - 0.7F;
            leftThigh.rotateAngleX = left - 0.7F;
        }
    }
}

