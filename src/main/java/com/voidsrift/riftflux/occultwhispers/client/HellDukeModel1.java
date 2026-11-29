package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

final class HellDukeModel1
extends ModelBase {
    ModelRenderer RightForeleg;
    ModelRenderer LeftForeleg;
    ModelRenderer RightThigh;
    ModelRenderer LeftThigh;
    ModelRenderer LowerTorso;
    ModelRenderer UpperTorso;
    ModelRenderer RightBicep;
    ModelRenderer LeftBicep;
    ModelRenderer RightForearm;
    ModelRenderer LeftForearm;
    ModelRenderer Head;
    ModelRenderer Nose;
    ModelRenderer RightEar;
    ModelRenderer LeftEar;
    ModelRenderer RightHornOne;
    ModelRenderer LeftHornOne;
    ModelRenderer RightHornTwo;
    ModelRenderer LeftHornTwo;

    public HellDukeModel1() {
        this.textureWidth = 128;
        this.textureHeight = 128;
        this.RightForeleg = new ModelRenderer(this, 0, 30);
        this.RightForeleg.addBox(-2.0f, 10.0f, -3.0f, 4, 10, 4);
        this.RightForeleg.setRotationPoint(0.0f, 0.0f, 0.3f);
        this.RightForeleg.setTextureSize(128, 128);
        this.RightForeleg.mirror = true;
        this.setRotation(this.RightForeleg, 0.0523599f, 0.0f, 0.0698132f);
        this.LeftForeleg = new ModelRenderer(this, 16, 30);
        this.LeftForeleg.addBox(-2.0f, 10.0f, -3.0f, 4, 10, 4);
        this.LeftForeleg.setRotationPoint(0.0f, 0.0f, 0.3f);
        this.LeftForeleg.setTextureSize(128, 128);
        this.LeftForeleg.mirror = true;
        this.setRotation(this.LeftForeleg, 0.0523599f, 0.0f, -0.0698132f);
        this.RightThigh = new ModelRenderer(this, 0, 16);
        this.RightThigh.addBox(-2.0f, 0.0f, -2.0f, 4, 10, 4);
        this.RightThigh.setRotationPoint(-3.2f, 4.0f, 0.5f);
        this.RightThigh.setTextureSize(128, 128);
        this.RightThigh.mirror = true;
        this.setRotation(this.RightThigh, -0.0523599f, 0.0f, 0.0698132f);
        this.LeftThigh = new ModelRenderer(this, 16, 16);
        this.LeftThigh.addBox(-2.0f, 0.0f, -2.0f, 4, 10, 4);
        this.LeftThigh.setRotationPoint(3.2f, 4.0f, 0.5f);
        this.LeftThigh.setTextureSize(128, 128);
        this.LeftThigh.mirror = true;
        this.setRotation(this.LeftThigh, -0.0523599f, 0.0f, -0.0698132f);
        this.LowerTorso = new ModelRenderer(this, 36, 0);
        this.LowerTorso.addBox(-4.5f, 0.0f, -3.3f, 9, 10, 5);
        this.LowerTorso.setRotationPoint(0.0f, -5.0f, 0.0f);
        this.LowerTorso.setTextureSize(128, 128);
        this.LowerTorso.mirror = true;
        this.setRotation(this.LowerTorso, 0.122173f, 0.0f, 0.0f);
        this.UpperTorso = new ModelRenderer(this, 0, 0);
        this.UpperTorso.addBox(-6.0f, -8.0f, -3.0f, 12, 8, 6);
        this.UpperTorso.setRotationPoint(0.0f, -4.0f, -0.7f);
        this.UpperTorso.setTextureSize(128, 128);
        this.UpperTorso.mirror = true;
        this.setRotation(this.UpperTorso, 0.2443461f, 0.0f, 0.0f);
        this.RightBicep = new ModelRenderer(this, 0, 45);
        this.RightBicep.addBox(-4.0f, -1.0f, -2.0f, 4, 11, 4);
        this.RightBicep.setRotationPoint(-6.0f, -10.0f, -2.0f);
        this.RightBicep.setTextureSize(128, 128);
        this.RightBicep.mirror = true;
        this.setRotation(this.RightBicep, 0.1396263f, 0.0f, 0.1396263f);
        this.LeftBicep = new ModelRenderer(this, 16, 45);
        this.LeftBicep.addBox(0.0f, -1.0f, -2.0f, 4, 11, 4);
        this.LeftBicep.setRotationPoint(6.0f, -10.0f, -2.0f);
        this.LeftBicep.setTextureSize(128, 128);
        this.LeftBicep.mirror = true;
        this.setRotation(this.LeftBicep, 0.1396263f, 0.0f, -0.1396263f);
        this.RightForearm = new ModelRenderer(this, 0, 60);
        this.RightForearm.addBox(-4.0f, 9.0f, 0.5f, 4, 11, 4);
        this.RightForearm.setRotationPoint(0.1f, 0.0f, -1.0f);
        this.RightForearm.setTextureSize(128, 128);
        this.RightForearm.mirror = true;
        this.setRotation(this.RightForearm, -0.1396263f, 0.0f, 0.1396263f);
        this.LeftForearm = new ModelRenderer(this, 16, 60);
        this.LeftForearm.addBox(0.0f, 9.0f, 0.5f, 4, 11, 4);
        this.LeftForearm.setRotationPoint(-0.1f, 0.0f, -1.0f);
        this.LeftForearm.setTextureSize(128, 128);
        this.LeftForearm.mirror = true;
        this.setRotation(this.LeftForearm, -0.1396263f, 0.0f, -0.1396263f);
        this.Head = new ModelRenderer(this, 33, 16);
        this.Head.addBox(-2.0f, -6.0f, -2.5f, 4, 6, 5);
        this.Head.setRotationPoint(0.0f, -11.5f, -3.0f);
        this.Head.setTextureSize(128, 128);
        this.Head.mirror = true;
        this.setRotation(this.Head, 0.2617994f, 0.0f, 0.0f);
        this.Nose = new ModelRenderer(this, 33, 27);
        this.Nose.addBox(-2.0f, -5.0f, -5.0f, 4, 4, 4);
        this.Nose.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Nose.setTextureSize(128, 128);
        this.Nose.mirror = true;
        this.setRotation(this.Nose, 0.3712389f, 0.0f, 0.0f);
        this.RightEar = new ModelRenderer(this, 33, 35);
        this.RightEar.addBox(-4.0f, -4.0f, 0.0f, 1, 2, 1);
        this.RightEar.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RightEar.setTextureSize(128, 128);
        this.RightEar.mirror = true;
        this.setRotation(this.RightEar, 0.2617994f, 0.0f, 0.3141593f);
        this.LeftEar = new ModelRenderer(this, 33, 35);
        this.LeftEar.addBox(3.0f, -4.0f, 0.0f, 1, 2, 1);
        this.LeftEar.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.LeftEar.setTextureSize(128, 128);
        this.LeftEar.mirror = true;
        this.setRotation(this.LeftEar, 0.2617994f, 0.0f, -0.3141593f);
        this.RightHornOne = new ModelRenderer(this, 45, 35);
        this.RightHornOne.addBox(-0.5f, -9.0f, -0.7f, 1, 3, 1);
        this.RightHornOne.setRotationPoint(0.0f, -1.0f, 1.0f);
        this.RightHornOne.setTextureSize(128, 128);
        this.RightHornOne.mirror = true;
        this.setRotation(this.RightHornOne, 0.5934119f, 0.4014257f, 0.0f);
        this.LeftHornOne = new ModelRenderer(this, 45, 35);
        this.LeftHornOne.addBox(-0.5f, -9.0f, -0.6f, 1, 3, 1);
        this.LeftHornOne.setRotationPoint(0.0f, -1.0f, 1.0f);
        this.LeftHornOne.setTextureSize(128, 128);
        this.LeftHornOne.mirror = true;
        this.setRotation(this.LeftHornOne, 0.6108652f, -0.4014257f, 0.0f);
        this.RightHornTwo = new ModelRenderer(this, 45, 35);
        this.RightHornTwo.addBox(-0.5f, -11.0f, -2.2f, 1, 3, 1);
        this.RightHornTwo.setRotationPoint(0.0f, -1.0f, 1.0f);
        this.RightHornTwo.setTextureSize(128, 128);
        this.RightHornTwo.mirror = true;
        this.setRotation(this.RightHornTwo, 0.4014257f, 0.4014257f, 0.0f);
        this.LeftHornTwo = new ModelRenderer(this, 45, 35);
        this.LeftHornTwo.addBox(-0.5f, -11.0f, -2.2f, 1, 3, 1);
        this.LeftHornTwo.setRotationPoint(0.0f, -1.0f, 1.0f);
        this.LeftHornTwo.setTextureSize(128, 128);
        this.LeftHornTwo.mirror = true;
        this.setRotation(this.LeftHornTwo, 0.4014257f, -0.4014257f, 0.0f);
        this.Head.addChild(this.Nose);
        this.Head.addChild(this.RightEar);
        this.Head.addChild(this.LeftEar);
        this.Head.addChild(this.RightHornOne);
        this.Head.addChild(this.RightHornTwo);
        this.Head.addChild(this.LeftHornOne);
        this.Head.addChild(this.LeftHornTwo);
        this.RightBicep.addChild(this.RightForearm);
        this.LeftBicep.addChild(this.LeftForearm);
        this.RightThigh.addChild(this.RightForeleg);
        this.LeftThigh.addChild(this.LeftForeleg);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5);
        this.RightThigh.render(f5);
        this.LeftThigh.render(f5);
        this.LowerTorso.render(f5);
        this.UpperTorso.render(f5);
        this.RightBicep.render(f5);
        this.LeftBicep.render(f5);
        this.Head.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, null);
        this.Head.rotateAngleY = f3 / 57.295776f;
        this.Head.rotateAngleX = f4 / 57.295776f;
        this.RightBicep.rotateAngleX = MathHelper.cos(f * 0.3331f + (float)Math.PI) * 2.0f * f1 * 0.5f;
        this.LeftBicep.rotateAngleX = MathHelper.cos(f * 0.3331f) * 2.0f * f1 * 0.5f;
        this.RightForearm.rotateAngleZ = 0.0f;
        this.LeftForearm.rotateAngleZ = 0.0f;
        this.LeftForeleg.rotateAngleZ = 0.0f;
        this.RightForeleg.rotateAngleZ = 0.0f;
        this.RightThigh.rotateAngleX = MathHelper.cos(f * 0.3331f) * 1.4f * f1;
        this.LeftThigh.rotateAngleX = MathHelper.cos(f * 0.3331f + (float)Math.PI) * 1.4f * f1;
        this.RightThigh.rotateAngleY = 0.0f;
        this.LeftThigh.rotateAngleY = 0.0f;
    }
}

