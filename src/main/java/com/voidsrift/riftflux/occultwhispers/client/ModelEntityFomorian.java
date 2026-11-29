package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

final class ModelEntityFomorian extends ModelBase {
    private final ModelRenderer head;
    private final ModelRenderer body;
    private final ModelRenderer rightarm;
    private final ModelRenderer leftarm;
    private final ModelRenderer rightleg;
    private final ModelRenderer leftleg;
    private final ModelRenderer Nose;
    private final ModelRenderer Beard;
    private final ModelRenderer ShoulderRight;
    private final ModelRenderer ShoulderLeft;
    private final ModelRenderer Club1;
    private final ModelRenderer Club2;
    private final ModelRenderer ClubOffshoot1;
    private final ModelRenderer ClubOffshoot2;

    public ModelEntityFomorian() {
        this.textureWidth = 64;
        this.textureHeight = 128;
        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-4.0f, -8.0f, -4.0f, 8, 8, 8);
        this.head.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.head.setTextureSize(64, 128);
        this.head.mirror = true;
        this.setRotation(this.head, 0.0f, 0.0f, 0.0f);
        this.body = new ModelRenderer(this, 16, 16);
        this.body.addBox(-4.0f, 0.0f, -2.0f, 8, 12, 4);
        this.body.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.body.setTextureSize(64, 128);
        this.body.mirror = true;
        this.setRotation(this.body, 0.0f, 0.0f, 0.0f);
        this.rightarm = new ModelRenderer(this, 40, 16);
        this.rightarm.addBox(-3.0f, -2.0f, -2.0f, 4, 12, 4);
        this.rightarm.setRotationPoint(-5.0f, 2.0f, 0.0f);
        this.rightarm.setTextureSize(64, 128);
        this.rightarm.mirror = true;
        this.setRotation(this.rightarm, 0.0f, 0.0f, 0.0f);
        this.leftarm = new ModelRenderer(this, 40, 16);
        this.leftarm.addBox(-1.0f, -2.0f, -2.0f, 4, 12, 4);
        this.leftarm.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.leftarm.setTextureSize(64, 128);
        this.leftarm.mirror = true;
        this.setRotation(this.leftarm, 0.0f, 0.0f, 0.0f);
        this.rightleg = new ModelRenderer(this, 0, 16);
        this.rightleg.addBox(-2.0f, 0.0f, -2.0f, 4, 12, 4);
        this.rightleg.setRotationPoint(-2.0f, 12.0f, 0.0f);
        this.rightleg.setTextureSize(64, 128);
        this.rightleg.mirror = true;
        this.setRotation(this.rightleg, 0.0f, 0.0f, 0.0f);
        this.leftleg = new ModelRenderer(this, 0, 16);
        this.leftleg.addBox(-2.0f, 0.0f, -2.0f, 4, 12, 4);
        this.leftleg.setRotationPoint(2.0f, 12.0f, 0.0f);
        this.leftleg.setTextureSize(64, 128);
        this.leftleg.mirror = true;
        this.setRotation(this.leftleg, 0.0f, 0.0f, 0.0f);
        this.Nose = new ModelRenderer(this, 0, 0);
        this.Nose.addBox(-0.5f, -6.0f, -4.0f, 1, 2, 3);
        this.Nose.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Nose.setTextureSize(64, 128);
        this.Nose.mirror = true;
        this.setRotation(this.Nose, 0.5235988f, 0.0f, 0.0f);
        this.Beard = new ModelRenderer(this, 32, 8);
        this.Beard.addBox(-3.5f, -1.0f, -4.5f, 7, 6, 2);
        this.Beard.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Beard.setTextureSize(64, 128);
        this.Beard.mirror = true;
        this.setRotation(this.Beard, 0.0f, 0.0f, 0.0f);
        this.ShoulderRight = new ModelRenderer(this, 0, 32);
        this.ShoulderRight.addBox(-4.0f, -3.0f, -2.5f, 5, 5, 5);
        this.ShoulderRight.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.ShoulderRight.setTextureSize(64, 128);
        this.ShoulderRight.mirror = true;
        this.setRotation(this.ShoulderRight, 0.0f, 0.0f, 0.0f);
        this.ShoulderLeft = new ModelRenderer(this, 21, 32);
        this.ShoulderLeft.addBox(-1.0f, -2.5f, -2.5f, 5, 5, 5);
        this.ShoulderLeft.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.ShoulderLeft.setTextureSize(64, 128);
        this.ShoulderLeft.mirror = true;
        this.setRotation(this.ShoulderLeft, 0.0f, 0.0f, 0.0f);
        this.Club1 = new ModelRenderer(this, 0, 44);
        this.Club1.addBox(-2.0f, 7.0f, -5.0f, 2, 2, 10);
        this.Club1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Club1.setTextureSize(64, 128);
        this.Club1.mirror = true;
        this.setRotation(this.Club1, 0.0f, 0.0f, 0.0f);
        this.Club2 = new ModelRenderer(this, 0, 57);
        this.Club2.addBox(-2.5f, 6.5f, -15.0f, 3, 3, 10);
        this.Club2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Club2.setTextureSize(64, 128);
        this.Club2.mirror = true;
        this.setRotation(this.Club2, 0.0f, 0.0f, 0.0f);
        this.ClubOffshoot1 = new ModelRenderer(this, 0, 57);
        this.ClubOffshoot1.addBox(-6.0f, 7.5f, -3.0f, 3, 1, 1);
        this.ClubOffshoot1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.ClubOffshoot1.setTextureSize(64, 128);
        this.ClubOffshoot1.mirror = true;
        this.setRotation(this.ClubOffshoot1, 0.0f, -0.5410521f, 0.0f);
        this.ClubOffshoot2 = new ModelRenderer(this, 0, 59);
        this.ClubOffshoot2.addBox(-1.0f, 0.0f, -16.0f, 1, 1, 3);
        this.ClubOffshoot2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.ClubOffshoot2.setTextureSize(64, 128);
        this.ClubOffshoot2.mirror = true;
        this.setRotation(this.ClubOffshoot2, 0.715585f, 0.0f, 0.0f);
        this.head.addChild(this.Nose);
        this.head.addChild(this.Beard);
        this.rightarm.addChild(this.ShoulderRight);
        this.leftarm.addChild(this.ShoulderLeft);
        this.rightarm.addChild(this.Club1);
        this.rightarm.addChild(this.Club2);
        this.rightarm.addChild(this.ClubOffshoot1);
        this.rightarm.addChild(this.ClubOffshoot2);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.head.render(f5);
        this.body.render(f5);
        this.rightarm.render(f5);
        this.leftarm.render(f5);
        this.rightleg.render(f5);
        this.leftleg.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity ent) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, null);
        this.rightleg.rotateAngleX = MathHelper.cos(f * 0.6662f) * 0.3f * f1;
        this.leftleg.rotateAngleX = MathHelper.cos(f * 0.6662f + (float)Math.PI) * 0.3f * f1;
        this.rightleg.rotateAngleY = 0.0f;
        this.leftleg.rotateAngleY = 0.0f;
        this.rightarm.rotateAngleX = MathHelper.cos(f * 0.6662f) * 0.3f * f1;
        this.leftarm.rotateAngleX = MathHelper.cos(f * 0.6662f + (float)Math.PI) * 0.3f * f1;
        this.rightarm.rotateAngleY = 0.0f;
        this.leftarm.rotateAngleY = 0.0f;
        this.head.rotateAngleY = f3 / 57.295776f;
        this.head.rotateAngleX = f4 / 57.295776f;
    }
}

