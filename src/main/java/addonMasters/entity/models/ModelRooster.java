/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.MathHelper
 */
package addonMasters.entity.models;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelRooster
extends ModelBase {
    ModelRenderer head;
    ModelRenderer bill;
    ModelRenderer chin;
    ModelRenderer body;
    ModelRenderer rightLeg;
    ModelRenderer leftLeg;
    ModelRenderer rightWing;
    ModelRenderer leftWing;
    ModelRenderer combfront;
    ModelRenderer combmiddle;
    ModelRenderer combback;
    ModelRenderer tail1;
    ModelRenderer tail2;
    ModelRenderer tail3;
    ModelRenderer tail4;
    ModelRenderer tail5;
    ModelRenderer tail6;

    public ModelRooster() {
        this.textureWidth = 64;
        this.textureHeight = 32;
        int b0 = 16;
        this.head = new ModelRenderer((ModelBase)this, 0, 0);
        this.head.addBox(-2.0f, -6.0f, -2.0f, 4, 6, 3, 0.0f);
        this.head.setRotationPoint(0.0f, (float)(-1 + b0), -4.0f);
        this.bill = new ModelRenderer((ModelBase)this, 14, 0);
        this.bill.addBox(-2.0f, -4.0f, -4.0f, 4, 2, 2, 0.0f);
        this.bill.setRotationPoint(0.0f, (float)(-1 + b0), -4.0f);
        this.chin = new ModelRenderer((ModelBase)this, 14, 4);
        this.chin.addBox(-1.0f, -2.0f, -3.0f, 2, 2, 2, 0.0f);
        this.chin.setRotationPoint(0.0f, (float)(-1 + b0), -4.0f);
        this.body = new ModelRenderer((ModelBase)this, 0, 9);
        this.body.addBox(-3.0f, -4.0f, -3.0f, 6, 8, 6, 0.0f);
        this.body.setRotationPoint(0.0f, (float)b0, 0.0f);
        this.rightLeg = new ModelRenderer((ModelBase)this, 26, 0);
        this.rightLeg.addBox(-1.0f, 0.0f, -3.0f, 3, 5, 3);
        this.rightLeg.setRotationPoint(-2.0f, (float)(3 + b0), 1.0f);
        this.leftLeg = new ModelRenderer((ModelBase)this, 26, 0);
        this.leftLeg.addBox(-1.0f, 0.0f, -3.0f, 3, 5, 3);
        this.leftLeg.setRotationPoint(1.0f, (float)(3 + b0), 1.0f);
        this.rightWing = new ModelRenderer((ModelBase)this, 24, 13);
        this.rightWing.addBox(0.0f, 0.0f, -3.0f, 1, 4, 6);
        this.rightWing.setRotationPoint(-4.0f, (float)(-3 + b0), 0.0f);
        this.leftWing = new ModelRenderer((ModelBase)this, 24, 13);
        this.leftWing.addBox(-1.0f, 0.0f, -3.0f, 1, 4, 6);
        this.leftWing.setRotationPoint(4.0f, (float)(-3 + b0), 0.0f);
        this.combfront = new ModelRenderer((ModelBase)this, 38, 0);
        this.combfront.addBox(-0.5f, -7.0f, -1.7f, 1, 1, 1);
        this.combfront.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.combfront.setTextureSize(64, 32);
        this.combmiddle = new ModelRenderer((ModelBase)this, 38, 0);
        this.combmiddle.addBox(-0.5f, -7.5f, -1.0f, 1, 2, 1);
        this.combmiddle.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.combmiddle.setTextureSize(64, 32);
        this.combback = new ModelRenderer((ModelBase)this, 38, 0);
        this.combback.addBox(-0.5f, -7.0f, -0.2f, 1, 1, 1);
        this.combback.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.combback.setTextureSize(64, 32);
        this.tail1 = new ModelRenderer((ModelBase)this, 38, 13);
        this.tail1.addBox(-0.5f, -5.0f, 4.0f, 1, 4, 1);
        this.tail1.setRotationPoint(0.0f, 16.0f, 0.0f);
        this.tail1.setTextureSize(64, 32);
        this.tail2 = new ModelRenderer((ModelBase)this, 38, 13);
        this.tail2.addBox(0.5f, -6.0f, 4.0f, 1, 5, 1);
        this.tail2.setRotationPoint(0.0f, 16.0f, 0.0f);
        this.tail2.setTextureSize(64, 32);
        this.tail3 = new ModelRenderer((ModelBase)this, 42, 13);
        this.tail3.addBox(-1.5f, -5.5f, 4.0f, 1, 5, 1);
        this.tail3.setRotationPoint(0.0f, 16.0f, 0.0f);
        this.tail3.setTextureSize(64, 32);
        this.tail4 = new ModelRenderer((ModelBase)this, 38, 13);
        this.tail4.addBox(0.5f, -6.0f, 5.0f, 1, 1, 1);
        this.tail4.setRotationPoint(0.0f, 16.0f, 0.0f);
        this.tail4.setTextureSize(64, 32);
        this.tail5 = new ModelRenderer((ModelBase)this, 42, 13);
        this.tail5.addBox(-0.5f, -6.0f, 5.0f, 1, 5, 1);
        this.tail5.setRotationPoint(0.0f, 16.0f, 0.0f);
        this.tail5.setTextureSize(64, 32);
        this.tail6 = new ModelRenderer((ModelBase)this, 42, 13);
        this.tail6.addBox(-0.5f, -6.0f, 6.0f, 1, 1, 1);
        this.tail6.setRotationPoint(0.0f, 16.0f, 0.0f);
        this.tail6.setTextureSize(64, 32);
        this.head.addChild(this.combback);
        this.head.addChild(this.combfront);
        this.head.addChild(this.combmiddle);
    }

    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.head.render(f5);
        this.bill.render(f5);
        this.chin.render(f5);
        this.body.render(f5);
        this.rightLeg.render(f5);
        this.leftLeg.render(f5);
        this.rightWing.render(f5);
        this.leftWing.render(f5);
        this.tail1.render(f5);
        this.tail2.render(f5);
        this.tail3.render(f5);
        this.tail4.render(f5);
        this.tail5.render(f5);
        this.tail6.render(f5);
    }

    public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7Entity) {
        this.head.rotateAngleX = par5 / 57.295776f;
        this.head.rotateAngleY = par4 / 57.295776f;
        this.bill.rotateAngleX = this.head.rotateAngleX;
        this.bill.rotateAngleY = this.head.rotateAngleY;
        this.chin.rotateAngleX = this.head.rotateAngleX;
        this.chin.rotateAngleY = this.head.rotateAngleY;
        this.body.rotateAngleX = 1.5707964f;
        this.rightLeg.rotateAngleX = MathHelper.cos((float)(par1 * 0.6662f)) * 1.4f * par2;
        this.leftLeg.rotateAngleX = MathHelper.cos((float)(par1 * 0.6662f + (float)Math.PI)) * 1.4f * par2;
        this.rightWing.rotateAngleZ = par3;
        this.leftWing.rotateAngleZ = -par3;
    }
}

