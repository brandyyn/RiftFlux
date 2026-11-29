package com.voidsrift.riftflux.occultwhispers.client;

import com.voidsrift.riftflux.occultwhispers.OccultBoggart;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelEntityBoggart
extends ModelBase {
    ModelRenderer Torso;
    ModelRenderer RightLeg;
    ModelRenderer LeftLeg;
    ModelRenderer LeftArm;
    ModelRenderer RightArm;
    ModelRenderer Head;
    ModelRenderer Hat1;
    ModelRenderer Hat2;
    ModelRenderer RightEar;
    ModelRenderer LeftEar;
    ModelRenderer Hat3;
    ModelRenderer Nose;
    ModelRenderer RightEyebrow;
    ModelRenderer LeftEyebrow;

    public ModelEntityBoggart() {
        this.textureWidth = 128;
        this.textureHeight = 128;
        this.Torso = new ModelRenderer(this, 0, 0);
        this.Torso.addBox(-3.0f, 0.0f, -1.466667f, 6, 8, 3);
        this.Torso.setRotationPoint(0.0f, 8.0f, 0.0f);
        this.Torso.setTextureSize(64, 32);
        this.Torso.mirror = true;
        this.setRotation(this.Torso, 0.0f, 0.0f, 0.0f);
        this.RightLeg = new ModelRenderer(this, 0, 12);
        this.RightLeg.addBox(-1.5f, 0.0f, -1.5f, 3, 8, 3);
        this.RightLeg.setRotationPoint(-1.5f, 16.0f, 0.0f);
        this.RightLeg.setTextureSize(64, 32);
        this.RightLeg.mirror = true;
        this.setRotation(this.RightLeg, 0.0f, 0.0f, 0.0f);
        this.LeftLeg = new ModelRenderer(this, 13, 12);
        this.LeftLeg.addBox(-1.5f, 0.0f, -1.5f, 3, 8, 3);
        this.LeftLeg.setRotationPoint(1.5f, 16.0f, 0.0f);
        this.LeftLeg.setTextureSize(64, 32);
        this.LeftLeg.mirror = true;
        this.setRotation(this.LeftLeg, 0.0f, 0.0f, 0.0f);
        this.LeftArm = new ModelRenderer(this, 0, 24);
        this.LeftArm.addBox(0.0f, -1.0f, -1.5f, 2, 8, 3);
        this.LeftArm.setRotationPoint(3.0f, 9.0f, 0.0f);
        this.LeftArm.setTextureSize(64, 32);
        this.LeftArm.mirror = true;
        this.setRotation(this.LeftArm, 0.0f, 0.0f, 0.0f);
        this.RightArm = new ModelRenderer(this, 11, 24);
        this.RightArm.addBox(-2.0f, -1.0f, -1.5f, 2, 8, 3);
        this.RightArm.setRotationPoint(-3.0f, 9.0f, 0.0f);
        this.RightArm.setTextureSize(64, 32);
        this.RightArm.mirror = true;
        this.setRotation(this.RightArm, 0.0f, 0.0f, 0.0f);
        this.Head = new ModelRenderer(this, 0, 35);
        this.Head.addBox(-2.5f, -5.0f, -2.5f, 5, 5, 5);
        this.Head.setRotationPoint(0.0f, 8.0f, 0.0f);
        this.Head.setTextureSize(64, 32);
        this.Head.mirror = true;
        this.setRotation(this.Head, 0.0f, 0.0f, 0.0f);
        this.Hat1 = new ModelRenderer(this, 0, 46);
        this.Hat1.addBox(-2.5f, -5.5f, -1.0f, 5, 3, 5);
        this.Hat1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Hat1.setTextureSize(64, 32);
        this.Hat1.mirror = true;
        this.setRotation(this.Hat1, 0.2792527f, 0.0f, 0.0f);
        this.Hat2 = new ModelRenderer(this, 21, 46);
        this.Hat2.addBox(-2.0f, -6.5f, -1.6f, 4, 2, 3);
        this.Hat2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Hat2.setTextureSize(64, 32);
        this.Hat2.mirror = true;
        this.setRotation(this.Hat2, -0.6108652f, 0.0f, 0.0f);
        this.RightEar = new ModelRenderer(this, 0, 54);
        this.RightEar.addBox(-2.4f, -4.0f, 1.0f, 0, 3, 2);
        this.RightEar.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RightEar.setTextureSize(64, 32);
        this.RightEar.mirror = true;
        this.setRotation(this.RightEar, 0.2094395f, -0.1919862f, 0.0f);
        this.LeftEar = new ModelRenderer(this, 5, 54);
        this.LeftEar.addBox(2.4f, -4.0f, 1.0f, 0, 3, 2);
        this.LeftEar.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.LeftEar.setTextureSize(64, 32);
        this.LeftEar.mirror = true;
        this.setRotation(this.LeftEar, 0.2094395f, 0.1919862f, 0.0f);
        this.Hat3 = new ModelRenderer(this, 36, 46);
        this.Hat3.addBox(-1.5f, -4.0f, 4.0f, 3, 3, 1);
        this.Hat3.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Hat3.setTextureSize(64, 32);
        this.Hat3.mirror = true;
        this.setRotation(this.Hat3, 0.0872665f, 0.0f, 0.0f);
        this.Nose = new ModelRenderer(this, 10, 54);
        this.Nose.addBox(-0.5f, -3.5f, -3.5f, 1, 2, 2);
        this.Nose.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Nose.setTextureSize(128, 128);
        this.Nose.mirror = true;
        this.setRotation(this.Nose, 0.296706f, 0.0f, 0.0f);
        this.RightEyebrow = new ModelRenderer(this, 17, 54);
        this.RightEyebrow.addBox(-4.0f, -4.7f, -2.6f, 2, 1, 0);
        this.RightEyebrow.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RightEyebrow.setTextureSize(128, 128);
        this.RightEyebrow.mirror = true;
        this.setRotation(this.RightEyebrow, 0.0f, 0.0f, 0.3141593f);
        this.LeftEyebrow = new ModelRenderer(this, 17, 56);
        this.LeftEyebrow.addBox(2.0f, -4.7f, -2.6f, 2, 1, 0);
        this.LeftEyebrow.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.LeftEyebrow.setTextureSize(128, 128);
        this.LeftEyebrow.mirror = true;
        this.setRotation(this.LeftEyebrow, 0.0f, 0.0f, -0.3141593f);
        this.Head.addChild(this.Hat1);
        this.Head.addChild(this.Hat2);
        this.Head.addChild(this.Hat3);
        this.Head.addChild(this.RightEar);
        this.Head.addChild(this.LeftEar);
        this.Head.addChild(this.Nose);
        this.Head.addChild(this.RightEyebrow);
        this.Head.addChild(this.LeftEyebrow);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.Torso.render(f5);
        this.RightLeg.render(f5);
        this.LeftLeg.render(f5);
        this.LeftArm.render(f5);
        this.RightArm.render(f5);
        this.Head.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        boolean carryingvictim;
        super.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        OccultBoggart boggart = (OccultBoggart)entity;
        boolean bl = carryingvictim = boggart.riddenByEntity != null;
        if (carryingvictim) {
            this.RightArm.rotateAngleX = 180.0f;
            this.LeftArm.rotateAngleX = 180.0f;
        }
        this.RightLeg.rotateAngleX = MathHelper.cos(f * 0.6662f) * 0.9f * f1;
        this.LeftLeg.rotateAngleX = MathHelper.cos(f * 0.6662f + (float)Math.PI) * 0.9f * f1;
        this.RightLeg.rotateAngleY = 0.0f;
        this.LeftLeg.rotateAngleY = 0.0f;
        this.RightArm.rotateAngleX = MathHelper.cos(f * 0.6662f) * 0.9f * f1;
        this.LeftArm.rotateAngleX = MathHelper.cos(f * 0.6662f + (float)Math.PI) * 0.9f * f1;
        this.RightArm.rotateAngleY = 0.0f;
        this.LeftArm.rotateAngleY = 0.0f;
        this.Head.rotateAngleY = f3 / 57.295776f;
        this.Head.rotateAngleX = f4 / 57.295776f;
    }
}

