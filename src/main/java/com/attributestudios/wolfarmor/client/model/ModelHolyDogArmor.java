package com.attributestudios.wolfarmor.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

@SideOnly(Side.CLIENT)
public final class ModelHolyDogArmor extends ModelArmoredDoggo {
    private final ModelRenderer ring;
    private final ModelRenderer bigRightWing;
    private final ModelRenderer bigLeftWing;
    private final ModelRenderer rightFrontWing;
    private final ModelRenderer rightBackWing;
    private final ModelRenderer leftFrontWing;
    private final ModelRenderer leftBackWing;

    public ModelHolyDogArmor() {
        this.wolfHeadMain = part(-1.0F, 13.5F, -7.0F);
        box(this.wolfHeadMain, 0, 12, false, -2.0F, -5.0F, 0.0F, 2, 2, 1, 0.1F);
        box(this.wolfHeadMain, 0, 15, false, 2.0F, -5.0F, 0.0F, 2, 2, 1, 0.1F);
        box(this.wolfHeadMain, 0, 0, false, -2.5F, -3.5F, -2.5F, 7, 7, 5, -0.3F);

        this.wolfBody = part(0.0F, 14.0F, 2.0F);
        box(this.wolfBody, 0, 12, false, -3.0F, 3.0F, -3.0F, 6, 4, 6, 0.3F);
        box(this.wolfBody, 24, 13, false, -3.0F, 0.6F, -2.11F, 6, 2, 5, 0.1F);
        ModelRenderer armor = child(this.wolfBody, 0.0F, -2.0F, 3.0F, -0.1309F, 0.0F, 0.0F);
        box(armor, 0, 22, false, -3.0F, 0.1F, -4.65F, 6, 3, 5, 0.2F);
        ModelRenderer ringHolder = child(this.wolfBody, 0.0F, -1.0F, 5.0F, -0.1745F, 0.0F, 0.0F);
        this.ring = child(ringHolder, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        box(this.ring, 47, 0, false, -3.5F, -3.5F, 0.0F, 7, 7, 0, 0.0F);
        ModelRenderer subRing = child(this.ring, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7854F);
        box(subRing, 47, 0, false, -3.5F, -3.5F, 0.0F, 7, 7, 0, 0.0F);

        ModelRenderer mane = part(-1.0F, 14.0F, -3.0F);
        box(mane, 24, 0, false, -3.0F, -3.0F, -3.0F, 8, 6, 7, 0.1F);
        box(mane, 0, 30, false, -3.5F, -1.0F, 1.0F, 9, 1, 1, 0.1F);
        this.bigRightWing = child(mane, -3.4F, -0.5F, 1.5F, 0.5236F, 0.0F, 0.1309F);
        box(this.bigRightWing, 54, 9, false, 0.0F, -2.0F, -2.0F, 0, 6, 4, 0.0F);
        this.bigLeftWing = child(mane, 5.4F, -0.5F, 1.5F, 0.5236F, 0.0F, -0.1309F);
        box(this.bigLeftWing, 54, 3, true, 0.0F, -2.0F, -2.0F, 0, 6, 4, 0.0F);

        this.wolfLeg1 = holyLeg(-2.5F, 16.0F, 7.0F, true, 46, 28, 52);
        this.rightBackWing = holyWing(this.wolfLeg1, -0.5F, -0.1309F, 48, 12, false);
        this.wolfLeg2 = holyLeg(0.5F, 16.0F, 7.0F, false, 38, 44, 36);
        this.leftBackWing = holyWing(this.wolfLeg2, 2.5F, 0.1309F, 48, 10, true);
        this.wolfLeg3 = holyLeg(-2.5F, 16.0F, -4.0F, true, 54, 20, 28);
        this.rightFrontWing = holyWing(this.wolfLeg3, -0.5F, -0.1309F, 42, 10, false);
        this.wolfLeg4 = holyLeg(0.5F, 16.0F, -4.0F, false, 30, 36, 44);
        this.leftFrontWing = holyWing(this.wolfLeg4, 2.5F, 0.1309F, 42, 12, true);

        ModelRenderer tail = part(-1.0F, 12.0F, 8.0F);
        box(tail, 22, 20, false, 0.0F, 0.0F, -1.0F, 2, 5, 2, 0.1F);
        installManeAndTail(mane, tail);
    }

    private ModelRenderer holyLeg(float x, float y, float z, boolean right,
                                  int upperTextureX, int bootTextureX, int clawTextureX) {
        ModelRenderer leg = part(x, y, z);
        box(leg, upperTextureX, 20, false, 0.0F, 0.0F, -1.0F, 2, 6, 2, 0.1F);
        box(leg, bootTextureX, 28, right, 0.0F, 6.0F, -1.0F, 2, 2, 2, 0.3F);
        box(leg, clawTextureX, 20, !right, right ? -0.75F : 1.75F, 6.25F, -0.5F, 1, 1, 1, -0.1F);
        return leg;
    }

    private ModelRenderer holyWing(ModelRenderer leg, float x, float rotateY,
                                   int textureX, int textureY, boolean mirror) {
        ModelRenderer wing = child(leg, x, 6.75F, 0.0F, 0.2182F, rotateY, 0.0F);
        box(wing, textureX, textureY, mirror, 0.0F, -1.0F, -0.75F, 0, 2, 3, 0.0F);
        return wing;
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float limbSwing,
                                    float limbSwingAmount, float partialTicks) {
        super.setLivingAnimations(entity, limbSwing, limbSwingAmount, partialTicks);
        float age = entity.ticksExisted + partialTicks;
        float progress = age / 60.0F % 1.0F;
        float wave = MathHelper.sin(progress * 2.0F * (float) Math.PI);
        this.ring.rotateAngleZ = age / 160.0F % 1.0F * 2.0F * (float) Math.PI;
        this.bigRightWing.rotateAngleX = 0.5236F + 0.2F * wave;
        this.bigLeftWing.rotateAngleX = 0.5236F + 0.2F * wave;
        this.rightBackWing.rotateAngleX = 0.2182F + 0.1F * wave;
        this.rightFrontWing.rotateAngleX = 0.2182F + 0.1F * wave;
        this.leftBackWing.rotateAngleX = 0.2182F + 0.1F * wave;
        this.leftFrontWing.rotateAngleX = 0.2182F + 0.1F * wave;
    }
}
