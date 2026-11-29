package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

final class ModelTritonTrident
extends ModelBase {
    ModelRenderer Staff0;
    ModelRenderer TridBase;
    ModelRenderer TridMiddle;
    ModelRenderer TridRightOne;
    ModelRenderer TridLeftOne;
    ModelRenderer Crest1;
    ModelRenderer Crest2;

    ModelTritonTrident() {
        this.textureWidth = 128;
        this.textureHeight = 128;
        this.Staff0 = new ModelRenderer(this, 0, 0);
        this.Staff0.addBox(-15.0f, 0.0f, 16.0f, 30, 1, 1);
        this.Staff0.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Staff0.setTextureSize(128, 128);
        this.Staff0.mirror = true;
        this.setRotation(this.Staff0, 0.0f, 0.0f, 0.0f);
        this.TridBase = new ModelRenderer(this, 0, 3);
        this.TridBase.addBox(-16.0f, 0.0f, 14.0f, 1, 1, 5);
        this.TridBase.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.TridBase.setTextureSize(128, 128);
        this.TridBase.mirror = true;
        this.setRotation(this.TridBase, 0.0f, 0.0f, 0.0f);
        this.TridMiddle = new ModelRenderer(this, 0, 9);
        this.TridMiddle.addBox(-22.0f, 0.0f, 16.0f, 6, 1, 1);
        this.TridMiddle.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.TridMiddle.setTextureSize(128, 128);
        this.TridMiddle.mirror = true;
        this.setRotation(this.TridMiddle, 0.0f, 0.0f, 0.0f);
        this.TridRightOne = new ModelRenderer(this, 0, 13);
        this.TridRightOne.addBox(-27.6f, 0.0f, 10.0f, 6, 1, 1);
        this.TridRightOne.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.TridRightOne.setTextureSize(128, 128);
        this.TridRightOne.mirror = true;
        this.setRotation(this.TridRightOne, 0.0f, 0.4363323f, 0.0f);
        this.TridLeftOne = new ModelRenderer(this, 0, 11);
        this.TridLeftOne.addBox(-13.7f, 0.0f, 19.0f, 6, 1, 1);
        this.TridLeftOne.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.TridLeftOne.setTextureSize(128, 128);
        this.TridLeftOne.mirror = true;
        this.setRotation(this.TridLeftOne, 0.0f, -0.4363323f, 0.0f);
        this.Crest1 = new ModelRenderer(this, 0, 15);
        this.Crest1.addBox(-15.0f, -0.1f, 15.0f, 5, 0, 3);
        this.Crest1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Crest1.setTextureSize(128, 128);
        this.Crest1.mirror = true;
        this.setRotation(this.Crest1, 0.0f, 0.0f, 0.0f);
        this.Crest2 = new ModelRenderer(this, 0, 18);
        this.Crest2.addBox(-15.0f, 1.1f, 15.0f, 5, 0, 3);
        this.Crest2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Crest2.setTextureSize(128, 128);
        this.Crest2.mirror = true;
        this.setRotation(this.Crest2, 0.0f, 0.0f, 0.0f);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5);
        this.Staff0.render(f5);
        this.TridBase.render(f5);
        this.TridMiddle.render(f5);
        this.TridRightOne.render(f5);
        this.TridLeftOne.render(f5);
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
