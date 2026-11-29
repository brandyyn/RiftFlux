package com.voidsrift.riftflux.occultwhispers.client;

import com.voidsrift.riftflux.occultwhispers.OccultSamhainBoss.Aillen;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

@SideOnly(value=Side.CLIENT)
public class ModelAillen
extends ModelBase {
    ModelRenderer RightLeg;
    ModelRenderer LeftLeg;
    ModelRenderer Torso;
    ModelRenderer RightArm;
    ModelRenderer LeftArm;
    ModelRenderer Neck;
    ModelRenderer Head;
    ModelRenderer RightEarBottom;
    ModelRenderer LeftEarBottom;
    ModelRenderer RightEarTop;
    ModelRenderer LeftEarTop;
    ModelRenderer HarpGrip;
    ModelRenderer HarpTop1;
    ModelRenderer HarpTop2;
    ModelRenderer HarpMiddle1;
    ModelRenderer HarpMiddle2;
    ModelRenderer HarpStrings;

    public ModelAillen() {
        this.textureWidth = 128;
        this.textureHeight = 64;
        this.RightLeg = new ModelRenderer(this, 0, 37);
        this.RightLeg.addBox(-1.0f, 0.0f, -1.0f, 2, 12, 2);
        this.RightLeg.setRotationPoint(-1.0f, 12.0f, 0.0f);
        this.RightLeg.setTextureSize(128, 64);
        this.RightLeg.mirror = true;
        this.setRotation(this.RightLeg, 0.0f, 0.0f, 0.0f);
        this.LeftLeg = new ModelRenderer(this, 0, 37);
        this.LeftLeg.addBox(-1.0f, 0.0f, -1.0f, 2, 12, 2);
        this.LeftLeg.setRotationPoint(1.0f, 12.0f, 0.0f);
        this.LeftLeg.setTextureSize(128, 64);
        this.LeftLeg.mirror = true;
        this.setRotation(this.LeftLeg, 0.0f, 0.0f, 0.0f);
        this.Torso = new ModelRenderer(this, 0, 8);
        this.Torso.addBox(-2.5f, -10.0f, -1.0f, 5, 10, 2);
        this.Torso.setRotationPoint(0.0f, 12.0f, 0.0f);
        this.Torso.setTextureSize(128, 64);
        this.Torso.mirror = true;
        this.setRotation(this.Torso, 0.0f, 0.0f, 0.0f);
        this.RightArm = new ModelRenderer(this, 0, 21);
        this.RightArm.addBox(-1.0f, -1.0f, -1.0f, 1, 12, 2);
        this.RightArm.setRotationPoint(-2.5f, 3.0f, 0.0f);
        this.RightArm.setTextureSize(128, 64);
        this.RightArm.mirror = true;
        this.setRotation(this.RightArm, 0.0f, 0.0f, 0.0f);
        this.LeftArm = new ModelRenderer(this, 0, 21);
        this.LeftArm.addBox(0.0f, -1.0f, -1.0f, 1, 12, 2);
        this.LeftArm.setRotationPoint(2.5f, 3.0f, 0.0f);
        this.LeftArm.setTextureSize(128, 64);
        this.LeftArm.mirror = true;
        this.setRotation(this.LeftArm, 0.0f, 0.0f, 0.0f);
        this.Neck = new ModelRenderer(this, 15, 0);
        this.Neck.addBox(-1.0f, -1.0f, -1.0f, 2, 1, 2);
        this.Neck.setRotationPoint(0.0f, 2.0f, 0.0f);
        this.Neck.setTextureSize(128, 64);
        this.Neck.mirror = true;
        this.setRotation(this.Neck, 0.0f, 0.0f, 0.0f);
        this.Head = new ModelRenderer(this, 0, 0);
        this.Head.addBox(-2.0f, -5.0f, -1.5f, 4, 4, 3);
        this.Head.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Head.setTextureSize(128, 64);
        this.Head.mirror = true;
        this.setRotation(this.Head, 0.0f, 0.0f, 0.0f);
        this.RightEarBottom = new ModelRenderer(this, 24, 0);
        this.RightEarBottom.addBox(-3.4f, -3.5f, -1.0f, 2, 3, 2);
        this.RightEarBottom.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RightEarBottom.setTextureSize(128, 64);
        this.RightEarBottom.mirror = true;
        this.setRotation(this.RightEarBottom, 0.0f, 0.0f, 0.3490659f);
        this.LeftEarBottom = new ModelRenderer(this, 24, 0);
        this.LeftEarBottom.addBox(1.4f, -3.5f, -1.0f, 2, 3, 2);
        this.LeftEarBottom.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.LeftEarBottom.setTextureSize(128, 64);
        this.LeftEarBottom.mirror = true;
        this.setRotation(this.LeftEarBottom, 0.0f, 0.0f, -0.3490659f);
        this.RightEarTop = new ModelRenderer(this, 33, 0);
        this.RightEarTop.addBox(-2.5f, -7.5f, -1.0f, 1, 5, 2);
        this.RightEarTop.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RightEarTop.setTextureSize(128, 64);
        this.RightEarTop.mirror = true;
        this.setRotation(this.RightEarTop, 0.0f, 0.0f, 0.0f);
        this.LeftEarTop = new ModelRenderer(this, 33, 0);
        this.LeftEarTop.addBox(1.5f, -5.5f, -1.0f, 1, 5, 2);
        this.LeftEarTop.setRotationPoint(0.0f, -2.0f, 0.0f);
        this.LeftEarTop.setTextureSize(128, 64);
        this.LeftEarTop.mirror = true;
        this.setRotation(this.LeftEarTop, 0.0f, 0.0f, 0.0f);
        this.HarpGrip = new ModelRenderer(this, 7, 21);
        this.HarpGrip.addBox(-0.5f, -0.5f, -3.0f, 1, 1, 7);
        this.HarpGrip.setRotationPoint(0.0f, 10.5f, 0.0f);
        this.HarpGrip.setTextureSize(128, 64);
        this.HarpGrip.mirror = true;
        this.setRotation(this.HarpGrip, -0.4014257f, 0.0f, 0.0f);
        this.HarpTop1 = new ModelRenderer(this, 7, 30);
        this.HarpTop1.addBox(-0.5f, -1.5f, -2.8f, 1, 2, 1);
        this.HarpTop1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.HarpTop1.setTextureSize(128, 64);
        this.HarpTop1.mirror = true;
        this.setRotation(this.HarpTop1, 0.122173f, 0.0f, 0.0f);
        this.HarpTop2 = new ModelRenderer(this, 7, 30);
        this.HarpTop2.addBox(-0.5f, 1.0f, -2.6f, 1, 2, 1);
        this.HarpTop2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.HarpTop2.setTextureSize(128, 64);
        this.HarpTop2.mirror = true;
        this.setRotation(this.HarpTop2, -0.2094395f, 0.0f, 0.0f);
        this.HarpMiddle1 = new ModelRenderer(this, 12, 30);
        this.HarpMiddle1.addBox(-0.5f, 2.5f, -1.0f, 1, 1, 4);
        this.HarpMiddle1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.HarpMiddle1.setTextureSize(128, 64);
        this.HarpMiddle1.mirror = true;
        this.setRotation(this.HarpMiddle1, 0.6363323f, 0.0f, 0.0f);
        this.HarpMiddle2 = new ModelRenderer(this, 12, 30);
        this.HarpMiddle2.addBox(-0.5f, 2.3f, -2.5f, 1, 1, 4);
        this.HarpMiddle2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.HarpMiddle2.setTextureSize(128, 64);
        this.HarpMiddle2.mirror = true;
        this.setRotation(this.HarpMiddle2, -0.2443461f, 0.0f, 0.0f);
        this.HarpStrings = new ModelRenderer(this, 24, 21);
        this.HarpStrings.addBox(0.0f, 0.0f, -2.1f, 0, 3, 5);
        this.HarpStrings.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.HarpStrings.setTextureSize(128, 64);
        this.HarpStrings.mirror = true;
        this.setRotation(this.HarpStrings, 0.0f, 0.0f, 0.0f);
        this.Neck.addChild(this.Head);
        this.Neck.addChild(this.RightEarBottom);
        this.Neck.addChild(this.RightEarTop);
        this.Neck.addChild(this.LeftEarBottom);
        this.Neck.addChild(this.LeftEarTop);
        this.HarpGrip.addChild(this.HarpTop1);
        this.HarpGrip.addChild(this.HarpTop2);
        this.HarpGrip.addChild(this.HarpMiddle1);
        this.HarpGrip.addChild(this.HarpMiddle2);
        this.HarpGrip.addChild(this.HarpStrings);
        this.RightArm.addChild(this.HarpGrip);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.RightLeg.render(f5);
        this.LeftLeg.render(f5);
        this.Torso.render(f5);
        this.RightArm.render(f5);
        this.LeftArm.render(f5);
        this.Neck.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        Aillen aillen = (Aillen)entity;
        this.Neck.rotateAngleY = f3 / 57.295776f;
        this.Neck.rotateAngleX = f4 / 57.295776f;
        this.RightLeg.rotateAngleX = MathHelper.cos(f * 0.6662f) * 0.2f * f1;
        this.LeftLeg.rotateAngleX = MathHelper.cos(f * 0.6662f + (float)Math.PI) * 0.2f * f1;
        this.RightLeg.rotateAngleY = 0.0f;
        this.LeftLeg.rotateAngleY = 0.0f;
        this.RightArm.rotateAngleX = MathHelper.cos(f * 0.6662f) * 0.2f * f1;
        this.LeftArm.rotateAngleX = MathHelper.cos(f * 0.6662f + (float)Math.PI) * 0.2f * f1;
        this.RightArm.rotateAngleY = 0.0f;
        this.LeftArm.rotateAngleY = 0.0f;
        float f6 = MathHelper.sin(this.onGround * (float)Math.PI);
        float f7 = MathHelper.sin((1.0f - (1.0f - this.onGround) * (1.0f - this.onGround)) * (float)Math.PI);
        this.RightArm.rotateAngleZ = 0.0f;
        this.LeftArm.rotateAngleZ = 0.0f;
        this.RightArm.rotateAngleY = -(0.1f - f6 * 0.6f);
        this.LeftArm.rotateAngleY = 0.1f - f6 * 0.6f;
        this.RightArm.rotateAngleX -= f6 * 1.2f - f7 * 0.4f;
        this.LeftArm.rotateAngleX -= f6 * 1.2f - f7 * 0.4f;
        this.RightArm.rotateAngleZ += MathHelper.cos(f2 * 0.09f) * 0.05f + 0.05f;
        this.LeftArm.rotateAngleZ -= MathHelper.cos(f2 * 0.09f) * 0.05f + 0.05f;
        this.RightArm.rotateAngleX += MathHelper.sin(f2 * 0.067f) * 0.05f;
        this.LeftArm.rotateAngleX -= MathHelper.sin(f2 * 0.067f) * 0.05f;
        if (aillen.breathesFire()) {
            this.RightArm.rotateAngleX = -0.4f;
            this.LeftArm.rotateAngleX = -0.4f;
            this.RightArm.rotateAngleY = 0.5f;
            this.LeftArm.rotateAngleY = -0.5f;
        } else {
            this.RightArm.rotateAngleX = 0.0f;
            this.LeftArm.rotateAngleX = 0.0f;
            this.RightArm.rotateAngleY = 0.0f;
            this.LeftArm.rotateAngleY = 0.0f;
        }
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float f1, float f2, float partialTick) {
        Aillen aillen = (Aillen)entity;
    }

    private float func_78172_a(float p_78172_1_, float p_78172_2_) {
        return (Math.abs(p_78172_1_ % p_78172_2_ - p_78172_2_ * 0.5f) - p_78172_2_ * 0.25f) / (p_78172_2_ * 0.25f);
    }

    private void goToPosition(float original, float positionneeded, float speed) {
        if (original < positionneeded) {
            original += speed;
        }
        if (original > positionneeded) {
            original -= speed;
        }
    }
}

