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

public class ModelBull
extends ModelBase {
    ModelRenderer Nose;
    ModelRenderer head;
    ModelRenderer body;
    ModelRenderer leg1;
    ModelRenderer leg2;
    ModelRenderer leg3;
    ModelRenderer leg4;
    ModelRenderer HornR1;
    ModelRenderer HornR2;
    ModelRenderer HornR3;
    ModelRenderer HornL1;
    ModelRenderer HornL2;
    ModelRenderer HornL3;
    ModelRenderer BullBody;

    public ModelBull() {
        this.textureWidth = 65;
        this.textureHeight = 64;
        this.Nose = new ModelRenderer((ModelBase)this, 39, 0);
        this.Nose.addBox(0.0f, 0.0f, 0.0f, 6, 4, 2);
        this.Nose.setRotationPoint(-3.0f, -1.0f, -8.0f);
        this.Nose.setTextureSize(65, 64);
        this.Nose.mirror = true;
        this.setRotation(this.Nose, 0.0f, 0.0f, 0.0f);
        this.head = new ModelRenderer((ModelBase)this, 0, 0);
        this.head.addBox(-4.0f, -4.0f, -7.0f, 8, 8, 7);
        this.head.setRotationPoint(0.0f, 3.0f, -7.0f);
        this.head.setTextureSize(65, 64);
        this.head.mirror = true;
        this.setRotation(this.head, 0.2094395f, 0.0f, 0.0f);
        this.body = new ModelRenderer((ModelBase)this, 20, 12);
        this.body.addBox(-6.0f, -6.0f, -7.0f, 12, 10, 10);
        this.body.setRotationPoint(0.0f, 6.0f, 7.0f);
        this.body.setTextureSize(65, 64);
        this.body.mirror = true;
        this.setRotation(this.body, 1.343904f, 0.0f, 0.0f);
        this.leg1 = new ModelRenderer((ModelBase)this, 0, 16);
        this.leg1.addBox(-2.9f, 0.0f, -2.0f, 4, 12, 4);
        this.leg1.setRotationPoint(-3.0f, 12.0f, 7.0f);
        this.leg1.setTextureSize(65, 64);
        this.leg1.mirror = true;
        this.setRotation(this.leg1, 0.0f, 0.0f, 0.0f);
        this.leg2 = new ModelRenderer((ModelBase)this, 0, 16);
        this.leg2.addBox(-1.1f, 0.0f, -2.0f, 4, 12, 4);
        this.leg2.setRotationPoint(3.0f, 12.0f, 7.0f);
        this.leg2.setTextureSize(65, 64);
        this.leg2.mirror = true;
        this.setRotation(this.leg2, 0.0f, 0.0f, 0.0f);
        this.leg3 = new ModelRenderer((ModelBase)this, 0, 16);
        this.leg3.addBox(-3.0f, 0.0f, -3.0f, 4, 12, 4);
        this.leg3.setRotationPoint(-3.0f, 12.0f, -5.0f);
        this.leg3.setTextureSize(65, 64);
        this.leg3.mirror = true;
        this.setRotation(this.leg3, 0.0f, 0.0f, 0.0f);
        this.leg4 = new ModelRenderer((ModelBase)this, 0, 16);
        this.leg4.addBox(-1.0f, 0.0f, -3.0f, 4, 12, 4);
        this.leg4.setRotationPoint(3.0f, 12.0f, -5.0f);
        this.leg4.setTextureSize(65, 64);
        this.leg4.mirror = true;
        this.setRotation(this.leg4, 0.0f, 0.0f, 0.0f);
        this.HornR1 = new ModelRenderer((ModelBase)this, 23, 0);
        this.HornR1.addBox(-1.0f, -1.0f, -1.0f, 2, 2, 2);
        this.HornR1.setRotationPoint(-3.5f, -3.5f, -2.0f);
        this.HornR1.setTextureSize(65, 64);
        this.HornR1.mirror = true;
        this.setRotation(this.HornR1, 0.0f, 0.0f, 0.0f);
        this.HornR2 = new ModelRenderer((ModelBase)this, 31, 0);
        this.HornR2.addBox(-1.5f, -3.0f, -0.5f, 1, 3, 1);
        this.HornR2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.HornR2.setTextureSize(65, 64);
        this.HornR2.mirror = true;
        this.setRotation(this.HornR2, 0.0f, 0.0f, -0.4363323f);
        this.HornR3 = new ModelRenderer((ModelBase)this, 35, 0);
        this.HornR3.addBox(-2.7f, -3.9f, 0.3f, 1, 2, 1);
        this.HornR3.setRotationPoint(-0.0f, 0.0f, 0.0f);
        this.HornR3.setTextureSize(65, 64);
        this.HornR3.mirror = true;
        this.setRotation(this.HornR3, 0.3665191f, 0.0f, 0.0f);
        this.HornL1 = new ModelRenderer((ModelBase)this, 23, 0);
        this.HornL1.addBox(-1.0f, -1.0f, -1.0f, 2, 2, 2);
        this.HornL1.setRotationPoint(3.5f, -3.5f, -2.0f);
        this.HornL1.setTextureSize(65, 64);
        this.HornL1.mirror = true;
        this.setRotation(this.HornL1, 0.0f, 0.0f, 0.0f);
        this.HornL2 = new ModelRenderer((ModelBase)this, 31, 0);
        this.HornL2.addBox(0.5f, -3.0f, -0.5f, 1, 3, 1);
        this.HornL2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.HornL2.setTextureSize(65, 64);
        this.HornL2.mirror = true;
        this.setRotation(this.HornL2, 0.0f, 0.0f, 0.4363323f);
        this.HornL3 = new ModelRenderer((ModelBase)this, 35, 0);
        this.HornL3.addBox(1.7f, -3.9f, 0.3f, 1, 2, 1);
        this.HornL3.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.HornL3.setTextureSize(65, 64);
        this.HornL3.mirror = true;
        this.setRotation(this.HornL3, 0.3665191f, 0.0f, 0.0f);
        this.BullBody = new ModelRenderer((ModelBase)this, 0, 32);
        this.BullBody.addBox(-6.0f, -5.0f, -3.0f, 13, 11, 10);
        this.BullBody.setRotationPoint(-0.5f, 6.0f, -5.0f);
        this.BullBody.setTextureSize(65, 64);
        this.BullBody.mirror = true;
        this.setRotation(this.BullBody, 0.0f, 0.0f, 0.0f);
        this.HornR1.addChild(this.HornR2);
        this.HornR1.addChild(this.HornR3);
        this.HornL1.addChild(this.HornL2);
        this.HornL1.addChild(this.HornL3);
        this.head.addChild(this.HornR1);
        this.head.addChild(this.HornL1);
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
        this.BullBody.render(f5);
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

