/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.entity.Entity
 */
package rpgInventory.models;

import java.util.ArrayList;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class GloveLeft
extends ModelBase {
    public ModelRenderer Shape1;
    public ModelRenderer Shape2;
    public ModelRenderer Shape3;
    public ModelRenderer Shape4;
    public ModelRenderer Shape5;
    public ModelRenderer Shape6;
    public ModelRenderer Shape7;
    public ModelRenderer Shape8;
    public ModelRenderer Shape9;
    public ModelRenderer Shape10;
    public ModelRenderer Shape11;
    public ModelRenderer Shape12;
    public ModelRenderer Shape13;
    public ModelRenderer Shape14;
    public ArrayList<ModelRenderer> parts = new ArrayList();

    public GloveLeft() {
        this.textureWidth = 64;
        this.textureHeight = 32;
        this.Shape1 = new GlovePanelRenderer((ModelBase)this, 0, 9, -1.0f, 8.0f, -2.7997306f, 4, 1, 0.7497706f, 1, 4);
        this.Shape1.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape1.setTextureSize(64, 32);
        this.Shape1.mirror = true;
        this.setRotation(this.Shape1, 0.0f, 0.0f, 0.0f);
        this.Shape2 = new GloveSideRenderer((ModelBase)this, 0, 9, 3.0f, 8.0f, -2.0f, 0.7497706f, 1.0f, 4.0f);
        this.Shape2.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape2.setTextureSize(64, 32);
        this.Shape2.mirror = true;
        this.setRotation(this.Shape2, 0.0f, 0.0f, 0.0f);
        this.Shape3 = new GlovePanelRenderer((ModelBase)this, 0, 9, -1.0f, 8.0f, 2.04996f, 4, 1, 0.7497706f, 1, 4);
        this.Shape3.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape3.setTextureSize(64, 32);
        this.Shape3.mirror = true;
        this.setRotation(this.Shape3, 0.0f, 0.0f, 0.0f);
        this.Shape4 = new GloveSideRenderer((ModelBase)this, 21, 7, 2.6f, 6.5f, -2.06f, 1.0f, 3.0f, 4.12f);
        this.Shape4.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape4.setTextureSize(64, 32);
        this.Shape4.mirror = true;
        this.setRotation(this.Shape4, 0.0f, 0.0f, 0.0f);
        this.Shape5 = new GlovePanelRenderer((ModelBase)this, 21, 7, -1.06f, 6.5f, -2.6f, 4.12f, 3, 1.0f, 1, 4);
        this.Shape5.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape5.setTextureSize(64, 32);
        this.Shape5.mirror = true;
        this.setRotation(this.Shape5, 0.0f, 0.0f, 0.0f);
        this.Shape6 = new GlovePanelRenderer((ModelBase)this, 21, 7, -1.06f, 6.5f, 1.6f, 4.12f, 3, 1.0f, 1, 4);
        this.Shape6.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape6.setTextureSize(64, 32);
        this.Shape6.mirror = true;
        this.setRotation(this.Shape6, 0.0f, 0.0f, 0.0f);
        this.Shape7 = new GlovePanelRenderer((ModelBase)this, 21, 0, -1.0f, 5.0f, -2.4f, 4, 5, 1.0f, 1);
        this.Shape7.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape7.setTextureSize(64, 32);
        this.Shape7.mirror = true;
        this.setRotation(this.Shape7, 0.0f, 0.0f, 0.0f);
        this.Shape8 = new GloveSideRenderer((ModelBase)this, 21, 0, 2.4f, 5.0f, -2.0f, 5);
        this.Shape8.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape8.setTextureSize(64, 32);
        this.Shape8.mirror = true;
        this.setRotation(this.Shape8, 0.0f, 0.0f, 0.0f);
        this.Shape9 = new GlovePanelRenderer((ModelBase)this, 21, 0, -1.0f, 5.0f, 1.4f, 4, 5, 1.0f, 1);
        this.Shape9.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape9.setTextureSize(64, 32);
        this.Shape9.mirror = true;
        this.setRotation(this.Shape9, 0.0f, 0.0f, 0.0f);
        this.Shape10 = new GlovePanelRenderer((ModelBase)this, 0, 0, -1.0f, 9.5f, -2.0f, 4, 1, 4.0f, 4);
        this.Shape10.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape10.setTextureSize(64, 32);
        this.Shape10.mirror = true;
        this.setRotation(this.Shape10, 0.0f, 0.0f, 0.0f);
        this.Shape11 = new GloveSideRenderer((ModelBase)this, 0, 9, -1.7497706f, 8.0f, -2.0f, 0.7497706f, 1.0f, 4.0f);
        this.Shape11.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape11.setTextureSize(64, 32);
        this.Shape11.mirror = true;
        this.setRotation(this.Shape11, 0.0f, 0.0f, 0.0f);
        this.Shape12 = new GloveSideRenderer((ModelBase)this, 21, 7, -1.6f, 6.5f, -2.06f, 1.0f, 3.0f, 4.12f);
        this.Shape12.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape12.setTextureSize(64, 32);
        this.Shape12.mirror = true;
        this.setRotation(this.Shape12, 0.0f, 0.0f, 0.0f);
        this.Shape13 = new GloveSideRenderer((ModelBase)this, 21, 0, -1.4f, 5.0f, -2.0f, 5);
        this.Shape13.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape13.setTextureSize(64, 32);
        this.Shape13.mirror = true;
        this.setRotation(this.Shape13, 0.0f, 0.0f, 0.0f);
        this.Shape14 = new GlovePanelRenderer((ModelBase)this, 0, 0, -1.3f, 4.98f, -2.3f,
                4.6f, 5.3f, 4.6f, 4, 4, 1);
        this.Shape14.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape14.setTextureSize(64, 32);
        this.Shape14.mirror = true;
        this.setRotation(this.Shape14, 0.0f, 0.0f, 0.0f);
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
        this.parts.add(this.Shape11);
        this.parts.add(this.Shape12);
        this.parts.add(this.Shape13);
        this.parts.add(this.Shape14);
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
        this.Shape11.render(f5);
        this.Shape12.render(f5);
        this.Shape13.render(f5);
        this.Shape14.render(f5);
    }

    public void renderLeftGlove(float f5) {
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
        this.Shape11.render(f5);
        this.Shape12.render(f5);
        this.Shape13.render(f5);
        this.Shape14.render(f5);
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
