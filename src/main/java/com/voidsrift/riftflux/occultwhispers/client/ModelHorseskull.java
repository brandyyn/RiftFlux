package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

final class ModelHorseskull
extends ModelBase {
    ModelRenderer Head;
    ModelRenderer HeadNose;

    public ModelHorseskull() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.Head = new ModelRenderer(this, 0, 0);
        this.Head.addBox(-2.5f, -5.0f, -5.0f, 5, 5, 7);
        this.Head.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Head.setTextureSize(64, 64);
        this.Head.mirror = true;
        this.setRotation(this.Head, 0.2268928f, 0.0f, 0.0f);
        this.HeadNose = new ModelRenderer(this, 0, 13);
        this.HeadNose.addBox(-2.0f, -5.0f, -10.0f, 4, 5, 6);
        this.HeadNose.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.HeadNose.setTextureSize(64, 64);
        this.HeadNose.mirror = true;
        this.setRotation(this.HeadNose, 0.0f, 0.0f, 0.0f);
        this.Head.addChild(this.HeadNose);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.Head.render(f5);
        this.HeadNose.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity ent) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, null);
        this.Head.rotateAngleY = f3 / 57.295776f;
        this.Head.rotateAngleX = f4 / 57.295776f;
    }
}

