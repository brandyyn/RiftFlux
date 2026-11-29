package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

final class ModelFairy extends ModelBase {
    private final ModelRenderer Torso;
    private final ModelRenderer RightLeg;
    private final ModelRenderer LeftLeg;
    private final ModelRenderer LeftArm;
    private final ModelRenderer RightArm;
    private final ModelRenderer Head;
    private final ModelRenderer Hat1;
    private final ModelRenderer Hat2;
    private final ModelRenderer RightEar;
    private final ModelRenderer LeftEar;

    public ModelFairy() {
        this.textureWidth = 128;
        this.textureHeight = 128;
        this.Torso = new ModelRenderer(this, 0, 0);
        this.Torso.addBox(-3.0f, 0.0f, -1.466667f, 6, 8, 3);
        this.Torso.setRotationPoint(0.0f, 8.0f, 0.0f);
        this.Torso.setTextureSize(128, 128);
        this.Torso.mirror = true;
        this.setRotation(this.Torso, 0.0f, 0.0f, 0.0f);
        this.RightLeg = new ModelRenderer(this, 0, 12);
        this.RightLeg.addBox(-1.0f, 0.0f, -1.0f, 2, 8, 2);
        this.RightLeg.setRotationPoint(-1.5f, 16.0f, 0.0f);
        this.RightLeg.setTextureSize(128, 128);
        this.RightLeg.mirror = true;
        this.setRotation(this.RightLeg, 0.0f, 0.0f, 0.0f);
        this.LeftLeg = new ModelRenderer(this, 9, 12);
        this.LeftLeg.addBox(-1.0f, 0.0f, -1.0f, 2, 8, 2);
        this.LeftLeg.setRotationPoint(1.5f, 16.0f, 0.0f);
        this.LeftLeg.setTextureSize(128, 128);
        this.LeftLeg.mirror = true;
        this.setRotation(this.LeftLeg, 0.0f, 0.0f, 0.0f);
        this.LeftArm = new ModelRenderer(this, 0, 24);
        this.LeftArm.addBox(0.0f, -0.5f, -1.0f, 2, 8, 2);
        this.LeftArm.setRotationPoint(3.0f, 9.0f, 0.0f);
        this.LeftArm.setTextureSize(128, 128);
        this.LeftArm.mirror = true;
        this.setRotation(this.LeftArm, 0.0f, 0.0f, 0.0f);
        this.RightArm = new ModelRenderer(this, 9, 24);
        this.RightArm.addBox(-2.0f, -0.5f, -1.0f, 2, 8, 2);
        this.RightArm.setRotationPoint(-3.0f, 9.0f, 0.0f);
        this.RightArm.setTextureSize(128, 128);
        this.RightArm.mirror = true;
        this.setRotation(this.RightArm, 0.0f, 0.0f, 0.0f);
        this.Head = new ModelRenderer(this, 0, 35);
        this.Head.addBox(-2.5f, -5.0f, -2.5f, 5, 5, 5);
        this.Head.setRotationPoint(0.0f, 8.0f, 0.0f);
        this.Head.setTextureSize(128, 128);
        this.Head.mirror = true;
        this.setRotation(this.Head, 0.0f, 0.0f, 0.0f);
        this.Hat1 = new ModelRenderer(this, 0, 46);
        this.Hat1.addBox(-1.5f, -5.5f, -1.5f, 3, 1, 3);
        this.Hat1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Hat1.setTextureSize(128, 128);
        this.Hat1.mirror = true;
        this.setRotation(this.Hat1, 0.0f, 0.0f, 0.0f);
        this.Hat2 = new ModelRenderer(this, 13, 47);
        this.Hat2.addBox(-1.0f, -5.5f, 0.0f, 2, 1, 2);
        this.Hat2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Hat2.setTextureSize(128, 128);
        this.Hat2.mirror = true;
        this.setRotation(this.Hat2, -0.2792527f, 0.0f, 0.0f);
        this.RightEar = new ModelRenderer(this, 0, 51);
        this.RightEar.addBox(-2.4f, -3.0f, 1.0f, 0, 2, 2);
        this.RightEar.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RightEar.setTextureSize(128, 128);
        this.RightEar.mirror = true;
        this.setRotation(this.RightEar, 0.2094395f, -0.1919862f, 0.0f);
        this.LeftEar = new ModelRenderer(this, 5, 51);
        this.LeftEar.addBox(2.4f, -3.0f, 1.0f, 0, 2, 2);
        this.LeftEar.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.LeftEar.setTextureSize(128, 128);
        this.LeftEar.mirror = true;
        this.setRotation(this.LeftEar, 0.2094395f, 0.1919862f, 0.0f);
        this.Head.addChild(this.Hat1);
        this.Head.addChild(this.Hat2);
        this.Head.addChild(this.RightEar);
        this.Head.addChild(this.LeftEar);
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
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity ent) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, null);
        this.RightLeg.rotateAngleX = MathHelper.cos(f * 0.6662f) * 0.3f * f1;
        this.LeftLeg.rotateAngleX = MathHelper.cos(f * 0.6662f + (float)Math.PI) * 0.3f * f1;
        this.RightLeg.rotateAngleY = 0.0f;
        this.LeftLeg.rotateAngleY = 0.0f;
        this.RightArm.rotateAngleX = MathHelper.cos(f * 0.6662f) * 0.3f * f1;
        this.LeftArm.rotateAngleX = MathHelper.cos(f * 0.6662f + (float)Math.PI) * 0.3f * f1;
        this.RightArm.rotateAngleY = 0.0f;
        this.LeftArm.rotateAngleY = 0.0f;
        this.Head.rotateAngleY = f3 / 57.295776f;
        this.Head.rotateAngleX = f4 / 57.295776f;
    }
}

