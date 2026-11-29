package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelPoseidonStatue
extends ModelBase {
    ModelRenderer PosStatuePlatformOne;
    ModelRenderer PosStatuePlatformTwo;
    ModelRenderer UpperTorso;
    ModelRenderer LeftThigh;
    ModelRenderer RightThigh;
    ModelRenderer LowerTorso;
    ModelRenderer RightForeLeg;
    ModelRenderer LeftForeLeg;
    ModelRenderer PosStatuePlatformThree;
    ModelRenderer Head;
    ModelRenderer LeftUpperArm;
    ModelRenderer LeftLowerArm;
    ModelRenderer RightUpperArm;
    ModelRenderer RightLowerArm;
    ModelRenderer TridentGrip;
    ModelRenderer TridentProngHolder;
    ModelRenderer TridentProngTwo;
    ModelRenderer TridentProngOne;

    public ModelPoseidonStatue() {
        this.textureWidth = 64;
        this.textureHeight = 32;
        this.PosStatuePlatformOne = new ModelRenderer(this, 0, 0);
        this.PosStatuePlatformOne.addBox(0.0f, 0.0f, 0.0f, 16, 2, 16);
        this.PosStatuePlatformOne.setRotationPoint(-8.0f, 22.0f, -8.0f);
        this.PosStatuePlatformOne.setTextureSize(64, 32);
        this.PosStatuePlatformOne.mirror = true;
        this.setRotation(this.PosStatuePlatformOne, 0.0f, 0.0f, 0.0f);
        this.PosStatuePlatformTwo = new ModelRenderer(this, 0, 0);
        this.PosStatuePlatformTwo.addBox(0.0f, 0.0f, 0.0f, 14, 2, 14);
        this.PosStatuePlatformTwo.setRotationPoint(-7.0f, 20.0f, -7.0f);
        this.PosStatuePlatformTwo.setTextureSize(64, 32);
        this.PosStatuePlatformTwo.mirror = true;
        this.setRotation(this.PosStatuePlatformTwo, 0.0f, 0.0f, 0.0f);
        this.UpperTorso = new ModelRenderer(this, 0, 0);
        this.UpperTorso.addBox(0.0f, 0.0f, 0.0f, 8, 6, 4);
        this.UpperTorso.setRotationPoint(-4.0f, -3.0f, 0.4f);
        this.UpperTorso.setTextureSize(64, 32);
        this.UpperTorso.mirror = true;
        this.setRotation(this.UpperTorso, -0.1745329f, -0.1919862f, 0.0f);
        this.LeftThigh = new ModelRenderer(this, 0, 0);
        this.LeftThigh.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.LeftThigh.setRotationPoint(0.5f, 8.0f, 0.0f);
        this.LeftThigh.setTextureSize(64, 32);
        this.LeftThigh.mirror = true;
        this.setRotation(this.LeftThigh, 0.0f, -0.2792527f, 0.0f);
        this.RightThigh = new ModelRenderer(this, 0, 0);
        this.RightThigh.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.RightThigh.setRotationPoint(-4.0f, 7.6f, 0.0f);
        this.RightThigh.setTextureSize(64, 32);
        this.RightThigh.mirror = true;
        this.setRotation(this.RightThigh, -0.4886922f, 0.1396263f, 0.0f);
        this.LowerTorso = new ModelRenderer(this, 0, 0);
        this.LowerTorso.addBox(0.0f, 0.0f, 0.0f, 6, 6, 4);
        this.LowerTorso.setRotationPoint(-3.0f, 1.8f, 0.0f);
        this.LowerTorso.setTextureSize(64, 32);
        this.LowerTorso.mirror = true;
        this.setRotation(this.LowerTorso, -0.0872665f, -0.1745329f, 0.0f);
        this.RightForeLeg = new ModelRenderer(this, 0, 0);
        this.RightForeLeg.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.RightForeLeg.setRotationPoint(-4.5f, 13.0f, -3.0f);
        this.RightForeLeg.setTextureSize(64, 32);
        this.RightForeLeg.mirror = true;
        this.setRotation(this.RightForeLeg, -0.1396263f, 0.1396263f, 0.0f);
        this.LeftForeLeg = new ModelRenderer(this, 0, 0);
        this.LeftForeLeg.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.LeftForeLeg.setRotationPoint(0.5f, 14.0f, 0.0f);
        this.LeftForeLeg.setTextureSize(64, 32);
        this.LeftForeLeg.mirror = true;
        this.setRotation(this.LeftForeLeg, 0.0f, -0.296706f, 0.0f);
        this.PosStatuePlatformThree = new ModelRenderer(this, 0, 0);
        this.PosStatuePlatformThree.addBox(0.0f, 0.0f, 0.0f, 6, 1, 6);
        this.PosStatuePlatformThree.setRotationPoint(-6.0f, 19.0f, -6.0f);
        this.PosStatuePlatformThree.setTextureSize(64, 32);
        this.PosStatuePlatformThree.mirror = true;
        this.setRotation(this.PosStatuePlatformThree, 0.0f, 0.0f, 0.0f);
        this.Head = new ModelRenderer(this, 0, 0);
        this.Head.addBox(0.0f, 0.0f, 0.0f, 5, 5, 5);
        this.Head.setRotationPoint(-2.0f, -8.0f, 1.0f);
        this.Head.setTextureSize(64, 32);
        this.Head.mirror = true;
        this.setRotation(this.Head, -0.1745329f, -0.4537856f, 0.0f);
        this.LeftUpperArm = new ModelRenderer(this, 0, 0);
        this.LeftUpperArm.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.LeftUpperArm.setRotationPoint(3.0f, -2.0f, 2.0f);
        this.LeftUpperArm.setTextureSize(64, 32);
        this.LeftUpperArm.mirror = true;
        this.setRotation(this.LeftUpperArm, 0.0f, -0.2268928f, -0.3316126f);
        this.LeftLowerArm = new ModelRenderer(this, 0, 0);
        this.LeftLowerArm.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.LeftLowerArm.setRotationPoint(5.0f, 3.0f, 2.5f);
        this.LeftLowerArm.setTextureSize(64, 32);
        this.LeftLowerArm.mirror = true;
        this.setRotation(this.LeftLowerArm, 0.0f, -0.1919862f, 0.4014257f);
        this.RightUpperArm = new ModelRenderer(this, 0, 0);
        this.RightUpperArm.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.RightUpperArm.setRotationPoint(-7.0f, -2.0f, 1.0f);
        this.RightUpperArm.setTextureSize(64, 32);
        this.RightUpperArm.mirror = true;
        this.setRotation(this.RightUpperArm, -0.5235988f, 0.0f, 0.0f);
        this.RightLowerArm = new ModelRenderer(this, 0, 0);
        this.RightLowerArm.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.RightLowerArm.setRotationPoint(-7.0f, 3.0f, -1.0f);
        this.RightLowerArm.setTextureSize(64, 32);
        this.RightLowerArm.mirror = true;
        this.setRotation(this.RightLowerArm, -1.27409f, 0.0f, 0.0f);
        this.TridentGrip = new ModelRenderer(this, 0, 0);
        this.TridentGrip.addBox(0.0f, 0.0f, 0.0f, 1, 24, 1);
        this.TridentGrip.setRotationPoint(-6.0f, -4.0f, -7.2f);
        this.TridentGrip.setTextureSize(64, 32);
        this.TridentGrip.mirror = true;
        this.setRotation(this.TridentGrip, 0.122173f, 0.0f, 0.0f);
        this.TridentProngHolder = new ModelRenderer(this, 0, 0);
        this.TridentProngHolder.addBox(0.0f, 0.0f, 0.0f, 5, 1, 1);
        this.TridentProngHolder.setRotationPoint(-7.9f, -1.0f, -6.3f);
        this.TridentProngHolder.setTextureSize(64, 32);
        this.TridentProngHolder.mirror = true;
        this.setRotation(this.TridentProngHolder, -0.715585f, 0.0f, 0.0f);
        this.TridentProngTwo = new ModelRenderer(this, 0, 0);
        this.TridentProngTwo.addBox(0.0f, 0.0f, 0.0f, 1, 4, 1);
        this.TridentProngTwo.setRotationPoint(-3.1f, -4.0f, -7.0f);
        this.TridentProngTwo.setTextureSize(64, 32);
        this.TridentProngTwo.mirror = true;
        this.setRotation(this.TridentProngTwo, 0.0698132f, 0.0f, 0.2792527f);
        this.TridentProngOne = new ModelRenderer(this, 0, 0);
        this.TridentProngOne.addBox(0.0f, 0.0f, 0.0f, 1, 4, 1);
        this.TridentProngOne.setRotationPoint(-8.7f, -3.7f, -7.0f);
        this.TridentProngOne.setTextureSize(64, 32);
        this.TridentProngOne.mirror = true;
        this.setRotation(this.TridentProngOne, 0.1047198f, 0.0698132f, -0.2792527f);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5);
        this.PosStatuePlatformOne.render(f5);
        this.PosStatuePlatformTwo.render(f5);
        this.UpperTorso.render(f5);
        this.LeftThigh.render(f5);
        this.RightThigh.render(f5);
        this.LowerTorso.render(f5);
        this.RightForeLeg.render(f5);
        this.LeftForeLeg.render(f5);
        this.PosStatuePlatformThree.render(f5);
        this.Head.render(f5);
        this.LeftUpperArm.render(f5);
        this.LeftLowerArm.render(f5);
        this.RightUpperArm.render(f5);
        this.RightLowerArm.render(f5);
        this.TridentGrip.render(f5);
        this.TridentProngHolder.render(f5);
        this.TridentProngTwo.render(f5);
        this.TridentProngOne.render(f5);
    }

    public void renderModel(float f5) {
        this.PosStatuePlatformOne.render(f5);
        this.PosStatuePlatformTwo.render(f5);
        this.UpperTorso.render(f5);
        this.LeftThigh.render(f5);
        this.RightThigh.render(f5);
        this.LowerTorso.render(f5);
        this.RightForeLeg.render(f5);
        this.LeftForeLeg.render(f5);
        this.PosStatuePlatformThree.render(f5);
        this.Head.render(f5);
        this.LeftUpperArm.render(f5);
        this.LeftLowerArm.render(f5);
        this.RightUpperArm.render(f5);
        this.RightLowerArm.render(f5);
        this.TridentGrip.render(f5);
        this.TridentProngHolder.render(f5);
        this.TridentProngTwo.render(f5);
        this.TridentProngOne.render(f5);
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

