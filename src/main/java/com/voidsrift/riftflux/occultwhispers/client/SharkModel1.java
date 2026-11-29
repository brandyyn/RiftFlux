package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

final class SharkModel1 extends ModelBase {
    private final ModelRenderer Body;
    private final ModelRenderer Neck;
    private final ModelRenderer HeadTop;
    private final ModelRenderer HeadJaw;
    private final ModelRenderer TailOne;
    private final ModelRenderer TailTwo;
    private final ModelRenderer TailThree;
    private final ModelRenderer TailfinTop;
    private final ModelRenderer TailfinBottom;
    private final ModelRenderer MidTailfinTop;
    private final ModelRenderer MidTailfinBottom;
    private final ModelRenderer RightFin;
    private final ModelRenderer LeftFin;
    private final ModelRenderer DorsalFin;
    private final ModelRenderer Shape1;

    public SharkModel1() {
        this.textureWidth = 128;
        this.textureHeight = 64;
        this.Body = new ModelRenderer(this, 0, 0);
        this.Body.addBox(-4.5f, 0.0f, -7.0f, 9, 9, 14);
        this.Body.setRotationPoint(0.0f, 11.0f, 0.0f);
        this.Body.setTextureSize(128, 64);
        this.Body.mirror = true;
        this.setRotation(this.Body, 0.0f, 0.0f, 0.0f);
        this.Neck = new ModelRenderer(this, 47, 0);
        this.Neck.addBox(-4.0f, 0.5f, -11.0f, 8, 8, 4);
        this.Neck.setRotationPoint(0.0f, 11.0f, 0.0f);
        this.Neck.setTextureSize(128, 64);
        this.Neck.mirror = true;
        this.setRotation(this.Neck, 0.0f, 0.0f, 0.0f);
        this.HeadTop = new ModelRenderer(this, 72, 0);
        this.HeadTop.addBox(-3.5f, 0.0f, -18.0f, 7, 4, 7);
        this.HeadTop.setRotationPoint(0.0f, 11.0f, 0.0f);
        this.HeadTop.setTextureSize(128, 64);
        this.HeadTop.mirror = true;
        this.setRotation(this.HeadTop, 0.0698132f, 0.0f, 0.0f);
        this.HeadJaw = new ModelRenderer(this, 72, 12);
        this.HeadJaw.addBox(-2.5f, 7.0f, -13.5f, 5, 2, 3);
        this.HeadJaw.setRotationPoint(0.0f, 11.0f, 0.0f);
        this.HeadJaw.setTextureSize(128, 64);
        this.HeadJaw.mirror = true;
        this.setRotation(this.HeadJaw, -0.0523599f, 0.0f, 0.0f);
        this.TailOne = new ModelRenderer(this, 0, 24);
        this.TailOne.addBox(-4.0f, 0.0f, 0.0f, 8, 8, 9);
        this.TailOne.setRotationPoint(0.0f, 11.0f, 7.0f);
        this.TailOne.setTextureSize(128, 64);
        this.TailOne.mirror = true;
        this.setRotation(this.TailOne, 0.0f, 0.0f, 0.0f);
        this.TailTwo = new ModelRenderer(this, 0, 42);
        this.TailTwo.addBox(-3.5f, 1.0f, 9.0f, 7, 6, 5);
        this.TailTwo.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.TailTwo.setTextureSize(128, 64);
        this.TailTwo.mirror = true;
        this.setRotation(this.TailTwo, 0.0f, 0.0f, 0.0f);
        this.TailThree = new ModelRenderer(this, 0, 54);
        this.TailThree.addBox(-3.0f, 2.0f, 14.0f, 6, 4, 5);
        this.TailThree.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.TailThree.setTextureSize(128, 64);
        this.TailThree.mirror = true;
        this.setRotation(this.TailThree, 0.0f, 0.0f, 0.0f);
        this.TailfinTop = new ModelRenderer(this, 23, 52);
        this.TailfinTop.addBox(-0.5f, 13.0f, 10.0f, 1, 4, 7);
        this.TailfinTop.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.TailfinTop.setTextureSize(128, 64);
        this.TailfinTop.mirror = true;
        this.setRotation(this.TailfinTop, 0.7853982f, 0.0f, 0.0f);
        this.TailfinBottom = new ModelRenderer(this, 25, 45);
        this.TailfinBottom.addBox(-0.5f, -9.0f, 17.0f, 1, 2, 4);
        this.TailfinBottom.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.TailfinBottom.setTextureSize(128, 64);
        this.TailfinBottom.mirror = true;
        this.setRotation(this.TailfinBottom, -0.6981317f, 0.0f, 0.0f);
        this.MidTailfinTop = new ModelRenderer(this, 35, 24);
        this.MidTailfinTop.addBox(-0.5f, 4.0f, 4.0f, 1, 3, 4);
        this.MidTailfinTop.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.MidTailfinTop.setTextureSize(128, 64);
        this.MidTailfinTop.mirror = true;
        this.setRotation(this.MidTailfinTop, 0.7853982f, 0.0f, 0.0f);
        this.MidTailfinBottom = new ModelRenderer(this, 35, 32);
        this.MidTailfinBottom.addBox(-0.5f, 1.0f, 11.0f, 1, 2, 3);
        this.MidTailfinBottom.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.MidTailfinBottom.setTextureSize(128, 64);
        this.MidTailfinBottom.mirror = true;
        this.setRotation(this.MidTailfinBottom, -0.5235988f, 0.0f, 0.0f);
        this.RightFin = new ModelRenderer(this, 47, 13);
        this.RightFin.addBox(-10.0f, 2.5f, -6.0f, 7, 1, 4);
        this.RightFin.setRotationPoint(0.0f, 11.0f, 0.0f);
        this.RightFin.setTextureSize(128, 64);
        this.RightFin.mirror = true;
        this.setRotation(this.RightFin, 0.0f, 0.4014257f, -0.4363323f);
        this.LeftFin = new ModelRenderer(this, 47, 19);
        this.LeftFin.addBox(3.0f, 3.0f, -6.0f, 7, 1, 4);
        this.LeftFin.setRotationPoint(0.0f, 11.0f, 0.0f);
        this.LeftFin.setTextureSize(128, 64);
        this.LeftFin.mirror = true;
        this.setRotation(this.LeftFin, 0.0f, -0.4014257f, 0.3490659f);
        this.DorsalFin = new ModelRenderer(this, 47, 25);
        this.DorsalFin.addBox(-0.5f, -6.0f, -2.0f, 1, 7, 4);
        this.DorsalFin.setRotationPoint(0.0f, 11.0f, 0.0f);
        this.DorsalFin.setTextureSize(128, 64);
        this.DorsalFin.mirror = true;
        this.setRotation(this.DorsalFin, -0.3490659f, 0.0f, 0.0f);
        this.Shape1 = new ModelRenderer(this, 58, 25);
        this.Shape1.addBox(-3.5f, 5.0f, -16.0f, 7, 1, 8);
        this.Shape1.setRotationPoint(0.0f, 11.0f, 0.0f);
        this.Shape1.setTextureSize(128, 64);
        this.Shape1.mirror = true;
        this.setRotation(this.Shape1, -0.0523599f, 0.0f, 0.0f);
        this.TailOne.addChild(this.TailTwo);
        this.TailTwo.addChild(this.TailThree);
        this.TailThree.addChild(this.TailfinTop);
        this.TailThree.addChild(this.TailfinBottom);
        this.TailOne.addChild(this.MidTailfinTop);
        this.TailOne.addChild(this.MidTailfinBottom);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.Body.render(f5);
        this.Neck.render(f5);
        this.HeadTop.render(f5);
        this.HeadJaw.render(f5);
        this.TailOne.render(f5);
        this.RightFin.render(f5);
        this.LeftFin.render(f5);
        this.DorsalFin.render(f5);
        this.Shape1.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity wank) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, wank);
        this.TailOne.rotateAngleY = -1.0f * this.func_78172_a(f, 19.5f) * f1;
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float f1, float f2, float partialTick) {
        this.TailTwo.rotateAngleY = this.TailOne.rotateAngleY * 0.55f;
        this.TailThree.rotateAngleY = this.TailTwo.rotateAngleY * 0.55f;
    }

    private float func_78172_a(float p_78172_1_, float p_78172_2_) {
        return (Math.abs(p_78172_1_ % p_78172_2_ - p_78172_2_ * 0.5f) - p_78172_2_ * 0.25f) / (p_78172_2_ * 0.25f);
    }
}

