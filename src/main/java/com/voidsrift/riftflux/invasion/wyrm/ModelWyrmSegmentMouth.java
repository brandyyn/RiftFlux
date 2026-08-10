package com.voidsrift.riftflux.invasion.wyrm;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelWyrmSegmentMouth
extends ModelBase {
    public ModelRenderer head;
    public ModelRenderer cube_r1;
    public ModelRenderer cube_r2;
    public ModelRenderer cube_r3;
    public ModelRenderer cube_r4;
    public ModelRenderer cube_r5;
    public ModelRenderer cube_r6;
    public ModelRenderer cube_r7;
    public ModelRenderer cube_r8;
    public ModelRenderer cube_r9;
    public ModelRenderer cube_r10;
    public ModelRenderer cube_r11;
    public ModelRenderer cube_r12;
    public ModelRenderer cube_r13;
    public ModelRenderer cube_r14;
    public ModelRenderer cube_r15;
    public ModelRenderer cube_r16;
    public ModelRenderer topFlap;
    public ModelRenderer cube_r17;
    public ModelRenderer bottomFlap;
    public ModelRenderer cube_r18;

    public ModelWyrmSegmentMouth() {
        this.textureWidth = 128;
        this.textureHeight = 128;
        this.head = new ModelRenderer(this);
        this.head.setRotationPoint(3.0f, 8.0f, 0.0f);
        this.head.cubeList.add(new ModelBox(this.head, 0, 32, -19.0f, 4.0f, -3.0f, 8, 8, 8, 0.0f));
        this.head.cubeList.add(new ModelBox(this.head, 32, 32, 5.0f, 4.0f, -3.0f, 8, 8, 8, 0.0f));
        this.head.cubeList.add(new ModelBox(this.head, 0, 0, -11.0f, 0.0f, -7.0f, 16, 16, 16, 0.0f));
        this.cube_r1 = new ModelRenderer(this);
        this.cube_r1.setRotationPoint(-3.0f, 12.0f, 9.0f);
        this.head.addChild(this.cube_r1);
        this.setAngle(this.cube_r1, 0.3491f, 0.0f, 0.0f);
        this.cube_r1.cubeList.add(new ModelBox(this.cube_r1, 44, 58, -3.0f, 0.0f, 0.0f, 6, 0, 2, 0.0f));
        this.cube_r2 = new ModelRenderer(this);
        this.cube_r2.setRotationPoint(-7.0f, 8.0f, 9.0f);
        this.head.addChild(this.cube_r2);
        this.setAngle(this.cube_r2, 0.0f, 0.3491f, 0.0f);
        this.cube_r2.cubeList.add(new ModelBox(this.cube_r2, 64, 0, 0.0f, -3.0f, 0.0f, 0, 6, 2, 0.0f));
        this.cube_r3 = new ModelRenderer(this);
        this.cube_r3.setRotationPoint(1.0f, 8.0f, 9.0f);
        this.head.addChild(this.cube_r3);
        this.setAngle(this.cube_r3, 0.0f, -0.3491f, 0.0f);
        this.cube_r3.cubeList.add(new ModelBox(this.cube_r3, 56, 62, 0.0f, -3.0f, 0.0f, 0, 6, 2, 0.0f));
        this.cube_r4 = new ModelRenderer(this);
        this.cube_r4.setRotationPoint(-3.0f, 4.0f, 9.0f);
        this.head.addChild(this.cube_r4);
        this.setAngle(this.cube_r4, -0.3491f, 0.0f, 0.0f);
        this.cube_r4.cubeList.add(new ModelBox(this.cube_r4, 44, 56, -3.0f, 0.0f, 0.0f, 6, 0, 2, 0.0f));
        this.cube_r5 = new ModelRenderer(this);
        this.cube_r5.setRotationPoint(-9.0f, 8.0f, -9.0f);
        this.head.addChild(this.cube_r5);
        this.setAngle(this.cube_r5, 0.0f, -0.3054f, 0.0f);
        this.cube_r5.cubeList.add(new ModelBox(this.cube_r5, 48, 62, 0.0f, -5.0f, 0.0f, 0, 10, 2, 0.0f));
        this.cube_r6 = new ModelRenderer(this);
        this.cube_r6.setRotationPoint(-7.0f, 8.0f, -9.0f);
        this.head.addChild(this.cube_r6);
        this.setAngle(this.cube_r6, 0.0f, -0.3491f, 0.0f);
        this.cube_r6.cubeList.add(new ModelBox(this.cube_r6, 64, 8, 0.0f, -3.0f, 0.0f, 0, 6, 2, 0.0f));
        this.cube_r7 = new ModelRenderer(this);
        this.cube_r7.setRotationPoint(-3.0f, 14.0f, -9.0f);
        this.head.addChild(this.cube_r7);
        this.setAngle(this.cube_r7, -0.3054f, 0.0f, 0.0f);
        this.cube_r7.cubeList.add(new ModelBox(this.cube_r7, 44, 52, -5.0f, 0.0f, 0.0f, 10, 0, 2, 0.0f));
        this.cube_r8 = new ModelRenderer(this);
        this.cube_r8.setRotationPoint(-3.0f, 12.0f, -9.0f);
        this.head.addChild(this.cube_r8);
        this.setAngle(this.cube_r8, -0.3491f, 0.0f, 0.0f);
        this.cube_r8.cubeList.add(new ModelBox(this.cube_r8, 44, 60, -3.0f, 0.0f, 0.0f, 6, 0, 2, 0.0f));
        this.cube_r9 = new ModelRenderer(this);
        this.cube_r9.setRotationPoint(1.0f, 8.0f, -9.0f);
        this.head.addChild(this.cube_r9);
        this.setAngle(this.cube_r9, 0.0f, 0.3491f, 0.0f);
        this.cube_r9.cubeList.add(new ModelBox(this.cube_r9, 64, 16, 0.0f, -3.0f, 0.0f, 0, 6, 2, 0.0f));
        this.cube_r10 = new ModelRenderer(this);
        this.cube_r10.setRotationPoint(3.0f, 8.0f, -9.0f);
        this.head.addChild(this.cube_r10);
        this.setAngle(this.cube_r10, 0.0f, 0.3054f, 0.0f);
        this.cube_r10.cubeList.add(new ModelBox(this.cube_r10, 52, 62, 0.0f, -5.0f, 0.0f, 0, 10, 2, 0.0f));
        this.cube_r11 = new ModelRenderer(this);
        this.cube_r11.setRotationPoint(-3.0f, 2.0f, -9.0f);
        this.head.addChild(this.cube_r11);
        this.setAngle(this.cube_r11, 0.3054f, 0.0f, 0.0f);
        this.cube_r11.cubeList.add(new ModelBox(this.cube_r11, 44, 54, -5.0f, 0.0f, 0.0f, 10, 0, 2, 0.0f));
        this.cube_r12 = new ModelRenderer(this);
        this.cube_r12.setRotationPoint(-3.0f, 4.0f, -9.0f);
        this.head.addChild(this.cube_r12);
        this.setAngle(this.cube_r12, 0.3491f, 0.0f, 0.0f);
        this.cube_r12.cubeList.add(new ModelBox(this.cube_r12, 60, 56, -3.0f, 0.0f, 0.0f, 6, 0, 2, 0.0f));
        this.cube_r13 = new ModelRenderer(this);
        this.cube_r13.setRotationPoint(-9.0f, 8.0f, 9.0f);
        this.head.addChild(this.cube_r13);
        this.setAngle(this.cube_r13, 0.0f, 0.3054f, 0.0f);
        this.cube_r13.cubeList.add(new ModelBox(this.cube_r13, 60, 58, 0.0f, -5.0f, 0.0f, 0, 10, 2, 0.0f));
        this.cube_r14 = new ModelRenderer(this);
        this.cube_r14.setRotationPoint(3.0f, 8.0f, 9.0f);
        this.head.addChild(this.cube_r14);
        this.setAngle(this.cube_r14, 0.0f, -0.3054f, 0.0f);
        this.cube_r14.cubeList.add(new ModelBox(this.cube_r14, 44, 62, 0.0f, -5.0f, 0.0f, 0, 10, 2, 0.0f));
        this.cube_r15 = new ModelRenderer(this);
        this.cube_r15.setRotationPoint(-3.0f, 14.0f, 9.0f);
        this.head.addChild(this.cube_r15);
        this.setAngle(this.cube_r15, 0.3054f, 0.0f, 0.0f);
        this.cube_r15.cubeList.add(new ModelBox(this.cube_r15, 44, 50, -5.0f, 0.0f, 0.0f, 10, 0, 2, 0.0f));
        this.cube_r16 = new ModelRenderer(this);
        this.cube_r16.setRotationPoint(-3.0f, 2.0f, 9.0f);
        this.head.addChild(this.cube_r16);
        this.setAngle(this.cube_r16, -0.3054f, 0.0f, 0.0f);
        this.cube_r16.cubeList.add(new ModelBox(this.cube_r16, 44, 48, -5.0f, 0.0f, 0.0f, 10, 0, 2, 0.0f));
        this.topFlap = new ModelRenderer(this);
        this.topFlap.setRotationPoint(0.0f, 0.0f, 1.0f);
        this.head.addChild(this.topFlap);
        this.cube_r17 = new ModelRenderer(this);
        this.cube_r17.setRotationPoint(-3.0f, 0.0f, -1.0f);
        this.topFlap.addChild(this.cube_r17);
        this.setAngle(this.cube_r17, 0.0f, 0.0f, -0.9599f);
        this.cube_r17.cubeList.add(new ModelBox(this.cube_r17, 0, 48, -1.0f, -7.0f, -3.0f, 3, 11, 8, 0.0f));
        this.bottomFlap = new ModelRenderer(this);
        this.bottomFlap.setRotationPoint(1.0f, 16.0f, 1.0f);
        this.head.addChild(this.bottomFlap);
        this.cube_r18 = new ModelRenderer(this);
        this.cube_r18.setRotationPoint(-4.0f, 0.0f, -1.0f);
        this.bottomFlap.addChild(this.cube_r18);
        this.setAngle(this.cube_r18, 0.0f, 0.0f, 0.9599f);
        this.cube_r18.cubeList.add(new ModelBox(this.cube_r18, 22, 48, -1.0f, -4.0f, -3.0f, 3, 11, 8, 0.0f));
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
    }

    public void setAngle(ModelRenderer modelRenderer, float x, float y, float z) {
        modelRenderer.rotateAngleX = x;
        modelRenderer.rotateAngleY = y;
        modelRenderer.rotateAngleZ = z;
    }
}

