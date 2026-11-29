package com.voidsrift.riftflux.occultwhispers.client;

import com.voidsrift.riftflux.occultwhispers.OccultSnare;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

final class ModelSnareroots extends ModelBase {
    private final ModelRenderer TopRoot1;
    private final ModelRenderer TopRoot2;
    private final ModelRenderer TopRoot3;
    private final ModelRenderer GrabRoot1One;
    private final ModelRenderer GrabRoot1Two;
    private final ModelRenderer GrabRoot1Three;
    private final ModelRenderer GrabRoot2One;
    private final ModelRenderer GrabRoot2Two;
    private final ModelRenderer GrabRoot2Three;
    private final ModelRenderer GrabRoot3One;
    private final ModelRenderer GrabRoot3Two;
    private final ModelRenderer GrabRoot3Three;

    public ModelSnareroots() {
        this.textureWidth = 128;
        this.textureHeight = 128;
        this.TopRoot1 = new ModelRenderer(this, 0, 0);
        this.TopRoot1.addBox(0.0f, 0.0f, 0.0f, 2, 2, 0);
        this.TopRoot1.setRotationPoint(0.0f, 22.0f, -4.0f);
        this.TopRoot1.setTextureSize(128, 128);
        this.TopRoot1.mirror = true;
        this.setRotation(this.TopRoot1, 0.0f, 0.0f, 0.0f);
        this.TopRoot2 = new ModelRenderer(this, 0, 2);
        this.TopRoot2.addBox(0.0f, 0.0f, 0.0f, 2, 2, 0);
        this.TopRoot2.setRotationPoint(-4.0f, 22.0f, 2.0f);
        this.TopRoot2.setTextureSize(128, 128);
        this.TopRoot2.mirror = true;
        this.setRotation(this.TopRoot2, 0.0f, -0.6108652f, 0.0f);
        this.TopRoot3 = new ModelRenderer(this, 0, 4);
        this.TopRoot3.addBox(0.0f, 0.0f, 0.0f, 3, 2, 0);
        this.TopRoot3.setRotationPoint(3.0f, 22.0f, 5.0f);
        this.TopRoot3.setTextureSize(128, 128);
        this.TopRoot3.mirror = true;
        this.setRotation(this.TopRoot3, 0.0f, 0.6981317f, 0.0f);
        this.GrabRoot1One = new ModelRenderer(this, 0, 9);
        this.GrabRoot1One.addBox(0.0f, -4.0f, 0.0f, 1, 4, 1);
        this.GrabRoot1One.setRotationPoint(0.0f, 24.0f, -4.0f);
        this.GrabRoot1One.setTextureSize(128, 128);
        this.GrabRoot1One.mirror = true;
        this.setRotation(this.GrabRoot1One, 0.2443461f, 0.0f, 0.0f);
        this.GrabRoot1Two = new ModelRenderer(this, 4, 8);
        this.GrabRoot1Two.addBox(0.0f, -8.5f, -2.0f, 1, 5, 1);
        this.GrabRoot1Two.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.GrabRoot1Two.setTextureSize(128, 128);
        this.GrabRoot1Two.mirror = true;
        this.setRotation(this.GrabRoot1Two, -0.2617994f, 0.0f, 0.0f);
        this.GrabRoot1Three = new ModelRenderer(this, 8, 7);
        this.GrabRoot1Three.addBox(0.0f, -14.0f, 1.5f, 1, 6, 1);
        this.GrabRoot1Three.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.GrabRoot1Three.setTextureSize(128, 128);
        this.GrabRoot1Three.mirror = true;
        this.setRotation(this.GrabRoot1Three, 0.1570796f, 0.0f, 0.0f);
        this.GrabRoot2One = new ModelRenderer(this, 0, 19);
        this.GrabRoot2One.addBox(0.0f, -5.0f, -1.0f, 1, 5, 1);
        this.GrabRoot2One.setRotationPoint(-3.5f, 24.0f, 3.0f);
        this.GrabRoot2One.setTextureSize(128, 128);
        this.GrabRoot2One.mirror = true;
        this.setRotation(this.GrabRoot2One, -0.1570796f, -0.6108652f, 0.0f);
        this.GrabRoot2Two = new ModelRenderer(this, 4, 20);
        this.GrabRoot2Two.addBox(0.0f, -8.5f, 0.7f, 1, 4, 1);
        this.GrabRoot2Two.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.GrabRoot2Two.setTextureSize(128, 128);
        this.GrabRoot2Two.mirror = true;
        this.setRotation(this.GrabRoot2Two, 0.1919862f, -0.6108652f, 0.0f);
        this.GrabRoot2Three = new ModelRenderer(this, 8, 17);
        this.GrabRoot2Three.addBox(0.0f, -15.0f, -2.3f, 1, 7, 1);
        this.GrabRoot2Three.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.GrabRoot2Three.setTextureSize(128, 128);
        this.GrabRoot2Three.mirror = true;
        this.setRotation(this.GrabRoot2Three, -0.1745329f, -0.6108652f, 0.0f);
        this.GrabRoot3One = new ModelRenderer(this, 0, 29);
        this.GrabRoot3One.addBox(0.0f, -3.0f, 0.0f, 1, 3, 1);
        this.GrabRoot3One.setRotationPoint(4.0f, 24.0f, 4.0f);
        this.GrabRoot3One.setTextureSize(128, 128);
        this.GrabRoot3One.mirror = true;
        this.setRotation(this.GrabRoot3One, 0.296706f, 0.6981317f, 0.0f);
        this.GrabRoot3Two = new ModelRenderer(this, 4, 28);
        this.GrabRoot3Two.addBox(0.0f, -6.5f, -1.4f, 1, 4, 1);
        this.GrabRoot3Two.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.GrabRoot3Two.setTextureSize(128, 128);
        this.GrabRoot3Two.mirror = true;
        this.setRotation(this.GrabRoot3Two, -0.2094395f, 0.6981317f, 0.0f);
        this.GrabRoot3Three = new ModelRenderer(this, 8, 28);
        this.GrabRoot3Three.addBox(0.0f, -10.3f, 0.8f, 1, 4, 1);
        this.GrabRoot3Three.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.GrabRoot3Three.setTextureSize(128, 128);
        this.GrabRoot3Three.mirror = true;
        this.setRotation(this.GrabRoot3Three, 0.1396263f, 0.6981317f, 0.0f);
        this.GrabRoot1One.addChild(this.GrabRoot1Two);
        this.GrabRoot1One.addChild(this.GrabRoot1Three);
        this.GrabRoot2One.addChild(this.GrabRoot2Two);
        this.GrabRoot2One.addChild(this.GrabRoot2Three);
        this.GrabRoot3One.addChild(this.GrabRoot3Two);
        this.GrabRoot3One.addChild(this.GrabRoot3Three);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.TopRoot1.render(f5);
        this.TopRoot2.render(f5);
        this.TopRoot3.render(f5);
        this.GrabRoot1One.render(f5);
        this.GrabRoot2One.render(f5);
        this.GrabRoot3One.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float f1, float f2, float partialTick) {
        OccultSnare roots = (OccultSnare)entity;
        if (roots.getSnaredStatus()) {
            this.GrabRoot1One.isHidden = false;
            this.GrabRoot2One.isHidden = false;
            this.GrabRoot3One.isHidden = false;
        } else {
            this.GrabRoot1One.isHidden = true;
            this.GrabRoot2One.isHidden = true;
            this.GrabRoot3One.isHidden = true;
        }
    }
}

