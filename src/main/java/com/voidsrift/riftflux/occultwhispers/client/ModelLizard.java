package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

final class ModelLizard extends ModelBase {
    private final ModelRenderer Body;
    private final ModelRenderer Tail1;
    private final ModelRenderer Tail2;
    private final ModelRenderer Tail3;
    private final ModelRenderer Head;
    private final ModelRenderer FrontRightleg;
    private final ModelRenderer FrontLeftleg;
    private final ModelRenderer BackRightleg;
    private final ModelRenderer BackLeftleg;

    public ModelLizard() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.Body = new ModelRenderer(this, 0, 0);
        this.Body.addBox(-4.0f, -6.5f, -5.0f, 8, 7, 14);
        this.Body.setRotationPoint(0.0f, 21.0f, -2.0f);
        this.Body.setTextureSize(64, 64);
        this.Body.mirror = true;
        this.setRotation(this.Body, 0.0f, 0.0f, 0.0f);
        this.Tail1 = new ModelRenderer(this, 0, 21);
        this.Tail1.addBox(-3.5f, -3.0f, 0.0f, 7, 6, 9);
        this.Tail1.setRotationPoint(0.0f, -3.0f, 9.0f);
        this.Tail1.setTextureSize(64, 64);
        this.Tail1.mirror = true;
        this.setRotation(this.Tail1, -0.0872665f, 0.0f, 0.0f);
        this.Tail2 = new ModelRenderer(this, 32, 21);
        this.Tail2.addBox(-3.0f, -2.5f, 0.0f, 6, 5, 10);
        this.Tail2.setRotationPoint(0.0f, 0.0f, 7.0f);
        this.Tail2.setTextureSize(64, 64);
        this.Tail2.mirror = true;
        this.setRotation(this.Tail2, -0.0523599f, 0.0f, 0.0f);
        this.Tail3 = new ModelRenderer(this, 0, 36);
        this.Tail3.addBox(-2.5f, -2.5f, 0.0f, 5, 5, 11);
        this.Tail3.setRotationPoint(0.0f, 0.0f, 10.0f);
        this.Tail3.setTextureSize(64, 64);
        this.Tail3.mirror = true;
        this.setRotation(this.Tail3, 0.1570796f, 0.0f, 0.0f);
        this.Head = new ModelRenderer(this, 34, 0);
        this.Head.addBox(-3.5f, -3.0f, -8.0f, 7, 6, 8);
        this.Head.setRotationPoint(0.0f, -3.5f, -5.0f);
        this.Head.setTextureSize(64, 64);
        this.Head.mirror = true;
        this.setRotation(this.Head, 0.0f, 0.0f, 0.0f);
        this.FrontRightleg = new ModelRenderer(this, 25, 36);
        this.FrontRightleg.addBox(-9.0f, 0.0f, -3.5f, 9, 0, 7);
        this.FrontRightleg.setRotationPoint(-3.0f, -1.5f, -2.0f);
        this.FrontRightleg.setTextureSize(64, 64);
        this.FrontRightleg.mirror = true;
        this.setRotation(this.FrontRightleg, 0.0f, -0.5235988f, -0.5235988f);
        this.FrontLeftleg = new ModelRenderer(this, 25, 43);
        this.FrontLeftleg.addBox(0.0f, 0.0f, -3.5f, 9, 0, 7);
        this.FrontLeftleg.setRotationPoint(3.0f, -1.5f, -2.0f);
        this.FrontLeftleg.setTextureSize(64, 64);
        this.FrontLeftleg.mirror = true;
        this.setRotation(this.FrontLeftleg, 0.0f, 0.5235988f, 0.5235988f);
        this.BackRightleg = new ModelRenderer(this, 25, 50);
        this.BackRightleg.addBox(-9.0f, 0.0f, -3.5f, 9, 0, 7);
        this.BackRightleg.setRotationPoint(-3.0f, -1.5f, 6.0f);
        this.BackRightleg.setTextureSize(64, 64);
        this.BackRightleg.mirror = true;
        this.setRotation(this.BackRightleg, 0.0f, 0.5235988f, -0.5235988f);
        this.BackLeftleg = new ModelRenderer(this, 25, 57);
        this.BackLeftleg.addBox(0.0f, 0.0f, -3.5f, 9, 0, 7);
        this.BackLeftleg.setRotationPoint(3.0f, -1.5f, 6.0f);
        this.BackLeftleg.setTextureSize(64, 64);
        this.BackLeftleg.mirror = true;
        this.setRotation(this.BackLeftleg, 0.0f, -0.5235988f, 0.5235988f);
        this.Body.addChild(this.Tail1);
        this.Tail1.addChild(this.Tail2);
        this.Tail2.addChild(this.Tail3);
        this.Body.addChild(this.Head);
        this.Body.addChild(this.FrontRightleg);
        this.Body.addChild(this.FrontLeftleg);
        this.Body.addChild(this.BackRightleg);
        this.Body.addChild(this.BackLeftleg);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        if (this.isChild) {
            float f6 = 2.0f;
            GL11.glPushMatrix();
            GL11.glScalef(1.0f / f6, 1.0f / f6, 1.0f / f6);
            GL11.glTranslatef(0.0f, 24.0f * f5, 0.0f);
            try {
                this.Body.render(f5);
            } finally {
                GL11.glPopMatrix();
            }
        } else {
            this.Body.render(f5);
        }
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.Head.rotateAngleY = f3 / 57.295776f;
        this.Head.rotateAngleX = f4 / 57.295776f;
        this.FrontRightleg.rotateAngleY = MathHelper.cos(f * 0.6662f) * 0.98f * f1 * -1.0f;
        this.BackLeftleg.rotateAngleY = MathHelper.cos(f * 0.6662f + (float)Math.PI) * 0.98f * f1 * -1.0f;
        this.FrontRightleg.rotateAngleX = 0.0f;
        this.BackLeftleg.rotateAngleX = 0.0f;
        this.BackRightleg.rotateAngleY = MathHelper.cos(f * 0.6662f) * 0.98f * f1;
        this.FrontLeftleg.rotateAngleY = MathHelper.cos(f * 0.6662f + (float)Math.PI) * 0.98f * f1;
        this.BackRightleg.rotateAngleX = 0.0f;
        this.FrontLeftleg.rotateAngleX = 0.0f;
    }
}

