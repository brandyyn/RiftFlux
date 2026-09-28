package com.voidsrift.riftflux.morecreeps.client.model;

import com.voidsrift.riftflux.morecreeps.entity.EntityNonSwimmer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * 1.2.5 Non-Swimmer biped. While swimming the arms flail up and down; 1.2.5 advanced that flailing with random steps
 * kept in the shared model on every frame. It is now a wave of the same range and speed (at 60 frames per second)
 * derived from the entity's age, so each Non-Swimmer flails on its own and freezes while the game is paused.
 */
@SideOnly(Side.CLIENT)
public class ModelNonSwimmer extends ModelBase {
    private static final float WAG_MIN = 2.20115868F;
    private static final float WAG_MAX = 4.1415944F;
    /** Ticks to swing up and back down: about 0.27 and 0.2 radians per tick. */
    private static final float WAG_UP_TICKS = 7.2F;
    private static final float WAG_DOWN_TICKS = 9.7F;

    public ModelRenderer bipedHead;
    public ModelRenderer bipedBody;
    public ModelRenderer bipedRightArm;
    public ModelRenderer bipedLeftArm;
    public ModelRenderer bipedRightLeg;
    public ModelRenderer bipedLeftLeg;

    public ModelNonSwimmer() {
        bipedHead = new ModelRenderer(this, 0, 0);
        bipedHead.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, 0.0F);
        bipedHead.setRotationPoint(0.0F, 0.0F, 0.0F);
        bipedBody = new ModelRenderer(this, 16, 16);
        bipedBody.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, 0.0F);
        bipedBody.setRotationPoint(0.0F, 0.0F, 0.0F);
        bipedRightArm = new ModelRenderer(this, 40, 16);
        bipedRightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, 0.0F);
        bipedRightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
        bipedLeftArm = new ModelRenderer(this, 40, 16);
        bipedLeftArm.mirror = true;
        bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, 0.0F);
        bipedLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
        bipedRightLeg = new ModelRenderer(this, 0, 16);
        bipedRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, 0.0F);
        bipedRightLeg.setRotationPoint(-2.0F, 12.0F, 0.0F);
        bipedLeftLeg = new ModelRenderer(this, 0, 16);
        bipedLeftLeg.mirror = true;
        bipedLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, 0.0F);
        bipedLeftLeg.setRotationPoint(2.0F, 12.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        bipedHead.render(f5);
        bipedBody.render(f5);
        bipedRightArm.render(f5);
        bipedLeftArm.render(f5);
        bipedRightLeg.render(f5);
        bipedLeftLeg.render(f5);
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        bipedHead.rotateAngleY = f3 / (180F / (float) Math.PI);
        bipedHead.rotateAngleX = f4 / (180F / (float) Math.PI);
        bipedRightArm.rotateAngleZ = 0.0F;
        bipedLeftArm.rotateAngleZ = 0.0F;
        bipedRightLeg.rotateAngleX = MathHelper.cos(f * 0.6662F) * 1.4F * f1;
        bipedLeftLeg.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * f1;
        bipedRightLeg.rotateAngleY = 0.0F;
        bipedLeftLeg.rotateAngleY = 0.0F;

        if (isRiding) {
            bipedRightLeg.rotateAngleX = -1.256637F;
            bipedLeftLeg.rotateAngleX = -1.256637F;
            bipedRightLeg.rotateAngleY = 0.3141593F;
            bipedLeftLeg.rotateAngleY = -0.3141593F;
        }

        bipedRightArm.rotateAngleY = 0.0F;
        bipedLeftArm.rotateAngleY = 0.0F;
        bipedBody.rotateAngleY = 0.0F;
        bipedRightArm.rotationPointZ = 0.0F;
        bipedRightArm.rotationPointX = -5.0F;
        bipedLeftArm.rotationPointZ = 0.0F;
        bipedLeftArm.rotationPointX = 5.0F;

        if (onGround > -9990.0F) {
            bipedBody.rotateAngleY = MathHelper.sin(MathHelper.sqrt_float(onGround) * (float) Math.PI * 2.0F) * 0.2F;
            bipedRightArm.rotationPointZ = MathHelper.sin(bipedBody.rotateAngleY) * 5.0F;
            bipedRightArm.rotationPointX = -MathHelper.cos(bipedBody.rotateAngleY) * 5.0F;
            bipedLeftArm.rotationPointZ = -MathHelper.sin(bipedBody.rotateAngleY) * 5.0F;
            bipedLeftArm.rotationPointX = MathHelper.cos(bipedBody.rotateAngleY) * 5.0F;
            bipedRightArm.rotateAngleY += bipedBody.rotateAngleY * 3.0F;
            bipedLeftArm.rotateAngleY += bipedBody.rotateAngleY;
            bipedRightArm.rotateAngleZ = MathHelper.sin(onGround * (float) Math.PI) * -0.4F;
        }

        bipedBody.rotateAngleX = 0.0F;
        bipedRightLeg.rotationPointZ = 0.0F;
        bipedLeftLeg.rotationPointZ = 0.0F;
        bipedRightLeg.rotationPointY = 12.0F;
        bipedLeftLeg.rotationPointY = 12.0F;
        bipedHead.rotationPointY = 0.0F;

        bipedRightArm.rotateAngleZ += MathHelper.cos(f2 * 0.09F) * 0.05F + 0.05F;
        bipedLeftArm.rotateAngleZ -= MathHelper.cos(f2 * 0.09F) * 0.05F + 0.05F;

        float armMove = 0.0F;
        if (entity instanceof EntityNonSwimmer && ((EntityNonSwimmer) entity).isSwimming()) {
            float period = WAG_UP_TICKS + WAG_DOWN_TICKS;
            float phase = (f2 + entity.getEntityId() * 3.0F) % period;
            float wag = phase < WAG_UP_TICKS
                    ? WAG_MIN + (WAG_MAX - WAG_MIN) * (phase / WAG_UP_TICKS)
                    : WAG_MAX - (WAG_MAX - WAG_MIN) * ((phase - WAG_UP_TICKS) / WAG_DOWN_TICKS);
            // 1.2.5 added up to 0.6 of random jitter each frame.
            armMove = wag + (MathHelper.sin(f2 * 2.7F) * 0.5F + 0.5F) * 0.6F;
        }
        bipedRightArm.rotateAngleX = armMove + MathHelper.cos(f2 * 0.6662F + (float) Math.PI) * 2.0F * f1 * 0.5F;
        bipedLeftArm.rotateAngleX = -armMove + MathHelper.cos(f2 * 0.6662F) * 2.0F * f1 * 0.5F;
    }
}
