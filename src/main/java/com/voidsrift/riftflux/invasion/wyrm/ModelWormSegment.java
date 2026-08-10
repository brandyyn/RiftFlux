package com.voidsrift.riftflux.invasion.wyrm;

import com.voidsrift.riftflux.invasion.wyrm.ModelWyrmSegmentEye;
import com.voidsrift.riftflux.invasion.wyrm.ModelWyrmSegmentHead;
import com.voidsrift.riftflux.invasion.wyrm.ModelWyrmSegmentMouth;
import com.voidsrift.riftflux.invasion.wyrm.EntityMiniWorm;
import com.voidsrift.riftflux.invasion.wyrm.EntityWormSegment;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;

public class ModelWormSegment
extends ModelBase {
    public ModelWyrmSegmentHead modelHead;
    public ModelWyrmSegmentEye modelEye;
    public ModelWyrmSegmentMouth modelMouth;

    public ModelWormSegment() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.modelEye = new ModelWyrmSegmentEye();
        this.modelHead = new ModelWyrmSegmentHead();
        this.modelMouth = new ModelWyrmSegmentMouth();
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
        this.modelEye.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entity);
        this.modelHead.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entity);
        this.modelMouth.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entity);
        if (entity instanceof EntityWormSegment) {
            EntityWormSegment seg = (EntityWormSegment)entity;
            if (seg.isEyeSegmentPublic()) {
                this.modelEye.head.render(scaleFactor);
            } else if (seg.isMouthSegmentPublic()) {
                this.modelMouth.head.render(scaleFactor);
            } else {
                this.modelHead.head.render(scaleFactor);
            }
        } else if (entity instanceof EntityMiniWorm) {
            int n = ((EntityMiniWorm)entity).getSegNumber();
            if (n % 2 == 1) {
                this.modelMouth.head.render(scaleFactor);
            } else if (n > 0) {
                this.modelEye.head.render(scaleFactor);
            } else {
                this.modelHead.head.render(scaleFactor);
            }
        } else {
            this.modelEye.head.render(scaleFactor);
        }
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entity) {
    }
}

