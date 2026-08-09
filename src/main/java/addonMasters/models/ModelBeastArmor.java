/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.model.ModelRenderer
 */
package addonMasters.models;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;

public class ModelBeastArmor
extends ModelBiped {
    ModelRenderer SpaulderL;
    ModelRenderer SpaulderR;
    ModelRenderer Horn1;
    ModelRenderer Horn2;
    ModelRenderer Horn3;
    ModelRenderer Horn4;

    public ModelBeastArmor(float par1) {
        super(par1, 0.0f, 65, 64);
        this.textureWidth = 65;
        this.textureHeight = 64;
        this.SpaulderL = new ModelRenderer((ModelBase)this, 0, 38);
        this.SpaulderL.addBox(0.0f, -3.0f, -2.5f, 5, 3, 5, par1);
        this.SpaulderL.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.SpaulderL.setTextureSize(65, 64);
        this.SpaulderL.mirror = true;
        this.setRotation(this.SpaulderL, 0.0f, 0.0f, 0.1745329f);
        this.SpaulderR = new ModelRenderer((ModelBase)this, 0, 46);
        this.SpaulderR.addBox(-5.0f, -3.0f, -2.5f, 5, 3, 5, par1);
        this.SpaulderR.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.SpaulderR.setTextureSize(65, 64);
        this.SpaulderR.mirror = true;
        this.setRotation(this.SpaulderR, 0.0f, 0.0f, -0.1745329f);
        this.Horn1 = new ModelRenderer((ModelBase)this, 0, 34);
        this.Horn1.addBox(4.0f, -7.0f, 1.0f, 1, 2, 2, par1 / 2.0f);
        this.Horn1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Horn1.setTextureSize(65, 64);
        this.Horn1.mirror = true;
        this.setRotation(this.Horn1, 0.0f, 0.0f, 0.0f);
        this.Horn2 = new ModelRenderer((ModelBase)this, 0, 32);
        this.Horn2.addBox(1.0f, -7.0f, 4.0f, 3, 1, 1, par1 / 2.0f);
        this.Horn2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Horn2.setTextureSize(65, 64);
        this.Horn2.mirror = true;
        this.setRotation(this.Horn2, 0.0f, 0.7853982f, 0.1745329f);
        this.Horn3 = new ModelRenderer((ModelBase)this, 0, 34);
        this.Horn3.addBox(-5.0f, -7.0f, 1.0f, 1, 2, 2, par1 / 2.0f);
        this.Horn3.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Horn3.setTextureSize(65, 64);
        this.Horn3.mirror = true;
        this.setRotation(this.Horn3, 0.0f, 0.0f, 0.0f);
        this.Horn4 = new ModelRenderer((ModelBase)this, 0, 32);
        this.Horn4.addBox(-4.0f, -7.0f, 4.0f, 3, 1, 1, par1 / 2.0f);
        this.Horn4.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Horn4.setTextureSize(65, 64);
        this.Horn4.mirror = true;
        this.setRotation(this.Horn4, 0.0f, -0.7853982f, -0.1745329f);
        this.bipedHead.addChild(this.Horn1);
        this.bipedHead.addChild(this.Horn2);
        this.bipedHead.addChild(this.Horn3);
        this.bipedHead.addChild(this.Horn4);
        this.bipedLeftArm.addChild(this.SpaulderL);
        this.bipedRightArm.addChild(this.SpaulderR);
    }

    @Deprecated
    public ModelBeastArmor(float par1, float par2, int par3, int par4) {
        this(par1);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void showBeastHelmet(boolean show) {
        this.Horn3.showModel = this.Horn4.showModel = show;
        this.Horn2.showModel = this.Horn4.showModel;
        this.Horn1.showModel = this.Horn4.showModel;
    }

    public void showBeastSpaulders(boolean show) {
        this.SpaulderL.showModel = this.SpaulderR.showModel = show;
    }
}

