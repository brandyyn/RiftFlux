package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

final class CorpseModel
extends ModelBase {
    public ModelRenderer Body;
    public ModelRenderer RightLeg;
    public ModelRenderer LeftLeg;
    public ModelRenderer InnerBody;
    public ModelRenderer Head;
    public ModelRenderer RightArm;
    public ModelRenderer LeftArm;
    public ModelRenderer Shape1;
    public ModelRenderer Nose;

    public CorpseModel() {
        this.textureWidth = 128;
        this.textureHeight = 128;
        this.Body = new ModelRenderer(this, 0, 0);
        this.Body.addBox(0.0f, 0.0f, 0.0f, 9, 6, 20, 0.0f);
        this.Body.setRotationPoint(-4.5f, 18.0f, -10.0f);
        this.Body.rotateAngleX = 0.0f;
        this.Body.rotateAngleY = 0.0f;
        this.Body.rotateAngleZ = 0.0f;
        this.Body.mirror = false;
        this.RightLeg = new ModelRenderer(this, 48, 32);
        this.RightLeg.addBox(0.0f, 0.0f, 0.0f, 4, 4, 12, 0.0f);
        this.RightLeg.setRotationPoint(-4.0f, 19.0f, -15.0f);
        this.RightLeg.rotateAngleX = 0.0f;
        this.RightLeg.rotateAngleY = 0.0f;
        this.RightLeg.rotateAngleZ = 0.0f;
        this.RightLeg.mirror = false;
        this.LeftLeg = new ModelRenderer(this, 80, 32);
        this.LeftLeg.addBox(0.0f, 0.0f, 0.0f, 4, 4, 12, 0.0f);
        this.LeftLeg.setRotationPoint(0.0f, 19.0f, -15.0f);
        this.LeftLeg.rotateAngleX = 0.0f;
        this.LeftLeg.rotateAngleY = 0.0f;
        this.LeftLeg.rotateAngleZ = 0.0f;
        this.LeftLeg.mirror = false;
        this.InnerBody = new ModelRenderer(this, 0, 26);
        this.InnerBody.addBox(0.0f, 0.0f, 0.0f, 8, 5, 13, 0.0f);
        this.InnerBody.setRotationPoint(-4.0f, 18.5f, -3.5f);
        this.InnerBody.rotateAngleX = 0.0f;
        this.InnerBody.rotateAngleY = 0.0f;
        this.InnerBody.rotateAngleZ = 0.0f;
        this.InnerBody.mirror = false;
        this.Head = new ModelRenderer(this, 58, 0);
        this.Head.addBox(0.0f, 0.0f, 0.0f, 8, 7, 10, 0.0f);
        this.Head.setRotationPoint(-4.0f, 17.5f, 9.0f);
        this.Head.rotateAngleX = 0.0f;
        this.Head.rotateAngleY = 0.0f;
        this.Head.rotateAngleZ = 0.0f;
        this.Head.mirror = false;
        this.RightArm = new ModelRenderer(this, 0, 44);
        this.RightArm.addBox(0.0f, 0.0f, 0.0f, 4, 4, 8, 0.0f);
        this.RightArm.setRotationPoint(-8.0f, 15.0f, 3.5f);
        this.RightArm.rotateAngleX = -0.7853982f;
        this.RightArm.rotateAngleY = 0.0f;
        this.RightArm.rotateAngleZ = 0.0f;
        this.RightArm.mirror = false;
        this.LeftArm = new ModelRenderer(this, 24, 44);
        this.LeftArm.addBox(0.0f, 0.0f, 0.0f, 4, 4, 8, 0.0f);
        this.LeftArm.setRotationPoint(4.0f, 15.0f, 3.5f);
        this.LeftArm.rotateAngleX = -0.7853982f;
        this.LeftArm.rotateAngleY = 0.0f;
        this.LeftArm.rotateAngleZ = 0.0f;
        this.LeftArm.mirror = false;
        this.Shape1 = new ModelRenderer(this, 48, 48);
        this.Shape1.addBox(0.0f, 0.0f, 0.0f, 8, 4, 4, 0.0f);
        this.Shape1.setRotationPoint(-4.0f, 15.0f, 3.5f);
        this.Shape1.rotateAngleX = -0.7853982f;
        this.Shape1.rotateAngleY = 0.0f;
        this.Shape1.rotateAngleZ = 0.0f;
        this.Shape1.mirror = false;
        this.Nose = new ModelRenderer(this, 58, 17);
        this.Nose.addBox(0.0f, 0.0f, 0.0f, 2, 2, 4, 0.0f);
        this.Nose.setRotationPoint(-1.0f, 15.5f, 8.0f);
        this.Nose.rotateAngleX = 0.0f;
        this.Nose.rotateAngleY = 0.0f;
        this.Nose.rotateAngleZ = 0.0f;
        this.Nose.mirror = false;
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5);
        this.Body.render(f5);
        this.RightLeg.render(f5);
        this.LeftLeg.render(f5);
        this.InnerBody.render(f5);
        this.Head.render(f5);
        this.RightArm.render(f5);
        this.LeftArm.render(f5);
        this.Shape1.render(f5);
        this.Nose.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, null);
    }
}

