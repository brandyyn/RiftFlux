package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelZeusStatue
extends ModelBase {
    ModelRenderer PlatformOne;
    ModelRenderer PlatformTwo;
    ModelRenderer ThroneOne;
    ModelRenderer ThroneTwo;
    ModelRenderer ThroneThree;
    ModelRenderer ThroneFour;
    ModelRenderer UpperTorso;
    ModelRenderer LowerTorso;
    ModelRenderer RightThigh;
    ModelRenderer LeftThigh;
    ModelRenderer RightForeLeg;
    ModelRenderer LeftForeLeg;
    ModelRenderer RightBicep;
    ModelRenderer RightForeArm;
    ModelRenderer LeftBicep;
    ModelRenderer LeftForeArm;
    ModelRenderer Head;
    ModelRenderer Cube;
    ModelRenderer StaffOne;
    ModelRenderer StaffTwo;

    public ModelZeusStatue() {
        this.textureWidth = 128;
        this.textureHeight = 32;
        this.PlatformOne = new ModelRenderer(this, 0, 0);
        this.PlatformOne.addBox(0.0f, 0.0f, 0.0f, 16, 2, 16);
        this.PlatformOne.setRotationPoint(-8.0f, 22.0f, -8.0f);
        this.PlatformOne.setTextureSize(128, 32);
        this.PlatformOne.mirror = true;
        this.setRotation(this.PlatformOne, 0.0f, 0.0f, 0.0f);
        this.PlatformTwo = new ModelRenderer(this, 0, 0);
        this.PlatformTwo.addBox(0.0f, 0.0f, 0.0f, 14, 2, 14);
        this.PlatformTwo.setRotationPoint(-7.0f, 20.0f, -7.0f);
        this.PlatformTwo.setTextureSize(128, 32);
        this.PlatformTwo.mirror = true;
        this.setRotation(this.PlatformTwo, 0.0f, 0.0f, 0.0f);
        this.ThroneOne = new ModelRenderer(this, 0, 0);
        this.ThroneOne.addBox(0.0f, 0.0f, 0.0f, 6, 24, 14);
        this.ThroneOne.setRotationPoint(1.0f, -4.0f, -7.0f);
        this.ThroneOne.setTextureSize(128, 32);
        this.ThroneOne.mirror = true;
        this.setRotation(this.ThroneOne, 0.0f, 0.0f, 0.0f);
        this.ThroneTwo = new ModelRenderer(this, 0, 0);
        this.ThroneTwo.addBox(0.0f, 0.0f, 0.0f, 6, 6, 14);
        this.ThroneTwo.setRotationPoint(-5.0f, 14.0f, -7.0f);
        this.ThroneTwo.setTextureSize(128, 32);
        this.ThroneTwo.mirror = true;
        this.setRotation(this.ThroneTwo, 0.0f, 0.0f, 0.0f);
        this.ThroneThree = new ModelRenderer(this, 0, 0);
        this.ThroneThree.addBox(0.0f, 0.0f, 0.0f, 6, 4, 3);
        this.ThroneThree.setRotationPoint(-5.0f, 10.0f, 4.0f);
        this.ThroneThree.setTextureSize(128, 32);
        this.ThroneThree.mirror = true;
        this.setRotation(this.ThroneThree, 0.0f, 0.0f, 0.0f);
        this.ThroneFour = new ModelRenderer(this, 0, 0);
        this.ThroneFour.addBox(0.0f, 0.0f, 0.0f, 6, 4, 3);
        this.ThroneFour.setRotationPoint(-5.0f, 10.0f, -7.0f);
        this.ThroneFour.setTextureSize(128, 32);
        this.ThroneFour.mirror = true;
        this.setRotation(this.ThroneFour, 0.0f, 0.0f, 0.0f);
        this.UpperTorso = new ModelRenderer(this, 0, 0);
        this.UpperTorso.addBox(0.0f, 0.0f, 0.0f, 4, 6, 8);
        this.UpperTorso.setRotationPoint(-3.1f, 1.4f, -4.0f);
        this.UpperTorso.setTextureSize(128, 32);
        this.UpperTorso.mirror = true;
        this.setRotation(this.UpperTorso, 0.0f, 0.0f, 0.0698132f);
        this.LowerTorso = new ModelRenderer(this, 0, 0);
        this.LowerTorso.addBox(0.0f, 0.0f, 0.0f, 4, 6, 6);
        this.LowerTorso.setRotationPoint(-3.3f, 7.5f, -3.0f);
        this.LowerTorso.setTextureSize(128, 32);
        this.LowerTorso.mirror = true;
        this.setRotation(this.LowerTorso, 0.0f, 0.0f, -0.0349066f);
        this.RightThigh = new ModelRenderer(this, 0, 0);
        this.RightThigh.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.RightThigh.setRotationPoint(-3.0f, 11.0f, 0.0f);
        this.RightThigh.setTextureSize(128, 32);
        this.RightThigh.mirror = true;
        this.setRotation(this.RightThigh, 0.4f, 0.2617994f, 1.518436f);
        this.LeftThigh = new ModelRenderer(this, 0, 0);
        this.LeftThigh.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.LeftThigh.setRotationPoint(-2.5f, 11.0f, -3.0f);
        this.LeftThigh.setTextureSize(128, 32);
        this.LeftThigh.mirror = true;
        this.setRotation(this.LeftThigh, -0.4f, -0.2617994f, 1.518436f);
        this.RightForeLeg = new ModelRenderer(this, 0, 0);
        this.RightForeLeg.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.RightForeLeg.setRotationPoint(-9.0f, 14.0f, 1.6f);
        this.RightForeLeg.setTextureSize(128, 32);
        this.RightForeLeg.mirror = true;
        this.setRotation(this.RightForeLeg, 0.0f, 0.2617994f, 0.0f);
        this.LeftForeLeg = new ModelRenderer(this, 0, 0);
        this.LeftForeLeg.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.LeftForeLeg.setRotationPoint(-8.5f, 14.0f, -4.6f);
        this.LeftForeLeg.setTextureSize(128, 32);
        this.LeftForeLeg.mirror = true;
        this.setRotation(this.LeftForeLeg, 0.0f, -0.2617994f, 0.0f);
        this.RightBicep = new ModelRenderer(this, 0, 0);
        this.RightBicep.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.RightBicep.setRotationPoint(-2.0f, 2.0f, 4.0f);
        this.RightBicep.setTextureSize(128, 32);
        this.RightBicep.mirror = true;
        this.setRotation(this.RightBicep, 0.0f, 0.1396263f, 0.6283185f);
        this.RightForeArm = new ModelRenderer(this, 0, 0);
        this.RightForeArm.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.RightForeArm.setRotationPoint(-4.0f, 6.0f, 4.3f);
        this.RightForeArm.setTextureSize(128, 32);
        this.RightForeArm.mirror = true;
        this.setRotation(this.RightForeArm, 0.0f, 0.1396263f, 2.059489f);
        this.LeftBicep = new ModelRenderer(this, 0, 0);
        this.LeftBicep.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.LeftBicep.setRotationPoint(-1.0f, 2.0f, -7.0f);
        this.LeftBicep.setTextureSize(128, 32);
        this.LeftBicep.mirror = true;
        this.setRotation(this.LeftBicep, 0.0f, -0.2268928f, 0.9773844f);
        this.LeftForeArm = new ModelRenderer(this, 0, 0);
        this.LeftForeArm.addBox(0.0f, 0.0f, 0.0f, 3, 6, 3);
        this.LeftForeArm.setRotationPoint(-5.0f, 5.0f, -7.4f);
        this.LeftForeArm.setTextureSize(128, 32);
        this.LeftForeArm.mirror = true;
        this.setRotation(this.LeftForeArm, 0.0f, -0.2268928f, 1.343904f);
        this.Head = new ModelRenderer(this, 0, 0);
        this.Head.addBox(0.0f, 0.0f, 0.0f, 5, 5, 5);
        this.Head.setRotationPoint(-4.0f, -3.6f, -2.5f);
        this.Head.setTextureSize(128, 32);
        this.Head.mirror = true;
        this.setRotation(this.Head, 0.0f, 0.0f, 0.0f);
        this.Cube = new ModelRenderer(this, 116, 0);
        this.Cube.addBox(0.0f, 0.0f, 0.0f, 3, 3, 3);
        this.Cube.setRotationPoint(-10.5f, 1.0f, 4.1f);
        this.Cube.setTextureSize(128, 32);
        this.Cube.mirror = true;
        this.setRotation(this.Cube, 0.0f, 0.0f, 0.0f);
        this.StaffOne = new ModelRenderer(this, 89, 0);
        this.StaffOne.addBox(0.0f, 0.0f, 0.0f, 1, 20, 1);
        this.StaffOne.setRotationPoint(-12.0f, 1.0f, -6.4f);
        this.StaffOne.setTextureSize(128, 32);
        this.StaffOne.mirror = true;
        this.setRotation(this.StaffOne, 0.0f, -0.2268928f, -0.2617994f);
        this.StaffTwo = new ModelRenderer(this, 99, 0);
        this.StaffTwo.addBox(0.0f, 0.0f, 0.0f, 2, 2, 2);
        this.StaffTwo.setRotationPoint(-12.7f, 0.0f, -7.1f);
        this.StaffTwo.setTextureSize(128, 32);
        this.StaffTwo.mirror = true;
        this.setRotation(this.StaffTwo, 0.0f, -0.2268928f, -0.2617994f);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5);
        this.PlatformOne.render(f5);
        this.PlatformTwo.render(f5);
        this.ThroneOne.render(f5);
        this.ThroneTwo.render(f5);
        this.ThroneThree.render(f5);
        this.ThroneFour.render(f5);
        this.UpperTorso.render(f5);
        this.LowerTorso.render(f5);
        this.RightThigh.render(f5);
        this.LeftThigh.render(f5);
        this.RightForeLeg.render(f5);
        this.LeftForeLeg.render(f5);
        this.RightBicep.render(f5);
        this.RightForeArm.render(f5);
        this.LeftBicep.render(f5);
        this.LeftForeArm.render(f5);
        this.Head.render(f5);
        this.Cube.render(f5);
        this.StaffOne.render(f5);
        this.StaffTwo.render(f5);
    }

    public void renderModel(float f5) {
        this.PlatformOne.render(f5);
        this.PlatformTwo.render(f5);
        this.ThroneOne.render(f5);
        this.ThroneTwo.render(f5);
        this.ThroneThree.render(f5);
        this.ThroneFour.render(f5);
        this.UpperTorso.render(f5);
        this.LowerTorso.render(f5);
        this.RightThigh.render(f5);
        this.LeftThigh.render(f5);
        this.RightForeLeg.render(f5);
        this.LeftForeLeg.render(f5);
        this.RightBicep.render(f5);
        this.RightForeArm.render(f5);
        this.LeftBicep.render(f5);
        this.LeftForeArm.render(f5);
        this.Head.render(f5);
        this.Cube.render(f5);
        this.StaffOne.render(f5);
        this.StaffTwo.render(f5);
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

