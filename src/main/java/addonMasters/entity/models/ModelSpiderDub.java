/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.MathHelper
 *  org.lwjgl.opengl.GL11
 */
package addonMasters.entity.models;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

@SideOnly(value=Side.CLIENT)
public class ModelSpiderDub
extends ModelBase {
    public ModelRenderer spiderHead;
    public ModelRenderer spiderNeck;
    public ModelRenderer spiderBody;
    public ModelRenderer spiderLeg1;
    public ModelRenderer spiderLeg2;
    public ModelRenderer spiderLeg3;
    public ModelRenderer spiderLeg4;
    public ModelRenderer spiderLeg5;
    public ModelRenderer spiderLeg6;
    public ModelRenderer spiderLeg7;
    public ModelRenderer spiderLeg8;
    private static final String __OBFID = "CL_00000860";

    public ModelSpiderDub() {
        float f = 0.0f;
        int b0 = 15;
        this.spiderHead = new ModelRenderer((ModelBase)this, 32, 4);
        this.spiderHead.addBox(-4.0f, -4.0f, -8.0f, 8, 8, 8, f);
        this.spiderHead.setRotationPoint(0.0f, (float)b0, -3.0f);
        this.spiderNeck = new ModelRenderer((ModelBase)this, 0, 0);
        this.spiderNeck.addBox(-3.0f, -3.0f, -3.0f, 6, 6, 6, f);
        this.spiderNeck.setRotationPoint(0.0f, (float)b0, 0.0f);
        this.spiderBody = new ModelRenderer((ModelBase)this, 0, 12);
        this.spiderBody.addBox(-5.0f, -4.0f, -6.0f, 10, 8, 12, f);
        this.spiderBody.setRotationPoint(0.0f, (float)b0, 9.0f);
        this.spiderLeg1 = new ModelRenderer((ModelBase)this, 18, 0);
        this.spiderLeg1.addBox(-15.0f, -1.0f, -1.0f, 16, 2, 2, f);
        this.spiderLeg1.setRotationPoint(-4.0f, (float)b0, 2.0f);
        this.spiderLeg2 = new ModelRenderer((ModelBase)this, 18, 0);
        this.spiderLeg2.addBox(-1.0f, -1.0f, -1.0f, 16, 2, 2, f);
        this.spiderLeg2.setRotationPoint(4.0f, (float)b0, 2.0f);
        this.spiderLeg3 = new ModelRenderer((ModelBase)this, 18, 0);
        this.spiderLeg3.addBox(-15.0f, -1.0f, -1.0f, 16, 2, 2, f);
        this.spiderLeg3.setRotationPoint(-4.0f, (float)b0, 1.0f);
        this.spiderLeg4 = new ModelRenderer((ModelBase)this, 18, 0);
        this.spiderLeg4.addBox(-1.0f, -1.0f, -1.0f, 16, 2, 2, f);
        this.spiderLeg4.setRotationPoint(4.0f, (float)b0, 1.0f);
        this.spiderLeg5 = new ModelRenderer((ModelBase)this, 18, 0);
        this.spiderLeg5.addBox(-15.0f, -1.0f, -1.0f, 16, 2, 2, f);
        this.spiderLeg5.setRotationPoint(-4.0f, (float)b0, 0.0f);
        this.spiderLeg6 = new ModelRenderer((ModelBase)this, 18, 0);
        this.spiderLeg6.addBox(-1.0f, -1.0f, -1.0f, 16, 2, 2, f);
        this.spiderLeg6.setRotationPoint(4.0f, (float)b0, 0.0f);
        this.spiderLeg7 = new ModelRenderer((ModelBase)this, 18, 0);
        this.spiderLeg7.addBox(-15.0f, -1.0f, -1.0f, 16, 2, 2, f);
        this.spiderLeg7.setRotationPoint(-4.0f, (float)b0, -1.0f);
        this.spiderLeg8 = new ModelRenderer((ModelBase)this, 18, 0);
        this.spiderLeg8.addBox(-1.0f, -1.0f, -1.0f, 16, 2, 2, f);
        this.spiderLeg8.setRotationPoint(4.0f, (float)b0, -1.0f);
    }

    public void render(Entity par1Entity, float par2, float par3, float par4, float par5, float par6, float par7) {
        this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1Entity);
        if (this.isChild) {
            float f6 = 2.0f;
            GL11.glPushMatrix();
            GL11.glTranslatef((float)0.0f, (float)(5.0f * par7), (float)(2.0f * par7));
            this.spiderHead.render(par7);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glScalef((float)(1.0f / f6), (float)(1.0f / f6), (float)(1.0f / f6));
            GL11.glTranslatef((float)0.0f, (float)(24.0f * par7), (float)0.0f);
            this.spiderNeck.render(par7);
            this.spiderBody.render(par7);
            this.spiderLeg1.render(par7);
            this.spiderLeg2.render(par7);
            this.spiderLeg3.render(par7);
            this.spiderLeg4.render(par7);
            this.spiderLeg5.render(par7);
            this.spiderLeg6.render(par7);
            this.spiderLeg7.render(par7);
            this.spiderLeg8.render(par7);
            GL11.glPopMatrix();
        } else {
            this.spiderHead.render(par7);
            this.spiderNeck.render(par7);
            this.spiderBody.render(par7);
            this.spiderLeg1.render(par7);
            this.spiderLeg2.render(par7);
            this.spiderLeg3.render(par7);
            this.spiderLeg4.render(par7);
            this.spiderLeg5.render(par7);
            this.spiderLeg6.render(par7);
            this.spiderLeg7.render(par7);
            this.spiderLeg8.render(par7);
        }
    }

    public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7Entity) {
        this.spiderHead.rotateAngleY = par4 / 57.295776f;
        this.spiderHead.rotateAngleX = par5 / 57.295776f;
        float f6 = 0.7853982f;
        this.spiderLeg1.rotateAngleZ = -f6;
        this.spiderLeg2.rotateAngleZ = f6;
        this.spiderLeg3.rotateAngleZ = -f6 * 0.74f;
        this.spiderLeg4.rotateAngleZ = f6 * 0.74f;
        this.spiderLeg5.rotateAngleZ = -f6 * 0.74f;
        this.spiderLeg6.rotateAngleZ = f6 * 0.74f;
        this.spiderLeg7.rotateAngleZ = -f6;
        this.spiderLeg8.rotateAngleZ = f6;
        float f7 = -0.0f;
        float f8 = 0.3926991f;
        this.spiderLeg1.rotateAngleY = f8 * 2.0f + f7;
        this.spiderLeg2.rotateAngleY = -f8 * 2.0f - f7;
        this.spiderLeg3.rotateAngleY = f8 * 1.0f + f7;
        this.spiderLeg4.rotateAngleY = -f8 * 1.0f - f7;
        this.spiderLeg5.rotateAngleY = -f8 * 1.0f + f7;
        this.spiderLeg6.rotateAngleY = f8 * 1.0f - f7;
        this.spiderLeg7.rotateAngleY = -f8 * 2.0f + f7;
        this.spiderLeg8.rotateAngleY = f8 * 2.0f - f7;
        float f9 = -(MathHelper.cos((float)(par1 * 0.6662f * 2.0f + 0.0f)) * 0.4f) * par2;
        float f10 = -(MathHelper.cos((float)(par1 * 0.6662f * 2.0f + (float)Math.PI)) * 0.4f) * par2;
        float f11 = -(MathHelper.cos((float)(par1 * 0.6662f * 2.0f + 1.5707964f)) * 0.4f) * par2;
        float f12 = -(MathHelper.cos((float)(par1 * 0.6662f * 2.0f + 4.712389f)) * 0.4f) * par2;
        float f13 = Math.abs(MathHelper.sin((float)(par1 * 0.6662f + 0.0f)) * 0.4f) * par2;
        float f14 = Math.abs(MathHelper.sin((float)(par1 * 0.6662f + (float)Math.PI)) * 0.4f) * par2;
        float f15 = Math.abs(MathHelper.sin((float)(par1 * 0.6662f + 1.5707964f)) * 0.4f) * par2;
        float f16 = Math.abs(MathHelper.sin((float)(par1 * 0.6662f + 4.712389f)) * 0.4f) * par2;
        this.spiderLeg1.rotateAngleY += f9;
        this.spiderLeg2.rotateAngleY += -f9;
        this.spiderLeg3.rotateAngleY += f10;
        this.spiderLeg4.rotateAngleY += -f10;
        this.spiderLeg5.rotateAngleY += f11;
        this.spiderLeg6.rotateAngleY += -f11;
        this.spiderLeg7.rotateAngleY += f12;
        this.spiderLeg8.rotateAngleY += -f12;
        this.spiderLeg1.rotateAngleZ += f13;
        this.spiderLeg2.rotateAngleZ += -f13;
        this.spiderLeg3.rotateAngleZ += f14;
        this.spiderLeg4.rotateAngleZ += -f14;
        this.spiderLeg5.rotateAngleZ += f15;
        this.spiderLeg6.rotateAngleZ += -f15;
        this.spiderLeg7.rotateAngleZ += f16;
        this.spiderLeg8.rotateAngleZ += -f16;
    }
}

