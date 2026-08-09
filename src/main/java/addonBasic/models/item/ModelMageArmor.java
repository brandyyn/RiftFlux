/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.entity.Entity
 */
package addonBasic.models.item;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelMageArmor
extends ModelBiped {
    boolean mageChest = false;
    boolean mageArms = false;
    boolean mageFeet = false;
    boolean magehead = false;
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
    ModelRenderer Shape11;
    ModelRenderer Shape12;
    ModelRenderer Shape13;
    ModelRenderer Shape14;
    ModelRenderer Shape15;
    ModelRenderer Shape16;
    ModelRenderer Shape17;
    ModelRenderer Shape18;
    ModelRenderer Shape19;
    ModelRenderer Shape20;
    ModelRenderer Shape21;
    ModelRenderer Shape22;
    ModelRenderer head;
    ModelRenderer body;
    ModelRenderer rightarm;
    ModelRenderer leftarm;
    ModelRenderer rightleg;
    ModelRenderer leftleg;

    public ModelMageArmor(float par1) {
        super(par1, 0.0f, 65, 64);
        this.textureWidth = 65;
        this.textureHeight = 64;
        this.Shape1 = new ModelRenderer((ModelBase)this, 0, 51);
        this.Shape1.addBox(-2.0f, -8.0f, -6.0f, 4, 1, 12, par1);
        this.Shape1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape1.setTextureSize(65, 64);
        this.Shape1.mirror = true;
        this.setRotation(this.Shape1, 0.0f, 0.0f, 0.0f);
        this.Shape2 = new ModelRenderer((ModelBase)this, 0, 59);
        this.Shape2.addBox(-6.0f, -8.0f, -2.0f, 12, 1, 4, par1);
        this.Shape2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape2.setTextureSize(65, 64);
        this.Shape2.mirror = true;
        this.setRotation(this.Shape2, 0.0f, 0.0f, 0.0f);
        this.Shape3 = new ModelRenderer((ModelBase)this, 0, 62);
        this.Shape3.addBox(-4.0f, -8.0f, -5.0f, 8, 1, 1, par1);
        this.Shape3.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape3.setTextureSize(65, 64);
        this.Shape3.mirror = true;
        this.setRotation(this.Shape3, 0.0f, 0.0f, 0.0f);
        this.Shape4 = new ModelRenderer((ModelBase)this, 0, 55);
        this.Shape4.addBox(4.0f, -8.0f, -4.0f, 1, 1, 8, par1);
        this.Shape4.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape4.setTextureSize(65, 64);
        this.Shape4.mirror = true;
        this.setRotation(this.Shape4, 0.0f, 0.0f, 0.0f);
        this.Shape5 = new ModelRenderer((ModelBase)this, 0, 55);
        this.Shape5.addBox(-5.0f, -8.0f, -4.0f, 1, 1, 8, par1);
        this.Shape5.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape5.setTextureSize(65, 64);
        this.Shape5.mirror = true;
        this.setRotation(this.Shape5, 0.0f, 0.0f, 0.0f);
        this.Shape6 = new ModelRenderer((ModelBase)this, 0, 62);
        this.Shape6.addBox(-4.0f, -8.0f, 4.0f, 8, 1, 1, par1);
        this.Shape6.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape6.setTextureSize(65, 64);
        this.Shape6.mirror = true;
        this.setRotation(this.Shape6, 0.0f, 0.0f, 0.0f);
        this.Shape7 = new ModelRenderer((ModelBase)this, 0, 56);
        this.Shape7.addBox(-3.5f, -9.0f, -3.5f, 7, 1, 7);
        this.Shape7.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape7.setTextureSize(65, 64);
        this.Shape7.mirror = true;
        this.setRotation(this.Shape7, 0.0f, 0.0f, 0.0f);
        this.Shape8 = new ModelRenderer((ModelBase)this, 0, 56);
        this.Shape8.addBox(-3.0f, -11.0f, -3.0f, 6, 2, 6);
        this.Shape8.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape8.setTextureSize(65, 64);
        this.Shape8.mirror = true;
        this.setRotation(this.Shape8, 0.0f, 0.0f, 0.0f);
        this.Shape9 = new ModelRenderer((ModelBase)this, 0, 57);
        this.Shape9.addBox(-2.5f, -13.0f, -2.5f, 5, 2, 5);
        this.Shape9.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape9.setTextureSize(65, 64);
        this.Shape9.mirror = true;
        this.setRotation(this.Shape9, 0.0f, 0.0f, 0.0f);
        this.Shape10 = new ModelRenderer((ModelBase)this, 0, 58);
        this.Shape10.addBox(-1.5f, -14.0f, -2.0f, 4, 1, 4);
        this.Shape10.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape10.setTextureSize(65, 64);
        this.Shape10.mirror = true;
        this.setRotation(this.Shape10, 0.0f, 0.0f, 0.0f);
        this.Shape11 = new ModelRenderer((ModelBase)this, 0, 58);
        this.Shape11.addBox(-2.0f, -15.0f, -1.5f, 4, 1, 3);
        this.Shape11.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape11.setTextureSize(65, 64);
        this.Shape11.mirror = true;
        this.setRotation(this.Shape11, 0.0f, 0.0f, 0.0f);
        this.Shape12 = new ModelRenderer((ModelBase)this, 0, 58);
        this.Shape12.addBox(-3.0f, -16.0f, -1.0f, 4, 1, 2);
        this.Shape12.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape12.setTextureSize(65, 64);
        this.Shape12.mirror = true;
        this.setRotation(this.Shape12, 0.0f, 0.0f, 0.0f);
        this.Shape13 = new ModelRenderer((ModelBase)this, 0, 55);
        this.Shape13.addBox(-2.0f, -17.0f, -0.5f, 2, 1, 1);
        this.Shape13.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape13.setTextureSize(65, 64);
        this.Shape13.mirror = true;
        this.setRotation(this.Shape13, 0.0f, 0.0f, 0.0f);
        this.Shape14 = new ModelRenderer((ModelBase)this, 0, 39);
        this.Shape14.addBox(-1.0f, -1.0f, -2.5f, 5, 2, 5, par1);
        this.Shape14.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape14.setTextureSize(65, 64);
        this.Shape14.mirror = true;
        this.setRotation(this.Shape14, 0.0f, 0.0f, 0.296706f);
        this.Shape15 = new ModelRenderer((ModelBase)this, 0, 39);
        this.Shape15.addBox(-4.0f, -1.0f, -2.5f, 5, 2, 5, par1);
        this.Shape15.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape15.setTextureSize(65, 64);
        this.Shape15.mirror = true;
        this.setRotation(this.Shape15, 0.0f, 0.0f, -0.296706f);
        this.Shape16 = new ModelRenderer((ModelBase)this, 47, 50);
        this.Shape16.addBox(-4.0f, 9.0f, -2.0f, 8, 13, 1);
        this.Shape16.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape16.setTextureSize(65, 64);
        this.Shape16.mirror = true;
        this.setRotation(this.Shape16, 0.3316126f, 0.0f, 0.0f);
        this.Shape17 = new ModelRenderer((ModelBase)this, 20, 43);
        this.Shape17.addBox(-2.0f, 10.0f, -3.0f, 4, 2, 1, par1 / 2.0f);
        this.Shape17.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape17.setTextureSize(65, 64);
        this.Shape17.mirror = true;
        this.setRotation(this.Shape17, 0.0f, 0.0f, 0.0f);
        this.Shape18 = new ModelRenderer((ModelBase)this, 20, 40);
        this.Shape18.addBox(-1.5f, 9.5f, -4.0f, 3, 2, 1, par1 / 2.0f);
        this.Shape18.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape18.setTextureSize(65, 64);
        this.Shape18.mirror = true;
        this.setRotation(this.Shape18, 0.0f, 0.0f, 0.0f);
        this.Shape19 = new ModelRenderer((ModelBase)this, 20, 38);
        this.Shape19.addBox(-0.5f, 9.0f, -5.0f, 1, 1, 1, par1 / 2.0f);
        this.Shape19.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape19.setTextureSize(65, 64);
        this.Shape19.mirror = true;
        this.setRotation(this.Shape19, 0.0f, 0.0f, 0.0f);
        this.Shape20 = new ModelRenderer((ModelBase)this, 20, 43);
        this.Shape20.addBox(-2.0f, 10.0f, -3.0f, 4, 2, 1, par1 / 2.0f);
        this.Shape20.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape20.setTextureSize(65, 64);
        this.Shape20.mirror = true;
        this.setRotation(this.Shape20, 0.0f, 0.0f, 0.0f);
        this.Shape21 = new ModelRenderer((ModelBase)this, 20, 40);
        this.Shape21.addBox(-1.0f, 9.5f, -4.0f, 3, 2, 1, par1 / 2.0f);
        this.Shape21.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape21.setTextureSize(65, 64);
        this.Shape21.mirror = true;
        this.setRotation(this.Shape21, 0.0f, 0.0f, 0.0f);
        this.Shape22 = new ModelRenderer((ModelBase)this, 20, 38);
        this.Shape22.addBox(0.0f, 9.0f, -5.0f, 1, 1, 1, par1 / 2.0f);
        this.Shape22.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape22.setTextureSize(65, 64);
        this.Shape22.mirror = true;
        this.setRotation(this.Shape22, 0.0f, 0.0f, 0.0f);
        this.bipedRightLeg.addChild(this.Shape22);
        this.bipedRightLeg.addChild(this.Shape21);
        this.bipedRightLeg.addChild(this.Shape20);
        this.bipedLeftLeg.addChild(this.Shape19);
        this.bipedLeftLeg.addChild(this.Shape18);
        this.bipedLeftLeg.addChild(this.Shape17);
        this.bipedBody.addChild(this.Shape16);
        this.bipedLeftArm.addChild(this.Shape14);
        this.bipedRightArm.addChild(this.Shape15);
        this.bipedHead.addChild(this.Shape13);
        this.bipedHead.addChild(this.Shape12);
        this.bipedHead.addChild(this.Shape11);
        this.bipedHead.addChild(this.Shape10);
        this.bipedHead.addChild(this.Shape9);
        this.bipedHead.addChild(this.Shape8);
        this.bipedHead.addChild(this.Shape7);
        this.bipedHead.addChild(this.Shape6);
        this.bipedHead.addChild(this.Shape5);
        this.bipedHead.addChild(this.Shape4);
        this.bipedHead.addChild(this.Shape3);
        this.bipedHead.addChild(this.Shape2);
        this.bipedHead.addChild(this.Shape1);
    }

    @Deprecated
    public ModelMageArmor(float par1, float par2, int par3, int par4) {
        this(par1);
    }

    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void showMageArms(boolean show) {
        this.Shape14.showModel = this.Shape15.showModel = show;
    }

    public void showMageChest(boolean show) {
        this.Shape16.showModel = show;
    }

    public void showMageFeet(boolean show) {
        this.Shape19.showModel = this.Shape18.showModel = show;
        this.Shape20.showModel = this.Shape18.showModel;
        this.Shape21.showModel = this.Shape18.showModel;
        this.Shape22.showModel = this.Shape18.showModel;
    }

    public void showMageHat(boolean show) {
        this.Shape12.showModel = this.Shape13.showModel = show;
        this.Shape11.showModel = this.Shape13.showModel;
        this.Shape10.showModel = this.Shape13.showModel;
        this.Shape9.showModel = this.Shape13.showModel;
        this.Shape8.showModel = this.Shape13.showModel;
        this.Shape7.showModel = this.Shape13.showModel;
        this.Shape6.showModel = this.Shape13.showModel;
        this.Shape5.showModel = this.Shape13.showModel;
        this.Shape4.showModel = this.Shape13.showModel;
        this.Shape3.showModel = this.Shape13.showModel;
        this.Shape2.showModel = this.Shape13.showModel;
        this.Shape1.showModel = this.Shape13.showModel;
    }
}
