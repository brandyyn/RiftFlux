package com.voidsrift.riftflux.morecreeps.client.model;

import com.voidsrift.riftflux.morecreeps.entity.EntityHunchbackSkeleton;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

/** Thin-limbed biped like the 1.12.2 skeleton model; the arms stay in the empty-hand pose as in 1.12.2. */
@SideOnly(Side.CLIENT)
public class ModelHunchbackSkeleton extends ModelBiped {
    public ModelHunchbackSkeleton() {
        this(0.0F, false);
    }

    public ModelHunchbackSkeleton(float modelSize, boolean keepWideLimbs) {
        super(modelSize, 0.0F, 64, 32);

        if (!keepWideLimbs) {
            bipedRightArm = new ModelRenderer(this, 40, 16);
            bipedRightArm.addBox(-1.0F, -2.0F, -1.0F, 2, 12, 2, modelSize);
            bipedRightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
            bipedLeftArm = new ModelRenderer(this, 40, 16);
            bipedLeftArm.mirror = true;
            bipedLeftArm.addBox(-1.0F, -2.0F, -1.0F, 2, 12, 2, modelSize);
            bipedLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
            bipedRightLeg = new ModelRenderer(this, 0, 16);
            bipedRightLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 12, 2, modelSize);
            bipedRightLeg.setRotationPoint(-2.0F, 12.0F, 0.0F);
            bipedLeftLeg = new ModelRenderer(this, 0, 16);
            bipedLeftLeg.mirror = true;
            bipedLeftLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 12, 2, modelSize);
            bipedLeftLeg.setRotationPoint(2.0F, 12.0F, 0.0F);
        }
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTickTime) {
        // 1.12.2 ArmPose.EMPTY unless swinging with a bow; 1.7.10 has no bow-and-arrow arm pose on ModelBiped
        // besides aimedBow, which is the equivalent.
        heldItemRight = 0;
        heldItemLeft = 0;
        ItemStack itemstack = entity.getHeldItem();
        aimedBow = itemstack != null && itemstack.getItem() == Items.bow
                && ((EntityHunchbackSkeleton) entity).isSwingingArms();

        super.setLivingAnimations(entity, limbSwing, limbSwingAmount, partialTickTime);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entity) {
        super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entity);
        ItemStack itemstack = ((EntityLivingBase) entity).getHeldItem();
        EntityHunchbackSkeleton skeleton = (EntityHunchbackSkeleton) entity;

        if (skeleton.isSwingingArms() && (itemstack == null || itemstack.getItem() != Items.bow)) {
            // 1.7.10 ModelBase.onGround is the swing progress (1.12.2 swingProgress).
            float f = MathHelper.sin(onGround * (float) Math.PI);
            float f1 = MathHelper.sin((1.0F - (1.0F - onGround) * (1.0F - onGround)) * (float) Math.PI);
            bipedRightArm.rotateAngleZ = 0.0F;
            bipedLeftArm.rotateAngleZ = 0.0F;
            bipedRightArm.rotateAngleY = -(0.1F - f * 0.6F);
            bipedLeftArm.rotateAngleY = 0.1F - f * 0.6F;
            bipedRightArm.rotateAngleX = -((float) Math.PI / 2F);
            bipedLeftArm.rotateAngleX = -((float) Math.PI / 2F);
            bipedRightArm.rotateAngleX -= f * 1.2F - f1 * 0.4F;
            bipedLeftArm.rotateAngleX -= f * 1.2F - f1 * 0.4F;
            bipedRightArm.rotateAngleZ += MathHelper.cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
            bipedLeftArm.rotateAngleZ -= MathHelper.cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
            bipedRightArm.rotateAngleX += MathHelper.sin(ageInTicks * 0.067F) * 0.05F;
            bipedLeftArm.rotateAngleX -= MathHelper.sin(ageInTicks * 0.067F) * 0.05F;
        }
    }
}
