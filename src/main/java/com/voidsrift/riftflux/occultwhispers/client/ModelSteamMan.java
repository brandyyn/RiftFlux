package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelSteamMan
extends ModelBase {
    ModelRenderer head;
    ModelRenderer body;
    ModelRenderer rightarm;
    ModelRenderer leftarm;
    ModelRenderer Launcher;
    ModelRenderer rightleg;
    ModelRenderer leftleg;

    public ModelSteamMan() {
        this.textureWidth = 128;
        this.textureHeight = 128;
        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-4.0f, -8.0f, -4.0f, 7, 7, 7);
        this.head.setRotationPoint(0.5f, 1.0f, 0.5f);
        this.head.setTextureSize(128, 128);
        this.head.mirror = true;
        this.setRotation(this.head, 0.0f, 0.0f, 0.0f);
        this.body = new ModelRenderer(this, 24, 16);
        this.body.addBox(-4.0f, 0.0f, -2.0f, 8, 12, 4);
        this.body.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.body.setTextureSize(128, 128);
        this.body.mirror = true;
        this.setRotation(this.body, 0.0f, 0.0f, 0.0f);
        this.rightarm = new ModelRenderer(this, 48, 16);
        this.rightarm.addBox(-3.0f, -2.0f, -2.0f, 3, 12, 3);
        this.rightarm.setRotationPoint(-4.0f, 2.0f, 0.5f);
        this.rightarm.setTextureSize(128, 128);
        this.rightarm.mirror = true;
        this.setRotation(this.rightarm, 0.0f, 0.0f, 0.0f);
        this.leftarm = new ModelRenderer(this, 60, 16);
        this.leftarm.addBox(-1.0f, -2.0f, -2.0f, 3, 12, 3);
        this.leftarm.setRotationPoint(5.0f, 2.0f, 0.5f);
        this.leftarm.setTextureSize(128, 128);
        this.leftarm.mirror = true;
        this.setRotation(this.leftarm, 0.0f, 0.0f, 0.0f);
        this.Launcher = new ModelRenderer(this, 0, 32);
        this.Launcher.addBox(0.0f, 0.0f, 0.0f, 5, 5, 9);
        this.Launcher.setRotationPoint(-8.6f, -5.0f, -5.0f);
        this.Launcher.setTextureSize(128, 128);
        this.Launcher.mirror = true;
        this.setRotation(this.Launcher, 0.0f, 0.0f, 0.0f);
        this.rightleg = new ModelRenderer(this, 0, 17);
        this.rightleg.addBox(0.0f, 0.0f, 0.0f, 3, 12, 3);
        this.rightleg.setRotationPoint(-3.533333f, 12.0f, -1.5f);
        this.rightleg.setTextureSize(128, 128);
        this.rightleg.mirror = true;
        this.setRotation(this.rightleg, 0.0f, 0.0f, 0.0f);
        this.leftleg = new ModelRenderer(this, 12, 17);
        this.leftleg.addBox(0.0f, 0.0f, 0.0f, 3, 12, 3);
        this.leftleg.setRotationPoint(0.5f, 12.0f, -1.5f);
        this.leftleg.setTextureSize(128, 128);
        this.leftleg.mirror = true;
        this.setRotation(this.leftleg, 0.0f, 0.0f, 0.0f);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5);
        this.head.render(f5);
        this.body.render(f5);
        this.rightarm.render(f5);
        this.leftarm.render(f5);
        this.Launcher.render(f5);
        this.rightleg.render(f5);
        this.leftleg.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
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

