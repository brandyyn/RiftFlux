package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelAmunRaStatue
extends ModelBase {
    ModelRenderer PlatformOne;
    ModelRenderer PlatformTwo;
    ModelRenderer UpperTorso;
    ModelRenderer LowerTorso;
    ModelRenderer RightThigh;
    ModelRenderer LeftThigh;
    ModelRenderer RightForeLeg;
    ModelRenderer LeftForeLeg;
    ModelRenderer RightUpperArm;
    ModelRenderer LeftUpperArm;
    ModelRenderer RightForeArm;
    ModelRenderer LeftForeArm;
    ModelRenderer Head;
    ModelRenderer SunOne;
    ModelRenderer SunTwo;
    ModelRenderer SunThree;
    ModelRenderer SunFour;
    ModelRenderer HeadPieceOne;
    ModelRenderer HeadPieceTwo;
    ModelRenderer HeadPieceThree;

    public ModelAmunRaStatue() {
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
        this.UpperTorso.setRotationPoint(-4.0f, -3.8f, -3.0f);
        this.UpperTorso.setTextureSize(64, 32);
        this.UpperTorso.mirror = true;
        this.setRotation(this.UpperTorso, 0.2094395f, 0.0f, 0.0f);
        this.LowerTorso = new ModelRenderer(this, 0, 0);
        this.LowerTorso.addBox(0.0f, 0.0f, 0.0f, 6, 6, 4);
        this.LowerTorso.setRotationPoint(-3.0f, 2.0f, -1.7f);
        this.LowerTorso.setTextureSize(64, 32);
        this.LowerTorso.mirror = true;
        this.setRotation(this.LowerTorso, 0.0872665f, 0.0f, 0.0f);
        this.RightThigh = new ModelRenderer(this, 0, 0);
        this.RightThigh.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.RightThigh.setRotationPoint(-3.4f, 7.8f, -0.5f);
        this.RightThigh.setTextureSize(64, 32);
        this.RightThigh.mirror = true;
        this.setRotation(this.RightThigh, -0.122173f, 0.2268928f, 0.0f);
        this.LeftThigh = new ModelRenderer(this, 0, 0);
        this.LeftThigh.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.LeftThigh.setRotationPoint(0.5f, 7.8f, -1.2f);
        this.LeftThigh.setTextureSize(64, 32);
        this.LeftThigh.mirror = true;
        this.setRotation(this.LeftThigh, -0.122173f, -0.2268928f, 0.0f);
        this.RightForeLeg = new ModelRenderer(this, 0, 0);
        this.RightForeLeg.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.RightForeLeg.setRotationPoint(-3.6f, 14.0f, -1.2f);
        this.RightForeLeg.setTextureSize(64, 32);
        this.RightForeLeg.mirror = true;
        this.setRotation(this.RightForeLeg, 0.0872665f, 0.2268928f, 0.0f);
        this.LeftForeLeg = new ModelRenderer(this, 0, 0);
        this.LeftForeLeg.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.LeftForeLeg.setRotationPoint(0.7f, 14.0f, -1.8f);
        this.LeftForeLeg.setTextureSize(64, 32);
        this.LeftForeLeg.mirror = true;
        this.setRotation(this.LeftForeLeg, 0.0872665f, -0.2268928f, 0.0f);
        this.RightUpperArm = new ModelRenderer(this, 0, 0);
        this.RightUpperArm.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.RightUpperArm.setRotationPoint(-7.0f, -4.0f, -2.0f);
        this.RightUpperArm.setTextureSize(64, 32);
        this.RightUpperArm.mirror = true;
        this.setRotation(this.RightUpperArm, -0.296706f, 0.0f, 0.0872665f);
        this.LeftUpperArm = new ModelRenderer(this, 0, 0);
        this.LeftUpperArm.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.LeftUpperArm.setRotationPoint(4.0f, -3.7f, -2.0f);
        this.LeftUpperArm.setTextureSize(64, 32);
        this.LeftUpperArm.mirror = true;
        this.setRotation(this.LeftUpperArm, -0.296706f, 0.0f, -0.0872665f);
        this.RightForeArm = new ModelRenderer(this, 0, 0);
        this.RightForeArm.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.RightForeArm.setRotationPoint(-7.5f, 2.6f, -4.0f);
        this.RightForeArm.setTextureSize(64, 32);
        this.RightForeArm.mirror = true;
        this.setRotation(this.RightForeArm, -0.3665191f, -0.2617994f, -0.6457718f);
        this.LeftForeArm = new ModelRenderer(this, 0, 0);
        this.LeftForeArm.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.LeftForeArm.setRotationPoint(5.1f, 1.0f, -3.4f);
        this.LeftForeArm.setTextureSize(64, 32);
        this.LeftForeArm.mirror = true;
        this.setRotation(this.LeftForeArm, -0.3665191f, 0.2617994f, 0.6457718f);
        this.Head = new ModelRenderer(this, 0, 0);
        this.Head.addBox(0.0f, 0.0f, 0.0f, 5, 5, 5);
        this.Head.setRotationPoint(-2.5f, -8.0f, -5.4f);
        this.Head.setTextureSize(64, 32);
        this.Head.mirror = true;
        this.setRotation(this.Head, 0.418879f, 0.0f, 0.0f);
        this.SunOne = new ModelRenderer(this, 0, 0);
        this.SunOne.addBox(0.0f, 0.0f, 0.0f, 4, 4, 4);
        this.SunOne.setRotationPoint(-2.0f, 4.0f, -6.5f);
        this.SunOne.setTextureSize(64, 32);
        this.SunOne.mirror = true;
        this.setRotation(this.SunOne, 0.0f, 0.0f, 0.0f);
        this.SunTwo = new ModelRenderer(this, 0, 0);
        this.SunTwo.addBox(0.0f, 0.0f, 0.0f, 3, 3, 5);
        this.SunTwo.setRotationPoint(-1.5f, 4.5f, -7.0f);
        this.SunTwo.setTextureSize(64, 32);
        this.SunTwo.mirror = true;
        this.setRotation(this.SunTwo, 0.0f, 0.0f, 0.0f);
        this.SunThree = new ModelRenderer(this, 0, 0);
        this.SunThree.addBox(0.0f, 0.0f, 0.0f, 5, 3, 3);
        this.SunThree.setRotationPoint(-2.5f, 4.5f, -6.0f);
        this.SunThree.setTextureSize(64, 32);
        this.SunThree.mirror = true;
        this.setRotation(this.SunThree, 0.0f, 0.0f, 0.0f);
        this.SunFour = new ModelRenderer(this, 0, 0);
        this.SunFour.addBox(0.0f, 0.0f, 0.0f, 3, 5, 3);
        this.SunFour.setRotationPoint(-1.5f, 3.5f, -6.0f);
        this.SunFour.setTextureSize(64, 32);
        this.SunFour.mirror = true;
        this.setRotation(this.SunFour, 0.0f, 0.0f, 0.0f);
        this.HeadPieceOne = new ModelRenderer(this, 0, 0);
        this.HeadPieceOne.addBox(0.0f, 0.0f, 0.0f, 4, 7, 5);
        this.HeadPieceOne.setRotationPoint(-2.0f, -15.0f, -6.6f);
        this.HeadPieceOne.setTextureSize(64, 32);
        this.HeadPieceOne.mirror = true;
        this.setRotation(this.HeadPieceOne, 0.1570796f, 0.0f, 0.0f);
        this.HeadPieceTwo = new ModelRenderer(this, 0, 0);
        this.HeadPieceTwo.addBox(0.0f, 0.0f, 0.0f, 1, 7, 5);
        this.HeadPieceTwo.setRotationPoint(-2.0f, -15.0f, -6.5f);
        this.HeadPieceTwo.setTextureSize(64, 32);
        this.HeadPieceTwo.mirror = true;
        this.setRotation(this.HeadPieceTwo, 0.1570796f, 0.0f, 0.0698132f);
        this.HeadPieceThree = new ModelRenderer(this, 0, 0);
        this.HeadPieceThree.addBox(0.0f, 0.0f, 0.0f, 1, 7, 5);
        this.HeadPieceThree.setRotationPoint(1.0f, -15.0f, -6.5f);
        this.HeadPieceThree.setTextureSize(64, 32);
        this.HeadPieceThree.mirror = true;
        this.setRotation(this.HeadPieceThree, 0.1570796f, 0.0f, -0.0698132f);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5);
        this.PlatformOne.render(f5);
        this.PlatformTwo.render(f5);
        this.UpperTorso.render(f5);
        this.LowerTorso.render(f5);
        this.RightThigh.render(f5);
        this.LeftThigh.render(f5);
        this.RightForeLeg.render(f5);
        this.LeftForeLeg.render(f5);
        this.RightUpperArm.render(f5);
        this.LeftUpperArm.render(f5);
        this.RightForeArm.render(f5);
        this.LeftForeArm.render(f5);
        this.Head.render(f5);
        this.SunOne.render(f5);
        this.SunTwo.render(f5);
        this.SunThree.render(f5);
        this.SunFour.render(f5);
        this.HeadPieceOne.render(f5);
        this.HeadPieceTwo.render(f5);
        this.HeadPieceThree.render(f5);
    }

    public void renderModel(float f5) {
        this.PlatformOne.render(f5);
        this.PlatformTwo.render(f5);
        this.UpperTorso.render(f5);
        this.LowerTorso.render(f5);
        this.RightThigh.render(f5);
        this.LeftThigh.render(f5);
        this.RightForeLeg.render(f5);
        this.LeftForeLeg.render(f5);
        this.RightUpperArm.render(f5);
        this.LeftUpperArm.render(f5);
        this.RightForeArm.render(f5);
        this.LeftForeArm.render(f5);
        this.Head.render(f5);
        this.SunOne.render(f5);
        this.SunTwo.render(f5);
        this.SunThree.render(f5);
        this.SunFour.render(f5);
        this.HeadPieceOne.render(f5);
        this.HeadPieceTwo.render(f5);
        this.HeadPieceThree.render(f5);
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

