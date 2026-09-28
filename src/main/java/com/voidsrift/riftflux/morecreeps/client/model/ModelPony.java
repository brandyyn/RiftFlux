package com.voidsrift.riftflux.morecreeps.client.model;

import com.voidsrift.riftflux.morecreeps.entity.EntityPony;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

/**
 * 1.2.5 {@code CREEPSModelPony}. Babies draw a full-size head on a half-size body; the ninth breed adds wings and a
 * horn. The pose (baby, breed, sickness, attack pose) is read from the rendered pony every frame, and all motion is
 * derived from limb swing and {@code ageInTicks}; the model keeps no animation state of its own (1.2.5's unused
 * per-render tail counter is gone).
 */
@SideOnly(Side.CLIENT)
public class ModelPony extends ModelBase {
    public ModelRenderer leg1;
    public ModelRenderer leg2;
    public ModelRenderer leg3;
    public ModelRenderer leg4;
    public ModelRenderer body;
    public ModelRenderer mane2;
    public ModelRenderer neck;
    public ModelRenderer ponyHead;
    public ModelRenderer eyeL;
    public ModelRenderer snout;
    public ModelRenderer earL;
    public ModelRenderer mane1;
    public ModelRenderer tail;
    public ModelRenderer eyeR;
    public ModelRenderer earR;
    public ModelRenderer tail2;
    public ModelRenderer saddle;
    public ModelRenderer leg2hoof;
    public ModelRenderer leg1hoof;
    public ModelRenderer leg3hoof;
    public ModelRenderer leg4hoof;
    public ModelRenderer saddle2;
    public ModelRenderer saddle3;
    public ModelRenderer saddle4;
    public ModelRenderer saddle5;
    public ModelRenderer wingL;
    public ModelRenderer wingR;
    public ModelRenderer horn;

    public ModelPony() {
        leg1 = new ModelRenderer(this, 18, 23);
        leg1.addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2, 0.0F);
        leg1.setRotationPoint(-1.5F, 17.0F, -2.0F);

        leg2 = new ModelRenderer(this, 18, 23);
        leg2.addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2, 0.0F);
        leg2.setRotationPoint(2.5F, 17.0F, -2.0F);

        leg3 = new ModelRenderer(this, 18, 23);
        leg3.addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2, 0.0F);
        leg3.setRotationPoint(2.5F, 17.0F, 7.0F);

        leg4 = new ModelRenderer(this, 18, 23);
        leg4.addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2, 0.0F);
        leg4.setRotationPoint(-1.5F, 17.0F, 7.0F);

        body = new ModelRenderer(this, 26, 12);
        body.addBox(-3.5F, -4.0F, -6.0F, 7, 8, 12, 0.0F);
        body.setRotationPoint(0.5F, 13.0F, 2.0F);

        mane2 = new ModelRenderer(this, 54, 0);
        mane2.addBox(0.0F, 0.0F, 0.0F, 2, 9, 3, -0.1F);
        mane2.setRotationPoint(-0.5F, 4.5F, -7.666667F);
        mane2.rotateAngleX = 0.4461433F;

        neck = new ModelRenderer(this, 18, 0);
        neck.addBox(-1.5F, 0.0F, 0.0F, 3, 7, 3, 0.0F);
        neck.setRotationPoint(0.5F, 8.0F, -8.6F);
        neck.rotateAngleX = 0.7063936F;

        ponyHead = new ModelRenderer(this, 0, 0);
        ponyHead.addBox(-3.0F, -6.0F, -3.0F, 4, 4, 5, 0.0F);
        ponyHead.setRotationPoint(1.5F, 10.0F, -7.0F);

        eyeL = new ModelRenderer(this, 7, 18);
        eyeL.addBox(0.0F, 0.0F, 0.0F, 1, 1, 1, 0.0F);
        eyeL.setRotationPoint(2.0F, 5.0F, -9.0F);

        snout = new ModelRenderer(this, 0, 11);
        snout.addBox(0.0F, 0.0F, 0.0F, 3, 3, 4, 0.0F);
        snout.setRotationPoint(-1.0F, 5.0F, -14.0F);

        earL = new ModelRenderer(this, 7, 20);
        earL.addBox(0.0F, 0.0F, 0.0F, 1, 2, 2, -0.3F);
        earL.setRotationPoint(1.5F, 2.0F, -8.0F);

        mane1 = new ModelRenderer(this, 18, 12);
        mane1.addBox(0.0F, 0.0F, 0.0F, 2, 2, 6, 0.0F);
        mane1.setRotationPoint(-0.5F, 3.933333F, -10.96667F);
        mane1.rotateAngleX = 0.3137737F;

        tail = new ModelRenderer(this, 0, 24);
        tail.addBox(-0.5F, 0.0F, 1.0F, 1, 6, 1, 0.25F);
        tail.setRotationPoint(0.5F, 12.0F, 5.966667F);
        tail.rotateAngleX = 0.5235988F;

        eyeR = new ModelRenderer(this, 0, 18);
        eyeR.addBox(0.0F, 0.0F, 0.0F, 1, 1, 1, 0.0F);
        eyeR.setRotationPoint(-2.0F, 5.0F, -9.0F);

        earR = new ModelRenderer(this, 0, 20);
        earR.addBox(0.0F, 0.0F, 0.0F, 1, 2, 2, -0.3F);
        earR.setRotationPoint(-1.5F, 2.0F, -8.0F);

        tail2 = new ModelRenderer(this, 14, 11);
        tail2.addBox(-0.5F, 5.5F, 0.0F, 1, 3, 1, 0.75F);
        tail2.setRotationPoint(0.5F, 12.0F, 7.0F);
        tail2.rotateAngleX = 0.5235988F;

        saddle = new ModelRenderer(this, 30, 0);
        saddle.addBox(-2.0F, 0.0F, -2.5F, 4, 1, 5, 1.95F);
        saddle.setRotationPoint(0.5F, 10.4F, 2.0F);

        leg2hoof = new ModelRenderer(this, 4, 24);
        leg2hoof.addBox(-1.0F, 5.0F, -1.0F, 2, 2, 2, 0.25F);
        leg2hoof.setRotationPoint(2.5F, 17.0F, -2.0F);

        leg1hoof = new ModelRenderer(this, 4, 24);
        leg1hoof.addBox(-1.0F, 5.0F, -1.0F, 2, 2, 2, 0.25F);
        leg1hoof.setRotationPoint(-1.5F, 17.0F, -2.0F);

        leg3hoof = new ModelRenderer(this, 4, 24);
        leg3hoof.addBox(-1.0F, 5.0F, -1.0F, 2, 2, 2, 0.25F);
        leg3hoof.setRotationPoint(2.5F, 17.0F, 7.0F);

        leg4hoof = new ModelRenderer(this, 4, 24);
        leg4hoof.addBox(-1.0F, 5.0F, -1.0F, 2, 2, 2, 0.25F);
        leg4hoof.setRotationPoint(-1.5F, 17.0F, 7.0F);

        saddle2 = new ModelRenderer(this, 30, 6);
        saddle2.addBox(0.0F, 0.0F, 0.0F, 1, 3, 3, 0.25F);
        saddle2.setRotationPoint(3.5F, 13.7F, 1.0F);

        saddle3 = new ModelRenderer(this, 30, 6);
        saddle3.addBox(0.0F, 0.0F, 0.0F, 1, 3, 3, 0.25F);
        saddle3.setRotationPoint(-3.5F, 13.7F, 1.0F);

        saddle4 = new ModelRenderer(this, 38, 10);
        saddle4.addBox(-3.5F, -4.9F, -5.0F, 5, 1, 1, 0.15F);
        saddle4.setRotationPoint(1.5F, 13.0F, 2.0F);

        saddle5 = new ModelRenderer(this, 38, 10);
        saddle5.addBox(-3.5F, -4.9F, 4.0F, 5, 1, 1, 0.15F);
        saddle5.setRotationPoint(1.5F, 13.0F, 2.0F);

        wingL = new ModelRenderer(this, 16, 3);
        wingL.addBox(0.0F, 0.0F, -4.5F, 1, 13, 9);
        wingL.setRotationPoint(4.0F, 9.0F, 2.0F);

        wingR = new ModelRenderer(this, 16, 3);
        wingR.addBox(0.0F, 0.0F, -4.5F, 1, 13, 9);
        wingR.setRotationPoint(-4.0F, 9.0F, 2.0F);

        horn = new ModelRenderer(this, 0, 25);
        horn.addBox(0.0F, -5.0F, 0.0F, 1, 5, 1);
        horn.setRotationPoint(0.0F, 3.0F, -8.0F);
        horn.rotateAngleX = 0.2617994F;
    }

    private static boolean isAdult(Entity entity) {
        return !(entity instanceof EntityPony) || ((EntityPony) entity).getAdult();
    }

    private static boolean isWinged(Entity entity) {
        return entity instanceof EntityPony && ((EntityPony) entity).getPonyBreed() == EntityPony.FLYING_BREED;
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        boolean winged = isWinged(entity);

        if (!isAdult(entity)) {
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 5.0F * f5, 2.0F * f5);
            ponyHead.render(f5);
            eyeL.render(f5);
            snout.render(f5);
            earL.render(f5);
            eyeR.render(f5);
            earR.render(f5);
            mane2.render(f5);
            mane1.render(f5);
            neck.render(f5);
            if (winged) {
                horn.render(f5);
            }
            GL11.glPopMatrix();

            GL11.glPushMatrix();
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            GL11.glTranslatef(0.0F, 24.0F * f5, 0.0F);
            leg1.render(f5);
            leg2.render(f5);
            leg3.render(f5);
            leg4.render(f5);
            body.render(f5);
            tail.render(f5);
            tail2.render(f5);
            saddle.render(f5);
            leg2hoof.render(f5);
            leg1hoof.render(f5);
            leg3hoof.render(f5);
            leg4hoof.render(f5);
            saddle2.render(f5);
            saddle3.render(f5);
            saddle4.render(f5);
            saddle5.render(f5);
            if (winged) {
                wingL.render(f5);
                wingR.render(f5);
            }
            GL11.glPopMatrix();
        } else {
            leg1.render(f5);
            leg2.render(f5);
            leg3.render(f5);
            leg4.render(f5);
            body.render(f5);
            mane2.render(f5);
            neck.render(f5);
            ponyHead.render(f5);
            eyeL.render(f5);
            snout.render(f5);
            earL.render(f5);
            mane1.render(f5);
            tail.render(f5);
            eyeR.render(f5);
            earR.render(f5);
            tail2.render(f5);
            saddle.render(f5);
            leg2hoof.render(f5);
            leg1hoof.render(f5);
            leg3hoof.render(f5);
            leg4hoof.render(f5);
            saddle2.render(f5);
            saddle3.render(f5);
            saddle4.render(f5);
            saddle5.render(f5);
            if (winged) {
                wingL.render(f5);
                wingR.render(f5);
                horn.render(f5);
            }
        }
    }

    private static void setLegX(ModelRenderer leg, ModelRenderer hoof, float angle) {
        leg.rotateAngleX = angle;
        hoof.rotateAngleX = angle;
    }

    private static void setLegZ(ModelRenderer leg, ModelRenderer hoof, float angle) {
        leg.rotateAngleZ = angle;
        hoof.rotateAngleZ = angle;
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        EntityPony pony = entity instanceof EntityPony ? (EntityPony) entity : null;
        boolean attackPose = pony != null && pony.isAttackPose();
        boolean winged = isWinged(entity);
        boolean sick = pony != null && pony.getSicky() > 0;

        float wingFlap = MathHelper.cos(f2 * 0.6662F + (float) Math.PI) * 0.24F;
        float swingA = MathHelper.cos(f * 0.6662F) * 1.4F * f1;
        float swingB = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * f1;

        if (attackPose) {
            if (winged) {
                wingL.rotateAngleZ = wingFlap - 1.33F;
                wingR.rotateAngleZ = -wingFlap + 1.33F;
            }
            body.rotateAngleX = -0.22307166F;
            saddle.rotateAngleX = -0.22307166F;
            saddle4.rotateAngleX = -0.22307166F;
            saddle5.rotateAngleX = -0.22307166F;
            wingL.rotateAngleX = -0.22307166F;
            wingR.rotateAngleX = -0.22307166F;

            leg1.setRotationPoint(-1.5F, 15.0F, -3.0F);
            leg2.setRotationPoint(2.5F, 15.0F, -3.0F);
            leg1hoof.setRotationPoint(-1.5F, 15.0F, -3.0F);
            leg2hoof.setRotationPoint(2.5F, 15.0F, -3.0F);
            setLegX(leg1, leg1hoof, swingA - 1.375F);
            setLegX(leg2, leg2hoof, swingB - 1.375F);
            setLegX(leg3, leg3hoof, swingB);
            setLegX(leg4, leg4hoof, swingA);

            mane2.setRotationPoint(-0.5F, 2.5F, -7.666667F);
            neck.setRotationPoint(0.5F, 6.0F, -8.6F);
            ponyHead.setRotationPoint(1.5F, 8.0F, -7.0F);
            eyeL.setRotationPoint(2.0F, 3.0F, -9.0F);
            snout.setRotationPoint(-1.0F, 3.0F, -14.0F);
            earL.setRotationPoint(1.5F, 0.0F, -8.0F);
            mane1.setRotationPoint(-0.5F, 1.933333F, -10.96667F);
            eyeR.setRotationPoint(-2.0F, 3.0F, -9.0F);
            earR.setRotationPoint(-1.5F, 0.0F, -8.0F);
            horn.setRotationPoint(0.0F, 1.0F, -8.0F);
        } else {
            leg1.setRotationPoint(-1.5F, 17.0F, -2.0F);
            leg2.setRotationPoint(2.5F, 17.0F, -2.0F);
            leg1hoof.setRotationPoint(-1.5F, 17.0F, -2.0F);
            leg2hoof.setRotationPoint(2.5F, 17.0F, -2.0F);
            setLegX(leg1, leg1hoof, swingA);
            setLegX(leg2, leg2hoof, swingB);
            setLegX(leg3, leg3hoof, swingB);
            setLegX(leg4, leg4hoof, swingA);

            mane2.setRotationPoint(-0.5F, 4.5F, -7.666667F);
            neck.setRotationPoint(0.5F, 8.0F, -8.6F);
            ponyHead.setRotationPoint(1.5F, 10.0F, -7.0F);
            eyeL.setRotationPoint(2.0F, 5.0F, -9.0F);
            snout.setRotationPoint(-1.0F, 5.0F, -14.0F);
            earL.setRotationPoint(1.5F, 2.3F, -8.0F);
            mane1.setRotationPoint(-0.5F, 3.933333F, -10.96667F);
            eyeR.setRotationPoint(-2.0F, 5.0F, -9.0F);
            earR.setRotationPoint(-1.5F, 2.3F, -8.0F);
            horn.setRotationPoint(0.0F, 3.0F, -8.0F);

            if (winged) {
                wingL.rotateAngleZ = wingFlap - 1.33F;
                wingR.rotateAngleZ = -wingFlap + 1.33F;
            }
            body.rotateAngleX = 0.0F;
            saddle.rotateAngleX = 0.0F;
            saddle4.rotateAngleX = 0.0F;
            saddle5.rotateAngleX = 0.0F;
            wingL.rotateAngleX = 0.0F;
            wingR.rotateAngleX = 0.0F;
        }

        if (sick) {
            // Lying on its side with the legs twitching.
            float front = -0.7F + MathHelper.cos(f2 * 0.6662F + (float) Math.PI) * 0.0324F;
            float back = -2.0F - MathHelper.cos(f2 * 0.6662F + (float) Math.PI) * 0.0524F;
            setLegZ(leg4, leg4hoof, front);
            setLegZ(leg1, leg1hoof, front);
            setLegZ(leg3, leg3hoof, back);
            setLegZ(leg2, leg2hoof, back);
            tail.rotateAngleY = 0.0F;
            tail2.rotateAngleY = 0.0F;
        } else {
            setLegZ(leg4, leg4hoof, 0.0F);
            setLegZ(leg1, leg1hoof, 0.0F);
            setLegZ(leg3, leg3hoof, 0.0F);
            setLegZ(leg2, leg2hoof, 0.0F);
            tail.rotateAngleY = wingFlap;
            tail2.rotateAngleY = wingFlap;
        }
    }
}
