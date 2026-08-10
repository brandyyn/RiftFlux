/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.entity.Entity
 */
package com.voidsrift.riftflux.vortex.hexxitgear.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelSageHood
extends ModelBiped {
    ModelRenderer head;
    ModelRenderer Shape1;
    ModelRenderer Shape2;
    ModelRenderer Shape3;

    public ModelSageHood() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.head = new ModelRenderer((ModelBase)this, 0, 0);
        this.head.addBox(-4.0f, -7.5f, -4.0f, 8, 8, 8);
        this.head.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.head.setTextureSize(64, 64);
        this.head.mirror = true;
        this.Shape1 = new ModelRenderer((ModelBase)this, 0, 33);
        this.Shape1.addBox(-5.0f, -9.0f, -5.0f, 10, 9, 10);
        this.Shape1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape1.setTextureSize(64, 64);
        this.Shape1.mirror = true;
        this.setRotation(this.Shape1, 0.0f, 0.0f, 0.0f);
        this.Shape2 = new ModelRenderer((ModelBase)this, 49, 0);
        this.Shape2.addBox(-3.0f, -9.0f, 5.0f, 6, 5, 1);
        this.Shape2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape2.setTextureSize(64, 64);
        this.Shape2.mirror = true;
        this.setRotation(this.Shape2, 0.0f, 0.0f, 0.0f);
        this.Shape3 = new ModelRenderer((ModelBase)this, 49, 6);
        this.Shape3.addBox(-2.0f, -9.0f, 6.0f, 4, 3, 1);
        this.Shape3.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape3.setTextureSize(64, 64);
        this.Shape3.mirror = true;
        this.setRotation(this.Shape3, 0.0f, 0.0f, 0.0f);
    }

    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        float scaledUp = f5 + 0.009f;
        float suLarge = f5 + 0.002f;
        this.setRotationAngles(f, f1, f2, f3, f4, scaledUp, entity);
        this.head.render(scaledUp);
        this.Shape1.render(suLarge);
        this.Shape2.render(suLarge);
        this.Shape3.render(suLarge);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float p_78087_1_, float p_78087_2_, float p_78087_3_, float p_78087_4_, float p_78087_5_, float p_78087_6_, Entity p_78087_7_) {
        this.setup(this.head, p_78087_4_, p_78087_5_);
        this.setup(this.Shape1, p_78087_4_, p_78087_5_);
        this.setup(this.Shape2, p_78087_4_, p_78087_5_);
        this.setup(this.Shape3, p_78087_4_, p_78087_5_);
    }

    private void setup(ModelRenderer box, float x, float y) {
        box.rotateAngleY = x / 57.295776f;
        box.rotateAngleX = y / 57.295776f;
        box.rotationPointY = this.isSneak ? 1.0f : 0.0f;
    }
}
