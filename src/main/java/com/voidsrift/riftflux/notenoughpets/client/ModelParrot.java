package com.voidsrift.riftflux.notenoughpets.client;

import com.voidsrift.riftflux.notenoughpets.EntityRiftBird;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

/** The 1.12 parrot model (as carried by NotEnoughPets), shared by parrots and crows. */
@SideOnly(Side.CLIENT)
public class ModelParrot extends ModelBase {
    private static final float WING_ANGLE = -((float) Math.PI * 2.0F / 9.0F);

    private final ModelRenderer body;
    private final ModelRenderer tail;
    private final ModelRenderer wingLeft;
    private final ModelRenderer wingRight;
    private final ModelRenderer head;
    private final ModelRenderer legLeft;
    private final ModelRenderer legRight;
    private final ModelRenderer feather;
    private State state = State.STANDING;

    public enum State {
        FLYING,
        STANDING,
        SITTING,
        PARTY,
        ON_SHOULDER
    }

    public ModelParrot() {
        textureWidth = 32;
        textureHeight = 32;
        body = new ModelRenderer(this, 2, 8);
        body.addBox(-1.5F, 0.0F, -1.5F, 3, 6, 3);
        body.setRotationPoint(0.0F, 16.5F, -3.0F);
        tail = new ModelRenderer(this, 22, 1);
        tail.addBox(-1.5F, -1.0F, -1.0F, 3, 4, 1);
        tail.setRotationPoint(0.0F, 21.07F, 1.16F);
        wingLeft = new ModelRenderer(this, 19, 8);
        wingLeft.addBox(-0.5F, 0.0F, -1.5F, 1, 5, 3);
        wingLeft.setRotationPoint(1.5F, 16.94F, -2.76F);
        wingRight = new ModelRenderer(this, 19, 8);
        wingRight.addBox(-0.5F, 0.0F, -1.5F, 1, 5, 3);
        wingRight.setRotationPoint(-1.5F, 16.94F, -2.76F);
        head = new ModelRenderer(this, 2, 2);
        head.addBox(-1.0F, -1.5F, -1.0F, 2, 3, 2);
        head.setRotationPoint(0.0F, 15.69F, -2.76F);
        ModelRenderer head2 = new ModelRenderer(this, 10, 0);
        head2.addBox(-1.0F, -0.5F, -2.0F, 2, 1, 4);
        head2.setRotationPoint(0.0F, -2.0F, -1.0F);
        head.addChild(head2);
        ModelRenderer beak1 = new ModelRenderer(this, 11, 7);
        beak1.addBox(-0.5F, -1.0F, -0.5F, 1, 2, 1);
        beak1.setRotationPoint(0.0F, -0.5F, -1.5F);
        head.addChild(beak1);
        ModelRenderer beak2 = new ModelRenderer(this, 16, 7);
        beak2.addBox(-0.5F, 0.0F, -0.5F, 1, 2, 1);
        beak2.setRotationPoint(0.0F, -1.75F, -2.45F);
        head.addChild(beak2);
        feather = new ModelRenderer(this, 2, 18);
        feather.addBox(0.0F, -4.0F, -2.0F, 0, 5, 4);
        feather.setRotationPoint(0.0F, -2.15F, 0.15F);
        head.addChild(feather);
        legLeft = new ModelRenderer(this, 14, 18);
        legLeft.addBox(-0.5F, 0.0F, -0.5F, 1, 2, 1);
        legLeft.setRotationPoint(1.0F, 22.0F, -1.05F);
        legRight = new ModelRenderer(this, 14, 18);
        legRight.addBox(-0.5F, 0.0F, -0.5F, 1, 2, 1);
        legRight.setRotationPoint(-1.0F, 22.0F, -1.05F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
            float headPitch, float scale) {
        setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        renderParts(scale);
    }

    private void renderParts(float scale) {
        if (isChild) {
            // Babies: a big head on a half-size body, like other baby mobs.
            GL11.glPushMatrix();
            GL11.glScalef(0.75F, 0.75F, 0.75F);
            GL11.glTranslatef(0.0F, 9.0F * scale, 0.5F * scale);
            head.render(scale);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            GL11.glTranslatef(0.0F, 24.0F * scale, 0.0F);
            renderBody(scale);
            GL11.glPopMatrix();
        } else {
            head.render(scale);
            renderBody(scale);
        }
    }

    private void renderBody(float scale) {
        body.render(scale);
        wingLeft.render(scale);
        wingRight.render(scale);
        tail.render(scale);
        legLeft.render(scale);
        legRight.render(scale);
    }

    /** Renders a perched bird in the shoulder pose (head and body still; legs tucked). */
    public void renderOnShoulder(float limbSwing, float limbSwingAmount, float headYaw, float headPitch, float scale) {
        resetPose();
        legLeft.rotateAngleX += (float) Math.PI * 2.0F / 9.0F;
        legRight.rotateAngleX += (float) Math.PI * 2.0F / 9.0F;
        state = State.ON_SHOULDER;
        setRotationAngles(limbSwing, limbSwingAmount, 0.0F, headYaw, headPitch, scale, null);
        renderParts(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
            float headPitch, float scale, Entity entity) {
        float bob = ageInTicks * 0.3F;
        head.rotateAngleX = headPitch * 0.017453292F;
        head.rotateAngleY = headYaw * 0.017453292F;
        head.rotateAngleZ = 0.0F;
        head.rotationPointX = 0.0F;
        body.rotationPointX = 0.0F;
        tail.rotationPointX = 0.0F;
        wingRight.rotationPointX = -1.5F;
        wingLeft.rotationPointX = 1.5F;
        if (state != State.FLYING && state != State.ON_SHOULDER) {
            if (state == State.SITTING) return;
            if (state == State.PARTY) {
                int ticks = entity == null ? 0 : entity.ticksExisted;
                float x = MathHelper.cos(ticks);
                float y = MathHelper.sin(ticks);
                head.rotationPointX = x;
                head.rotationPointY = 15.69F + y;
                head.rotateAngleX = 0.0F;
                head.rotateAngleY = 0.0F;
                head.rotateAngleZ = MathHelper.sin(ticks) * 0.4F;
                body.rotationPointX = x;
                body.rotationPointY = 16.5F + y;
                wingLeft.rotateAngleZ = -0.0873F - ageInTicks;
                wingLeft.rotationPointX = 1.5F + x;
                wingLeft.rotationPointY = 16.94F + y;
                wingRight.rotateAngleZ = 0.0873F + ageInTicks;
                wingRight.rotationPointX = -1.5F + x;
                wingRight.rotationPointY = 16.94F + y;
                tail.rotationPointX = x;
                tail.rotationPointY = 21.07F + y;
                return;
            }
            legLeft.rotateAngleX += MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
            legRight.rotateAngleX += MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        }
        head.rotationPointY = 15.69F + bob;
        tail.rotateAngleX = 1.015F + MathHelper.cos(limbSwing * 0.6662F) * 0.3F * limbSwingAmount;
        tail.rotationPointY = 21.07F + bob;
        body.rotationPointY = 16.5F + bob;
        wingLeft.rotateAngleZ = -0.0873F - ageInTicks;
        wingLeft.rotationPointY = 16.94F + bob;
        wingRight.rotateAngleZ = 0.0873F + ageInTicks;
        wingRight.rotationPointY = 16.94F + bob;
        legLeft.rotationPointY = 22.0F + bob;
        legRight.rotationPointY = 22.0F + bob;
    }

    private void resetPose() {
        feather.rotateAngleX = -0.2214F;
        body.rotateAngleX = 0.4937F;
        wingLeft.rotateAngleX = WING_ANGLE;
        wingLeft.rotateAngleY = -(float) Math.PI;
        wingRight.rotateAngleX = WING_ANGLE;
        wingRight.rotateAngleY = -(float) Math.PI;
        legLeft.rotateAngleX = -0.0299F;
        legRight.rotateAngleX = -0.0299F;
        legLeft.rotationPointY = 22.0F;
        legRight.rotationPointY = 22.0F;
        legLeft.rotateAngleZ = 0.0F;
        legRight.rotateAngleZ = 0.0F;
    }

    @Override
    public void setLivingAnimations(EntityLivingBase living, float limbSwing, float limbSwingAmount, float partialTicks) {
        resetPose();
        if (!(living instanceof EntityRiftBird)) {
            state = State.STANDING;
            return;
        }
        EntityRiftBird bird = (EntityRiftBird) living;
        if (bird.isPartying()) {
            legLeft.rotateAngleZ = -0.34906584F;
            legRight.rotateAngleZ = 0.34906584F;
            state = State.PARTY;
        } else if (bird.isSitting()) {
            head.rotationPointY = 17.59F;
            tail.rotateAngleX = 1.5388988F;
            tail.rotationPointY = 22.97F;
            body.rotationPointY = 18.4F;
            wingLeft.rotateAngleZ = -0.0873F;
            wingLeft.rotationPointY = 18.84F;
            wingRight.rotateAngleZ = 0.0873F;
            wingRight.rotationPointY = 18.84F;
            ++legLeft.rotationPointY;
            ++legRight.rotationPointY;
            ++legLeft.rotateAngleX;
            ++legRight.rotateAngleX;
            state = State.SITTING;
        } else if (bird.isFlying()) {
            legLeft.rotateAngleX += (float) Math.PI * 2.0F / 9.0F;
            legRight.rotateAngleX += (float) Math.PI * 2.0F / 9.0F;
            state = State.FLYING;
        } else {
            state = State.STANDING;
        }
    }
}
