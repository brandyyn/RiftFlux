package com.attributestudios.wolfarmor.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

@SideOnly(Side.CLIENT)
public final class ModelQuetzalDogArmor extends ModelArmoredDoggo {
    private final ModelRenderer leafCenter;
    private final ModelRenderer leafTopLeft;
    private final ModelRenderer leafMiddleLeft;
    private final ModelRenderer leafBottomLeft;
    private final ModelRenderer leafTopRight;
    private final ModelRenderer leafMiddleRight;
    private final ModelRenderer leafBottomRight;

    public ModelQuetzalDogArmor() {
        this.wolfHeadMain = part(-1.0F, 13.5F, -7.0F);
        box(this.wolfHeadMain, 0, 14, false, -2.5F, -3.5F, -2.5F, 7, 7, 4, -0.3F);
        box(this.wolfHeadMain, 49, 8, false, -0.5F, -0.001F, -5.0F, 3, 2, 3, 0.2F);
        this.leafCenter = leaf(this.wolfHeadMain, 1.0F, -3.0F, 0.25F,
                -0.3491F, 0.0F, 28, 21, 3, 7, false);
        ModelRenderer topLeft = child(this.wolfHeadMain, -1.0F, -3.0F, 0.25F,
                0.0F, 0.0F, -0.4363F);
        this.leafTopLeft = leaf(topLeft, 0.0F, 0.0F, 0.0F,
                -0.48F, 0.0F, 34, 21, 3, 6, false);
        ModelRenderer topRight = child(this.wolfHeadMain, 3.0F, -3.0F, 0.25F,
                0.0F, 0.0F, 0.4363F);
        this.leafTopRight = leaf(topRight, 0.0F, 0.0F, 0.0F,
                -0.48F, 0.0F, 34, 21, 3, 6, true);
        ModelRenderer middleLeft = child(this.wolfHeadMain, -2.0F, -2.0F, 0.25F,
                0.0F, 0.0F, -1.1345F);
        this.leafMiddleLeft = leaf(middleLeft, 0.0F, 0.0F, 0.0F,
                -0.3491F, 0.0F, 34, 27, 3, 5, false);
        ModelRenderer middleRight = child(this.wolfHeadMain, 4.0F, -2.0F, 0.25F,
                0.0F, 0.0F, 1.1345F);
        this.leafMiddleRight = leaf(middleRight, 0.0F, 0.0F, 0.0F,
                -0.3491F, 0.0F, 34, 27, 3, 5, true);
        ModelRenderer bottomLeft = child(this.wolfHeadMain, -2.0F, 0.0F, 0.25F,
                0.0F, 0.0F, -1.7453F);
        this.leafBottomLeft = leaf(bottomLeft, 0.0F, 0.0F, 0.0F,
                -0.4363F, 0.0F, 28, 28, 3, 4, false);
        ModelRenderer bottomRight = child(this.wolfHeadMain, 4.0F, 0.0F, 0.25F,
                0.0F, 0.0F, 1.7453F);
        this.leafBottomRight = leaf(bottomRight, 0.0F, 0.0F, 0.0F,
                -0.4363F, 0.0F, 28, 28, 3, 4, true);

        this.wolfBody = part(0.0F, 14.0F, 2.0F);
        box(this.wolfBody, 18, 3, false, -1.5F, 3.0F, 2.0F, 3, 4, 1, 0.1F);
        box(this.wolfBody, 20, 21, true, 0.0F, -1.0F, 3.0F, 0, 7, 4, 0.0F);
        ModelRenderer furLeft = child(this.wolfBody, -1.0F, -0.5F, 3.0F, 0.0F, 0.6981F, 0.0F);
        box(furLeft, 10, 20, false, 0.0F, -3.5F, 0.0F, 0, 7, 5, 0.0F);
        ModelRenderer furRight = child(this.wolfBody, 1.0F, -0.5F, 3.0F, 0.0F, -0.6981F, 0.0F);
        box(furRight, 10, 20, true, 0.0F, -3.5F, 0.0F, 0, 7, 5, 0.0F);
        ModelRenderer backOne = child(this.wolfBody, -0.5F, 0.75F, 3.75F, 0.0436F, 0.0F, 0.0F);
        box(backOne, 0, 0, false, -3.0F, 1.0F, -2.0F, 7, 4, 2, -0.4F);
        ModelRenderer backTwo = child(this.wolfBody, 0.0F, -4.0F, 3.0F, 0.1745F, 0.0F, 0.0F);
        box(backTwo, 22, 14, false, -3.0F, 2.0F, -2.0F, 6, 4, 2, 0.3F);
        ModelRenderer backThree = child(this.wolfBody, -0.5F, -5.0F, 4.0F, 0.2618F, 0.0F, 0.0F);
        box(backThree, 42, 0, false, -3.0F, 0.0F, -4.0F, 7, 4, 4, 0.0F);

        ModelRenderer mane = part(-1.0F, 14.0F, -3.0F);
        box(mane, 19, 1, false, -3.0F, -3.0F, -3.0F, 8, 6, 7, 0.1F);
        ModelRenderer maneBack = child(mane, 0.5F, -3.0F, 4.0F, 0.48F, 0.0F, 0.0F);
        box(maneBack, 0, 6, false, -2.0F, 0.0F, -4.0F, 5, 4, 4, 0.0F);
        ModelRenderer maneFurRight = child(mane, 2.0F, 0.5F, 4.0F, 0.0F, -0.6981F, 0.0F);
        box(maneFurRight, 0, 20, true, 0.0F, -3.5F, 0.0F, 0, 7, 5, 0.0F);
        ModelRenderer maneFurLeft = child(mane, 0.0F, 0.5F, 4.0F, 0.0F, 0.6981F, 0.0F);
        box(maneFurLeft, 0, 20, false, 0.0F, -3.5F, 0.0F, 0, 7, 5, 0.0F);

        this.wolfLeg1 = quetzalLeg(-2.5F, 16.0F, 7.0F, 56, 14, 40, 29);
        this.wolfLeg2 = quetzalLeg(0.5F, 16.0F, 7.0F, 50, 14, 40, 26);
        this.wolfLeg3 = quetzalLeg(-2.5F, 16.0F, -4.0F, 44, 14, 40, 23);
        this.wolfLeg4 = quetzalLeg(0.5F, 16.0F, -4.0F, 38, 14, 40, 20);

        ModelRenderer tail = part(-1.0F, 12.0F, 8.0F);
        box(tail, 56, 18, false, -0.5F, 0.0F, 0.5F, 3, 4, 1, -0.2F);
        installManeAndTail(mane, tail);
    }

    private ModelRenderer leaf(ModelRenderer parent, float x, float y, float z,
                               float rotateX, float rotateZ, int textureX, int textureY,
                               int width, int height, boolean mirror) {
        ModelRenderer leaf = child(parent, x, y, z, rotateX, 0.0F, rotateZ);
        box(leaf, textureX, textureY, mirror, -1.5F, -height, 0.0F,
                width, height, 0, 0.0F);
        return leaf;
    }

    private ModelRenderer quetzalLeg(float x, float y, float z,
                                     int plateX, int plateY, int cuffX, int cuffY) {
        ModelRenderer leg = part(x, y, z);
        box(leg, plateX, plateY, false, 0.0F, 3.0F, -1.0F, 2, 3, 1, 0.2F);
        box(leg, cuffX, cuffY, false, 0.0F, 4.0F, -1.0F, 2, 1, 2, 0.1F);
        return leg;
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float limbSwing,
                                    float limbSwingAmount, float partialTicks) {
        super.setLivingAnimations(entity, limbSwing, limbSwingAmount, partialTicks);
        float progress = (entity.ticksExisted + partialTicks) / 120.0F % 1.0F;
        float wave = MathHelper.sin(progress * 2.0F * (float) Math.PI) * 0.1F;
        this.leafCenter.rotateAngleX = -0.3491F + wave;
        this.leafTopLeft.rotateAngleX = -0.48F + wave;
        this.leafTopRight.rotateAngleX = -0.48F + wave;
        this.leafMiddleLeft.rotateAngleX = -0.3491F + wave;
        this.leafMiddleRight.rotateAngleX = -0.3491F + wave;
        this.leafBottomLeft.rotateAngleX = -0.4363F + wave;
        this.leafBottomRight.rotateAngleX = -0.4363F + wave;
    }
}
