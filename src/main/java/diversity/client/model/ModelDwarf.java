/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.MathHelper
 */
package diversity.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelDwarf
extends ModelBase {
    ModelRenderer Head;
    ModelRenderer Body;
    ModelRenderer LegLeft;
    ModelRenderer LegRight;
    ModelRenderer ArmLeftShoulder;
    ModelRenderer ArmLeftHand;
    ModelRenderer ArmRightHand;
    ModelRenderer Nose;
    ModelRenderer Skirt;
    ModelRenderer Beard1;
    ModelRenderer Beard2;
    ModelRenderer Helmet;
    public ModelRenderer ArmRightHandC;
    ModelRenderer ArmLeftHandC;
    ModelRenderer Cape;
    ModelRenderer HelmLight;

    public ModelDwarf() {
        this.textureWidth = 64;
        this.textureHeight = 128;
        this.Head = new ModelRenderer((ModelBase)this, 0, 0);
        this.Head.addBox(-4.0f, -9.0f, -4.0f, 8, 10, 8);
        this.Head.setRotationPoint(0.0f, 7.0f, -1.0f);
        this.Head.setTextureSize(64, 128);
        this.Head.mirror = true;
        this.setRotation(this.Head, 0.0f, 0.0f, 0.0f);
        this.Body = new ModelRenderer((ModelBase)this, 0, 39);
        this.Body.addBox(-5.0f, 0.0f, -4.0f, 8, 10, 6);
        this.Body.setRotationPoint(1.0f, 8.0f, 0.0f);
        this.Body.setTextureSize(64, 128);
        this.Body.mirror = true;
        this.setRotation(this.Body, 0.0f, 0.0f, 0.0f);
        this.LegLeft = new ModelRenderer((ModelBase)this, 0, 22);
        this.LegLeft.addBox(-2.1f, 0.0f, -2.0f, 4, 7, 4);
        this.LegLeft.setRotationPoint(2.0f, 17.0f, -1.0f);
        this.LegLeft.setTextureSize(64, 128);
        this.LegLeft.mirror = true;
        this.setRotation(this.LegLeft, 0.0f, 0.0f, 0.0f);
        this.LegRight = new ModelRenderer((ModelBase)this, 0, 22);
        this.LegRight.addBox(-1.9f, 0.0f, -2.0f, 4, 7, 4);
        this.LegRight.setRotationPoint(-2.0f, 17.0f, -1.0f);
        this.LegRight.setTextureSize(64, 128);
        this.LegRight.mirror = true;
        this.setRotation(this.LegRight, 0.0f, 0.0f, 0.0f);
        this.ArmLeftShoulder = new ModelRenderer((ModelBase)this, 40, 38);
        this.ArmLeftShoulder.addBox(-4.0f, 0.1f, -0.3f, 8, 4, 4);
        this.ArmLeftShoulder.setRotationPoint(0.0f, 15.0f, -5.0f);
        this.ArmLeftShoulder.setTextureSize(64, 128);
        this.ArmLeftShoulder.mirror = true;
        this.setRotation(this.ArmLeftShoulder, 2.356194f, 0.0f, 0.0f);
        this.ArmLeftHand = new ModelRenderer((ModelBase)this, 44, 22);
        this.ArmLeftHand.addBox(2.0f, -7.0f, 1.0f, 4, 6, 4);
        this.ArmLeftHand.setRotationPoint(2.0f, 11.0f, 1.0f);
        this.ArmLeftHand.setTextureSize(64, 128);
        this.ArmLeftHand.mirror = true;
        this.setRotation(this.ArmLeftHand, 2.356194f, 0.0f, 0.0f);
        this.ArmRightHand = new ModelRenderer((ModelBase)this, 44, 22);
        this.ArmRightHand.addBox(-6.0f, -7.0f, 1.0f, 4, 6, 4);
        this.ArmRightHand.setRotationPoint(-2.0f, 11.0f, 1.0f);
        this.ArmRightHand.setTextureSize(64, 128);
        this.ArmRightHand.mirror = true;
        this.setRotation(this.ArmRightHand, 2.356194f, 0.0f, 0.0f);
        this.Nose = new ModelRenderer((ModelBase)this, 24, 0);
        this.Nose.addBox(-1.0f, -2.0f, -7.0f, 2, 4, 2);
        this.Nose.setRotationPoint(0.0f, 7.0f, 0.0f);
        this.Nose.setTextureSize(64, 128);
        this.Nose.mirror = true;
        this.setRotation(this.Nose, 0.0f, 0.0f, 0.0f);
        this.Skirt = new ModelRenderer((ModelBase)this, 32, 4);
        this.Skirt.addBox(-5.5f, 8.0f, -4.5f, 9, 6, 7);
        this.Skirt.setRotationPoint(1.0f, 7.0f, 0.0f);
        this.Skirt.setTextureSize(64, 128);
        this.Skirt.mirror = true;
        this.setRotation(this.Skirt, 0.0f, 0.0f, 0.0f);
        this.Beard1 = new ModelRenderer((ModelBase)this, 28, 46);
        this.Beard1.addBox(-4.5f, -4.0f, -4.5f, 9, 18, 9);
        this.Beard1.setRotationPoint(0.0f, 7.0f, -1.0f);
        this.Beard1.setTextureSize(64, 128);
        this.Beard1.mirror = true;
        this.setRotation(this.Beard1, 0.0f, 0.0f, 0.0f);
        this.Beard2 = new ModelRenderer((ModelBase)this, 42, 75);
        this.Beard2.addBox(-5.0f, -5.0f, -5.0f, 10, 18, 1);
        this.Beard2.setRotationPoint(0.0f, 8.0f, -1.0f);
        this.Beard2.setTextureSize(64, 128);
        this.Beard2.mirror = true;
        this.setRotation(this.Beard2, 0.0f, 0.0f, 0.0f);
        this.Helmet = new ModelRenderer((ModelBase)this, 2, 75);
        this.Helmet.addBox(-4.5f, -9.5f, -4.5f, 9, 5, 9);
        this.Helmet.setRotationPoint(0.0f, 7.0f, -1.0f);
        this.Helmet.setTextureSize(64, 128);
        this.Helmet.mirror = true;
        this.setRotation(this.Helmet, 0.0f, 0.0f, 0.0f);
        this.ArmRightHandC = new ModelRenderer((ModelBase)this, 22, 22);
        this.ArmRightHandC.addBox(-4.0f, -1.0f, -2.0f, 4, 10, 4);
        this.ArmRightHandC.setRotationPoint(-4.0f, 9.0f, -1.0f);
        this.ArmRightHandC.setTextureSize(64, 128);
        this.ArmRightHandC.mirror = true;
        this.setRotation(this.ArmRightHandC, 0.0f, 0.0f, 0.0f);
        this.ArmLeftHandC = new ModelRenderer((ModelBase)this, 22, 22);
        this.ArmLeftHandC.addBox(0.0f, -1.0f, -2.0f, 4, 10, 4);
        this.ArmLeftHandC.setRotationPoint(4.0f, 9.0f, -1.0f);
        this.ArmLeftHandC.setTextureSize(64, 128);
        this.ArmLeftHandC.mirror = true;
        this.setRotation(this.ArmLeftHandC, 0.0f, 0.0f, 0.0f);
        this.Cape = new ModelRenderer((ModelBase)this, 0, 98);
        this.Cape.addBox(-8.5f, -1.0f, -7.0f, 17, 14, 8);
        this.Cape.setRotationPoint(0.0f, 8.0f, 3.0f);
        this.Cape.setTextureSize(64, 128);
        this.Cape.mirror = true;
        this.setRotation(this.Cape, 0.0f, 0.0f, 0.0f);
        this.HelmLight = new ModelRenderer((ModelBase)this, 2, 71);
        this.HelmLight.addBox(-1.5f, -8.5f, -5.6f, 3, 2, 1);
        this.HelmLight.setRotationPoint(0.0f, 7.0f, -1.0f);
        this.HelmLight.setTextureSize(64, 128);
        this.HelmLight.mirror = true;
        this.setRotation(this.HelmLight, 0.0f, 0.0f, 0.0f);
    }

    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.Head.render(f5);
        this.Body.render(f5);
        this.LegLeft.render(f5);
        this.LegRight.render(f5);
        this.ArmLeftShoulder.render(f5);
        this.ArmLeftHand.render(f5);
        this.ArmRightHand.render(f5);
        this.Nose.render(f5);
        this.Skirt.render(f5);
        this.Beard1.render(f5);
        this.Beard2.render(f5);
        this.Helmet.render(f5);
        this.ArmRightHandC.render(f5);
        this.ArmLeftHandC.render(f5);
        this.Cape.render(f5);
        this.HelmLight.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.Head.rotateAngleY = f4 / 57.295776f;
        this.Head.rotateAngleX = f5 / 57.295776f;
        this.Beard2.rotateAngleY = this.HelmLight.rotateAngleY = this.Head.rotateAngleY;
        this.Beard1.rotateAngleY = this.HelmLight.rotateAngleY;
        this.Helmet.rotateAngleY = this.HelmLight.rotateAngleY;
        this.Nose.rotateAngleY = this.HelmLight.rotateAngleY;
        this.Beard2.rotateAngleX = this.HelmLight.rotateAngleX = this.Head.rotateAngleX;
        this.Beard1.rotateAngleX = this.HelmLight.rotateAngleX;
        this.Helmet.rotateAngleX = this.HelmLight.rotateAngleX;
        this.Nose.rotateAngleX = this.HelmLight.rotateAngleX;
        this.ArmRightHandC.rotateAngleX = MathHelper.cos((float)(f * 0.6662f * 2.0f + 0.0f)) * 0.6f * f1;
        this.ArmLeftHandC.rotateAngleX = -MathHelper.cos((float)(f * 0.6662f * 2.0f + 0.0f)) * 0.6f * f1;
        this.LegRight.rotateAngleX = MathHelper.cos((float)(f * 0.6662f * 2.0f + 0.0f)) * 0.6f * f1;
        this.LegLeft.rotateAngleX = -MathHelper.cos((float)(f * 0.6662f * 2.0f + 0.0f)) * 0.6f * f1;
    }
}

