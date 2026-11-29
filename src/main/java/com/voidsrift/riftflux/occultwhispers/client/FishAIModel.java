package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

final class FishAIModel extends ModelBase {
    private final ModelRenderer FishBaseBody;
    private final ModelRenderer HeadOne;
    private final ModelRenderer HeadTwo;
    private final ModelRenderer TailOne;
    private final ModelRenderer TailTwo;
    private final ModelRenderer TailThree;
    private final ModelRenderer TailFin;
    private final ModelRenderer DorsalFin;
    private final ModelRenderer RightFin;
    private final ModelRenderer LeftFin;
    private final ModelRenderer PufferFishBody;

    public FishAIModel() {
        this.textureWidth = 128;
        this.textureHeight = 128;
        this.FishBaseBody = new ModelRenderer(this, 0, 0);
        this.FishBaseBody.addBox(0.0f, 0.0f, 0.0f, 2, 4, 4);
        this.FishBaseBody.setRotationPoint(-1.5f, 21.0f, -1.0f);
        this.FishBaseBody.setTextureSize(128, 128);
        this.FishBaseBody.mirror = true;
        this.setRotation(this.FishBaseBody, 0.0f, 0.0f, 0.0f);
        this.HeadOne = new ModelRenderer(this, 13, 0);
        this.HeadOne.addBox(0.0f, 0.0f, 0.0f, 1, 3, 2);
        this.HeadOne.setRotationPoint(-1.0f, 21.5f, -3.0f);
        this.HeadOne.setTextureSize(128, 128);
        this.HeadOne.mirror = true;
        this.setRotation(this.HeadOne, 0.0f, 0.0f, 0.0f);
        this.HeadTwo = new ModelRenderer(this, 20, 0);
        this.HeadTwo.addBox(0.0f, 0.0f, 0.0f, 1, 2, 1);
        this.HeadTwo.setRotationPoint(-1.0f, 22.0f, -4.0f);
        this.HeadTwo.setTextureSize(128, 128);
        this.HeadTwo.mirror = true;
        this.setRotation(this.HeadTwo, 0.0f, 0.0f, 0.0f);
        this.TailOne = new ModelRenderer(this, 0, 10);
        this.TailOne.addBox(0.0f, 0.0f, 0.0f, 1, 3, 2);
        this.TailOne.setRotationPoint(-1.0f, 21.5f, 3.0f);
        this.TailOne.setTextureSize(128, 128);
        this.TailOne.mirror = true;
        this.setRotation(this.TailOne, 0.0f, 0.0f, 0.0f);
        this.TailTwo = new ModelRenderer(this, 0, 15);
        this.TailTwo.addBox(0.0f, 0.0f, 0.0f, 1, 2, 1);
        this.TailTwo.setRotationPoint(-1.0f, 22.0f, 5.0f);
        this.TailTwo.setTextureSize(128, 128);
        this.TailTwo.mirror = true;
        this.setRotation(this.TailTwo, 0.0f, 0.0f, 0.0f);
        this.TailThree = new ModelRenderer(this, 0, 19);
        this.TailThree.addBox(0.0f, 0.0f, 0.0f, 1, 1, 1);
        this.TailThree.setRotationPoint(-1.0f, 22.5f, 6.0f);
        this.TailThree.setTextureSize(128, 128);
        this.TailThree.mirror = true;
        this.setRotation(this.TailThree, 0.0f, 0.0f, 0.0f);
        this.TailFin = new ModelRenderer(this, 8, 10);
        this.TailFin.addBox(0.0f, 0.0f, 0.0f, 0, 3, 2);
        this.TailFin.setRotationPoint(-0.5f, 21.5f, 7.0f);
        this.TailFin.setTextureSize(128, 128);
        this.TailFin.mirror = true;
        this.setRotation(this.TailFin, 0.0f, 0.0f, 0.0f);
        this.DorsalFin = new ModelRenderer(this, 8, 16);
        this.DorsalFin.addBox(0.0f, 0.0f, 0.0f, 0, 3, 6);
        this.DorsalFin.setRotationPoint(-0.5f, 19.0f, -1.0f);
        this.DorsalFin.setTextureSize(128, 128);
        this.DorsalFin.mirror = true;
        this.setRotation(this.DorsalFin, 0.0f, 0.0f, 0.0f);
        this.RightFin = new ModelRenderer(this, 13, 5);
        this.RightFin.addBox(0.0f, 0.0f, 0.0f, 2, 0, 3);
        this.RightFin.setRotationPoint(-3.2f, 24.0f, -0.5f);
        this.RightFin.setTextureSize(128, 128);
        this.RightFin.mirror = true;
        this.setRotation(this.RightFin, 0.0f, 0.0f, -0.5235988f);
        this.LeftFin = new ModelRenderer(this, 13, 9);
        this.LeftFin.addBox(0.0f, 0.0f, 0.0f, 2, 0, 3);
        this.LeftFin.setRotationPoint(0.5f, 23.01f, -0.5f);
        this.LeftFin.setTextureSize(128, 128);
        this.LeftFin.mirror = true;
        this.setRotation(this.LeftFin, 0.0f, 0.0f, 0.5235988f);
        this.PufferFishBody = new ModelRenderer(this, 8, 26);
        this.PufferFishBody.addBox(0.0f, 0.0f, 0.0f, 3, 3, 6);
        this.PufferFishBody.setRotationPoint(-2.0f, 21.5f, -1.3f);
        this.PufferFishBody.setTextureSize(128, 128);
        this.PufferFishBody.mirror = true;
        this.setRotation(this.PufferFishBody, 0.0f, 0.0f, 0.0f);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5);
        this.FishBaseBody.render(f5);
        this.HeadOne.render(f5);
        this.HeadTwo.render(f5);
        this.TailOne.render(f5);
        this.TailTwo.render(f5);
        this.TailThree.render(f5);
        this.TailFin.render(f5);
        this.DorsalFin.render(f5);
        this.RightFin.render(f5);
        this.LeftFin.render(f5);
        this.PufferFishBody.render(f5);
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

