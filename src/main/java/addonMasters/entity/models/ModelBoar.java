/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.MathHelper
 */
package addonMasters.entity.models;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelBoar
extends ModelBase {
    ModelRenderer Hornpart1L;
    ModelRenderer head;
    ModelRenderer body;
    ModelRenderer leg1;
    ModelRenderer leg2;
    ModelRenderer leg3;
    ModelRenderer leg4;
    ModelRenderer FrontBody;
    ModelRenderer Nose;
    ModelRenderer Hornpart1R;

    public ModelBoar() {
        this.textureWidth = 65;
        this.textureHeight = 64;
        this.Hornpart1L = new ModelRenderer((ModelBase)this, 18, 32);
        this.Hornpart1L.addBox(0.0f, 0.0f, -3.0f, 1, 1, 3);
        this.Hornpart1L.setRotationPoint(2.0f, 0.0f, 0.0f);
        this.Hornpart1L.setTextureSize(65, 64);
        this.Hornpart1L.mirror = true;
        this.setRotation(this.Hornpart1L, -0.1745329f, -0.2443461f, 0.0f);
        this.head = new ModelRenderer((ModelBase)this, 0, 0);
        this.head.addBox(-4.0f, -7.0f, -8.0f, 8, 8, 8);
        this.head.setRotationPoint(0.0f, 12.0f, -6.0f);
        this.head.setTextureSize(65, 64);
        this.head.mirror = true;
        this.setRotation(this.head, 0.2094395f, 0.0f, 0.0f);
        this.body = new ModelRenderer((ModelBase)this, 28, 16);
        this.body.addBox(-5.0f, -7.0f, -7.0f, 10, 11, 8);
        this.body.setRotationPoint(0.0f, 10.0f, 7.0f);
        this.body.setTextureSize(65, 64);
        this.body.mirror = true;
        this.setRotation(this.body, 1.308997f, 0.0f, 0.0f);
        this.leg1 = new ModelRenderer((ModelBase)this, 0, 20);
        this.leg1.addBox(-1.9f, 0.0f, -2.0f, 4, 8, 4);
        this.leg1.setRotationPoint(-3.0f, 16.0f, 7.0f);
        this.leg1.setTextureSize(65, 64);
        this.leg1.mirror = true;
        this.setRotation(this.leg1, 0.0f, 0.0f, 0.0f);
        this.leg2 = new ModelRenderer((ModelBase)this, 0, 20);
        this.leg2.addBox(-2.1f, 0.0f, -2.0f, 4, 8, 4);
        this.leg2.setRotationPoint(3.0f, 16.0f, 7.0f);
        this.leg2.setTextureSize(65, 64);
        this.leg2.mirror = true;
        this.setRotation(this.leg2, 0.0f, 0.0f, 0.0f);
        this.leg3 = new ModelRenderer((ModelBase)this, 0, 20);
        this.leg3.addBox(-2.0f, 0.0f, -2.0f, 4, 8, 4);
        this.leg3.setRotationPoint(-3.0f, 16.0f, -5.0f);
        this.leg3.setTextureSize(65, 64);
        this.leg3.mirror = true;
        this.setRotation(this.leg3, 0.0f, 0.0f, 0.0f);
        this.leg4 = new ModelRenderer((ModelBase)this, 0, 20);
        this.leg4.addBox(-2.0f, 0.0f, -2.0f, 4, 8, 4);
        this.leg4.setRotationPoint(3.0f, 16.0f, -5.0f);
        this.leg4.setTextureSize(65, 64);
        this.leg4.mirror = true;
        this.setRotation(this.leg4, 0.0f, 0.0f, 0.0f);
        this.FrontBody = new ModelRenderer((ModelBase)this, 0, 45);
        this.FrontBody.addBox(-4.0f, 0.0f, -4.0f, 11, 10, 9);
        this.FrontBody.setRotationPoint(-1.5f, 6.0f, -4.0f);
        this.FrontBody.setTextureSize(65, 64);
        this.FrontBody.mirror = true;
        this.setRotation(this.FrontBody, 0.0f, 0.0f, 0.0f);
        this.Nose = new ModelRenderer((ModelBase)this, 0, 36);
        this.Nose.addBox(-2.0f, -2.0f, -3.0f, 4, 3, 3);
        this.Nose.setRotationPoint(0.0f, -1.0f, -6.5f);
        this.Nose.setTextureSize(65, 64);
        this.Nose.mirror = true;
        this.setRotation(this.Nose, 0.0698132f, 0.0f, 0.0f);
        this.Hornpart1R = new ModelRenderer((ModelBase)this, 18, 36);
        this.Hornpart1R.addBox(0.0f, 0.0f, -3.0f, 1, 1, 3);
        this.Hornpart1R.setRotationPoint(-3.0f, 0.0f, 0.0f);
        this.Hornpart1R.setTextureSize(65, 64);
        this.Hornpart1R.mirror = true;
        this.setRotation(this.Hornpart1R, -0.1745329f, 0.2443461f, 0.0f);
        this.Nose.addChild(this.Hornpart1R);
        this.Nose.addChild(this.Hornpart1L);
        this.head.addChild(this.Nose);
    }

    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.head.render(f5);
        this.body.render(f5);
        this.leg1.render(f5);
        this.leg2.render(f5);
        this.leg3.render(f5);
        this.leg4.render(f5);
        this.FrontBody.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity ent) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, ent);
        this.leg1.rotateAngleX = MathHelper.cos((float)(f * 0.6662f)) * 1.4f * f1;
        this.leg2.rotateAngleX = MathHelper.cos((float)(f * 0.6662f + (float)Math.PI)) * 1.4f * f1;
        this.leg3.rotateAngleX = MathHelper.cos((float)(f * 0.6662f + (float)Math.PI)) * 1.4f * f1;
        this.leg4.rotateAngleX = MathHelper.cos((float)(f * 0.6662f)) * 1.4f * f1;
    }
}

