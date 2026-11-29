package com.attributestudios.wolfarmor.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

@SideOnly(Side.CLIENT)
public final class ModelRaijinDogArmor extends ModelArmoredDoggo {
    private final ModelRenderer scarfLeftA;
    private final ModelRenderer scarfLeftB;
    private final ModelRenderer scarfLeftC;
    private final ModelRenderer scarfLeftD;
    private final ModelRenderer scarfRightA;
    private final ModelRenderer scarfRightB;
    private final ModelRenderer scarfRightC;
    private final ModelRenderer scarfRightD;

    public ModelRaijinDogArmor() {
        this.wolfHeadMain = part(-1.0F, 13.5F, -7.0F);
        ModelRenderer leftHornTip = child(this.wolfHeadMain, -0.75F, -2.134F, -1.683F,
                0.0F, 0.0F, -0.3927F);
        box(leftHornTip, 4, 25, true, -0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
        ModelRenderer rightHornTip = child(this.wolfHeadMain, 2.75F, -2.134F, -1.683F,
                0.0F, 0.0F, 0.3927F);
        box(rightHornTip, 4, 25, false, -0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);

        this.wolfBody = part(0.0F, 14.0F, 2.0F);
        box(this.wolfBody, 0, 6, false, -4.0F, -1.75F, 0.0F, 8, 3, 3, -0.4F);
        ModelRenderer bodyRotation = child(this.wolfBody, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        box(bodyRotation, 22, 15, false, -3.0F, 1.0F, -3.0F, 6, 1, 3, 0.1F);
        box(bodyRotation, 0, 12, false, -3.5F, -2.25F, -0.5F, 7, 7, 4, -0.2F);
        ModelRenderer backHorn = child(bodyRotation, 0.0F, 0.75F, 3.0F, -2.618F, 0.0F, 0.0F);
        box(backHorn, 22, 19, false, -0.5F, -2.884F, 0.067F, 1, 3, 1, 0.0F);

        ModelRenderer mane = part(-1.0F, 14.0F, -3.0F);
        ModelRenderer maneRotation = child(mane, 1.0F, 2.5F, -2.5F, 0.0F, 0.0F, 0.0F);
        box(maneRotation, 34, 21, false, -4.0F, -5.5F, -0.5F, 8, 1, 7, 0.1F);
        box(maneRotation, 18, 12, false, -4.0F, -1.5F, -0.5F, 8, 1, 2, 0.1F);
        box(maneRotation, 22, 0, false, -4.5F, -5.0F, 1.0F, 9, 6, 6, -0.2F);
        box(maneRotation, 0, 0, false, -5.0F, -2.5F, 0.25F, 10, 3, 3, -0.4F);
        ModelRenderer scarfFront = child(maneRotation, 0.0F, 7.5F, 0.5F, 0.0F, 0.0F, 0.0F);
        box(scarfFront, 49, 18, false, -2.4221F, -13.3005F, -1.4812F, 5, 1, 1, 0.0F);

        addManeHorns(maneRotation);

        this.scarfRightA = child(maneRotation, -2.4221F, -5.3005F, -0.4812F,
                0.0F, 1.1345F, 0.0F);
        ModelRenderer topRight = child(this.scarfRightA, 2.4221F, 12.8005F, 0.9812F,
                0.0F, 0.0F, 0.0F);
        box(topRight, 49, 18, false, -7.4221F, -13.3005F, -1.4812F, 5, 1, 1, 0.0F);
        this.scarfRightB = child(this.scarfRightA, -5.0F, 0.0F, 0.0F,
                0.0F, 0.0F, 0.3927F);
        box(this.scarfRightB, 50, 12, true, -0.5779F, 0.0505F, -0.5188F, 1, 5, 1, 0.0F);
        this.scarfRightC = child(this.scarfRightB, 0.0176F, 4.9222F, 0.1054F,
                -0.8788F, 1.185F, -1.5534F);
        box(this.scarfRightC, 40, 12, true, -0.5F, 0.0F, -0.5F, 1, 8, 1, 0.0F);
        this.scarfRightD = child(this.scarfRightC, 0.0F, 8.0F, 0.0F,
                -2.2818F, 0.8634F, -1.6786F);
        box(this.scarfRightD, 44, 12, true, -1.0F, 0.0F, -0.5F, 2, 6, 1, 0.0F);

        this.scarfLeftA = child(maneRotation, 2.4221F, -5.3005F, -0.4812F,
                0.0F, -1.1345F, 0.0F);
        ModelRenderer topLeft = child(this.scarfLeftA, -2.4221F, 12.8005F, 0.9812F,
                0.0F, 0.0F, 0.0F);
        box(topLeft, 49, 18, true, 2.4221F, -13.3005F, -1.4812F, 5, 1, 1, 0.0F);
        this.scarfLeftB = child(this.scarfLeftA, 5.0F, 0.0F, 0.0F,
                0.0F, 0.0F, -0.3927F);
        box(this.scarfLeftB, 50, 12, false, -0.4221F, 0.0505F, -0.5188F, 1, 5, 1, 0.0F);
        this.scarfLeftC = child(this.scarfLeftB, -0.0176F, 4.9222F, 0.1054F,
                -0.8788F, -1.185F, 1.5534F);
        box(this.scarfLeftC, 40, 12, false, -0.5F, 0.0F, -0.5F, 1, 8, 1, 0.0F);
        this.scarfLeftD = child(this.scarfLeftC, 0.0F, 8.0F, 0.0F,
                -2.2818F, -0.8634F, 1.6786F);
        box(this.scarfLeftD, 44, 12, false, -1.0F, 0.0F, -0.5F, 2, 6, 1, 0.0F);

        this.wolfLeg1 = raijinLeg(-2.5F, 16.0F, 7.0F, true, 54, 54);
        this.wolfLeg2 = raijinLeg(0.5F, 16.0F, 7.0F, false, 54, 46);
        this.wolfLeg3 = raijinLeg(-2.5F, 16.0F, -4.0F, true, 54, 46);
        this.wolfLeg4 = raijinLeg(0.5F, 16.0F, -4.0F, false, 46, 54);
        ModelRenderer tail = part(-1.0F, 12.0F, 8.0F);
        installManeAndTail(mane, tail);
    }

    private void addManeHorns(ModelRenderer mane) {
        ModelRenderer upperHorn = child(mane, 0.0F, -3.5F, 6.5F, -1.6144F, 0.0F, 0.0F);
        box(upperHorn, 0, 23, false, -0.5F, -1.884F, 0.067F, 1, 2, 1, 0.0F);
        ModelRenderer upperBranch = child(upperHorn, 0.0F, 1.116F, 0.067F, -1.2217F, 0.0F, 0.0F);
        box(upperBranch, 8, 23, false, -0.5F, -4.0F, -3.0F, 1, 3, 1, 0.0F);
        ModelRenderer upperPoint = child(upperHorn, 0.0F, 1.116F, 0.067F, 1.0472F, 0.0F, 0.0F);
        box(upperPoint, 4, 23, false, -0.5F, -2.0F, 2.0F, 1, 1, 1, 0.0F);
        ModelRenderer upperBack = child(upperHorn, 0.0F, 1.116F, 0.067F, -0.5236F, 0.0F, 0.0F);
        box(upperBack, 12, 23, false, -0.5F, -6.3498F, 0.0391F, 1, 2, 1, 0.0F);

        ModelRenderer lowerHorn = child(mane, 0.0F, -0.5F, 6.5F, -2.138F, 0.0F, 0.0F);
        box(lowerHorn, 16, 23, false, -0.5F, -1.884F, 0.067F, 1, 2, 1, 0.0F);
        ModelRenderer lowerBranch = child(lowerHorn, 0.0F, 1.116F, 0.067F, -0.8727F, 0.0F, 0.0F);
        box(lowerBranch, 20, 23, false, -0.5F, -3.9284F, -2.2981F, 1, 2, 1, 0.0F);
        ModelRenderer lowerBack = child(lowerHorn, 0.0F, 1.116F, 0.067F, -0.2182F, 0.0F, 0.0F);
        box(lowerBack, 24, 23, false, -0.5F, -5.9068F, 0.3616F, 1, 2, 1, 0.0F);
    }

    private ModelRenderer raijinLeg(float x, float y, float z, boolean mirror,
                                    int upperTextureX, int lowerTextureX) {
        ModelRenderer leg = part(x, y, z);
        box(leg, upperTextureX, 0, mirror, 0.0F, 4.0F, -1.0F, 2, 1, 2, 0.1F);
        box(leg, lowerTextureX, 0, mirror, 0.0F, 6.0F, -1.0F, 2, 1, 2, 0.1F);
        return leg;
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float limbSwing,
                                    float limbSwingAmount, float partialTicks) {
        super.setLivingAnimations(entity, limbSwing, limbSwingAmount, partialTicks);
        float progress = (entity.ticksExisted + partialTicks) / 60.0F % 1.0F;
        float waveA = MathHelper.sin(progress * 2.0F * (float) Math.PI);
        float progressB = (progress + 0.25F) % 1.0F;
        float progressC = (progressB + 0.25F) % 1.0F;
        float progressD = (progressC + 0.25F) % 1.0F;
        float waveB = MathHelper.sin(progressB * 2.0F * (float) Math.PI);
        float waveC = MathHelper.sin(progressC * 2.0F * (float) Math.PI);
        float waveD = MathHelper.sin(progressD * 2.0F * (float) Math.PI);
        this.scarfLeftA.rotateAngleY = -1.1345F - 0.1F * waveA;
        this.scarfRightA.rotateAngleY = 1.1345F + 0.1F * waveA;
        this.scarfLeftA.rotateAngleZ = -0.1F + 0.04F * waveA;
        this.scarfRightA.rotateAngleZ = 0.1F - 0.04F * waveA;
        this.scarfLeftB.rotateAngleZ = -0.3927F - 0.1F * waveB;
        this.scarfRightB.rotateAngleZ = 0.3927F + 0.1F * waveB;
        this.scarfLeftC.rotateAngleX = -0.8788F + 0.2F * waveC;
        this.scarfRightC.rotateAngleX = -0.8788F + 0.2F * waveC;
        this.scarfLeftD.rotateAngleZ = 1.6786F - 0.3F * waveD;
        this.scarfRightD.rotateAngleZ = -1.6786F + 0.3F * waveD;
    }
}
