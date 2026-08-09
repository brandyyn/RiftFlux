/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.entity.Entity
 */
package addonBasic.models.weapons;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelClaymore
extends ModelBase {
    ModelRenderer core;
    ModelRenderer corestrip;
    ModelRenderer corestripR;
    ModelRenderer CoreStripL;
    ModelRenderer corestripD;
    ModelRenderer handle;
    ModelRenderer FlowerBase;
    ModelRenderer flowerDblock1;
    ModelRenderer flowerDblock2;
    ModelRenderer flowerDblock4;
    ModelRenderer flowerDblock3;
    ModelRenderer flowerbaseRight;
    ModelRenderer flowerbaseleft;
    ModelRenderer extra1;
    ModelRenderer extra2;
    ModelRenderer wing1;
    ModelRenderer Swing1b;
    ModelRenderer wing1c;
    ModelRenderer wing2a;
    ModelRenderer wing2b;
    ModelRenderer wing3a;
    ModelRenderer wing3c;
    ModelRenderer Shape8;
    ModelRenderer wing4a;
    ModelRenderer wing4b;
    ModelRenderer swordBase;
    ModelRenderer middleSwordPart;
    ModelRenderer top;

    public ModelClaymore() {
        this.textureWidth = 64;
        this.textureHeight = 32;
        this.core = new ModelRenderer((ModelBase)this, 0, 0);
        this.core.addBox(-2.0f, -2.0f, -1.0f, 4, 4, 3);
        this.core.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.core.setTextureSize(64, 32);
        this.core.mirror = true;
        this.setRotation(this.core, 0.0f, 0.0f, 0.0f);
        this.corestrip = new ModelRenderer((ModelBase)this, 16, 6);
        this.corestrip.addBox(-2.0f, -3.0f, 0.0f, 4, 1, 1);
        this.corestrip.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.corestrip.setTextureSize(64, 32);
        this.corestrip.mirror = true;
        this.setRotation(this.corestrip, 0.0f, 0.0f, 0.0f);
        this.corestripR = new ModelRenderer((ModelBase)this, 16, 0);
        this.corestripR.addBox(-3.0f, -2.0f, 0.0f, 1, 4, 1);
        this.corestripR.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.corestripR.setTextureSize(64, 32);
        this.corestripR.mirror = true;
        this.setRotation(this.corestripR, 0.0f, 0.0f, 0.0f);
        this.CoreStripL = new ModelRenderer((ModelBase)this, 16, 0);
        this.CoreStripL.addBox(2.0f, -2.0f, 0.0f, 1, 4, 1);
        this.CoreStripL.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.CoreStripL.setTextureSize(64, 32);
        this.CoreStripL.mirror = true;
        this.setRotation(this.CoreStripL, 0.0f, 0.0f, 0.0f);
        this.corestripD = new ModelRenderer((ModelBase)this, 16, 6);
        this.corestripD.addBox(-2.0f, 2.0f, 0.0f, 4, 1, 1);
        this.corestripD.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.corestripD.setTextureSize(64, 32);
        this.corestripD.mirror = true;
        this.setRotation(this.corestripD, 0.0f, 0.0f, 0.0f);
        this.handle = new ModelRenderer((ModelBase)this, 20, 23);
        this.handle.addBox(0.0f, -7.0f, 0.0f, 2, 8, 1);
        this.handle.setRotationPoint(-1.0f, -4.0f, 0.0f);
        this.handle.setTextureSize(64, 32);
        this.handle.mirror = true;
        this.setRotation(this.handle, 0.0f, 0.0f, 0.0f);
        this.FlowerBase = new ModelRenderer((ModelBase)this, 1, 22);
        this.FlowerBase.addBox(-3.0f, -6.0f, -0.5f, 6, 7, 2);
        this.FlowerBase.setRotationPoint(0.0f, -12.0f, 0.0f);
        this.FlowerBase.setTextureSize(64, 32);
        this.FlowerBase.mirror = true;
        this.setRotation(this.FlowerBase, 0.0f, 0.0f, 0.0f);
        this.flowerDblock1 = new ModelRenderer((ModelBase)this, 0, 9);
        this.flowerDblock1.addBox(0.0f, 0.0f, 0.0f, 1, 1, 1);
        this.flowerDblock1.setRotationPoint(-4.0f, -11.0f, 0.0f);
        this.flowerDblock1.setTextureSize(64, 32);
        this.flowerDblock1.mirror = true;
        this.setRotation(this.flowerDblock1, 0.0f, 0.0f, 0.0f);
        this.flowerDblock2 = new ModelRenderer((ModelBase)this, 0, 9);
        this.flowerDblock2.addBox(0.0f, 0.0f, 0.0f, 1, 1, 1);
        this.flowerDblock2.setRotationPoint(-5.0f, -10.0f, 0.0f);
        this.flowerDblock2.setTextureSize(64, 32);
        this.flowerDblock2.mirror = true;
        this.setRotation(this.flowerDblock2, 0.0f, 0.0f, 0.0f);
        this.flowerDblock4 = new ModelRenderer((ModelBase)this, 0, 9);
        this.flowerDblock4.addBox(0.0f, 0.0f, 0.0f, 1, 1, 1);
        this.flowerDblock4.setRotationPoint(3.0f, -11.0f, 0.0f);
        this.flowerDblock4.setTextureSize(64, 32);
        this.flowerDblock4.mirror = true;
        this.setRotation(this.flowerDblock4, 0.0f, 0.0f, 0.0f);
        this.flowerDblock3 = new ModelRenderer((ModelBase)this, 0, 9);
        this.flowerDblock3.addBox(0.0f, 0.0f, 0.0f, 1, 1, 1);
        this.flowerDblock3.setRotationPoint(4.0f, -10.0f, 0.0f);
        this.flowerDblock3.setTextureSize(64, 32);
        this.flowerDblock3.mirror = true;
        this.setRotation(this.flowerDblock3, 0.0f, 0.0f, 0.0f);
        this.flowerbaseRight = new ModelRenderer((ModelBase)this, 0, 12);
        this.flowerbaseRight.addBox(-6.0f, -7.0f, -0.5f, 3, 6, 2);
        this.flowerbaseRight.setRotationPoint(0.0f, -11.0f, 0.0f);
        this.flowerbaseRight.setTextureSize(64, 32);
        this.flowerbaseRight.mirror = true;
        this.setRotation(this.flowerbaseRight, 0.0f, 0.0f, 0.0f);
        this.flowerbaseleft = new ModelRenderer((ModelBase)this, 0, 12);
        this.flowerbaseleft.addBox(3.0f, -6.0f, -0.5f, 3, 6, 2);
        this.flowerbaseleft.setRotationPoint(0.0f, -12.0f, 0.0f);
        this.flowerbaseleft.setTextureSize(64, 32);
        this.flowerbaseleft.mirror = true;
        this.setRotation(this.flowerbaseleft, 0.0f, 0.0f, 0.0f);
        this.extra1 = new ModelRenderer((ModelBase)this, 16, 15);
        this.extra1.addBox(-5.0f, 0.0f, 0.0f, 2, 1, 1);
        this.extra1.setRotationPoint(0.0f, -12.0f, 0.0f);
        this.extra1.setTextureSize(64, 32);
        this.extra1.mirror = true;
        this.setRotation(this.extra1, 0.0f, 0.0f, 0.0f);
        this.extra2 = new ModelRenderer((ModelBase)this, 16, 15);
        this.extra2.addBox(3.0f, 0.0f, 0.0f, 2, 1, 1);
        this.extra2.setRotationPoint(0.0f, -12.0f, 0.0f);
        this.extra2.setTextureSize(64, 32);
        this.extra2.mirror = true;
        this.setRotation(this.extra2, 0.0f, 0.0f, 0.0f);
        this.wing1 = new ModelRenderer((ModelBase)this, 0, 9);
        this.wing1.addBox(-7.0f, -1.0f, 0.0f, 1, 1, 1);
        this.wing1.setRotationPoint(0.0f, -12.0f, 0.0f);
        this.wing1.setTextureSize(64, 32);
        this.wing1.mirror = true;
        this.setRotation(this.wing1, 0.0f, 0.0f, 0.0f);
        this.Swing1b = new ModelRenderer((ModelBase)this, 6, 9);
        this.Swing1b.addBox(-9.0f, -2.0f, 0.0f, 3, 1, 1);
        this.Swing1b.setRotationPoint(0.0f, -12.0f, 0.0f);
        this.Swing1b.setTextureSize(64, 32);
        this.Swing1b.mirror = true;
        this.setRotation(this.Swing1b, 0.0f, 0.0f, 0.0f);
        this.wing1c = new ModelRenderer((ModelBase)this, 15, 9);
        this.wing1c.addBox(-11.0f, -3.0f, 0.0f, 2, 1, 1);
        this.wing1c.setRotationPoint(0.0f, -12.0f, 0.0f);
        this.wing1c.setTextureSize(64, 32);
        this.wing1c.mirror = true;
        this.setRotation(this.wing1c, 0.0f, 0.0f, 0.0f);
        this.wing2a = new ModelRenderer((ModelBase)this, 11, 12);
        this.wing2a.addBox(-7.0f, -7.0f, 0.0f, 1, 4, 1);
        this.wing2a.setRotationPoint(0.0f, -12.0f, 0.0f);
        this.wing2a.setTextureSize(64, 32);
        this.wing2a.mirror = true;
        this.setRotation(this.wing2a, 0.0f, 0.0f, 0.0f);
        this.wing2b = new ModelRenderer((ModelBase)this, 21, 0);
        this.wing2b.addBox(-8.0f, -8.0f, 0.0f, 1, 2, 1);
        this.wing2b.setRotationPoint(0.0f, -12.0f, 0.0f);
        this.wing2b.setTextureSize(64, 32);
        this.wing2b.mirror = true;
        this.setRotation(this.wing2b, 0.0f, 0.0f, 0.0f);
        this.wing3a = new ModelRenderer((ModelBase)this, 0, 9);
        this.wing3a.addBox(6.0f, -1.0f, 0.0f, 1, 1, 1);
        this.wing3a.setRotationPoint(0.0f, -12.0f, 0.0f);
        this.wing3a.setTextureSize(64, 32);
        this.wing3a.mirror = true;
        this.setRotation(this.wing3a, 0.0f, 0.0f, 0.0f);
        this.wing3c = new ModelRenderer((ModelBase)this, 6, 9);
        this.wing3c.addBox(6.0f, -2.0f, 0.0f, 3, 1, 1);
        this.wing3c.setRotationPoint(0.0f, -12.0f, 0.0f);
        this.wing3c.setTextureSize(64, 32);
        this.wing3c.mirror = true;
        this.setRotation(this.wing3c, 0.0f, 0.0f, 0.0f);
        this.Shape8 = new ModelRenderer((ModelBase)this, 15, 9);
        this.Shape8.addBox(9.0f, -3.0f, 0.0f, 2, 1, 1);
        this.Shape8.setRotationPoint(0.0f, -12.0f, 0.0f);
        this.Shape8.setTextureSize(64, 32);
        this.Shape8.mirror = true;
        this.setRotation(this.Shape8, 0.0f, 0.0f, 0.0f);
        this.wing4a = new ModelRenderer((ModelBase)this, 11, 12);
        this.wing4a.addBox(6.0f, -7.0f, 0.0f, 1, 4, 1);
        this.wing4a.setRotationPoint(0.0f, -12.0f, 0.0f);
        this.wing4a.setTextureSize(64, 32);
        this.wing4a.mirror = true;
        this.setRotation(this.wing4a, 0.0f, 0.0f, 0.0f);
        this.wing4b = new ModelRenderer((ModelBase)this, 21, 0);
        this.wing4b.addBox(7.0f, -8.0f, 0.0f, 1, 2, 1);
        this.wing4b.setRotationPoint(0.0f, -12.0f, 0.0f);
        this.wing4b.setTextureSize(64, 32);
        this.wing4b.mirror = true;
        this.setRotation(this.wing4b, 0.0f, 0.0f, 0.0f);
        this.swordBase = new ModelRenderer((ModelBase)this, 37, 0);
        this.swordBase.addBox(-3.0f, -21.0f, 0.0f, 6, 23, 1);
        this.swordBase.setRotationPoint(0.0f, -20.0f, 0.0f);
        this.swordBase.setTextureSize(64, 32);
        this.swordBase.mirror = true;
        this.setRotation(this.swordBase, 0.0f, 0.0f, 0.0f);
        this.middleSwordPart = new ModelRenderer((ModelBase)this, 52, 0);
        this.middleSwordPart.addBox(-2.0f, -23.0f, -0.5f, 4, 25, 2);
        this.middleSwordPart.setRotationPoint(0.0f, -20.0f, 0.0f);
        this.middleSwordPart.setTextureSize(64, 32);
        this.middleSwordPart.mirror = true;
        this.setRotation(this.middleSwordPart, 0.0f, 0.0f, 0.0f);
        this.top = new ModelRenderer((ModelBase)this, 30, 0);
        this.top.addBox(-1.0f, -24.0f, 0.0f, 2, 1, 1);
        this.top.setRotationPoint(0.0f, -20.0f, 0.0f);
        this.top.setTextureSize(64, 32);
        this.top.mirror = true;
        this.setRotation(this.top, 0.0f, 0.0f, 0.0f);
    }

    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.render(f5);
    }

    public void render(float f5) {
        this.core.render(f5);
        this.corestrip.render(f5);
        this.corestripR.render(f5);
        this.CoreStripL.render(f5);
        this.corestripD.render(f5);
        this.handle.render(f5);
        this.FlowerBase.render(f5);
        this.flowerDblock1.render(f5);
        this.flowerDblock2.render(f5);
        this.flowerDblock4.render(f5);
        this.flowerDblock3.render(f5);
        this.flowerbaseRight.render(f5);
        this.flowerbaseleft.render(f5);
        this.extra1.render(f5);
        this.extra2.render(f5);
        this.wing1.render(f5);
        this.Swing1b.render(f5);
        this.wing1c.render(f5);
        this.wing2a.render(f5);
        this.wing2b.render(f5);
        this.wing3a.render(f5);
        this.wing3c.render(f5);
        this.Shape8.render(f5);
        this.wing4a.render(f5);
        this.wing4b.render(f5);
        this.swordBase.render(f5);
        this.middleSwordPart.render(f5);
        this.top.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
    }
}

