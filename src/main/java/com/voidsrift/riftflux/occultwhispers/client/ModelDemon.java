package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

final class ModelDemon
extends ModelBase {
    ModelRenderer head;
    ModelRenderer body;
    ModelRenderer rightarm;
    ModelRenderer leftarm;
    ModelRenderer rightleg;
    ModelRenderer leftleg;
    ModelRenderer RightWing;
    ModelRenderer LeftWing;
    ModelRenderer RightHornOne;
    ModelRenderer LeftHornOne;
    ModelRenderer RightHornTwo;
    ModelRenderer LeftHornTwo;
    public int heldItemLeft;
    public int heldItemRight;
    public boolean isSneak;
    public boolean aimedBow;

    public ModelDemon() {
        this.textureWidth = 128;
        this.textureHeight = 128;
        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-4.0f, -8.0f, -4.0f, 8, 8, 8);
        this.head.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.head.setTextureSize(128, 128);
        this.head.mirror = true;
        this.setRotation(this.head, 0.0f, 0.0f, 0.0f);
        this.body = new ModelRenderer(this, 16, 16);
        this.body.addBox(-4.0f, 0.0f, -2.0f, 8, 12, 4);
        this.body.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.body.setTextureSize(128, 128);
        this.body.mirror = true;
        this.setRotation(this.body, 0.0f, 0.0f, 0.0f);
        this.rightarm = new ModelRenderer(this, 40, 16);
        this.rightarm.addBox(-3.0f, -2.0f, -2.0f, 4, 12, 4);
        this.rightarm.setRotationPoint(-5.0f, 2.0f, 0.0f);
        this.rightarm.setTextureSize(128, 128);
        this.rightarm.mirror = true;
        this.setRotation(this.rightarm, 0.0f, 0.0f, 0.0f);
        this.leftarm = new ModelRenderer(this, 40, 32);
        this.leftarm.addBox(-1.0f, -2.0f, -2.0f, 4, 12, 4);
        this.leftarm.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.leftarm.setTextureSize(128, 128);
        this.leftarm.mirror = true;
        this.setRotation(this.leftarm, 0.0f, 0.0f, 0.0f);
        this.rightleg = new ModelRenderer(this, 0, 16);
        this.rightleg.addBox(-2.0f, 0.0f, -2.0f, 4, 12, 4);
        this.rightleg.setRotationPoint(-2.0f, 12.0f, 0.0f);
        this.rightleg.setTextureSize(128, 128);
        this.rightleg.mirror = true;
        this.setRotation(this.rightleg, 0.0f, 0.0f, 0.0f);
        this.leftleg = new ModelRenderer(this, 0, 32);
        this.leftleg.addBox(-2.0f, 0.0f, -2.0f, 4, 12, 4);
        this.leftleg.setRotationPoint(2.0f, 12.0f, 0.0f);
        this.leftleg.setTextureSize(128, 128);
        this.leftleg.mirror = true;
        this.setRotation(this.leftleg, 0.0f, 0.0f, 0.0f);
        this.RightWing = new ModelRenderer(this, 84, 0);
        this.RightWing.addBox(-1.5f, 1.0f, 1.0f, 0, 11, 13);
        this.RightWing.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RightWing.setTextureSize(128, 128);
        this.RightWing.mirror = true;
        this.setRotation(this.RightWing, 0.2268928f, -0.1919862f, 0.0f);
        this.LeftWing = new ModelRenderer(this, 57, 0);
        this.LeftWing.addBox(1.5f, 1.0f, 1.0f, 0, 11, 13);
        this.LeftWing.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.LeftWing.setTextureSize(128, 128);
        this.LeftWing.mirror = true;
        this.setRotation(this.LeftWing, 0.2268928f, 0.1919862f, 0.0f);
        this.RightHornOne = new ModelRenderer(this, 33, 0);
        this.RightHornOne.addBox(-2.0f, -12.0f, -1.0f, 2, 4, 2);
        this.RightHornOne.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RightHornOne.setTextureSize(128, 128);
        this.RightHornOne.mirror = true;
        this.setRotation(this.RightHornOne, 0.418879f, 0.3316126f, 0.0f);
        this.LeftHornOne = new ModelRenderer(this, 33, 0);
        this.LeftHornOne.addBox(0.0f, -12.0f, -1.1f, 2, 4, 2);
        this.LeftHornOne.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.LeftHornOne.setTextureSize(128, 128);
        this.LeftHornOne.mirror = true;
        this.setRotation(this.LeftHornOne, 0.418879f, -0.3316126f, 0.0f);
        this.RightHornTwo = new ModelRenderer(this, 33, 0);
        this.RightHornTwo.addBox(-2.0f, -15.0f, -3.1f, 2, 5, 2);
        this.RightHornTwo.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RightHornTwo.setTextureSize(128, 128);
        this.RightHornTwo.mirror = true;
        this.setRotation(this.RightHornTwo, 0.2094395f, 0.3316126f, 0.0f);
        this.LeftHornTwo = new ModelRenderer(this, 33, 0);
        this.LeftHornTwo.addBox(0.0f, -15.0f, -3.2f, 2, 5, 2);
        this.LeftHornTwo.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.LeftHornTwo.setTextureSize(128, 128);
        this.LeftHornTwo.mirror = true;
        this.setRotation(this.LeftHornTwo, 0.2094395f, -0.3316126f, 0.0f);
        this.head.addChild(this.RightHornOne);
        this.head.addChild(this.RightHornTwo);
        this.head.addChild(this.LeftHornOne);
        this.head.addChild(this.LeftHornTwo);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5);
        this.head.render(f5);
        this.body.render(f5);
        this.rightarm.render(f5);
        this.leftarm.render(f5);
        this.rightleg.render(f5);
        this.leftleg.render(f5);
        this.RightWing.render(f5);
        this.LeftWing.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
        float f7;
        float f6;
        super.setRotationAngles(f, f1, f2, f3, f4, f5, null);
        this.head.rotateAngleY = f3 / 57.295776f;
        this.head.rotateAngleX = f4 / 57.295776f;
        this.rightarm.rotateAngleX = MathHelper.cos(f * 0.6662f + (float)Math.PI) * 2.0f * f1 * 0.5f;
        this.leftarm.rotateAngleX = MathHelper.cos(f * 0.6662f) * 2.0f * f1 * 0.5f;
        this.rightarm.rotateAngleZ = 0.0f;
        this.leftarm.rotateAngleZ = 0.0f;
        this.rightleg.rotateAngleX = MathHelper.cos(f * 0.6662f) * 1.4f * f1;
        this.leftleg.rotateAngleX = MathHelper.cos(f * 0.6662f + (float)Math.PI) * 1.4f * f1;
        this.rightleg.rotateAngleY = 0.0f;
        this.leftleg.rotateAngleY = 0.0f;
        if (this.isRiding) {
            this.rightarm.rotateAngleX += -0.62831855f;
            this.leftarm.rotateAngleX += -0.62831855f;
            this.rightleg.rotateAngleX = -1.2566371f;
            this.leftleg.rotateAngleX = -1.2566371f;
            this.rightleg.rotateAngleY = 0.31415927f;
            this.leftleg.rotateAngleY = -0.31415927f;
        }
        if (this.heldItemLeft != 0) {
            this.leftarm.rotateAngleX = this.leftarm.rotateAngleX * 0.5f - 0.31415927f * (float)this.heldItemLeft;
        }
        if (this.heldItemRight != 0) {
            this.rightarm.rotateAngleX = this.rightarm.rotateAngleX * 0.5f - 0.31415927f * (float)this.heldItemRight;
        }
        this.rightarm.rotateAngleY = 0.0f;
        this.leftarm.rotateAngleY = 0.0f;
        if (this.onGround > -9990.0f) {
            f6 = this.onGround;
            this.body.rotateAngleY = MathHelper.sin(MathHelper.sqrt_float(f6) * (float)Math.PI * 2.0f) * 0.2f;
            this.rightarm.rotationPointZ = MathHelper.sin(this.body.rotateAngleY) * 5.0f;
            this.rightarm.rotationPointX = -MathHelper.cos(this.body.rotateAngleY) * 5.0f;
            this.leftarm.rotationPointZ = -MathHelper.sin(this.body.rotateAngleY) * 5.0f;
            this.leftarm.rotationPointX = MathHelper.cos(this.body.rotateAngleY) * 5.0f;
            this.rightarm.rotateAngleY += this.body.rotateAngleY;
            this.leftarm.rotateAngleY += this.body.rotateAngleY;
            this.leftarm.rotateAngleX += this.body.rotateAngleY;
            f6 = 1.0f - this.onGround;
            f6 *= f6;
            f6 *= f6;
            f6 = 1.0f - f6;
            f7 = MathHelper.sin(f6 * (float)Math.PI);
            float f8 = MathHelper.sin(this.onGround * (float)Math.PI) * -(this.head.rotateAngleX - 0.7f) * 0.75f;
            this.rightarm.rotateAngleX = (float)((double)this.rightarm.rotateAngleX - ((double)f7 * 1.2 + (double)f8));
            this.rightarm.rotateAngleY += this.body.rotateAngleY * 2.0f;
            this.rightarm.rotateAngleZ = MathHelper.sin(this.onGround * (float)Math.PI) * -0.4f;
        }
        if (this.isSneak) {
            this.body.rotateAngleX = 0.5f;
            this.rightarm.rotateAngleX += 0.4f;
            this.leftarm.rotateAngleX += 0.4f;
            this.rightleg.rotationPointZ = 4.0f;
            this.leftleg.rotationPointZ = 4.0f;
            this.rightleg.rotationPointY = 9.0f;
            this.leftleg.rotationPointY = 9.0f;
            this.head.rotationPointY = 1.0f;
        } else {
            this.body.rotateAngleX = 0.0f;
            this.rightleg.rotationPointZ = 0.1f;
            this.leftleg.rotationPointZ = 0.1f;
            this.rightleg.rotationPointY = 12.0f;
            this.leftleg.rotationPointY = 12.0f;
            this.head.rotationPointY = 0.0f;
        }
        this.rightarm.rotateAngleZ += MathHelper.cos(f2 * 0.09f) * 0.05f + 0.05f;
        this.leftarm.rotateAngleZ -= MathHelper.cos(f2 * 0.09f) * 0.05f + 0.05f;
        this.rightarm.rotateAngleX += MathHelper.sin(f2 * 0.067f) * 0.05f;
        this.leftarm.rotateAngleX -= MathHelper.sin(f2 * 0.067f) * 0.05f;
        if (this.aimedBow) {
            f6 = 0.0f;
            f7 = 0.0f;
            this.rightarm.rotateAngleZ = 0.0f;
            this.leftarm.rotateAngleZ = 0.0f;
            this.rightarm.rotateAngleY = -(0.1f - f6 * 0.6f) + this.head.rotateAngleY;
            this.leftarm.rotateAngleY = 0.1f - f6 * 0.6f + this.head.rotateAngleY + 0.4f;
            this.rightarm.rotateAngleX = -1.5707964f + this.head.rotateAngleX;
            this.leftarm.rotateAngleX = -1.5707964f + this.head.rotateAngleX;
            this.rightarm.rotateAngleX -= f6 * 1.2f - f7 * 0.4f;
            this.leftarm.rotateAngleX -= f6 * 1.2f - f7 * 0.4f;
            this.rightarm.rotateAngleZ += MathHelper.cos(f2 * 0.09f) * 0.05f + 0.05f;
            this.leftarm.rotateAngleZ -= MathHelper.cos(f2 * 0.09f) * 0.05f + 0.05f;
            this.rightarm.rotateAngleX += MathHelper.sin(f2 * 0.067f) * 0.05f;
            this.leftarm.rotateAngleX -= MathHelper.sin(f2 * 0.067f) * 0.05f;
        }
    }
}

