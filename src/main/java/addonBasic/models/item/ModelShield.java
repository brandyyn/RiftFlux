/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.entity.Entity
 */
package addonBasic.models.item;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import rpgInventory.models.MainShield;

public class ModelShield
extends MainShield {
    ModelRenderer Shape1;
    ModelRenderer Shape2;
    ModelRenderer Shape3;
    ModelRenderer Shape4;
    ModelRenderer Shape5;
    ModelRenderer Shape6;
    ModelRenderer Shape7;
    ModelRenderer Shape8;
    ModelRenderer Shape9;
    ModelRenderer Shape10;

    public ModelShield() {
        this.textureWidth = 64;
        this.textureHeight = 32;
        this.Shape1 = new ModelRenderer((ModelBase)this, 50, 8);
        this.Shape1.addBox(3.0f, 2.0f, -3.0f, 1, 6, 6);
        this.Shape1.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape1.setTextureSize(64, 32);
        this.Shape1.mirror = true;
        this.setRotation(this.Shape1, 0.0f, 0.0f, 0.0f);
        this.Shape2 = new ModelRenderer((ModelBase)this, 30, 0);
        this.Shape2.addBox(3.5f, 0.0f, -1.0f, 1, 10, 2);
        this.Shape2.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape2.setTextureSize(64, 32);
        this.Shape2.mirror = true;
        this.setRotation(this.Shape2, 0.0f, 0.0f, 0.0f);
        this.Shape3 = new ModelRenderer((ModelBase)this, 36, 0);
        this.Shape3.addBox(3.4f, 0.5f, -2.0f, 1, 9, 1);
        this.Shape3.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape3.setTextureSize(64, 32);
        this.Shape3.mirror = true;
        this.setRotation(this.Shape3, 0.0f, 0.0f, 0.0f);
        this.Shape4 = new ModelRenderer((ModelBase)this, 40, 0);
        this.Shape4.addBox(3.6f, 1.0f, -3.0f, 1, 8, 1);
        this.Shape4.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape4.setTextureSize(64, 32);
        this.Shape4.mirror = true;
        this.setRotation(this.Shape4, 0.0f, 0.0f, 0.0f);
        this.Shape5 = new ModelRenderer((ModelBase)this, 44, 0);
        this.Shape5.addBox(3.5f, 1.5f, -4.0f, 1, 7, 1);
        this.Shape5.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape5.setTextureSize(64, 32);
        this.Shape5.mirror = true;
        this.setRotation(this.Shape5, 0.0f, 0.0f, 0.0f);
        this.Shape6 = new ModelRenderer((ModelBase)this, 26, 0);
        this.Shape6.addBox(3.7f, 0.5f, 1.0f, 1, 9, 1);
        this.Shape6.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape6.setTextureSize(64, 32);
        this.Shape6.mirror = true;
        this.setRotation(this.Shape6, 0.0f, 0.0f, 0.0f);
        this.Shape7 = new ModelRenderer((ModelBase)this, 22, 0);
        this.Shape7.addBox(3.5f, 1.0f, 2.0f, 1, 8, 1);
        this.Shape7.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape7.setTextureSize(64, 32);
        this.Shape7.mirror = true;
        this.setRotation(this.Shape7, 0.0f, 0.0f, 0.0f);
        this.Shape8 = new ModelRenderer((ModelBase)this, 18, 0);
        this.Shape8.addBox(3.5f, 1.5f, 3.0f, 1, 7, 1);
        this.Shape8.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape8.setTextureSize(64, 32);
        this.Shape8.mirror = true;
        this.setRotation(this.Shape8, 0.0f, 0.0f, 0.0f);
        this.Shape9 = new ModelRenderer((ModelBase)this, 48, 0);
        this.Shape9.addBox(3.75f, 3.0f, -3.5f, 1, 1, 7);
        this.Shape9.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape9.setTextureSize(64, 32);
        this.Shape9.mirror = true;
        this.setRotation(this.Shape9, 0.0f, 0.0f, 0.0f);
        this.Shape10 = new ModelRenderer((ModelBase)this, 48, 0);
        this.Shape10.addBox(3.75f, 6.0f, -3.5f, 1, 1, 7);
        this.Shape10.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape10.setTextureSize(64, 32);
        this.Shape10.mirror = true;
        this.setRotation(this.Shape10, 0.0f, 0.0f, 0.0f);
        this.parts.add(this.Shape1);
        this.parts.add(this.Shape2);
        this.parts.add(this.Shape3);
        this.parts.add(this.Shape4);
        this.parts.add(this.Shape5);
        this.parts.add(this.Shape6);
        this.parts.add(this.Shape7);
        this.parts.add(this.Shape8);
        this.parts.add(this.Shape9);
        this.parts.add(this.Shape10);
    }

    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        this.Shape1.render(f5);
        this.Shape2.render(f5);
        this.Shape3.render(f5);
        this.Shape4.render(f5);
        this.Shape5.render(f5);
        this.Shape6.render(f5);
        this.Shape7.render(f5);
        this.Shape8.render(f5);
        this.Shape9.render(f5);
        this.Shape10.render(f5);
    }

    @Override
    public void renderShield(float f5) {
        this.Shape1.render(f5);
        this.Shape2.render(f5);
        this.Shape3.render(f5);
        this.Shape4.render(f5);
        this.Shape5.render(f5);
        this.Shape6.render(f5);
        this.Shape7.render(f5);
        this.Shape8.render(f5);
        this.Shape9.render(f5);
        this.Shape10.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity ent) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, ent);
    }
}

