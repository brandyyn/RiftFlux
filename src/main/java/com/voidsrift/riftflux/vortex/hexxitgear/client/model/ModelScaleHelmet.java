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

public class ModelScaleHelmet
extends ModelBiped {
    ModelRenderer head;
    ModelRenderer Shape1;
    ModelRenderer Shape2;
    ModelRenderer Shape3;
    ModelRenderer Shape4;
    ModelRenderer Shape5;
    ModelRenderer Shape6;
    ModelRenderer Shape7;
    ModelRenderer Shape8;
    ModelRenderer Shape9;
    ModelRenderer Shape10;
    ModelRenderer Shape11;

    public ModelScaleHelmet() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.head = new ModelRenderer((ModelBase)this, 0, 0);
        this.head.addBox(-4.0f, -8.0f, -4.0f, 8, 8, 8);
        this.head.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.head.setTextureSize(64, 64);
        this.head.mirror = true;
        this.setRotation(this.head, 0.0f, 0.0f, 0.0f);
        this.Shape1 = new ModelRenderer((ModelBase)this, 0, 16);
        this.Shape1.addBox(-5.0f, -9.0f, -5.0f, 10, 9, 10);
        this.Shape1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape1.setTextureSize(64, 64);
        this.Shape1.mirror = true;
        this.setRotation(this.Shape1, 0.0f, 0.0f, 0.0f);
        this.Shape2 = new ModelRenderer((ModelBase)this, 24, 0);
        this.Shape2.addBox(-6.0f, -7.0f, -2.0f, 1, 5, 3);
        this.Shape2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape2.setTextureSize(64, 64);
        this.Shape2.mirror = true;
        this.setRotation(this.Shape2, 0.0f, 0.0f, 0.0f);
        this.Shape3 = new ModelRenderer((ModelBase)this, 4, 20);
        this.Shape3.addBox(-7.0f, -8.0f, 0.0f, 1, 4, 2);
        this.Shape3.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape3.setTextureSize(64, 64);
        this.Shape3.mirror = true;
        this.setRotation(this.Shape3, 0.0f, 0.0f, 0.0f);
        this.Shape4 = new ModelRenderer((ModelBase)this, 2, 2);
        this.Shape4.addBox(-9.0f, -9.0f, 2.0f, 2, 1, 1);
        this.Shape4.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape4.setTextureSize(64, 64);
        this.Shape4.mirror = true;
        this.setRotation(this.Shape4, 0.0f, 0.0f, 0.0f);
        this.Shape5 = new ModelRenderer((ModelBase)this, 4, 4);
        this.Shape5.addBox(-8.0f, -8.0f, 1.0f, 1, 3, 1);
        this.Shape5.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape5.setTextureSize(64, 64);
        this.Shape5.mirror = true;
        this.setRotation(this.Shape5, 0.0f, 0.0f, 0.0f);
        this.Shape6 = new ModelRenderer((ModelBase)this, 2, 2);
        this.Shape6.addBox(-9.0f, -7.0f, 2.0f, 2, 1, 1);
        this.Shape6.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape6.setTextureSize(64, 64);
        this.Shape6.mirror = true;
        this.setRotation(this.Shape6, 0.0f, 0.0f, 0.0f);
        this.Shape7 = new ModelRenderer((ModelBase)this, 24, 0);
        this.Shape7.addBox(5.0f, -7.0f, -2.0f, 1, 5, 3);
        this.Shape7.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape7.setTextureSize(64, 64);
        this.Shape7.mirror = true;
        this.setRotation(this.Shape7, 0.0f, 0.0f, 0.0f);
        this.Shape8 = new ModelRenderer((ModelBase)this, 4, 20);
        this.Shape8.addBox(6.0f, -8.0f, 0.0f, 1, 4, 2);
        this.Shape8.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape8.setTextureSize(64, 64);
        this.Shape8.mirror = true;
        this.setRotation(this.Shape8, 0.0f, 0.0f, 0.0f);
        this.Shape9 = new ModelRenderer((ModelBase)this, 4, 4);
        this.Shape9.addBox(7.0f, -9.0f, 1.0f, 1, 3, 1);
        this.Shape9.setRotationPoint(0.0f, 1.0f, 0.0f);
        this.Shape9.setTextureSize(64, 64);
        this.Shape9.mirror = true;
        this.setRotation(this.Shape9, 0.0f, 0.0f, 0.0f);
        this.Shape10 = new ModelRenderer((ModelBase)this, 2, 2);
        this.Shape10.addBox(7.0f, -9.0f, 2.0f, 2, 1, 1);
        this.Shape10.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape10.setTextureSize(64, 64);
        this.Shape10.mirror = true;
        this.setRotation(this.Shape10, 0.0f, 0.0f, 0.0f);
        this.Shape11 = new ModelRenderer((ModelBase)this, 2, 2);
        this.Shape11.addBox(7.0f, -7.0f, 2.0f, 2, 1, 1);
        this.Shape11.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape11.setTextureSize(64, 64);
        this.Shape11.mirror = true;
        this.setRotation(this.Shape11, 0.0f, 0.0f, 0.0f);
    }

    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        float scaledUp = f5 + 0.009f;
        float suLarge = f5 + 0.002f;
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.head.render(scaledUp);
        this.Shape1.render(suLarge);
        this.Shape2.render(suLarge);
        this.Shape3.render(suLarge);
        this.Shape4.render(suLarge);
        this.Shape5.render(suLarge);
        this.Shape6.render(suLarge);
        this.Shape7.render(suLarge);
        this.Shape8.render(suLarge);
        this.Shape9.render(suLarge);
        this.Shape10.render(suLarge);
        this.Shape11.render(suLarge);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        float newX = this.bipedHeadwear.rotateAngleX;
        float newY = this.bipedHeadwear.rotateAngleY;
        this.setRotation(this.head, newX, newY, 0.0f);
        this.setRotation(this.Shape1, newX, newY, 0.0f);
        this.setRotation(this.Shape2, newX, newY, 0.0f);
        this.setRotation(this.Shape3, newX, newY, 0.0f);
        this.setRotation(this.Shape4, newX, newY, 0.0f);
        this.setRotation(this.Shape5, newX, newY, 0.0f);
        this.setRotation(this.Shape6, newX, newY, 0.0f);
        this.setRotation(this.Shape7, newX, newY, 0.0f);
        this.setRotation(this.Shape8, newX, newY, 0.0f);
        this.setRotation(this.Shape9, newX, newY, 0.0f);
        this.setRotation(this.Shape10, newX, newY, 0.0f);
        this.setRotation(this.Shape11, newX, newY, 0.0f);
    }
}
