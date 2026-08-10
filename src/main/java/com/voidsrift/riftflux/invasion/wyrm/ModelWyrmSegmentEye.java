package com.voidsrift.riftflux.invasion.wyrm;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelWyrmSegmentEye
extends ModelBase {
    public ModelRenderer head;
    public ModelRenderer topFlap;
    public ModelRenderer cube_r1;
    public ModelRenderer bottomFlap;
    public ModelRenderer cube_r2;

    public ModelWyrmSegmentEye() {
        this.textureWidth = 128;
        this.textureHeight = 128;
        this.head = new ModelRenderer(this);
        this.head.setRotationPoint(3.0f, 8.0f, 0.0f);
        this.head.cubeList.add(new ModelBox(this.head, 44, 48, -7.0f, 4.0f, 9.0f, 8, 8, 2, 0.0f));
        this.head.cubeList.add(new ModelBox(this.head, 44, 58, -7.0f, 4.0f, -9.0f, 8, 8, 2, 0.0f));
        this.head.cubeList.add(new ModelBox(this.head, 32, 32, -19.0f, 4.0f, -3.0f, 8, 8, 8, 0.0f));
        this.head.cubeList.add(new ModelBox(this.head, 0, 32, 5.0f, 4.0f, -3.0f, 8, 8, 8, 0.0f));
        this.head.cubeList.add(new ModelBox(this.head, 0, 0, -11.0f, 0.0f, -7.0f, 16, 16, 16, 0.0f));
        this.topFlap = new ModelRenderer(this);
        this.topFlap.setRotationPoint(0.0f, 0.0f, 1.0f);
        this.head.addChild(this.topFlap);
        this.cube_r1 = new ModelRenderer(this);
        this.cube_r1.setRotationPoint(-3.0f, 0.0f, -1.0f);
        this.topFlap.addChild(this.cube_r1);
        this.setAngle(this.cube_r1, 0.0f, 0.0f, -0.9599f);
        this.cube_r1.cubeList.add(new ModelBox(this.cube_r1, 0, 48, -1.0f, -7.0f, -3.0f, 3, 11, 8, 0.0f));
        this.bottomFlap = new ModelRenderer(this);
        this.bottomFlap.setRotationPoint(1.0f, 16.0f, 1.0f);
        this.head.addChild(this.bottomFlap);
        this.cube_r2 = new ModelRenderer(this);
        this.cube_r2.setRotationPoint(-4.0f, 0.0f, -1.0f);
        this.bottomFlap.addChild(this.cube_r2);
        this.setAngle(this.cube_r2, 0.0f, 0.0f, 0.9599f);
        this.cube_r2.cubeList.add(new ModelBox(this.cube_r2, 22, 48, -1.0f, -4.0f, -3.0f, 3, 11, 8, 0.0f));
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

