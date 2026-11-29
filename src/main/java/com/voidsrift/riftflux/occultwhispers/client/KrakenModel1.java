package com.voidsrift.riftflux.occultwhispers.client;

import com.voidsrift.riftflux.occultwhispers.OccultKraken;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

final class KrakenModel1
extends ModelBase {
    ModelRenderer Head;
    ModelRenderer HeadFinOne;
    ModelRenderer HeadFinTwo;
    ModelRenderer HeadFinThree;
    ModelRenderer HeadFins;
    ModelRenderer Tentacle1One;
    ModelRenderer Tentacle1Two;
    ModelRenderer Tentacle1Three;
    ModelRenderer Tentacle2One;
    ModelRenderer Tentacle2Two;
    ModelRenderer Tentacle2Three;
    ModelRenderer Tentacle3One;
    ModelRenderer Tentacle3Two;
    ModelRenderer Tentacle3Three;
    ModelRenderer Tentacle4One;
    ModelRenderer Tentacle4Two;
    ModelRenderer Tentacle4Three;
    ModelRenderer Tentacle5One;
    ModelRenderer Tentacle5Two;
    ModelRenderer Tentacle5Three;
    ModelRenderer Tentacle6One;
    ModelRenderer Tentacle6Two;
    ModelRenderer Tentacle6Three;
    ModelRenderer Tentacle7One;
    ModelRenderer Tentacle7Two;
    ModelRenderer Tentacle7Three;
    ModelRenderer Tentacle8One;
    ModelRenderer Tentacle8Two;
    ModelRenderer Tentacle8Three;
    private int tentmovecount = 140;
    private String tentmovemode = "negative";
    private float objPitch = 0.0f;

    public KrakenModel1() {
        int b0 = -16;
        this.textureWidth = 128;
        this.textureHeight = 128;
        this.Head = new ModelRenderer(this, 0, 0);
        this.Head.addBox(-6.0f, -20.0f, -6.0f, 12, 20, 12);
        this.Head.setTextureSize(128, 128);
        this.Head.mirror = true;
        this.Head.rotateAngleY += (float)(24 + b0);
        this.HeadFinOne = new ModelRenderer(this, 0, 32);
        this.HeadFinOne.addBox(-5.5f, -32.0f, -5.5f, 11, 12, 11);
        this.HeadFinOne.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.HeadFinOne.setTextureSize(128, 128);
        this.HeadFinOne.mirror = true;
        this.setRotation(this.HeadFinOne, 0.0f, 0.0f, 0.0f);
        this.HeadFinTwo = new ModelRenderer(this, 0, 55);
        this.HeadFinTwo.addBox(-5.0f, -40.0f, -5.0f, 10, 8, 10);
        this.HeadFinTwo.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.HeadFinTwo.setTextureSize(128, 128);
        this.HeadFinTwo.mirror = true;
        this.setRotation(this.HeadFinTwo, 0.0f, 0.0f, 0.0f);
        this.HeadFinThree = new ModelRenderer(this, 0, 73);
        this.HeadFinThree.addBox(-4.5f, -47.0f, -4.5f, 9, 7, 9);
        this.HeadFinThree.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.HeadFinThree.setTextureSize(128, 128);
        this.HeadFinThree.mirror = true;
        this.setRotation(this.HeadFinThree, 0.0f, 0.0f, 0.0f);
        this.HeadFins = new ModelRenderer(this, 0, 89);
        this.HeadFins.addBox(-8.5f, -46.9f, -2.0f, 17, 10, 3);
        this.HeadFins.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.HeadFins.setTextureSize(128, 128);
        this.HeadFins.mirror = true;
        this.setRotation(this.HeadFins, 0.0f, 0.0f, 0.0f);
        this.Tentacle1One = new ModelRenderer(this, 57, 0);
        this.Tentacle1One.addBox(-1.5f, 0.0f, -1.5f, 3, 18, 3);
        this.Tentacle1One.setRotationPoint(0.0f, -1.0f, -6.0f);
        this.Tentacle1One.setTextureSize(128, 128);
        this.Tentacle1One.mirror = true;
        this.setRotation(this.Tentacle1One, 0.0f, 0.0f, 0.0f);
        this.Tentacle1Two = new ModelRenderer(this, 61, 4);
        this.Tentacle1Two.addBox(-1.0f, 0.0f, -1.0f, 2, 14, 2);
        this.Tentacle1Two.setRotationPoint(0.0f, 16.0f, 0.0f);
        this.Tentacle1Two.setTextureSize(128, 128);
        this.Tentacle1Two.mirror = true;
        this.setRotation(this.Tentacle1Two, 0.0f, 0.0f, 0.0f);
        this.Tentacle1Three = new ModelRenderer(this, 66, 10);
        this.Tentacle1Three.addBox(-0.5f, 0.0f, -0.5f, 1, 10, 1);
        this.Tentacle1Three.setRotationPoint(0.0f, 14.0f, 0.0f);
        this.Tentacle1Three.setTextureSize(128, 128);
        this.Tentacle1Three.mirror = true;
        this.setRotation(this.Tentacle1Three, 0.0f, 0.0f, 0.0f);
        this.Tentacle2One = new ModelRenderer(this, 57, 0);
        this.Tentacle2One.addBox(-1.5f, 0.0f, -1.5f, 3, 18, 3);
        this.Tentacle2One.setRotationPoint(5.0f, -1.0f, -5.0f);
        this.Tentacle2One.setTextureSize(128, 128);
        this.Tentacle2One.mirror = true;
        this.setRotation(this.Tentacle2One, 0.0f, -0.7853982f, 0.0f);
        this.Tentacle2Two = new ModelRenderer(this, 61, 4);
        this.Tentacle2Two.addBox(-1.0f, 0.0f, -1.0f, 2, 14, 2);
        this.Tentacle2Two.setRotationPoint(0.0f, 16.0f, 0.0f);
        this.Tentacle2Two.setTextureSize(128, 128);
        this.Tentacle2Two.mirror = true;
        this.setRotation(this.Tentacle2Two, 0.0f, 0.0f, 0.0f);
        this.Tentacle2Three = new ModelRenderer(this, 66, 10);
        this.Tentacle2Three.addBox(-0.5f, 0.0f, -0.5f, 1, 10, 1);
        this.Tentacle2Three.setRotationPoint(0.0f, 14.0f, 0.0f);
        this.Tentacle2Three.setTextureSize(128, 128);
        this.Tentacle2Three.mirror = true;
        this.setRotation(this.Tentacle2Three, 0.0f, 0.0f, 0.0f);
        this.Tentacle3One = new ModelRenderer(this, 57, 0);
        this.Tentacle3One.addBox(-1.5f, 0.0f, -1.5f, 3, 18, 3);
        this.Tentacle3One.setRotationPoint(6.0f, -1.0f, 0.0f);
        this.Tentacle3One.setTextureSize(128, 128);
        this.Tentacle3One.mirror = true;
        this.setRotation(this.Tentacle3One, 0.0f, -1.570796f, 0.0f);
        this.Tentacle3Two = new ModelRenderer(this, 61, 4);
        this.Tentacle3Two.addBox(-1.0f, 0.0f, -1.0f, 2, 14, 2);
        this.Tentacle3Two.setRotationPoint(0.0f, 16.0f, 0.0f);
        this.Tentacle3Two.setTextureSize(128, 128);
        this.Tentacle3Two.mirror = true;
        this.setRotation(this.Tentacle3Two, 0.0f, 0.0f, 0.0f);
        this.Tentacle3Three = new ModelRenderer(this, 66, 10);
        this.Tentacle3Three.addBox(-0.5f, 0.0f, -0.5f, 1, 10, 1);
        this.Tentacle3Three.setRotationPoint(0.0f, 14.0f, 0.0f);
        this.Tentacle3Three.setTextureSize(128, 128);
        this.Tentacle3Three.mirror = true;
        this.setRotation(this.Tentacle3Three, 0.0f, 0.0f, 0.0f);
        this.Tentacle4One = new ModelRenderer(this, 57, 0);
        this.Tentacle4One.addBox(-1.5f, 0.0f, -1.5f, 3, 18, 3);
        this.Tentacle4One.setRotationPoint(5.0f, -1.0f, 5.0f);
        this.Tentacle4One.setTextureSize(128, 128);
        this.Tentacle4One.mirror = true;
        this.setRotation(this.Tentacle4One, 0.0f, -2.356194f, 0.0f);
        this.Tentacle4Two = new ModelRenderer(this, 61, 4);
        this.Tentacle4Two.addBox(-1.0f, 0.0f, -1.0f, 2, 14, 2);
        this.Tentacle4Two.setRotationPoint(0.0f, 16.0f, 0.0f);
        this.Tentacle4Two.setTextureSize(128, 128);
        this.Tentacle4Two.mirror = true;
        this.setRotation(this.Tentacle4Two, 0.0f, 0.0f, 0.0f);
        this.Tentacle4Three = new ModelRenderer(this, 66, 10);
        this.Tentacle4Three.addBox(-0.5f, 0.0f, -0.5f, 1, 10, 1);
        this.Tentacle4Three.setRotationPoint(0.0f, 14.0f, 0.0f);
        this.Tentacle4Three.setTextureSize(128, 128);
        this.Tentacle4Three.mirror = true;
        this.setRotation(this.Tentacle4Three, 0.0f, 0.0f, 0.0f);
        this.Tentacle5One = new ModelRenderer(this, 57, 0);
        this.Tentacle5One.addBox(-1.5f, 0.0f, -1.5f, 3, 18, 3);
        this.Tentacle5One.setRotationPoint(0.0f, -1.0f, 6.0f);
        this.Tentacle5One.setTextureSize(128, 128);
        this.Tentacle5One.mirror = true;
        this.setRotation(this.Tentacle5One, 0.0f, -3.141593f, 0.0f);
        this.Tentacle5Two = new ModelRenderer(this, 61, 4);
        this.Tentacle5Two.addBox(-1.0f, 0.0f, -1.0f, 2, 14, 2);
        this.Tentacle5Two.setRotationPoint(0.0f, 16.0f, 0.0f);
        this.Tentacle5Two.setTextureSize(128, 128);
        this.Tentacle5Two.mirror = true;
        this.setRotation(this.Tentacle5Two, 0.0f, 0.0f, 0.0f);
        this.Tentacle5Three = new ModelRenderer(this, 66, 10);
        this.Tentacle5Three.addBox(-0.5f, 0.0f, -0.5f, 1, 10, 1);
        this.Tentacle5Three.setRotationPoint(0.0f, 14.0f, 0.0f);
        this.Tentacle5Three.setTextureSize(128, 128);
        this.Tentacle5Three.mirror = true;
        this.setRotation(this.Tentacle5Three, 0.0f, 0.0f, 0.0f);
        this.Tentacle6One = new ModelRenderer(this, 57, 0);
        this.Tentacle6One.addBox(-1.5f, 0.0f, -1.5f, 3, 18, 3);
        this.Tentacle6One.setRotationPoint(-5.0f, -1.0f, 5.0f);
        this.Tentacle6One.setTextureSize(128, 128);
        this.Tentacle6One.mirror = true;
        this.setRotation(this.Tentacle6One, 0.0f, 2.356194f, 0.0f);
        this.Tentacle6Two = new ModelRenderer(this, 61, 4);
        this.Tentacle6Two.addBox(-1.0f, 0.0f, -1.0f, 2, 14, 2);
        this.Tentacle6Two.setRotationPoint(0.0f, 16.0f, 0.0f);
        this.Tentacle6Two.setTextureSize(128, 128);
        this.Tentacle6Two.mirror = true;
        this.setRotation(this.Tentacle6Two, 0.0f, 0.0f, 0.0f);
        this.Tentacle6Three = new ModelRenderer(this, 66, 10);
        this.Tentacle6Three.addBox(-0.5f, 0.0f, -0.5f, 1, 10, 1);
        this.Tentacle6Three.setRotationPoint(0.0f, 14.0f, 0.0f);
        this.Tentacle6Three.setTextureSize(128, 128);
        this.Tentacle6Three.mirror = true;
        this.setRotation(this.Tentacle6Three, 0.0f, 0.0f, 0.0f);
        this.Tentacle7One = new ModelRenderer(this, 57, 0);
        this.Tentacle7One.addBox(-1.5f, 0.0f, -1.5f, 3, 18, 3);
        this.Tentacle7One.setRotationPoint(-6.0f, -1.0f, 0.0f);
        this.Tentacle7One.setTextureSize(128, 128);
        this.Tentacle7One.mirror = true;
        this.setRotation(this.Tentacle7One, 0.0f, 1.570796f, 0.0f);
        this.Tentacle7Two = new ModelRenderer(this, 61, 4);
        this.Tentacle7Two.addBox(-1.0f, 0.0f, -1.0f, 2, 14, 2);
        this.Tentacle7Two.setRotationPoint(0.0f, 16.0f, 0.0f);
        this.Tentacle7Two.setTextureSize(128, 128);
        this.Tentacle7Two.mirror = true;
        this.setRotation(this.Tentacle7Two, 0.0f, 0.0f, 0.0f);
        this.Tentacle7Three = new ModelRenderer(this, 66, 10);
        this.Tentacle7Three.addBox(-0.5f, 0.0f, -0.5f, 1, 10, 1);
        this.Tentacle7Three.setRotationPoint(0.0f, 14.0f, 0.0f);
        this.Tentacle7Three.setTextureSize(128, 128);
        this.Tentacle7Three.mirror = true;
        this.setRotation(this.Tentacle7Three, 0.0f, 0.0f, 0.0f);
        this.Tentacle8One = new ModelRenderer(this, 57, 0);
        this.Tentacle8One.addBox(-1.5f, 0.0f, -1.5f, 3, 18, 3);
        this.Tentacle8One.setRotationPoint(-5.0f, -1.0f, -5.0f);
        this.Tentacle8One.setTextureSize(128, 128);
        this.Tentacle8One.mirror = true;
        this.setRotation(this.Tentacle8One, 0.0f, 0.7853982f, 0.0f);
        this.Tentacle8Two = new ModelRenderer(this, 61, 4);
        this.Tentacle8Two.addBox(-1.0f, 0.0f, -1.0f, 2, 14, 2);
        this.Tentacle8Two.setRotationPoint(0.0f, 16.0f, 0.0f);
        this.Tentacle8Two.setTextureSize(128, 128);
        this.Tentacle8Two.mirror = true;
        this.setRotation(this.Tentacle8Two, 0.0f, 0.0f, 0.0f);
        this.Tentacle8Three = new ModelRenderer(this, 66, 10);
        this.Tentacle8Three.addBox(0.0f, 0.0f, 0.0f, 1, 10, 1);
        this.Tentacle8Three.setRotationPoint(0.0f, 14.0f, 0.0f);
        this.Tentacle8Three.setTextureSize(128, 128);
        this.Tentacle8Three.mirror = true;
        this.setRotation(this.Tentacle8Three, 0.0f, 0.0f, 0.0f);
        this.Head.addChild(this.HeadFinOne);
        this.HeadFinOne.addChild(this.HeadFinTwo);
        this.HeadFinTwo.addChild(this.HeadFinThree);
        this.HeadFinThree.addChild(this.HeadFins);
        this.Head.addChild(this.Tentacle1One);
        this.Head.addChild(this.Tentacle2One);
        this.Head.addChild(this.Tentacle3One);
        this.Head.addChild(this.Tentacle4One);
        this.Head.addChild(this.Tentacle5One);
        this.Head.addChild(this.Tentacle6One);
        this.Head.addChild(this.Tentacle7One);
        this.Head.addChild(this.Tentacle8One);
        this.Tentacle1One.addChild(this.Tentacle1Two);
        this.Tentacle1Two.addChild(this.Tentacle1Three);
        this.Tentacle2One.addChild(this.Tentacle2Two);
        this.Tentacle2Two.addChild(this.Tentacle2Three);
        this.Tentacle3One.addChild(this.Tentacle3Two);
        this.Tentacle3Two.addChild(this.Tentacle3Three);
        this.Tentacle4One.addChild(this.Tentacle4Two);
        this.Tentacle4Two.addChild(this.Tentacle4Three);
        this.Tentacle5One.addChild(this.Tentacle5Two);
        this.Tentacle5Two.addChild(this.Tentacle5Three);
        this.Tentacle6One.addChild(this.Tentacle6Two);
        this.Tentacle6Two.addChild(this.Tentacle6Three);
        this.Tentacle7One.addChild(this.Tentacle7Two);
        this.Tentacle7Two.addChild(this.Tentacle7Three);
        this.Tentacle8One.addChild(this.Tentacle8Two);
        this.Tentacle8Two.addChild(this.Tentacle8Three);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.Head.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity wank) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, wank);
        float tentmoveamountneg = f2 / -63.5f;
        float tentmoveamountpos = f2 / 63.5f;
        if (this.Tentacle1One.rotateAngleX < -0.8f) {
            this.tentmovemode = "positive";
            this.Tentacle1One.rotateAngleX = -0.8f;
            this.Tentacle2One.rotateAngleX = -0.8f;
            this.Tentacle3One.rotateAngleX = -0.8f;
            this.Tentacle4One.rotateAngleX = -0.8f;
            this.Tentacle5One.rotateAngleX = -0.8f;
            this.Tentacle6One.rotateAngleX = -0.8f;
            this.Tentacle7One.rotateAngleX = -0.8f;
            this.Tentacle8One.rotateAngleX = -0.8f;
        } else if ((double)this.Tentacle1One.rotateAngleX > 0.1) {
            this.tentmovemode = "negative";
            this.Tentacle1One.rotateAngleX = 0.1f;
            this.Tentacle2One.rotateAngleX = 0.1f;
            this.Tentacle3One.rotateAngleX = 0.1f;
            this.Tentacle4One.rotateAngleX = 0.1f;
            this.Tentacle5One.rotateAngleX = 0.1f;
            this.Tentacle6One.rotateAngleX = 0.1f;
            this.Tentacle7One.rotateAngleX = 0.1f;
            this.Tentacle8One.rotateAngleX = 0.1f;
        }
        if (this.tentmovemode == "negative") {
            this.Tentacle1One.rotateAngleX = (float)((double)this.Tentacle1One.rotateAngleX - 0.006);
            this.Tentacle2One.rotateAngleX = (float)((double)this.Tentacle2One.rotateAngleX - 0.006);
            this.Tentacle3One.rotateAngleX = (float)((double)this.Tentacle3One.rotateAngleX - 0.006);
            this.Tentacle4One.rotateAngleX = (float)((double)this.Tentacle4One.rotateAngleX - 0.006);
            this.Tentacle5One.rotateAngleX = (float)((double)this.Tentacle5One.rotateAngleX - 0.006);
            this.Tentacle6One.rotateAngleX = (float)((double)this.Tentacle6One.rotateAngleX - 0.006);
            this.Tentacle7One.rotateAngleX = (float)((double)this.Tentacle7One.rotateAngleX - 0.006);
            this.Tentacle8One.rotateAngleX = (float)((double)this.Tentacle8One.rotateAngleX - 0.006);
        }
        if (this.tentmovemode == "positive") {
            this.Tentacle1One.rotateAngleX = (float)((double)this.Tentacle1One.rotateAngleX + 0.006);
            this.Tentacle2One.rotateAngleX = (float)((double)this.Tentacle2One.rotateAngleX + 0.006);
            this.Tentacle3One.rotateAngleX = (float)((double)this.Tentacle3One.rotateAngleX + 0.006);
            this.Tentacle4One.rotateAngleX = (float)((double)this.Tentacle4One.rotateAngleX + 0.006);
            this.Tentacle5One.rotateAngleX = (float)((double)this.Tentacle5One.rotateAngleX + 0.006);
            this.Tentacle6One.rotateAngleX = (float)((double)this.Tentacle6One.rotateAngleX + 0.006);
            this.Tentacle7One.rotateAngleX = (float)((double)this.Tentacle7One.rotateAngleX + 0.006);
            this.Tentacle8One.rotateAngleX = (float)((double)this.Tentacle8One.rotateAngleX + 0.006);
        }
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float f1, float f2, float partialTick) {
        float bounce = partialTick;
        OccultKraken kraken = (OccultKraken)entity;
        --this.tentmovecount;
        if (this.tentmovecount <= 0) {
            this.tentmovecount = 140;
            this.objPitch = kraken.squidPitch;
        }
        if (this.Head.rotateAngleX < this.objPitch) {
            this.Head.rotateAngleX = (float)((double)this.Head.rotateAngleX + 0.004);
        } else if (this.Head.rotateAngleX > this.objPitch) {
            this.Head.rotateAngleX = (float)((double)this.Head.rotateAngleX - 0.004);
        }
        this.Tentacle1Two.rotateAngleX = this.Tentacle1One.rotateAngleX * 0.55f;
        this.Tentacle1Three.rotateAngleX = this.Tentacle1Two.rotateAngleX * 0.55f;
        this.Tentacle2Two.rotateAngleX = this.Tentacle2One.rotateAngleX * 0.55f;
        this.Tentacle2Three.rotateAngleX = this.Tentacle2Two.rotateAngleX * 0.55f;
        this.Tentacle3Two.rotateAngleX = this.Tentacle3One.rotateAngleX * 0.55f;
        this.Tentacle3Three.rotateAngleX = this.Tentacle3Two.rotateAngleX * 0.55f;
        this.Tentacle4Two.rotateAngleX = this.Tentacle4One.rotateAngleX * 0.55f;
        this.Tentacle4Three.rotateAngleX = this.Tentacle4Two.rotateAngleX * 0.55f;
        this.Tentacle5Two.rotateAngleX = this.Tentacle5One.rotateAngleX * 0.55f;
        this.Tentacle5Three.rotateAngleX = this.Tentacle5Two.rotateAngleX * 0.55f;
        this.Tentacle6Two.rotateAngleX = this.Tentacle6One.rotateAngleX * 0.55f;
        this.Tentacle6Three.rotateAngleX = this.Tentacle6Two.rotateAngleX * 0.55f;
        this.Tentacle7Two.rotateAngleX = this.Tentacle7One.rotateAngleX * 0.55f;
        this.Tentacle7Three.rotateAngleX = this.Tentacle7Two.rotateAngleX * 0.55f;
        this.Tentacle8Two.rotateAngleX = this.Tentacle8One.rotateAngleX * 0.55f;
        this.Tentacle8Three.rotateAngleX = this.Tentacle8Two.rotateAngleX * 0.55f;
    }

    private float func_78172_a(float p_78172_1_, float p_78172_2_) {
        return (Math.abs(p_78172_1_ % p_78172_2_ - p_78172_2_ * 0.5f) - p_78172_2_ * 0.25f) / (p_78172_2_ * 0.25f);
    }
}

