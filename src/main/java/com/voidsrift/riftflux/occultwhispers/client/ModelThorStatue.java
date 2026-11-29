package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelThorStatue
extends ModelBase {
    ModelRenderer PlatformOne;
    ModelRenderer PlatformTwo;
    ModelRenderer UpperTorso;
    ModelRenderer LowerTorso;
    ModelRenderer LeftThigh;
    ModelRenderer LeftForeLeg;
    ModelRenderer RightThigh;
    ModelRenderer RightForeLeg;
    ModelRenderer PlatformThree;
    ModelRenderer PlatformFour;
    ModelRenderer PlatformFive;
    ModelRenderer RightUpperArm;
    ModelRenderer RightForeArm;
    ModelRenderer LeftUpperArm;
    ModelRenderer LeftForeArm;
    ModelRenderer Head;
    ModelRenderer HammerGrip;
    ModelRenderer HammerHead;
    ModelRenderer Shape1;
    ModelRenderer Shape2;

    public ModelThorStatue() {
        this.textureWidth = 64;
        this.textureHeight = 32;
        this.PlatformOne = new ModelRenderer(this, 0, 0);
        this.PlatformOne.addBox(0.0f, 0.0f, 0.0f, 16, 2, 16);
        this.PlatformOne.setRotationPoint(-8.0f, 22.0f, -8.0f);
        this.PlatformOne.setTextureSize(64, 32);
        this.PlatformOne.mirror = true;
        this.setRotation(this.PlatformOne, 0.0f, 0.0f, 0.0f);
        this.PlatformTwo = new ModelRenderer(this, 0, 0);
        this.PlatformTwo.addBox(0.0f, 0.0f, 0.0f, 14, 2, 14);
        this.PlatformTwo.setRotationPoint(-7.0f, 20.0f, -7.0f);
        this.PlatformTwo.setTextureSize(64, 32);
        this.PlatformTwo.mirror = true;
        this.setRotation(this.PlatformTwo, 0.0f, 0.0f, 0.0f);
        this.UpperTorso = new ModelRenderer(this, 0, 0);
        this.UpperTorso.addBox(0.0f, 0.0f, 0.0f, 8, 6, 4);
        this.UpperTorso.setRotationPoint(-4.0f, -5.0f, -4.0f);
        this.UpperTorso.setTextureSize(64, 32);
        this.UpperTorso.mirror = true;
        this.setRotation(this.UpperTorso, 0.1047198f, -0.2268928f, 0.0f);
        this.LowerTorso = new ModelRenderer(this, 0, 0);
        this.LowerTorso.addBox(0.0f, 0.0f, 0.0f, 6, 6, 4);
        this.LowerTorso.setRotationPoint(-3.0f, 1.0f, -3.0f);
        this.LowerTorso.setTextureSize(64, 32);
        this.LowerTorso.mirror = true;
        this.setRotation(this.LowerTorso, -0.0349066f, -0.2443461f, 0.0f);
        this.LeftThigh = new ModelRenderer(this, 0, 0);
        this.LeftThigh.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.LeftThigh.setRotationPoint(-3.0f, 8.0f, -2.0f);
        this.LeftThigh.setTextureSize(64, 32);
        this.LeftThigh.mirror = true;
        this.setRotation(this.LeftThigh, 0.6108652f, -0.4537856f, 0.0f);
        this.LeftForeLeg = new ModelRenderer(this, 0, 0);
        this.LeftForeLeg.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.LeftForeLeg.setRotationPoint(-4.4f, 12.5f, 1.0f);
        this.LeftForeLeg.setTextureSize(64, 32);
        this.LeftForeLeg.mirror = true;
        this.setRotation(this.LeftForeLeg, 0.0872665f, -0.4537856f, 0.0f);
        this.RightThigh = new ModelRenderer(this, 0, 0);
        this.RightThigh.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.RightThigh.setRotationPoint(0.0f, 7.1f, -2.0f);
        this.RightThigh.setTextureSize(64, 32);
        this.RightThigh.mirror = true;
        this.setRotation(this.RightThigh, -0.1047198f, -0.1396263f, 0.0f);
        this.RightForeLeg = new ModelRenderer(this, 0, 0);
        this.RightForeLeg.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.RightForeLeg.setRotationPoint(0.0f, 13.0f, -2.6f);
        this.RightForeLeg.setTextureSize(64, 32);
        this.RightForeLeg.mirror = true;
        this.setRotation(this.RightForeLeg, -0.2443461f, -0.1396263f, 0.0f);
        this.PlatformThree = new ModelRenderer(this, 0, 0);
        this.PlatformThree.addBox(0.0f, 0.0f, 0.0f, 5, 1, 5);
        this.PlatformThree.setRotationPoint(-6.0f, 19.0f, 1.0f);
        this.PlatformThree.setTextureSize(64, 32);
        this.PlatformThree.mirror = true;
        this.setRotation(this.PlatformThree, 0.0f, 0.0f, 0.0f);
        this.PlatformFour = new ModelRenderer(this, 0, 0);
        this.PlatformFour.addBox(0.0f, 0.0f, 0.0f, 4, 1, 4);
        this.PlatformFour.setRotationPoint(-5.5f, 18.0f, 1.5f);
        this.PlatformFour.setTextureSize(64, 32);
        this.PlatformFour.mirror = true;
        this.setRotation(this.PlatformFour, 0.0f, 0.0f, 0.0f);
        this.PlatformFive = new ModelRenderer(this, 0, 0);
        this.PlatformFive.addBox(0.0f, 0.0f, 0.0f, 5, 1, 5);
        this.PlatformFive.setRotationPoint(-1.0f, 19.0f, -5.0f);
        this.PlatformFive.setTextureSize(64, 32);
        this.PlatformFive.mirror = true;
        this.setRotation(this.PlatformFive, 0.0f, 0.0f, 0.0f);
        this.RightUpperArm = new ModelRenderer(this, 0, 0);
        this.RightUpperArm.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.RightUpperArm.setRotationPoint(3.0f, -4.0f, 1.5f);
        this.RightUpperArm.setTextureSize(64, 32);
        this.RightUpperArm.mirror = true;
        this.setRotation(this.RightUpperArm, 3.141593f, 0.0f, 0.5585054f);
        this.RightForeArm = new ModelRenderer(this, 0, 0);
        this.RightForeArm.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.RightForeArm.setRotationPoint(9.0f, -9.0f, -1.4f);
        this.RightForeArm.setTextureSize(64, 32);
        this.RightForeArm.mirror = true;
        this.setRotation(this.RightForeArm, 0.0f, 0.0f, 3.089233f);
        this.LeftUpperArm = new ModelRenderer(this, 0, 0);
        this.LeftUpperArm.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.LeftUpperArm.setRotationPoint(-6.6f, -4.3f, -4.0f);
        this.LeftUpperArm.setTextureSize(64, 32);
        this.LeftUpperArm.mirror = true;
        this.setRotation(this.LeftUpperArm, 0.0f, -0.3665191f, 0.296706f);
        this.LeftForeArm = new ModelRenderer(this, 0, 0);
        this.LeftForeArm.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.LeftForeArm.setRotationPoint(-8.3f, 2.0f, -4.7f);
        this.LeftForeArm.setTextureSize(64, 32);
        this.LeftForeArm.mirror = true;
        this.setRotation(this.LeftForeArm, 0.0f, -0.3665191f, 0.0f);
        this.Head = new ModelRenderer(this, 0, 0);
        this.Head.addBox(0.0f, 0.0f, 0.0f, 5, 5, 5);
        this.Head.setRotationPoint(-2.5f, -9.8f, -5.0f);
        this.Head.setTextureSize(64, 32);
        this.Head.mirror = true;
        this.setRotation(this.Head, 0.1570796f, -0.2268928f, 0.0f);
        this.HammerGrip = new ModelRenderer(this, 0, 0);
        this.HammerGrip.addBox(0.0f, 0.0f, 0.0f, 1, 7, 1);
        this.HammerGrip.setRotationPoint(3.0f, -14.0f, 0.0f);
        this.HammerGrip.setTextureSize(64, 32);
        this.HammerGrip.mirror = true;
        this.setRotation(this.HammerGrip, 0.0f, 0.0f, -1.328619f);
        this.HammerHead = new ModelRenderer(this, 0, 0);
        this.HammerHead.addBox(0.0f, 0.0f, 0.0f, 3, 5, 3);
        this.HammerHead.setRotationPoint(1.0f, -17.7f, -1.0f);
        this.HammerHead.setTextureSize(64, 32);
        this.HammerHead.mirror = true;
        this.setRotation(this.HammerHead, 0.0f, 0.0f, 0.2443461f);
        this.Shape1 = new ModelRenderer(this, 0, 0);
        this.Shape1.addBox(0.0f, 0.0f, 0.0f, 8, 11, 1);
        this.Shape1.setRotationPoint(-4.0f, -5.0f, -4.4f);
        this.Shape1.setTextureSize(64, 32);
        this.Shape1.mirror = true;
        this.setRotation(this.Shape1, -0.1745329f, -0.2268928f, 0.0f);
        this.Shape2 = new ModelRenderer(this, 0, 0);
        this.Shape2.addBox(0.0f, 0.0f, 0.0f, 8, 11, 1);
        this.Shape2.setRotationPoint(-3.7f, 6.0f, -6.0f);
        this.Shape2.setTextureSize(64, 32);
        this.Shape2.mirror = true;
        this.setRotation(this.Shape2, -0.2792527f, -0.2268928f, 0.0f);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5);
        this.PlatformOne.render(f5);
        this.PlatformTwo.render(f5);
        this.UpperTorso.render(f5);
        this.LowerTorso.render(f5);
        this.LeftThigh.render(f5);
        this.LeftForeLeg.render(f5);
        this.RightThigh.render(f5);
        this.RightForeLeg.render(f5);
        this.PlatformThree.render(f5);
        this.PlatformFour.render(f5);
        this.PlatformFive.render(f5);
        this.RightUpperArm.render(f5);
        this.RightForeArm.render(f5);
        this.LeftUpperArm.render(f5);
        this.LeftForeArm.render(f5);
        this.Head.render(f5);
        this.HammerGrip.render(f5);
        this.HammerHead.render(f5);
        this.Shape1.render(f5);
        this.Shape2.render(f5);
    }

    public void renderModel(float f5) {
        this.PlatformOne.render(f5);
        this.PlatformTwo.render(f5);
        this.UpperTorso.render(f5);
        this.LowerTorso.render(f5);
        this.LeftThigh.render(f5);
        this.LeftForeLeg.render(f5);
        this.RightThigh.render(f5);
        this.RightForeLeg.render(f5);
        this.PlatformThree.render(f5);
        this.PlatformFour.render(f5);
        this.PlatformFive.render(f5);
        this.RightUpperArm.render(f5);
        this.RightForeArm.render(f5);
        this.LeftUpperArm.render(f5);
        this.LeftForeArm.render(f5);
        this.Head.render(f5);
        this.HammerGrip.render(f5);
        this.HammerHead.render(f5);
        this.Shape1.render(f5);
        this.Shape2.render(f5);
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

