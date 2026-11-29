package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelHero
extends ModelBase {
    ModelRenderer head;
    ModelRenderer body;
    ModelRenderer rightarm;
    ModelRenderer leftarm;
    ModelRenderer rightleg;
    ModelRenderer leftleg;
    ModelRenderer NecrohatBase;
    ModelRenderer NecrohatOne;
    ModelRenderer NecrohatTwo;
    ModelRenderer NecrohatThree;
    ModelRenderer Seshahatbase;
    ModelRenderer SeshahatTop;
    ModelRenderer Headwear;
    public int heldItemLeft;
    public int heldItemRight;
    public boolean isSneak;
    public boolean aimedBow;

    public ModelHero() {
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
        this.NecrohatBase = new ModelRenderer(this, 0, 48);
        this.NecrohatBase.addBox(-5.5f, -8.0f, -5.5f, 11, 2, 11);
        this.NecrohatBase.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.NecrohatBase.setTextureSize(128, 128);
        this.NecrohatBase.mirror = true;
        this.setRotation(this.NecrohatBase, 0.0f, 0.0f, 0.0f);
        this.NecrohatOne = new ModelRenderer(this, 0, 61);
        this.NecrohatOne.addBox(-4.5f, -10.0f, -5.0f, 9, 3, 9);
        this.NecrohatOne.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.NecrohatOne.setTextureSize(128, 128);
        this.NecrohatOne.mirror = true;
        this.setRotation(this.NecrohatOne, -0.0872665f, 0.0f, 0.0f);
        this.NecrohatTwo = new ModelRenderer(this, 0, 73);
        this.NecrohatTwo.addBox(-2.5f, -14.0f, -4.5f, 5, 5, 5);
        this.NecrohatTwo.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.NecrohatTwo.setTextureSize(128, 128);
        this.NecrohatTwo.mirror = true;
        this.setRotation(this.NecrohatTwo, -0.2443461f, 0.0f, 0.0f);
        this.NecrohatThree = new ModelRenderer(this, 0, 83);
        this.NecrohatThree.addBox(-1.0f, -17.0f, -4.5f, 2, 4, 2);
        this.NecrohatThree.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.NecrohatThree.setTextureSize(128, 128);
        this.NecrohatThree.mirror = true;
        this.setRotation(this.NecrohatThree, -0.3490659f, 0.0f, 0.0f);
        this.Seshahatbase = new ModelRenderer(this, 0, 89);
        this.Seshahatbase.addBox(-7.0f, -7.0f, -7.0f, 14, 1, 14);
        this.Seshahatbase.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Seshahatbase.setTextureSize(128, 128);
        this.Seshahatbase.mirror = true;
        this.setRotation(this.Seshahatbase, 0.0f, 0.0f, 0.0f);
        this.SeshahatTop = new ModelRenderer(this, 0, 105);
        this.SeshahatTop.addBox(-3.5f, -11.0f, -3.5f, 7, 5, 7);
        this.SeshahatTop.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.SeshahatTop.setTextureSize(128, 128);
        this.SeshahatTop.mirror = true;
        this.setRotation(this.SeshahatTop, 0.0f, 0.0f, 0.0f);
        this.Headwear = new ModelRenderer(this, 57, 0);
        this.Headwear.addBox(-4.5f, -9.0f, -4.5f, 9, 9, 9);
        this.Headwear.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Headwear.setTextureSize(128, 128);
        this.Headwear.mirror = true;
        this.setRotation(this.Headwear, 0.0f, 0.0f, 0.0f);
        this.head.addChild(this.NecrohatBase);
        this.head.addChild(this.NecrohatOne);
        this.head.addChild(this.NecrohatTwo);
        this.head.addChild(this.NecrohatThree);
        this.head.addChild(this.Seshahatbase);
        this.head.addChild(this.SeshahatTop);
        this.head.addChild(this.Headwear);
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

