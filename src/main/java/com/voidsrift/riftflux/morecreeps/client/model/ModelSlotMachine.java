package com.voidsrift.riftflux.morecreeps.client.model;

import com.voidsrift.riftflux.morecreeps.entity.EntitySlotMachine;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

/**
 * 1.2.5 Slot Machine model. Reels and lever pose come from the rendered machine's reel state. 1.2.5 advanced a shared
 * reel angle by 0.9024 rad on every render call (frame-rate dependent and shared by all machines); the turning angle is
 * now derived from the entity's age, at the 1.2.5 speed for 60 frames per second.
 */
@SideOnly(Side.CLIENT)
public class ModelSlotMachine extends ModelBase {
    private static final float REEL_SPEED_PER_TICK = 0.9024F * 3.0F;
    private static final float LEVER_UP = 0.1745329F;
    private static final float LEVER_PULLED = 1.0471976F;

    public ModelRenderer guts2;
    public ModelRenderer back;
    public ModelRenderer front;
    public ModelRenderer guts1;
    public ModelRenderer sign;
    public ModelRenderer row1;
    public ModelRenderer row2;
    public ModelRenderer row3;
    public ModelRenderer arm;
    public ModelRenderer armBall;
    public ModelRenderer seat;
    public ModelRenderer stem;
    public ModelRenderer base;
    public ModelRenderer bottom;

    public ModelSlotMachine() {
        float off = 6.0F;
        guts2 = new ModelRenderer(this, 39, 0);
        guts2.addBox(0.0F, 0.0F, 0.0F, 9, 8, 4, -0.2F);
        guts2.setRotationPoint(-4.0F, 15.0F, 3.0F + off);

        back = new ModelRenderer(this, 0, 0);
        back.addBox(0.0F, 0.0F, 0.0F, 8, 15, 1);
        back.setRotationPoint(-3.5F, 9.0F, 6.7F + off);

        front = new ModelRenderer(this, 0, 16);
        front.addBox(0.0F, 0.0F, 0.0F, 9, 3, 4, -0.25F);
        front.setRotationPoint(-4.0F, 14.0F, -1.5F + off);

        guts1 = new ModelRenderer(this, 36, 19);
        guts1.addBox(0.0F, 0.0F, 0.0F, 9, 8, 5, 0.2F);
        guts1.setRotationPoint(-4.0F, 7.0F, 2.0F + off);

        sign = new ModelRenderer(this, 22, 0);
        sign.addBox(0.0F, 0.0F, 0.0F, 7, 3, 1);
        sign.setRotationPoint(-3.0F, 4.0F, 3.0F + off);

        row1 = new ModelRenderer(this, 20, 26);
        row1.addBox(-1.0F, -1.5F, -1.5F, 2, 3, 3);
        row1.setRotationPoint(-2.0F, 11.0F, 2.5F + off);

        row2 = new ModelRenderer(this, 10, 26);
        row2.addBox(-1.0F, -1.5F, -1.5F, 2, 3, 3);
        row2.setRotationPoint(0.5F, 11.0F, 2.5F + off);

        row3 = new ModelRenderer(this, 0, 26);
        row3.addBox(-1.0F, -1.5F, -1.5F, 2, 3, 3);
        row3.setRotationPoint(3.0F, 11.0F, 2.5F + off);

        arm = new ModelRenderer(this, 18, 0);
        arm.addBox(-0.5F, -6.0F, -0.5F, 1, 6, 1, -0.25F);
        arm.setRotationPoint(5.3F, 17.0F, 2.0F + off);
        arm.rotateAngleX = LEVER_UP;
        arm.rotateAngleZ = 0.13962634F;

        armBall = new ModelRenderer(this, 18, 7);
        armBall.addBox(-0.5F, -6.0F, -0.5F, 1, 1, 1, 0.25F);
        armBall.setRotationPoint(5.3F, 17.0F, 2.0F + off);
        armBall.rotateAngleX = LEVER_UP;
        armBall.rotateAngleZ = 0.13962634F;

        seat = new ModelRenderer(this, 22, 4);
        seat.addBox(0.0F, 0.0F, 0.0F, 4, 2, 4);
        seat.setRotationPoint(-1.5F, 17.0F, -8.0F + off);

        stem = new ModelRenderer(this, 18, 9);
        stem.addBox(0.0F, 0.0F, 0.0F, 1, 5, 1);
        stem.setRotationPoint(0.0F, 19.0F, -6.5F + off);

        base = new ModelRenderer(this, 22, 10);
        base.addBox(0.0F, 0.0F, 0.0F, 4, 1, 4, -0.33F);
        base.setRotationPoint(-1.5F, 23.5F, -8.0F + off);

        bottom = new ModelRenderer(this, 37, 12);
        bottom.addBox(0.0F, 0.0F, 0.0F, 9, 1, 5);
        bottom.setRotationPoint(-4.0F, 23.0F, 2.0F + off);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        guts2.render(scale);
        back.render(scale);
        front.render(scale);
        guts1.render(scale);
        sign.render(scale);
        arm.render(scale);
        armBall.render(scale);
        seat.render(scale);
        stem.render(scale);
        base.render(scale);
        bottom.render(scale);
        row1.render(scale);
        row2.render(scale);
        row3.render(scale);
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks) {
        if (!(entity instanceof EntitySlotMachine)) {
            return;
        }
        EntitySlotMachine machine = (EntitySlotMachine) entity;
        float turning = (machine.ticksExisted + partialTicks) * REEL_SPEED_PER_TICK;
        row1.rotateAngleX = machine.isReelTurning(1) ? turning : machine.getEndRotation(1);
        row2.rotateAngleX = machine.isReelTurning(2) ? turning : machine.getEndRotation(2);
        row3.rotateAngleX = machine.isReelTurning(3) ? turning : machine.getEndRotation(3);
        float lever = machine.isSpinning() ? LEVER_PULLED : LEVER_UP;
        arm.rotateAngleX = lever;
        armBall.rotateAngleX = lever;
    }
}
