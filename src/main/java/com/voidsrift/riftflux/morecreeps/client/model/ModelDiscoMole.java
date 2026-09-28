package com.voidsrift.riftflux.morecreeps.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/** 1.2.5 Disco Mole: a small mole in shades, arms raised in a disco pose. */
@SideOnly(Side.CLIENT)
public class ModelDiscoMole extends ModelBase {
    public ModelRenderer moleHead;
    public ModelRenderer body;
    public ModelRenderer snout;
    public ModelRenderer tail;
    public ModelRenderer legR;
    public ModelRenderer legL;
    public ModelRenderer armR;
    public ModelRenderer handR;
    public ModelRenderer armL;
    public ModelRenderer handL;
    public ModelRenderer glasses;
    public ModelRenderer nose;

    public ModelDiscoMole() {
        moleHead = new ModelRenderer(this, 0, 0);
        moleHead.addBox(-2.0F, -4.0F, -4.0F, 4, 4, 4);
        moleHead.setRotationPoint(0.0F, 13.0F, 0.0F);
        body = new ModelRenderer(this, 0, 8);
        body.addBox(-2.0F, -4.0F, -2.0F, 4, 8, 4);
        body.setRotationPoint(0.0F, 17.0F, 0.0F);
        snout = new ModelRenderer(this, 0, 20);
        snout.addBox(-1.0F, -2.0F, -7.0F, 2, 2, 3);
        snout.setRotationPoint(0.0F, 13.0F, 0.0F);
        tail = new ModelRenderer(this, 8, 25);
        tail.addBox(0.0F, 0.0F, 0.0F, 1, 1, 3);
        tail.setRotationPoint(0.0F, 20.0F, 2.0F);
        legR = new ModelRenderer(this, 0, 25);
        legR.addBox(-2.0F, 0.0F, -1.0F, 2, 3, 2);
        legR.setRotationPoint(-2.0F, 21.0F, 0.0F);
        legL = new ModelRenderer(this, 0, 25);
        legL.addBox(0.0F, 0.0F, -1.0F, 2, 3, 2);
        legL.setRotationPoint(1.0F, 21.0F, 0.0F);
        armR = new ModelRenderer(this, 16, 0);
        armR.addBox(-2.0F, 0.0F, -1.0F, 2, 3, 2);
        armR.setRotationPoint(-2.0F, 14.0F, -0.5F);
        handR = new ModelRenderer(this, 16, 5);
        handR.addBox(-2.0F, 3.0F, -0.5F, 2, 2, 1);
        handR.setRotationPoint(-2.0F, 14.0F, -0.5F);
        armL = new ModelRenderer(this, 16, 0);
        armL.addBox(0.0F, 0.0F, -1.0F, 2, 3, 2);
        armL.setRotationPoint(2.0F, 14.0F, -0.5F);
        handL = new ModelRenderer(this, 16, 5);
        handL.addBox(0.0F, 3.0F, -0.5F, 2, 2, 1);
        handL.setRotationPoint(2.0F, 14.0F, -0.5F);
        glasses = new ModelRenderer(this, 24, 0);
        glasses.addBox(-2.0F, -3.2F, -5.0F, 4, 2, 4, 0.25F);
        glasses.setRotationPoint(0.0F, 13.0F, 0.0F);
        nose = new ModelRenderer(this, 10, 20);
        nose.addBox(-0.5F, -1.8F, -8.0F, 1, 1, 1);
        nose.setRotationPoint(0.0F, 13.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        moleHead.render(f5);
        body.render(f5);
        snout.render(f5);
        tail.render(f5);
        legR.render(f5);
        legL.render(f5);
        armR.render(f5);
        handR.render(f5);
        armL.render(f5);
        handL.render(f5);
        glasses.render(f5);
        nose.render(f5);
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        float yaw = f3 / (180F / (float) Math.PI);
        float pitch = f4 / (180F / (float) Math.PI);
        moleHead.rotateAngleY = yaw;
        nose.rotateAngleY = yaw;
        snout.rotateAngleY = yaw;
        glasses.rotateAngleY = yaw;
        moleHead.rotateAngleX = pitch;
        nose.rotateAngleX = pitch;
        snout.rotateAngleX = pitch;
        glasses.rotateAngleX = pitch;

        armR.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 2.0F * f1 * 0.5F;
        armL.rotateAngleX = MathHelper.cos(f * 0.6662F) * 2.0F * f1 * 0.5F;
        legR.rotateAngleX = MathHelper.cos(f * 0.6662F) * 1.4F * f1;
        legL.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * f1;
        body.rotateAngleX = 0.0F;

        armR.rotateAngleZ = MathHelper.cos(f2 * 0.09F) * 0.05F + 0.05F;
        armL.rotateAngleZ = -(MathHelper.cos(f2 * 0.09F) * 0.05F + 0.05F);
        handR.rotateAngleZ = armR.rotateAngleZ;
        handL.rotateAngleZ = armL.rotateAngleZ;
        armR.rotateAngleX += MathHelper.sin(f2 * 0.067F) * 0.05F - 0.8470667F;
        armL.rotateAngleX -= MathHelper.sin(f2 * 0.067F) * 0.05F + 0.8470667F;
        handR.rotateAngleX = armR.rotateAngleX;
        handL.rotateAngleX = armL.rotateAngleX;
    }
}
