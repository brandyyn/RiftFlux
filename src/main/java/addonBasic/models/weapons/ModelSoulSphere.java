/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.MathHelper
 */
package addonBasic.models.weapons;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelSoulSphere
extends ModelBase {
    ModelRenderer circel1a;
    ModelRenderer circel1b;
    ModelRenderer circel1c;
    ModelRenderer circel1d;
    ModelRenderer circel1e;
    ModelRenderer Shape1;
    ModelRenderer Shape2;
    ModelRenderer Shape3;
    ModelRenderer Shape4;
    ModelRenderer Shape5;
    ModelRenderer Shape7;
    ModelRenderer Shape8;
    ModelRenderer Shape9;
    ModelRenderer Shape10;
    ModelRenderer Shape12;
    ModelRenderer Shape13;
    ModelRenderer Shape14;
    ModelRenderer Shape15;
    ModelRenderer Core;
    ModelRenderer Shape18;
    ModelRenderer Shape19;
    ModelRenderer Shape20;
    ModelRenderer Shape21;
    ModelRenderer Shape6;
    ModelRenderer Shape11;
    ModelRenderer Shape16;
    ModelRenderer Shape17;
    ModelRenderer Shape22;
    ModelRenderer Shape23;
    ModelRenderer FloatingSphere1;
    ModelRenderer FloatingSphere2;
    ModelRenderer FloatingSphere3;

    public ModelSoulSphere() {
        this.textureWidth = 64;
        this.textureHeight = 32;
        this.circel1a = new ModelRenderer((ModelBase)this, 0, 29);
        this.circel1a.addBox(-1.0f, 0.0f, -1.0f, 2, 1, 2);
        this.circel1a.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.circel1a.setTextureSize(64, 32);
        this.circel1a.mirror = true;
        this.setRotation(this.circel1a, 0.0f, 0.0f, 0.0f);
        this.circel1b = new ModelRenderer((ModelBase)this, 0, 22);
        this.circel1b.addBox(1.0f, 0.0f, -1.0f, 1, 1, 2);
        this.circel1b.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.circel1b.setTextureSize(64, 32);
        this.circel1b.mirror = true;
        this.setRotation(this.circel1b, 0.0f, 0.0f, 0.0f);
        this.circel1c = new ModelRenderer((ModelBase)this, 0, 26);
        this.circel1c.addBox(-1.0f, 0.0f, -2.0f, 2, 1, 1);
        this.circel1c.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.circel1c.setTextureSize(64, 32);
        this.circel1c.mirror = true;
        this.setRotation(this.circel1c, 0.0f, 0.0f, 0.0f);
        this.circel1d = new ModelRenderer((ModelBase)this, 0, 26);
        this.circel1d.addBox(-1.0f, 0.0f, 1.0f, 2, 1, 1);
        this.circel1d.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.circel1d.setTextureSize(64, 32);
        this.circel1d.mirror = true;
        this.setRotation(this.circel1d, 0.0f, 0.0f, 0.0f);
        this.circel1e = new ModelRenderer((ModelBase)this, 0, 22);
        this.circel1e.addBox(-2.0f, 0.0f, -1.0f, 1, 1, 2);
        this.circel1e.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.circel1e.setTextureSize(64, 32);
        this.circel1e.mirror = true;
        this.setRotation(this.circel1e, 0.0f, 0.0f, 0.0f);
        this.Shape1 = new ModelRenderer((ModelBase)this, 26, 0);
        this.Shape1.addBox(-2.0f, -1.0f, -2.0f, 4, 1, 4);
        this.Shape1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape1.setTextureSize(64, 32);
        this.Shape1.mirror = true;
        this.setRotation(this.Shape1, 0.0f, 0.0f, 0.0f);
        this.Shape2 = new ModelRenderer((ModelBase)this, 26, 6);
        this.Shape2.addBox(-2.0f, -1.0f, 2.0f, 4, 1, 1);
        this.Shape2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape2.setTextureSize(64, 32);
        this.Shape2.mirror = true;
        this.setRotation(this.Shape2, 0.0f, 0.0f, 0.0f);
        this.Shape3 = new ModelRenderer((ModelBase)this, 26, 6);
        this.Shape3.addBox(-2.0f, -1.0f, -3.0f, 4, 1, 1);
        this.Shape3.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape3.setTextureSize(64, 32);
        this.Shape3.mirror = true;
        this.setRotation(this.Shape3, 0.0f, 0.0f, 0.0f);
        this.Shape4 = new ModelRenderer((ModelBase)this, 26, 10);
        this.Shape4.addBox(2.0f, -1.0f, -2.0f, 1, 1, 4);
        this.Shape4.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape4.setTextureSize(64, 32);
        this.Shape4.mirror = true;
        this.setRotation(this.Shape4, 0.0f, 0.0f, 0.0f);
        this.Shape5 = new ModelRenderer((ModelBase)this, 26, 10);
        this.Shape5.addBox(-3.0f, -1.0f, -2.0f, 1, 1, 4);
        this.Shape5.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape5.setTextureSize(64, 32);
        this.Shape5.mirror = true;
        this.setRotation(this.Shape5, 0.0f, 0.0f, 0.0f);
        this.Shape7 = new ModelRenderer((ModelBase)this, 0, 26);
        this.Shape7.addBox(-1.0f, -2.0f, 3.0f, 2, 1, 1);
        this.Shape7.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape7.setTextureSize(64, 32);
        this.Shape7.mirror = true;
        this.setRotation(this.Shape7, 0.0f, 0.0f, 0.0f);
        this.Shape8 = new ModelRenderer((ModelBase)this, 0, 26);
        this.Shape8.addBox(-1.0f, -2.0f, -4.0f, 2, 1, 1);
        this.Shape8.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape8.setTextureSize(64, 32);
        this.Shape8.mirror = true;
        this.setRotation(this.Shape8, 0.0f, 0.0f, 0.0f);
        this.Shape9 = new ModelRenderer((ModelBase)this, 0, 22);
        this.Shape9.addBox(-4.0f, -2.0f, -1.0f, 1, 1, 2);
        this.Shape9.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape9.setTextureSize(64, 32);
        this.Shape9.mirror = true;
        this.setRotation(this.Shape9, 0.0f, 0.0f, 0.0f);
        this.Shape10 = new ModelRenderer((ModelBase)this, 0, 22);
        this.Shape10.addBox(3.0f, -2.0f, -1.0f, 1, 1, 2);
        this.Shape10.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape10.setTextureSize(64, 32);
        this.Shape10.mirror = true;
        this.setRotation(this.Shape10, 0.0f, 0.0f, 0.0f);
        this.Shape12 = new ModelRenderer((ModelBase)this, 0, 12);
        this.Shape12.addBox(-2.0f, -4.0f, -4.0f, 4, 2, 1);
        this.Shape12.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape12.setTextureSize(64, 32);
        this.Shape12.mirror = true;
        this.setRotation(this.Shape12, 0.0f, 0.0f, 0.0f);
        this.Shape13 = new ModelRenderer((ModelBase)this, 11, 12);
        this.Shape13.addBox(3.0f, -4.0f, -2.0f, 1, 2, 4);
        this.Shape13.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape13.setTextureSize(64, 32);
        this.Shape13.mirror = true;
        this.setRotation(this.Shape13, 0.0f, 0.0f, 0.0f);
        this.Shape14 = new ModelRenderer((ModelBase)this, 0, 12);
        this.Shape14.addBox(-2.0f, -4.0f, 3.0f, 4, 2, 1);
        this.Shape14.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape14.setTextureSize(64, 32);
        this.Shape14.mirror = true;
        this.setRotation(this.Shape14, 0.0f, 0.0f, 0.0f);
        this.Shape15 = new ModelRenderer((ModelBase)this, 11, 12);
        this.Shape15.addBox(-4.0f, -4.0f, -2.0f, 1, 2, 4);
        this.Shape15.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape15.setTextureSize(64, 32);
        this.Shape15.mirror = true;
        this.setRotation(this.Shape15, 0.0f, 0.0f, 0.0f);
        this.Core = new ModelRenderer((ModelBase)this, 0, 0);
        this.Core.addBox(-3.0f, -5.0f, -3.0f, 6, 4, 6);
        this.Core.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Core.setTextureSize(64, 32);
        this.Core.mirror = true;
        this.setRotation(this.Core, 0.0f, 0.0f, 0.0f);
        this.Shape18 = new ModelRenderer((ModelBase)this, 0, 22);
        this.Shape18.addBox(3.0f, -5.0f, -1.0f, 1, 1, 2);
        this.Shape18.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape18.setTextureSize(64, 32);
        this.Shape18.mirror = true;
        this.setRotation(this.Shape18, 0.0f, 0.0f, 0.0f);
        this.Shape19 = new ModelRenderer((ModelBase)this, 0, 22);
        this.Shape19.addBox(-4.0f, -5.0f, -1.0f, 1, 1, 2);
        this.Shape19.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape19.setTextureSize(64, 32);
        this.Shape19.mirror = true;
        this.setRotation(this.Shape19, 0.0f, 0.0f, 0.0f);
        this.Shape20 = new ModelRenderer((ModelBase)this, 0, 26);
        this.Shape20.addBox(-1.0f, -5.0f, -4.0f, 2, 1, 1);
        this.Shape20.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape20.setTextureSize(64, 32);
        this.Shape20.mirror = true;
        this.setRotation(this.Shape20, 0.0f, 0.0f, 0.0f);
        this.Shape21 = new ModelRenderer((ModelBase)this, 0, 26);
        this.Shape21.addBox(-1.0f, -5.0f, 3.0f, 2, 1, 1);
        this.Shape21.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape21.setTextureSize(64, 32);
        this.Shape21.mirror = true;
        this.setRotation(this.Shape21, 0.0f, 0.0f, 0.0f);
        this.Shape6 = new ModelRenderer((ModelBase)this, 10, 20);
        this.Shape6.addBox(-3.0f, -6.0f, -2.0f, 6, 1, 4);
        this.Shape6.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape6.setTextureSize(64, 32);
        this.Shape6.mirror = true;
        this.setRotation(this.Shape6, 0.0f, 0.0f, 0.0f);
        this.Shape11 = new ModelRenderer((ModelBase)this, 26, 6);
        this.Shape11.addBox(-2.0f, -6.0f, 2.0f, 4, 1, 1);
        this.Shape11.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape11.setTextureSize(64, 32);
        this.Shape11.mirror = true;
        this.setRotation(this.Shape11, 0.0f, 0.0f, 0.0f);
        this.Shape16 = new ModelRenderer((ModelBase)this, 26, 6);
        this.Shape16.addBox(-2.0f, -6.0f, -3.0f, 4, 1, 1);
        this.Shape16.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape16.setTextureSize(64, 32);
        this.Shape16.mirror = true;
        this.setRotation(this.Shape16, 0.0f, 0.0f, 0.0f);
        this.Shape17 = new ModelRenderer((ModelBase)this, 10, 26);
        this.Shape17.addBox(-1.0f, -7.0f, -2.0f, 2, 1, 4);
        this.Shape17.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape17.setTextureSize(64, 32);
        this.Shape17.mirror = true;
        this.setRotation(this.Shape17, 0.0f, 0.0f, 0.0f);
        this.Shape22 = new ModelRenderer((ModelBase)this, 0, 22);
        this.Shape22.addBox(1.0f, -7.0f, -1.0f, 1, 1, 2);
        this.Shape22.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape22.setTextureSize(64, 32);
        this.Shape22.mirror = true;
        this.setRotation(this.Shape22, 0.0f, 0.0f, 0.0f);
        this.Shape23 = new ModelRenderer((ModelBase)this, 0, 22);
        this.Shape23.addBox(-2.0f, -7.0f, -1.0f, 1, 1, 2);
        this.Shape23.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape23.setTextureSize(64, 32);
        this.Shape23.mirror = true;
        this.setRotation(this.Shape23, 0.0f, 0.0f, 0.0f);
        this.FloatingSphere1 = new ModelRenderer((ModelBase)this, 54, 16);
        this.FloatingSphere1.addBox(0.0f, -1.0f, 11.0f, 2, 2, 2);
        this.FloatingSphere1.setRotationPoint(0.0f, -2.5f, 0.0f);
        this.FloatingSphere1.setTextureSize(64, 32);
        this.FloatingSphere1.mirror = true;
        this.setRotation(this.FloatingSphere1, 0.0f, 0.0f, 0.0f);
        this.FloatingSphere2 = new ModelRenderer((ModelBase)this, 54, 10);
        this.FloatingSphere2.addBox(0.0f, -1.0f, 11.0f, 2, 2, 2);
        this.FloatingSphere2.setRotationPoint(0.0f, -2.5f, 0.0f);
        this.FloatingSphere2.setTextureSize(64, 32);
        this.FloatingSphere2.mirror = true;
        this.setRotation(this.FloatingSphere2, 0.0f, 0.0f, 0.0f);
        this.FloatingSphere3 = new ModelRenderer((ModelBase)this, 54, 22);
        this.FloatingSphere3.addBox(0.0f, -1.0f, 11.0f, 2, 2, 2);
        this.FloatingSphere3.setRotationPoint(0.0f, -2.5f, 0.0f);
        this.FloatingSphere3.setTextureSize(64, 32);
        this.FloatingSphere3.mirror = true;
        this.setRotation(this.FloatingSphere3, 0.0f, 0.0f, 0.0f);
    }

    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.render(f5);
    }

    public void render(float f5) {
        this.circel1a.render(f5);
        this.circel1b.render(f5);
        this.circel1c.render(f5);
        this.circel1d.render(f5);
        this.circel1e.render(f5);
        this.Shape1.render(f5);
        this.Shape2.render(f5);
        this.Shape3.render(f5);
        this.Shape4.render(f5);
        this.Shape5.render(f5);
        this.Shape7.render(f5);
        this.Shape8.render(f5);
        this.Shape9.render(f5);
        this.Shape10.render(f5);
        this.Shape12.render(f5);
        this.Shape13.render(f5);
        this.Shape14.render(f5);
        this.Shape15.render(f5);
        this.Core.render(f5);
        this.Shape18.render(f5);
        this.Shape19.render(f5);
        this.Shape20.render(f5);
        this.Shape21.render(f5);
        this.Shape6.render(f5);
        this.Shape11.render(f5);
        this.Shape16.render(f5);
        this.Shape17.render(f5);
        this.Shape22.render(f5);
        this.Shape23.render(f5);
    }

    public void renderFloatingShpere(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.renderSPheres(f5);
    }

    public void renderSPheres(float f5) {
        this.FloatingSphere1.render(f5);
        this.FloatingSphere2.render(f5);
        this.FloatingSphere3.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity ent) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, ent);
        this.FloatingSphere1.rotateAngleY = MathHelper.sin((float)f) * 1.0f + 3.6f;
        this.FloatingSphere2.rotateAngleY = MathHelper.sin((float)f) * 2.0f + 6.5f;
        this.FloatingSphere3.rotateAngleY = MathHelper.sin((float)f) * 3.0f + 4.5f;
        this.FloatingSphere1.rotateAngleX = MathHelper.sin((float)f) * 6.0f + 4.1f;
        this.FloatingSphere2.rotateAngleX = MathHelper.sin((float)f) * 4.0f + 4.7f;
        this.FloatingSphere3.rotateAngleX = MathHelper.sin((float)f) * 5.0f + 3.25f;
        this.FloatingSphere1.rotateAngleZ = MathHelper.sin((float)f) * 4.0f + 5.5f;
        this.FloatingSphere2.rotateAngleZ = MathHelper.sin((float)f) * 5.0f + 7.0f;
        this.FloatingSphere3.rotateAngleZ = MathHelper.sin((float)f) * 6.0f + 2.0f;
    }
}

