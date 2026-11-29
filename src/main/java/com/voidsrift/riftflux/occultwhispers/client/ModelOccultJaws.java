package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

final class ModelOccultJaws
extends ModelBase {
    ModelRenderer Shape1;
    ModelRenderer BottomJaw;
    ModelRenderer TopJawone;
    ModelRenderer BottomJawstwo;
    ModelRenderer TopJawstwo;
    ModelRenderer TopJawsthree;
    ModelRenderer TopJawliningAndTeeth;
    ModelRenderer BottomJawliningAndTeeth;
    private int bottomjawturnx = 0;

    ModelOccultJaws() {
        this.textureWidth = 256;
        this.textureHeight = 256;
        this.Shape1 = new ModelRenderer(this, 0, 0);
        this.Shape1.addBox(-23.0f, 0.0f, -23.0f, 46, 1, 46);
        this.Shape1.setRotationPoint(0.0f, 23.0f, 0.0f);
        this.Shape1.setTextureSize(256, 256);
        this.Shape1.mirror = true;
        this.setRotation(this.Shape1, 0.0f, 0.0f, 0.0f);
        this.BottomJaw = new ModelRenderer(this, 104, 47);
        this.BottomJaw.addBox(-15.0f, -34.0f, -7.7f, 30, 32, 4);
        this.BottomJaw.setRotationPoint(0.0f, 23.0f, 0.0f);
        this.BottomJaw.setTextureSize(256, 256);
        this.BottomJaw.mirror = true;
        this.setRotation(this.BottomJaw, 0.6108652f, 0.0f, 0.0f);
        this.TopJawone = new ModelRenderer(this, 0, 48);
        this.TopJawone.addBox(-16.0f, -36.0f, 2.4f, 32, 36, 6);
        this.TopJawone.setRotationPoint(0.0f, 23.0f, 0.0f);
        this.TopJawone.setTextureSize(256, 256);
        this.TopJawone.mirror = true;
        this.setRotation(this.TopJawone, -0.6108652f, 0.0f, 0.0f);
        this.BottomJawstwo = new ModelRenderer(this, 103, 83);
        this.BottomJawstwo.addBox(-15.0f, -28.0f, -11.7f, 30, 23, 4);
        this.BottomJawstwo.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.BottomJawstwo.setTextureSize(256, 256);
        this.BottomJawstwo.mirror = true;
        this.setRotation(this.BottomJawstwo, 0.0f, 0.0f, 0.0f);
        this.TopJawstwo = new ModelRenderer(this, 0, 90);
        this.TopJawstwo.addBox(-16.0f, -33.0f, 8.0f, 32, 28, 4);
        this.TopJawstwo.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.TopJawstwo.setTextureSize(256, 256);
        this.TopJawstwo.mirror = true;
        this.setRotation(this.TopJawstwo, 0.0f, 0.0f, 0.0f);
        this.TopJawsthree = new ModelRenderer(this, 0, 122);
        this.TopJawsthree.addBox(-16.0f, -29.0f, 12.0f, 32, 22, 2);
        this.TopJawsthree.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.TopJawsthree.setTextureSize(256, 256);
        this.TopJawsthree.mirror = true;
        this.setRotation(this.TopJawsthree, 0.0f, 0.0f, 0.0f);
        this.TopJawliningAndTeeth = new ModelRenderer(this, 0, 146);
        this.TopJawliningAndTeeth.addBox(-13.0f, -35.0f, -1.7f, 26, 34, 4);
        this.TopJawliningAndTeeth.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.TopJawliningAndTeeth.setTextureSize(256, 256);
        this.TopJawliningAndTeeth.mirror = true;
        this.setRotation(this.TopJawliningAndTeeth, 0.0f, 0.0f, 0.0f);
        this.BottomJawliningAndTeeth = new ModelRenderer(this, 102, 111);
        this.BottomJawliningAndTeeth.addBox(-12.0f, -33.0f, -3.6f, 24, 32, 4);
        this.BottomJawliningAndTeeth.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.BottomJawliningAndTeeth.setTextureSize(256, 256);
        this.BottomJawliningAndTeeth.mirror = true;
        this.setRotation(this.BottomJawliningAndTeeth, 0.0f, 0.0f, 0.0f);
        this.TopJawone.addChild(this.TopJawstwo);
        this.TopJawone.addChild(this.TopJawsthree);
        this.TopJawone.addChild(this.TopJawliningAndTeeth);
        this.BottomJaw.addChild(this.BottomJawstwo);
        this.BottomJaw.addChild(this.BottomJawliningAndTeeth);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5);
        this.Shape1.render(f5);
        this.BottomJaw.render(f5);
        this.TopJawone.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, null);
    }

    void setBitePhase(int ticksLeft) {
        float angle = ticksLeft % 40 < 20 ? 0.6108652F : 0.019104136F;
        BottomJaw.rotateAngleX = angle;
        TopJawone.rotateAngleX = -angle;
    }
}
