package com.voidsrift.riftflux.invasion.wyrm;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelWyrmSegmentHead
extends ModelBase {
    public ModelRenderer head;
    public ModelRenderer topFlap;
    public ModelRenderer cube_r1;
    public ModelRenderer bottomFlap;
    public ModelRenderer cube_r2;
    public ModelRenderer mouth;
    public ModelRenderer cube_r3;
    public ModelRenderer submouth;
    public ModelRenderer cube_r4;
    public ModelRenderer mouth2;
    public ModelRenderer cube_r5;
    public ModelRenderer submouth2;
    public ModelRenderer cube_r6;
    public ModelRenderer mouth3;
    public ModelRenderer cube_r7;
    public ModelRenderer submouth3;
    public ModelRenderer cube_r8;
    public ModelRenderer mouth4;
    public ModelRenderer cube_r9;
    public ModelRenderer submouth4;
    public ModelRenderer cube_r10;
    public ModelRenderer smallmouth;
    public ModelRenderer cube_r11;
    public ModelRenderer smathmouth2;
    public ModelRenderer cube_r12;
    public ModelRenderer smallmouth3;
    public ModelRenderer cube_r13;

    public ModelWyrmSegmentHead() {
        this.textureWidth = 128;
        this.textureHeight = 128;
        this.head = new ModelRenderer(this);
        this.head.setRotationPoint(3.0f, 8.0f, 0.0f);
        this.head.cubeList.add(new ModelBox(this.head, 64, 70, -7.0f, 4.0f, 9.0f, 8, 8, 2, 0.0f));
        this.head.cubeList.add(new ModelBox(this.head, 72, 51, -7.0f, 4.0f, -9.0f, 8, 8, 2, 0.0f));
        this.head.cubeList.add(new ModelBox(this.head, 0, 32, -19.0f, 4.0f, -3.0f, 8, 8, 8, 0.0f));
        this.head.cubeList.add(new ModelBox(this.head, 0, 0, -11.0f, 0.0f, -7.0f, 16, 16, 16, 0.0f));
        this.topFlap = new ModelRenderer(this);
        this.topFlap.setRotationPoint(0.0f, 0.0f, 1.0f);
        this.head.addChild(this.topFlap);
        this.cube_r1 = new ModelRenderer(this);
        this.cube_r1.setRotationPoint(-3.0f, 0.0f, -1.0f);
        this.topFlap.addChild(this.cube_r1);
        this.setAngle(this.cube_r1, 0.0f, 0.0f, -0.9599f);
        this.cube_r1.cubeList.add(new ModelBox(this.cube_r1, 56, 32, -1.0f, -7.0f, -3.0f, 3, 11, 8, 0.0f));
        this.bottomFlap = new ModelRenderer(this);
        this.bottomFlap.setRotationPoint(1.0f, 16.0f, 1.0f);
        this.head.addChild(this.bottomFlap);
        this.cube_r2 = new ModelRenderer(this);
        this.cube_r2.setRotationPoint(-4.0f, 0.0f, -1.0f);
        this.bottomFlap.addChild(this.cube_r2);
        this.setAngle(this.cube_r2, 0.0f, 0.0f, 0.9599f);
        this.cube_r2.cubeList.add(new ModelBox(this.cube_r2, 64, 0, -1.0f, -4.0f, -3.0f, 3, 11, 8, 0.0f));
        this.mouth = new ModelRenderer(this);
        this.mouth.setRotationPoint(5.0f, 4.0f, 0.0f);
        this.head.addChild(this.mouth);
        this.cube_r3 = new ModelRenderer(this);
        this.cube_r3.setRotationPoint(-1.0f, 0.0f, 1.0f);
        this.mouth.addChild(this.cube_r3);
        this.setAngle(this.cube_r3, 0.0f, 0.0f, 0.7418f);
        this.cube_r3.cubeList.add(new ModelBox(this.cube_r3, 32, 32, -1.0f, -10.0f, -5.0f, 2, 10, 10, 0.0f));
        this.submouth = new ModelRenderer(this);
        this.submouth.setRotationPoint(5.0f, -7.0f, 0.0f);
        this.mouth.addChild(this.submouth);
        this.cube_r4 = new ModelRenderer(this);
        this.cube_r4.setRotationPoint(-1.0f, 2.0f, 1.0f);
        this.submouth.addChild(this.cube_r4);
        this.setAngle(this.cube_r4, 0.0f, 0.0f, 1.9199f);
        this.cube_r4.cubeList.add(new ModelBox(this.cube_r4, 24, 52, -3.0f, -9.0f, -5.0f, 2, 8, 10, 0.0f));
        this.mouth2 = new ModelRenderer(this);
        this.mouth2.setRotationPoint(5.0f, 13.0f, 1.0f);
        this.head.addChild(this.mouth2);
        this.cube_r5 = new ModelRenderer(this);
        this.cube_r5.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.mouth2.addChild(this.cube_r5);
        this.setAngle(this.cube_r5, 0.0f, 0.0f, -0.7418f);
        this.cube_r5.cubeList.add(new ModelBox(this.cube_r5, 0, 48, -2.0f, 0.0f, -5.0f, 2, 10, 10, 0.0f));
        this.submouth2 = new ModelRenderer(this);
        this.submouth2.setRotationPoint(5.0f, 7.0f, 0.0f);
        this.mouth2.addChild(this.submouth2);
        this.cube_r6 = new ModelRenderer(this);
        this.cube_r6.setRotationPoint(1.0f, 0.0f, -1.0f);
        this.submouth2.addChild(this.cube_r6);
        this.setAngle(this.cube_r6, 0.0f, 0.0f, -1.8326f);
        this.cube_r6.cubeList.add(new ModelBox(this.cube_r6, 48, 52, -1.0f, -1.0f, -4.0f, 2, 8, 10, 0.0f));
        this.mouth3 = new ModelRenderer(this);
        this.mouth3.setRotationPoint(6.0f, 9.0f, -5.0f);
        this.head.addChild(this.mouth3);
        this.cube_r7 = new ModelRenderer(this);
        this.cube_r7.setRotationPoint(-1.0f, 0.0f, 0.0f);
        this.mouth3.addChild(this.cube_r7);
        this.setAngle(this.cube_r7, 0.0f, 0.7418f, 0.0f);
        this.cube_r7.cubeList.add(new ModelBox(this.cube_r7, 64, 19, 0.0f, -5.0f, -1.0f, 10, 10, 2, 0.0f));
        this.submouth3 = new ModelRenderer(this);
        this.submouth3.setRotationPoint(6.0f, 0.0f, -8.0f);
        this.mouth3.addChild(this.submouth3);
        this.cube_r8 = new ModelRenderer(this);
        this.cube_r8.setRotationPoint(0.0f, -3.0f, 1.0f);
        this.submouth3.addChild(this.cube_r8);
        this.setAngle(this.cube_r8, 0.0f, 1.1345f, 0.0f);
        this.cube_r8.cubeList.add(new ModelBox(this.cube_r8, 0, 68, -1.0f, -2.0f, 0.0f, 2, 10, 8, 0.0f));
        this.mouth4 = new ModelRenderer(this);
        this.mouth4.setRotationPoint(5.0f, 10.0f, 7.0f);
        this.head.addChild(this.mouth4);
        this.cube_r9 = new ModelRenderer(this);
        this.cube_r9.setRotationPoint(0.0f, -1.0f, 0.0f);
        this.mouth4.addChild(this.cube_r9);
        this.setAngle(this.cube_r9, 0.0f, -0.7418f, 0.0f);
        this.cube_r9.cubeList.add(new ModelBox(this.cube_r9, 20, 70, -1.0f, -5.0f, -1.0f, 10, 10, 2, 0.0f));
        this.submouth4 = new ModelRenderer(this);
        this.submouth4.setRotationPoint(7.0f, -1.0f, 6.0f);
        this.mouth4.addChild(this.submouth4);
        this.cube_r10 = new ModelRenderer(this);
        this.cube_r10.setRotationPoint(-1.0f, -1.0f, -1.0f);
        this.submouth4.addChild(this.cube_r10);
        this.setAngle(this.cube_r10, 0.0f, 0.3927f, 0.0f);
        this.cube_r10.cubeList.add(new ModelBox(this.cube_r10, 44, 70, 0.0f, -4.0f, 0.0f, 8, 10, 2, 0.0f));
        this.smallmouth = new ModelRenderer(this);
        this.smallmouth.setRotationPoint(6.0f, 8.0f, -2.0f);
        this.head.addChild(this.smallmouth);
        this.cube_r11 = new ModelRenderer(this);
        this.cube_r11.setRotationPoint(-1.0f, -1.0f, 1.0f);
        this.smallmouth.addChild(this.cube_r11);
        this.setAngle(this.cube_r11, -0.6109f, -0.2182f, 0.0f);
        this.cube_r11.cubeList.add(new ModelBox(this.cube_r11, 78, 31, -1.0f, -2.0f, -1.0f, 5, 5, 1, 0.0f));
        this.smathmouth2 = new ModelRenderer(this);
        this.smathmouth2.setRotationPoint(5.0f, 8.0f, 3.0f);
        this.head.addChild(this.smathmouth2);
        this.cube_r12 = new ModelRenderer(this);
        this.cube_r12.setRotationPoint(0.0f, -1.0f, -1.0f);
        this.smathmouth2.addChild(this.cube_r12);
        this.setAngle(this.cube_r12, 0.7418f, 0.1309f, 0.0436f);
        this.cube_r12.cubeList.add(new ModelBox(this.cube_r12, 78, 37, -1.0f, -2.0f, 0.0f, 5, 5, 1, 0.0f));
        this.smallmouth3 = new ModelRenderer(this);
        this.smallmouth3.setRotationPoint(5.0f, 11.0f, 0.0f);
        this.head.addChild(this.smallmouth3);
        this.cube_r13 = new ModelRenderer(this);
        this.cube_r13.setRotationPoint(0.0f, 0.0f, 0.5f);
        this.smallmouth3.addChild(this.cube_r13);
        this.setAngle(this.cube_r13, 0.0f, 0.0f, -0.48f);
        this.cube_r13.cubeList.add(new ModelBox(this.cube_r13, 72, 61, -1.0f, 0.0f, -3.0f, 5, 1, 6, 0.0f));
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.head.render(f5);
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        float ageInTicks = f2;
        this.bottomFlap.rotateAngleZ = 0.24f + MathHelper.sin(ageInTicks * 0.0785f + -1.5708f) * 0.24f;
        this.topFlap.rotateAngleX = -0.002f + MathHelper.sin(ageInTicks * 0.0785f + 1.5708f) * 0.002f;
        this.topFlap.rotateAngleY = 0.0192f + MathHelper.sin(ageInTicks * 0.0785f + -1.5708f) * 0.0192f;
        this.topFlap.rotateAngleZ = -0.2484f + MathHelper.sin(ageInTicks * 0.0785f + 1.5708f) * 0.2484f;
        this.mouth.rotateAngleZ = 0.1091f + MathHelper.sin(ageInTicks * 0.0785f + -1.5708f) * 0.1091f;
        this.submouth.rotateAngleZ = -0.1309f + MathHelper.sin(ageInTicks * 0.0785f + -1.5708f) * 0.3927f;
        this.mouth2.rotateAngleZ = -0.24f + MathHelper.sin(ageInTicks * 0.0785f + 1.5708f) * 0.24f;
        this.submouth2.rotateAngleZ = 0.0218f + MathHelper.sin(ageInTicks * 0.0785f + 1.5708f) * 0.3272f;
        this.mouth3.rotateAngleY = -0.2618f + MathHelper.sin(ageInTicks * 0.0785f + 1.5708f) * 0.2618f;
        this.submouth3.rotateAngleY = 0.0654f + MathHelper.sin(ageInTicks * 0.0785f + 1.5708f) * 0.3272f;
        this.mouth4.rotateAngleY = 0.0654f + MathHelper.sin(ageInTicks * 0.0785f + -1.5708f) * 0.3272f;
        this.submouth4.rotateAngleY = 0.0654f + MathHelper.sin(ageInTicks * 0.0785f + -1.5708f) * 0.3272f;
        this.smallmouth.rotateAngleX = -0.086f + MathHelper.sin(ageInTicks * 0.0785f + 1.5708f) * 0.086f;
        this.smallmouth.rotateAngleY = 0.3974f + MathHelper.sin(ageInTicks * 0.0785f + -1.5708f) * 0.3974f;
        this.smallmouth.rotateAngleZ = -0.4906f + MathHelper.sin(ageInTicks * 0.0785f + 1.5708f) * 0.4906f;
        this.smathmouth2.rotateAngleX = 0.1141f + MathHelper.sin(ageInTicks * 0.0785f + -1.5708f) * 0.1141f;
        this.smathmouth2.rotateAngleY = -0.3349f + MathHelper.sin(ageInTicks * 0.0785f + 1.5708f) * 0.3349f;
        this.smathmouth2.rotateAngleZ = -0.4099f + MathHelper.sin(ageInTicks * 0.0785f + 1.5708f) * 0.4099f;
        this.smallmouth3.rotateAngleZ = 0.4363f + MathHelper.sin(ageInTicks * 0.0785f + -1.5708f) * 0.4363f;
    }

    public void setAngle(ModelRenderer modelRenderer, float x, float y, float z) {
        modelRenderer.rotateAngleX = x;
        modelRenderer.rotateAngleY = y;
        modelRenderer.rotateAngleZ = z;
    }
}

