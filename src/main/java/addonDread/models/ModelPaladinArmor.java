/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.entity.Entity
 */
package addonDread.models;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelPaladinArmor
extends ModelBiped {
    ModelRenderer LspoulderDown;
    ModelRenderer helmV1;
    ModelRenderer hemlv4;
    ModelRenderer helmV2;
    ModelRenderer helmV3;
    ModelRenderer plume1;
    ModelRenderer plume2;
    ModelRenderer plume3;
    ModelRenderer plume4;
    ModelRenderer plume5;
    ModelRenderer plume6;
    ModelRenderer plume7;
    ModelRenderer plume8;
    ModelRenderer plume10;
    ModelRenderer plume9;
    ModelRenderer lspoulderMid;
    ModelRenderer lspoulderTop;
    ModelRenderer lspoulderBase;
    ModelRenderer rspoulderMid;
    ModelRenderer RspoulderTop;
    ModelRenderer RspoulderBottom;
    ModelRenderer rspoulderBase;

    public ModelPaladinArmor(float par1) {
        super(par1, 0.0f, 65, 64);
        this.textureWidth = 65;
        this.textureHeight = 64;
        this.LspoulderDown = new ModelRenderer((ModelBase)this, 40, 46);
        this.LspoulderDown.addBox(4.0f, 2.0f, -2.5f, 3, 1, 5);
        this.LspoulderDown.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.LspoulderDown.setTextureSize(65, 64);
        this.LspoulderDown.mirror = true;
        this.setRotation(this.LspoulderDown, 0.0f, 0.0f, 0.3f);
        this.helmV1 = new ModelRenderer((ModelBase)this, 0, 32);
        this.helmV1.addBox(-3.5f, -7.0f, -4.7f, 1, 6, 1);
        this.helmV1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.helmV1.setTextureSize(65, 64);
        this.helmV1.mirror = true;
        this.setRotation(this.helmV1, 0.0f, 0.0f, 0.0f);
        this.hemlv4 = new ModelRenderer((ModelBase)this, 0, 32);
        this.hemlv4.addBox(2.5f, -7.0f, -4.7f, 1, 6, 1);
        this.hemlv4.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.hemlv4.setTextureSize(65, 64);
        this.hemlv4.mirror = true;
        this.setRotation(this.hemlv4, 0.0f, 0.0f, 0.0f);
        this.helmV2 = new ModelRenderer((ModelBase)this, 0, 32);
        this.helmV2.addBox(-1.5f, -7.0f, -4.7f, 1, 6, 1);
        this.helmV2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.helmV2.setTextureSize(65, 64);
        this.helmV2.mirror = true;
        this.setRotation(this.helmV2, 0.0f, 0.0f, 0.0f);
        this.helmV3 = new ModelRenderer((ModelBase)this, 0, 32);
        this.helmV3.addBox(0.5f, -7.0f, -4.7f, 1, 6, 1);
        this.helmV3.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.helmV3.setTextureSize(65, 64);
        this.helmV3.mirror = true;
        this.setRotation(this.helmV3, 0.0f, 0.0f, 0.0f);
        this.plume1 = new ModelRenderer((ModelBase)this, 0, 41);
        this.plume1.addBox(-0.5f, -9.0f, 0.0f, 1, 1, 1);
        this.plume1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.plume1.setTextureSize(65, 64);
        this.plume1.mirror = true;
        this.setRotation(this.plume1, 0.0f, 0.0f, 0.0f);
        this.plume2 = new ModelRenderer((ModelBase)this, 0, 40);
        this.plume2.addBox(-0.5f, -10.0f, -1.0f, 1, 1, 4);
        this.plume2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.plume2.setTextureSize(65, 64);
        this.plume2.mirror = true;
        this.setRotation(this.plume2, 0.0f, 0.0f, 0.0f);
        this.plume3 = new ModelRenderer((ModelBase)this, 0, 34);
        this.plume3.addBox(-0.5f, -11.0f, -2.0f, 1, 1, 10);
        this.plume3.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.plume3.setTextureSize(65, 64);
        this.plume3.mirror = true;
        this.setRotation(this.plume3, 0.0f, 0.0f, 0.0f);
        this.plume4 = new ModelRenderer((ModelBase)this, 0, 33);
        this.plume4.addBox(-0.5f, -12.0f, -3.0f, 1, 1, 11);
        this.plume4.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.plume4.setTextureSize(65, 64);
        this.plume4.mirror = true;
        this.setRotation(this.plume4, 0.0f, 0.0f, 0.0f);
        this.plume5 = new ModelRenderer((ModelBase)this, 0, 34);
        this.plume5.addBox(-0.5f, -13.0f, -3.0f, 1, 1, 10);
        this.plume5.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.plume5.setTextureSize(65, 64);
        this.plume5.mirror = true;
        this.setRotation(this.plume5, 0.0f, 0.0f, 0.0f);
        this.plume6 = new ModelRenderer((ModelBase)this, 0, 35);
        this.plume6.addBox(-0.5f, -14.0f, -2.0f, 1, 1, 9);
        this.plume6.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.plume6.setTextureSize(65, 64);
        this.plume6.mirror = true;
        this.setRotation(this.plume6, 0.0f, 0.0f, 0.0f);
        this.plume7 = new ModelRenderer((ModelBase)this, 0, 37);
        this.plume7.addBox(-0.5f, -15.0f, -1.0f, 1, 1, 7);
        this.plume7.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.plume7.setTextureSize(65, 64);
        this.plume7.mirror = true;
        this.setRotation(this.plume7, 0.0f, 0.0f, 0.0f);
        this.plume8 = new ModelRenderer((ModelBase)this, 0, 39);
        this.plume8.addBox(-0.5f, -16.0f, 0.0f, 1, 1, 5);
        this.plume8.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.plume8.setTextureSize(65, 64);
        this.plume8.mirror = true;
        this.setRotation(this.plume8, 0.0f, 0.0f, 0.0f);
        this.plume10 = new ModelRenderer((ModelBase)this, 0, 41);
        this.plume10.addBox(-0.5f, -10.0f, 6.0f, 1, 1, 3);
        this.plume10.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.plume10.setTextureSize(65, 64);
        this.plume10.mirror = true;
        this.setRotation(this.plume10, 0.0f, 0.0f, 0.0f);
        this.plume9 = new ModelRenderer((ModelBase)this, 0, 42);
        this.plume9.addBox(-0.5f, -9.0f, 7.0f, 1, 1, 2);
        this.plume9.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.plume9.setTextureSize(65, 64);
        this.plume9.mirror = true;
        this.setRotation(this.plume9, 0.0f, 0.0f, 0.0f);
        this.lspoulderMid = new ModelRenderer((ModelBase)this, 36, 32);
        this.lspoulderMid.addBox(1.0f, -3.0f, -3.0f, 4, 8, 6);
        this.lspoulderMid.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.lspoulderMid.setTextureSize(65, 64);
        this.lspoulderMid.mirror = true;
        this.setRotation(this.lspoulderMid, 0.0f, 0.0f, -0.3f);
        this.lspoulderTop = new ModelRenderer((ModelBase)this, 42, 52);
        this.lspoulderTop.addBox(0.0f, -5.0f, -2.5f, 2, 3, 5);
        this.lspoulderTop.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.lspoulderTop.setTextureSize(65, 64);
        this.lspoulderTop.mirror = true;
        this.setRotation(this.lspoulderTop, 0.0f, 0.0f, 0.0f);
        this.lspoulderBase = new ModelRenderer((ModelBase)this, 26, 52);
        this.lspoulderBase.addBox(0.0f, -3.0f, -2.5f, 3, 7, 5);
        this.lspoulderBase.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.lspoulderBase.setTextureSize(65, 64);
        this.lspoulderBase.mirror = true;
        this.setRotation(this.lspoulderBase, 0.0f, 0.0f, 0.0f);
        this.rspoulderMid = new ModelRenderer((ModelBase)this, 36, 32);
        this.rspoulderMid.addBox(1.0f, -3.0f, -3.0f, 4, 8, 6);
        this.rspoulderMid.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.rspoulderMid.setTextureSize(65, 64);
        this.rspoulderMid.mirror = true;
        this.setRotation(this.rspoulderMid, 0.0f, -3.2f, 0.3f);
        this.RspoulderTop = new ModelRenderer((ModelBase)this, 42, 52);
        this.RspoulderTop.addBox(-2.0f, -5.0f, -2.5f, 2, 3, 5);
        this.RspoulderTop.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RspoulderTop.setTextureSize(65, 64);
        this.RspoulderTop.mirror = true;
        this.setRotation(this.RspoulderTop, 0.0f, 0.0f, 0.0f);
        this.RspoulderBottom = new ModelRenderer((ModelBase)this, 40, 46);
        this.RspoulderBottom.addBox(-7.0f, 2.0f, -2.5f, 3, 1, 5);
        this.RspoulderBottom.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RspoulderBottom.setTextureSize(65, 64);
        this.RspoulderBottom.mirror = true;
        this.setRotation(this.RspoulderBottom, 0.0f, 0.0f, -0.3f);
        this.rspoulderBase = new ModelRenderer((ModelBase)this, 26, 52);
        this.rspoulderBase.addBox(-3.0f, -3.0f, -2.5f, 3, 7, 5);
        this.rspoulderBase.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.rspoulderBase.setTextureSize(65, 64);
        this.rspoulderBase.mirror = true;
        this.setRotation(this.rspoulderBase, 0.0f, 0.0f, 0.0f);
        this.bipedHeadwear.addChild(this.helmV1);
        this.bipedHeadwear.addChild(this.helmV2);
        this.bipedHeadwear.addChild(this.helmV3);
        this.bipedHeadwear.addChild(this.hemlv4);
        this.bipedHead.addChild(this.plume1);
        this.bipedHead.addChild(this.plume2);
        this.bipedHead.addChild(this.plume3);
        this.bipedHead.addChild(this.plume4);
        this.bipedHead.addChild(this.plume5);
        this.bipedHead.addChild(this.plume6);
        this.bipedHead.addChild(this.plume7);
        this.bipedHead.addChild(this.plume8);
        this.bipedHead.addChild(this.plume9);
        this.bipedHead.addChild(this.plume10);
        this.bipedLeftArm.addChild(this.lspoulderBase);
        this.bipedLeftArm.addChild(this.lspoulderMid);
        this.bipedLeftArm.addChild(this.lspoulderTop);
        this.bipedLeftArm.addChild(this.LspoulderDown);
        this.bipedRightArm.addChild(this.rspoulderBase);
        this.bipedRightArm.addChild(this.rspoulderMid);
        this.bipedRightArm.addChild(this.RspoulderTop);
        this.bipedRightArm.addChild(this.RspoulderBottom);
    }

    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        super.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }
}


