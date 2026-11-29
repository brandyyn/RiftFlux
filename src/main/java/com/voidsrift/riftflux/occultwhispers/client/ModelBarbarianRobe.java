package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelBarbarianRobe
extends ModelBiped {
    ModelRenderer Chest = new ModelRenderer(this, 0, 0);
    ModelRenderer neckHood;
    ModelRenderer RightPants;
    ModelRenderer LeftPants;
    ModelRenderer RightSleeve;
    ModelRenderer LeftSleeve;
    ModelRenderer RightShoulder;
    ModelRenderer LeftShoulder;
    ModelRenderer RightSkirt;
    ModelRenderer LeftSkirt;
    ModelRenderer BackSkirt;

    public ModelBarbarianRobe(float expand) {
        super(expand, 0.0f, 64, 128);
        this.Chest.addBox(-4.5f, 0.0f, -2.5f, 9, 12, 5);
        this.Chest.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Chest.setTextureSize(64, 128);
        this.Chest.mirror = true;
        this.setRotation(this.Chest, 0.0f, 0.0f, 0.0f);
        this.neckHood = new ModelRenderer(this, 29, 0);
        this.neckHood.addBox(-4.5f, -4.5f, -0.5f, 9, 5, 5);
        this.neckHood.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.neckHood.setTextureSize(64, 128);
        this.neckHood.mirror = true;
        this.setRotation(this.neckHood, 0.0f, 0.0f, 0.0f);
        this.RightPants = new ModelRenderer(this, 0, 18);
        this.RightPants.addBox(-2.5f, 0.0f, -2.5f, 5, 9, 5);
        this.RightPants.setRotationPoint(-2.0f, 12.0f, 0.0f);
        this.RightPants.setTextureSize(64, 128);
        this.RightPants.mirror = true;
        this.setRotation(this.RightPants, 0.0f, 0.0f, 0.0f);
        this.LeftPants = new ModelRenderer(this, 21, 18);
        this.LeftPants.addBox(-2.5f, 0.0f, -2.5f, 5, 10, 5);
        this.LeftPants.setRotationPoint(2.0f, 12.0f, 0.0f);
        this.LeftPants.setTextureSize(64, 128);
        this.LeftPants.mirror = true;
        this.setRotation(this.LeftPants, 0.0f, 0.0f, 0.0f);
        this.RightSleeve = new ModelRenderer(this, 0, 34);
        this.RightSleeve.addBox(-3.5f, -2.5f, -2.5f, 5, 11, 5);
        this.RightSleeve.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RightSleeve.setTextureSize(64, 128);
        this.RightSleeve.mirror = true;
        this.setRotation(this.RightSleeve, 0.0f, 0.0f, 0.0f);
        this.LeftSleeve = new ModelRenderer(this, 21, 34);
        this.LeftSleeve.addBox(-1.5f, -2.5f, -2.5f, 5, 11, 5);
        this.LeftSleeve.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.LeftSleeve.setTextureSize(64, 128);
        this.LeftSleeve.mirror = true;
        this.setRotation(this.LeftSleeve, 0.0f, 0.0f, 0.0f);
        this.RightShoulder = new ModelRenderer(this, 42, 34);
        this.RightShoulder.addBox(-9.0f, -4.0f, 2.0f, 5, 4, 0);
        this.RightShoulder.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RightShoulder.setTextureSize(64, 128);
        this.RightShoulder.mirror = true;
        this.setRotation(this.RightShoulder, 0.0f, 0.0f, 0.0f);
        this.LeftShoulder = new ModelRenderer(this, 42, 39);
        this.LeftShoulder.addBox(4.0f, -4.0f, 2.0f, 5, 4, 0);
        this.LeftShoulder.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.LeftShoulder.setTextureSize(64, 128);
        this.LeftShoulder.mirror = true;
        this.setRotation(this.LeftShoulder, 0.0f, 0.0f, 0.0f);
        this.RightSkirt = new ModelRenderer(this, 0, 51);
        this.RightSkirt.addBox(-5.0f, 12.0f, -2.5f, 1, 12, 5);
        this.RightSkirt.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RightSkirt.setTextureSize(64, 128);
        this.RightSkirt.mirror = true;
        this.setRotation(this.RightSkirt, 0.0f, 0.0f, 0.0f);
        this.LeftSkirt = new ModelRenderer(this, 21, 51);
        this.LeftSkirt.addBox(4.0f, 12.0f, -2.5f, 1, 12, 5);
        this.LeftSkirt.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.LeftSkirt.setTextureSize(64, 128);
        this.LeftSkirt.mirror = true;
        this.setRotation(this.LeftSkirt, 0.0f, 0.0f, 0.0f);
        this.BackSkirt = new ModelRenderer(this, 34, 55);
        this.BackSkirt.addBox(-4.0f, 12.0f, 2.0f, 8, 12, 1);
        this.BackSkirt.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.BackSkirt.setTextureSize(64, 128);
        this.BackSkirt.mirror = true;
        this.setRotation(this.BackSkirt, 0.0f, 0.0f, 0.0f);
        this.bipedBody.addChild(this.neckHood);
        this.bipedBody.addChild(this.RightShoulder);
        this.bipedBody.addChild(this.LeftShoulder);
        this.bipedRightArm.addChild(this.RightSleeve);
        this.bipedLeftArm.addChild(this.LeftSleeve);
        this.bipedRightLeg.addChild(this.RightPants);
        this.bipedLeftLeg.addChild(this.LeftPants);
        this.bipedBody.addChild(this.Chest);
        this.bipedBody.addChild(this.RightSkirt);
        this.bipedBody.addChild(this.LeftSkirt);
        this.bipedBody.addChild(this.BackSkirt);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5);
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

