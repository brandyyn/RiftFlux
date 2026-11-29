package com.voidsrift.riftflux.occultwhispers.client;

import com.voidsrift.riftflux.occultwhispers.OccultSamhainBoss.Dullahan;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelDullahan
extends ModelHero {
    ModelRenderer dullahanHead = new ModelRenderer(this, 0, 0);

    public ModelDullahan() {
        this.dullahanHead.addBox(-3.0f, 8.0f, -4.0f, 8, 8, 8);
        this.dullahanHead.setRotationPoint(0.0f, 12.0f, 0.0f);
        this.dullahanHead.setTextureSize(128, 128);
        this.dullahanHead.mirror = true;
        this.setRotation(this.dullahanHead, 0.0f, 0.0f, 0.0f);
        this.leftarm.addChild(this.dullahanHead);
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        Dullahan dullahan = (Dullahan)entity;
        super.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.rightleg.rotateAngleX = MathHelper.cos(f * 0.6662f) * 1.4f * f1;
        this.leftleg.rotateAngleX = MathHelper.cos(f * 0.6662f + (float)Math.PI) * 1.4f * f1;
        this.rightleg.rotateAngleY = 0.0f;
        this.leftleg.rotateAngleY = 0.0f;
        this.rightarm.rotateAngleX = MathHelper.cos(f * 0.6662f) * 1.4f * f1;
        this.rightarm.rotateAngleY = 0.0f;
        if (this.isRiding) {
            this.rightarm.rotateAngleX = 0.0f;
            this.rightleg.rotateAngleX = -1.2566371f;
            this.leftleg.rotateAngleX = -1.2566371f;
            this.rightleg.rotateAngleY = 0.31415927f;
            this.leftleg.rotateAngleY = -0.31415927f;
        }
        if (this.heldItemLeft != 0) {
            this.leftarm.rotateAngleX = this.leftarm.rotateAngleX * 0.5f - 0.31415927f * (float)this.heldItemLeft;
        }
        if (this.heldItemRight != 0) {
            this.rightarm.rotateAngleX = this.rightarm.rotateAngleX * 0.5f - 0.31415927f * (float)this.heldItemRight;
        }
        if (dullahan.holdsHeadUp()) {
            this.leftarm.rotateAngleX = -1.81f;
            this.rightarm.rotateAngleX = -0.21f;
            this.dullahanHead.rotateAngleX = 1.7f;
            this.dullahanHead.rotationPointY = 12.0f;
            this.dullahanHead.rotationPointZ = -11.0f;
        } else {
            this.leftarm.rotateAngleX = 0.0f;
            this.dullahanHead.rotateAngleX = 0.0f;
            this.dullahanHead.rotationPointY = 0.0f;
            this.dullahanHead.rotationPointZ = 0.0f;
        }
        float f6 = MathHelper.sin(this.onGround * (float)Math.PI);
        float f7 = MathHelper.sin((1.0f - (1.0f - this.onGround) * (1.0f - this.onGround)) * (float)Math.PI);
        this.rightarm.rotateAngleZ = 0.0f;
        this.leftarm.rotateAngleZ = 0.0f;
        this.rightarm.rotateAngleY = -(0.1f - f6 * 0.6f);
        this.leftarm.rotateAngleY = 0.1f - f6 * 0.6f;
        this.rightarm.rotateAngleX -= f6 * 1.2f - f7 * 0.4f;
        this.leftarm.rotateAngleX -= f6 * 1.2f - f7 * 0.4f;
        this.rightarm.rotateAngleZ += MathHelper.cos(f2 * 0.09f) * 0.05f + 0.05f;
        this.leftarm.rotateAngleZ -= MathHelper.cos(f2 * 0.09f) * 0.05f + 0.05f;
        this.rightarm.rotateAngleX += MathHelper.sin(f2 * 0.067f) * 0.05f;
        this.leftarm.rotateAngleX -= MathHelper.sin(f2 * 0.067f) * 0.05f;
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    @Override
    public void render(Entity p_78088_1_, float p_78088_2_, float p_78088_3_, float p_78088_4_, float p_78088_5_, float p_78088_6_, float p_78088_7_) {
        this.setRotationAngles(p_78088_2_, p_78088_3_, p_78088_4_, p_78088_5_, p_78088_6_, p_78088_7_, p_78088_1_);
        this.head.isHidden = true;
        this.body.render(p_78088_7_);
        this.rightarm.render(p_78088_7_);
        this.leftarm.render(p_78088_7_);
        this.rightleg.render(p_78088_7_);
        this.leftleg.render(p_78088_7_);
    }
}

