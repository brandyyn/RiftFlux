/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.entity.Entity
 *  org.lwjgl.opengl.GL11
 */
package diversity.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import diversity.entity.EntityGlobalVillager;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

@SideOnly(value=Side.CLIENT)
public abstract class ModelGlobalVillager
extends ModelBiped {
    public ModelRenderer bipedVillagerArms;
    public ModelRenderer bipedVillagerNose;

    public ModelGlobalVillager(float p_i1163_1_) {
        this(p_i1163_1_, 0.0f, 64, 64);
    }

    public ModelGlobalVillager(float p_i1164_1_, float p_i1164_2_, int p_i1164_3_, int p_i1164_4_) {
        super(p_i1164_1_, p_i1164_2_, p_i1164_3_, p_i1164_4_);
        this.bipedHead = new ModelRenderer((ModelBase)this).setTextureSize(p_i1164_3_, p_i1164_4_);
        this.bipedHead.setRotationPoint(0.0f, 0.0f + p_i1164_2_, 0.0f);
        this.bipedHead.setTextureOffset(0, 0).addBox(-4.0f, -10.0f, -4.0f, 8, 10, 8, p_i1164_1_);
        this.bipedVillagerNose = new ModelRenderer((ModelBase)this).setTextureSize(p_i1164_3_, p_i1164_4_);
        this.bipedVillagerNose.setRotationPoint(0.0f, p_i1164_2_ - 2.0f, 0.0f);
        this.bipedVillagerNose.setTextureOffset(24, 0).addBox(-1.0f, -1.0f, -6.0f, 2, 4, 2, p_i1164_1_);
        this.bipedHead.addChild(this.bipedVillagerNose);
        this.bipedBody = new ModelRenderer((ModelBase)this).setTextureSize(p_i1164_3_, p_i1164_4_);
        this.bipedBody.setRotationPoint(0.0f, 0.0f + p_i1164_2_, 0.0f);
        this.bipedBody.setTextureOffset(16, 20).addBox(-4.0f, 0.0f, -3.0f, 8, 12, 6, p_i1164_1_);
        this.bipedBody.setTextureOffset(0, 38).addBox(-4.0f, 0.0f, -3.0f, 8, 18, 6, p_i1164_1_ + 0.5f);
        this.bipedVillagerArms = new ModelRenderer((ModelBase)this).setTextureSize(p_i1164_3_, p_i1164_4_);
        this.bipedVillagerArms.setRotationPoint(0.0f, 0.0f + p_i1164_2_ + 2.0f, 0.0f);
        this.bipedVillagerArms.setTextureOffset(44, 22).addBox(-8.0f, -2.0f, -2.0f, 4, 8, 4, p_i1164_1_);
        this.bipedVillagerArms.setTextureOffset(44, 22).addBox(4.0f, -2.0f, -2.0f, 4, 8, 4, p_i1164_1_);
        this.bipedVillagerArms.setTextureOffset(40, 38).addBox(-4.0f, 2.0f, -2.0f, 8, 4, 4, p_i1164_1_);
        this.bipedRightLeg = new ModelRenderer((ModelBase)this, 0, 22).setTextureSize(p_i1164_3_, p_i1164_4_);
        this.bipedRightLeg.setRotationPoint(-2.0f, 12.0f + p_i1164_2_, 0.0f);
        this.bipedRightLeg.addBox(-2.0f, 0.0f, -2.0f, 4, 12, 4, p_i1164_1_);
        this.bipedLeftLeg = new ModelRenderer((ModelBase)this, 0, 22).setTextureSize(p_i1164_3_, p_i1164_4_);
        this.bipedLeftLeg.mirror = true;
        this.bipedLeftLeg.setRotationPoint(2.0f, 12.0f + p_i1164_2_, 0.0f);
        this.bipedLeftLeg.addBox(-2.0f, 0.0f, -2.0f, 4, 12, 4, p_i1164_1_);
        this.bipedRightArm = new ModelRenderer((ModelBase)this).setTextureSize(p_i1164_3_, p_i1164_4_);
        this.bipedRightArm.setRotationPoint(-5.0f, 2.0f + p_i1164_2_, 0.0f);
        this.bipedRightArm.setTextureOffset(44, 22).addBox(-3.0f, -2.0f, -2.0f, 4, 12, 4, p_i1164_1_);
        this.bipedLeftArm = new ModelRenderer((ModelBase)this).setTextureSize(p_i1164_3_, p_i1164_4_);
        this.bipedLeftArm.mirror = true;
        this.bipedLeftArm.setRotationPoint(5.0f, 2.0f + p_i1164_2_, 0.0f);
        this.bipedLeftArm.setTextureOffset(44, 22).addBox(-1.0f, -2.0f, -2.0f, 4, 12, 4, p_i1164_1_);
    }

    public void render(Entity p_78088_1_, float p_78088_2_, float p_78088_3_, float p_78088_4_, float p_78088_5_, float p_78088_6_, float p_78088_7_) {
        this.setRotationAngles(p_78088_2_, p_78088_3_, p_78088_4_, p_78088_5_, p_78088_6_, p_78088_7_, p_78088_1_);
        if (this.isChild) {
            GL11.glPushMatrix();
            GL11.glScalef((float)1.3f, (float)1.3f, (float)1.3f);
            this.bipedHead.render(p_78088_7_);
            GL11.glPopMatrix();
        } else {
            this.bipedHead.render(p_78088_7_);
        }
        this.bipedBody.render(p_78088_7_);
        if (p_78088_1_ instanceof EntityGlobalVillager && ((EntityGlobalVillager)p_78088_1_).canDefend() && !((EntityGlobalVillager)p_78088_1_).isChild()) {
            this.bipedRightArm.render(p_78088_7_);
            this.bipedLeftArm.render(p_78088_7_);
        } else {
            this.bipedVillagerArms.render(p_78088_7_);
        }
        this.bipedRightLeg.render(p_78088_7_);
        this.bipedLeftLeg.render(p_78088_7_);
    }

    public void setRotationAngles(float p_78087_1_, float p_78087_2_, float p_78087_3_, float p_78087_4_, float p_78087_5_, float p_78087_6_, Entity p_78087_7_) {
        super.setRotationAngles(p_78087_1_, p_78087_2_, p_78087_3_, p_78087_4_, p_78087_5_, p_78087_6_, p_78087_7_);
        this.bipedVillagerArms.rotationPointY = 3.0f;
        this.bipedVillagerArms.rotationPointZ = -1.0f;
        this.bipedVillagerArms.rotateAngleX = -0.75f;
    }
}

