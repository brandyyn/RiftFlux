/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.MathHelper
 *  org.lwjgl.opengl.GL11
 */
package addonBasic.models.item;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;
import rpgInventory.models.MainShield;

public class ModelMageBook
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
    float f = 0.0f;
    float c = 0.0f;

    public ModelMageBook() {
        this.textureWidth = 64;
        this.textureHeight = 32;
        this.Shape1 = new ModelRenderer((ModelBase)this, 0, 0);
        this.Shape1.addBox(4.0f, 2.0f, -3.0f, 1, 3, 6);
        this.Shape1.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape1.setTextureSize(64, 32);
        this.Shape1.mirror = true;
        this.setRotation(this.Shape1, 0.0f, 0.0f, 0.0f);
        this.Shape2 = new ModelRenderer((ModelBase)this, 0, 0);
        this.Shape2.addBox(3.5f, -1.0f, -2.5f, 1, 3, 5);
        this.Shape2.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape2.setTextureSize(64, 32);
        this.Shape2.mirror = true;
        this.setRotation(this.Shape2, 0.0f, 0.0f, 0.0f);
        this.Shape3 = new ModelRenderer((ModelBase)this, 0, 0);
        this.Shape3.addBox(3.2f, 6.0f, -2.0f, 1, 3, 4);
        this.Shape3.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape3.setTextureSize(64, 32);
        this.Shape3.mirror = true;
        this.setRotation(this.Shape3, 0.0f, 0.0f, 0.0f);
        this.Shape4 = new ModelRenderer((ModelBase)this, 0, 0);
        this.Shape4.addBox(-1.5f, -1.0f, 2.5f, 5, 3, 1);
        this.Shape4.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape4.setTextureSize(64, 32);
        this.Shape4.mirror = true;
        this.setRotation(this.Shape4, 0.0f, 0.0f, 0.0f);
        this.Shape5 = new ModelRenderer((ModelBase)this, 0, 0);
        this.Shape5.addBox(-2.0f, 2.0f, -4.0f, 6, 3, 1);
        this.Shape5.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape5.setTextureSize(64, 32);
        this.Shape5.mirror = true;
        this.setRotation(this.Shape5, 0.0f, 0.0f, 0.0f);
        this.Shape6 = new ModelRenderer((ModelBase)this, 0, 0);
        this.Shape6.addBox(-1.0f, 6.0f, -3.2f, 4, 3, 1);
        this.Shape6.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape6.setTextureSize(64, 32);
        this.Shape6.mirror = true;
        this.setRotation(this.Shape6, 0.0f, 0.0f, 0.0f);
        this.Shape7 = new ModelRenderer((ModelBase)this, 0, 0);
        this.Shape7.addBox(-1.0f, 6.0f, 2.2f, 4, 3, 1);
        this.Shape7.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape7.setTextureSize(64, 32);
        this.Shape7.mirror = true;
        this.setRotation(this.Shape7, 0.0f, 0.0f, 0.0f);
        this.Shape8 = new ModelRenderer((ModelBase)this, 0, 0);
        this.Shape8.addBox(-2.0f, 2.0f, 3.0f, 6, 3, 1);
        this.Shape8.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape8.setTextureSize(64, 32);
        this.Shape8.mirror = true;
        this.setRotation(this.Shape8, 0.0f, 0.0f, 0.0f);
        this.Shape9 = new ModelRenderer((ModelBase)this, 0, 0);
        this.Shape9.addBox(-1.5f, -1.0f, -3.5f, 5, 3, 1);
        this.Shape9.setRotationPoint(5.0f, 2.0f, 0.0f);
        this.Shape9.setTextureSize(64, 32);
        this.Shape9.mirror = true;
        this.setRotation(this.Shape9, 0.0f, 0.0f, 0.0f);
        this.parts.add(this.Shape1);
        this.parts.add(this.Shape2);
        this.parts.add(this.Shape3);
        this.parts.add(this.Shape4);
        this.parts.add(this.Shape5);
        this.parts.add(this.Shape6);
        this.parts.add(this.Shape7);
        this.parts.add(this.Shape8);
        this.parts.add(this.Shape9);
    }

    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5);
        this.Shape1.render(f5);
    }

    @Override
    public void renderShield(float f5) {
        GL11.glEnable((int)3042);
        GL11.glDisable((int)2896);
        GL11.glEnable((int)3553);
        GL11.glEnable((int)3008);
        GL11.glBlendFunc((int)1, (int)771);
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)0.5f);
        this.renderAnimatedParts(f5);
    }

    @Override
    public void renderItemModel(float f5) {
        // ItemRenderer uses this hook for inventory, hotbar, entity, and
        // held-item passes.  Keep the same alpha/blend setup as the player
        // shield render so the aura/guard remain translucent in every view.
        this.renderShield(f5);
    }

    private void renderAnimatedParts(float f5) {
        this.Shape1.render(f5);
        this.Shape2.render(f5);
        this.Shape3.render(f5);
        this.Shape4.render(f5);
        this.Shape5.render(f5);
        this.Shape6.render(f5);
        this.Shape7.render(f5);
        this.Shape8.render(f5);
        this.Shape9.render(f5);
        if ((double)this.f == 0.1) {
            this.f = -0.1f;
        }
        this.f = (float)((double)this.f + 0.001);
        this.Shape1.offsetY = MathHelper.sin((float)(this.f * 6.0f)) * 0.3f;
        this.Shape2.offsetY = -MathHelper.sin((float)(this.f * 3.0f)) * 0.3f;
        this.Shape3.offsetY = MathHelper.sin((float)this.f) * 0.1f;
        this.Shape4.offsetY = -MathHelper.sin((float)(this.f * 2.0f)) * 0.4f;
        this.Shape5.offsetY = MathHelper.sin((float)(this.f * 3.0f)) * 0.2f;
        this.Shape6.offsetY = -MathHelper.sin((float)this.f) * 0.1f;
        this.Shape7.offsetY = MathHelper.sin((float)(this.f * 5.0f)) * 0.3f;
        this.Shape8.offsetY = -MathHelper.sin((float)(this.f * 7.0f)) * 0.2f;
        this.Shape9.offsetY = MathHelper.sin((float)(this.f * 4.0f)) * 0.4f;
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, null);
    }
}
