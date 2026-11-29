package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelDeerskull
extends ModelBiped {
    ModelRenderer skulltop = new ModelRenderer(this, 0, 34);
    ModelRenderer skullbottom;
    ModelRenderer antlerrightone;
    ModelRenderer antlerleftone;
    ModelRenderer angtlerrighttwo;
    ModelRenderer antlerlefttwo;
    ModelRenderer antlerrightthree;
    ModelRenderer antlerleftthree;
    ModelRenderer antlerrightfour;
    ModelRenderer antlerleftfour;
    ModelRenderer antlerrightfive;
    ModelRenderer antlerleftfive;

    public ModelDeerskull(float expand) {
        super(expand, 0.0f, 128, 128);
        this.skulltop.addBox(-4.5f, -5.0f, -5.0f, 9, 5, 10);
        this.skulltop.setRotationPoint(0.0f, -4.0f, 0.0f);
        this.skulltop.setTextureSize(64, 32);
        this.skulltop.mirror = true;
        this.setRotation(this.skulltop, 0.1570796f, 0.0f, 0.0f);
        this.skullbottom = new ModelRenderer(this, 38, 40);
        this.skullbottom.addBox(-3.5f, -5.0f, -9.0f, 7, 4, 5);
        this.skullbottom.setRotationPoint(0.0f, -4.0f, 0.0f);
        this.skullbottom.setTextureSize(64, 32);
        this.skullbottom.mirror = true;
        this.setRotation(this.skullbottom, 0.2792527f, 0.0f, 0.0f);
        this.antlerrightone = new ModelRenderer(this, 38, 34);
        this.antlerrightone.addBox(-9.0f, -5.0f, 2.0f, 6, 2, 2);
        this.antlerrightone.setRotationPoint(0.0f, -4.0f, 0.0f);
        this.antlerrightone.setTextureSize(64, 32);
        this.antlerrightone.mirror = true;
        this.setRotation(this.antlerrightone, 0.0f, -0.3839724f, 0.2443461f);
        this.antlerleftone = new ModelRenderer(this, 38, 34);
        this.antlerleftone.addBox(3.0f, -5.0f, 2.0f, 6, 2, 2);
        this.antlerleftone.setRotationPoint(0.0f, -4.0f, 0.0f);
        this.antlerleftone.setTextureSize(64, 32);
        this.antlerleftone.mirror = true;
        this.setRotation(this.antlerleftone, 0.0f, 0.3839724f, -0.2443461f);
        this.angtlerrighttwo = new ModelRenderer(this, 62, 34);
        this.angtlerrighttwo.addBox(-8.0f, -7.4f, -8.5f, 2, 2, 6);
        this.angtlerrighttwo.setRotationPoint(0.0f, -4.0f, 0.0f);
        this.angtlerrighttwo.setTextureSize(64, 32);
        this.angtlerrighttwo.mirror = true;
        this.setRotation(this.angtlerrighttwo, 0.1047198f, 0.4363323f, 0.0f);
        this.antlerlefttwo = new ModelRenderer(this, 62, 34);
        this.antlerlefttwo.addBox(6.0f, -7.4f, -8.5f, 2, 2, 6);
        this.antlerlefttwo.setRotationPoint(0.0f, -4.0f, 0.0f);
        this.antlerlefttwo.setTextureSize(64, 32);
        this.antlerlefttwo.mirror = true;
        this.setRotation(this.antlerlefttwo, 0.1047198f, -0.4363323f, 0.0f);
        this.antlerrightthree = new ModelRenderer(this, 62, 34);
        this.antlerrightthree.addBox(-10.5f, -4.0f, -12.5f, 1, 1, 6);
        this.antlerrightthree.setRotationPoint(0.0f, -4.0f, 0.0f);
        this.antlerrightthree.setTextureSize(64, 32);
        this.antlerrightthree.mirror = true;
        this.setRotation(this.antlerrightthree, -0.4886922f, 0.0f, 0.0f);
        this.antlerleftthree = new ModelRenderer(this, 62, 34);
        this.antlerleftthree.addBox(9.5f, -4.0f, -12.5f, 1, 1, 6);
        this.antlerleftthree.setRotationPoint(0.0f, -4.0f, 0.0f);
        this.antlerleftthree.setTextureSize(64, 32);
        this.antlerleftthree.mirror = true;
        this.setRotation(this.antlerleftthree, -0.4886922f, 0.0f, 0.0f);
        this.antlerrightfour = new ModelRenderer(this, 62, 34);
        this.antlerrightfour.addBox(-7.5f, -13.0f, -4.5f, 1, 6, 1);
        this.antlerrightfour.setRotationPoint(0.0f, -4.0f, 0.0f);
        this.antlerrightfour.setTextureSize(64, 32);
        this.antlerrightfour.mirror = true;
        this.setRotation(this.antlerrightfour, 0.1570796f, 0.4363323f, 0.0f);
        this.antlerleftfour = new ModelRenderer(this, 62, 34);
        this.antlerleftfour.addBox(6.5f, -13.0f, -4.5f, 1, 6, 1);
        this.antlerleftfour.setRotationPoint(0.0f, -4.0f, 0.0f);
        this.antlerleftfour.setTextureSize(64, 32);
        this.antlerleftfour.mirror = true;
        this.setRotation(this.antlerleftfour, 0.1570796f, -0.4363323f, 0.0f);
        this.antlerrightfive = new ModelRenderer(this, 62, 34);
        this.antlerrightfive.addBox(-7.0f, -10.0f, 2.5f, 1, 6, 1);
        this.antlerrightfive.setRotationPoint(0.0f, -4.0f, 0.0f);
        this.antlerrightfive.setTextureSize(64, 32);
        this.antlerrightfive.mirror = true;
        this.setRotation(this.antlerrightfive, 0.0f, -0.3839724f, 0.2443461f);
        this.antlerleftfive = new ModelRenderer(this, 62, 34);
        this.antlerleftfive.addBox(6.0f, -10.0f, 2.5f, 1, 6, 1);
        this.antlerleftfive.setRotationPoint(0.0f, -4.0f, 0.0f);
        this.antlerleftfive.setTextureSize(64, 32);
        this.antlerleftfive.mirror = true;
        this.setRotation(this.antlerleftfive, 0.0f, 0.3839724f, -0.2443461f);
        this.bipedHead.addChild(this.skulltop);
        this.bipedHead.addChild(this.skullbottom);
        this.bipedHead.addChild(this.antlerrightone);
        this.bipedHead.addChild(this.antlerleftone);
        this.bipedHead.addChild(this.angtlerrighttwo);
        this.bipedHead.addChild(this.antlerlefttwo);
        this.bipedHead.addChild(this.antlerrightthree);
        this.bipedHead.addChild(this.antlerleftthree);
        this.bipedHead.addChild(this.antlerrightfour);
        this.bipedHead.addChild(this.antlerleftfour);
        this.bipedHead.addChild(this.antlerrightfive);
        this.bipedHead.addChild(this.antlerleftfive);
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

