package com.voidsrift.riftflux.occultwhispers.client;


import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

@SideOnly(value=Side.CLIENT)
public class Modelspriggan
extends ModelSprigBase {
    ModelRenderer head;
    ModelRenderer headeyes;
    ModelRenderer headaccessory;
    ModelRenderer neck;
    ModelRenderer bodytop;
    ModelRenderer bodymiddle;
    ModelRenderer bodymiddlebutton;
    ModelRenderer bodybottom;
    ModelRenderer rightchest;
    ModelRenderer leftchest;
    public ModelRenderer rightarm;
    public ModelRenderer leftarm;
    ModelRenderer rightleg;
    ModelRenderer leftleg;
    ModelRenderer headhorns;
    ModelRenderer headhornslong1;
    ModelRenderer headhornslong2;
    ModelRenderer mantle;
    ModelRenderer rightarmlower;
    ModelRenderer leftarmlower;
    ModelRenderer spine;
    ModelRenderer rightleglower;
    ModelRenderer leftleglower;
    private float swingProgress;

    public Modelspriggan() {
        this.textureWidth = 128;
        this.textureHeight = 64;
        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-3.0f, -6.0f, -3.0f, 6, 6, 6);
        this.head.setRotationPoint(0.0f, 1.0f, 0.0f);
        this.head.setTextureSize(64, 32);
        this.setRotation(this.head, 0.0f, 0.0f, 0.0f);
        this.headeyes = new ModelRenderer(this, 24, 0);
        this.headeyes.addBox(-3.0f, -6.0f, -3.1f, 6, 6, 0);
        this.headeyes.setRotationPoint(0.0f, 1.0f, 0.0f);
        this.headeyes.setTextureSize(64, 32);
        this.setRotation(this.headeyes, 0.0f, 0.0f, 0.0f);
        this.headaccessory = new ModelRenderer(this, 36, 0);
        this.headaccessory.addBox(-3.5f, -6.5f, -3.5f, 7, 7, 7);
        this.headaccessory.setRotationPoint(0.0f, 1.0f, 0.0f);
        this.headaccessory.setTextureSize(64, 32);
        this.setRotation(this.headaccessory, 0.0f, 0.0f, 0.0f);
        this.neck = new ModelRenderer(this, 0, 12);
        this.neck.addBox(-1.0f, -1.0f, -1.0f, 2, 2, 2);
        this.neck.setRotationPoint(0.0f, 1.0f, 0.0f);
        this.neck.setTextureSize(64, 32);
        this.setRotation(this.neck, 0.0f, 0.0f, 0.0f);
        this.bodytop = new ModelRenderer(this, 0, 16);
        this.bodytop.addBox(-2.5f, 0.0f, -1.5f, 5, 6, 3);
        this.bodytop.setRotationPoint(0.0f, 1.0f, 0.0f);
        this.bodytop.setTextureSize(64, 32);
        this.setRotation(this.bodytop, -0.0872665f, 0.0f, 0.0f);
        this.bodymiddle = new ModelRenderer(this, 0, 25);
        this.bodymiddle.addBox(-2.0f, 5.5f, -1.5f, 4, 3, 2);
        this.bodymiddle.setRotationPoint(0.0f, 1.0f, 0.0f);
        this.bodymiddle.setTextureSize(64, 32);
        this.setRotation(this.bodymiddle, 0.0f, 0.0f, 0.0f);
        this.bodymiddlebutton = new ModelRenderer(this, 0, 25);
        this.bodymiddlebutton.addBox(-0.5f, 6.0f, -1.6f, 1, 2, 0);
        this.bodymiddlebutton.setRotationPoint(0.0f, 1.0f, 0.0f);
        this.bodymiddlebutton.setTextureSize(64, 32);
        this.setRotation(this.bodymiddlebutton, 0.0f, 0.0f, 0.0f);
        this.bodybottom = new ModelRenderer(this, 0, 30);
        this.bodybottom.addBox(-3.0f, 8.0f, -2.5f, 6, 3, 3);
        this.bodybottom.setRotationPoint(0.0f, 1.0f, 0.0f);
        this.bodybottom.setTextureSize(64, 32);
        this.setRotation(this.bodybottom, 0.0872665f, 0.0f, 0.0f);
        this.rightchest = new ModelRenderer(this, 0, 36);
        this.rightchest.addBox(-1.0f, -1.0f, -1.0f, 2, 2, 2);
        this.rightchest.setRotationPoint(-1.3f, 3.0f, -1.5f);
        this.rightchest.setTextureSize(64, 32);
        this.setRotation(this.rightchest, 0.7853982f, 0.1745329f, 0.0872665f);
        this.leftchest = new ModelRenderer(this, 0, 36);
        this.leftchest.mirror = true;
        this.leftchest.addBox(-1.0f, -1.0f, -1.0f, 2, 2, 2);
        this.leftchest.setRotationPoint(1.3f, 3.0f, -1.5f);
        this.leftchest.setTextureSize(64, 32);
        this.setRotation(this.leftchest, 0.7853982f, -0.1745329f, -0.0872665f);
        rightarm = new ModelRenderer(this, 16, 12);
        rightarm.addBox(-2.0f, -1.0f, -1.0f, 2, 7, 2);
        rightarm.setRotationPoint(-2.5f, 2.5f, 0.0f);
        rightarm.setTextureSize(64, 32);
        this.setRotation(rightarm, 0.0f, 0.0f, 0.2617994f);
        leftarm = new ModelRenderer(this, 16, 12);
        this.leftarm.mirror = true;
        leftarm.addBox(0.0f, -1.0f, -1.0f, 2, 7, 2);
        leftarm.setRotationPoint(2.5f, 2.5f, 0.0f);
        leftarm.setTextureSize(64, 32);
        this.setRotation(leftarm, 0.0f, 0.0f, -0.2617994f);
        this.rightleg = new ModelRenderer(this, 24, 12);
        this.rightleg.addBox(-1.5f, -1.5f, -1.5f, 3, 8, 3);
        this.rightleg.setRotationPoint(-2.0f, 11.0f, 0.0f);
        this.rightleg.setTextureSize(64, 32);
        this.setRotation(this.rightleg, -0.2617994f, 0.0f, -0.0872665f);
        this.leftleg = new ModelRenderer(this, 24, 12);
        this.leftleg.addBox(-1.5f, -1.5f, -1.5f, 3, 8, 3);
        this.leftleg.setRotationPoint(2.0f, 11.0f, 0.0f);
        this.leftleg.setTextureSize(64, 32);
        this.setRotation(this.leftleg, -0.2617994f, 0.0f, 0.0872665f);
        this.headhorns = new ModelRenderer(this, 36, 14);
        this.headhorns.addBox(-4.0f, -7.0f, -4.0f, 8, 8, 8);
        this.headhorns.setRotationPoint(0.0f, 1.0f, 0.0f);
        this.headhorns.setTextureSize(64, 32);
        this.setRotation(this.headhorns, 0.0f, 0.0f, 0.0f);
        this.headhornslong1 = new ModelRenderer(this, 36, 30);
        this.headhornslong1.addBox(-6.0f, -10.0f, -3.0f, 12, 5, 5);
        this.headhornslong1.setRotationPoint(0.0f, 1.0f, 0.0f);
        this.headhornslong1.setTextureSize(64, 32);
        this.setRotation(this.headhornslong1, 0.0f, 0.0f, 0.0f);
        this.headhornslong2 = new ModelRenderer(this, 36, 40);
        this.headhornslong2.addBox(-9.0f, -7.0f, -1.0f, 18, 5, 5);
        this.headhornslong2.setRotationPoint(0.0f, 1.0f, 0.0f);
        this.headhornslong2.setTextureSize(64, 32);
        this.setRotation(this.headhornslong2, 0.0f, 0.0f, 0.0f);
        this.mantle = new ModelRenderer(this, 82, 0);
        this.mantle.addBox(-5.0f, -1.5f, -2.0f, 10, 4, 4);
        this.mantle.setRotationPoint(0.0f, 1.0f, 0.0f);
        this.mantle.setTextureSize(64, 32);
        this.setRotation(this.mantle, 0.0f, 0.0f, 0.0f);
        this.rightarmlower = new ModelRenderer(this, 82, 8);
        this.rightarmlower.addBox(-5.0f, 3.0f, -1.5f, 2, 7, 3);
        this.rightarmlower.setRotationPoint(-2.5f, 2.5f, 0.0f);
        this.rightarmlower.setTextureSize(64, 32);
        this.setRotation(this.rightarmlower, 0.0f, 0.0f, -0.2617994f);
        this.convertToChild(rightarm, this.rightarmlower);
        this.leftarmlower = new ModelRenderer(this, 82, 8);
        this.leftarmlower.mirror = true;
        this.leftarmlower.addBox(3.0f, 3.0f, -1.5f, 2, 7, 3);
        this.leftarmlower.setRotationPoint(2.5f, 2.5f, 0.0f);
        this.leftarmlower.setTextureSize(64, 32);
        this.setRotation(this.leftarmlower, 0.0f, 0.0f, 0.2617994f);
        this.convertToChild(leftarm, this.leftarmlower);
        this.spine = new ModelRenderer(this, 82, 18);
        this.spine.addBox(-0.5f, 0.0f, 1.5f, 1, 10, 4);
        this.spine.setRotationPoint(0.0f, 1.0f, 0.0f);
        this.spine.setTextureSize(64, 32);
        this.setRotation(this.spine, -0.0872665f, 0.0f, 0.0f);
        this.rightleglower = new ModelRenderer(this, 110, 0);
        this.rightleglower.addBox(-0.5f, 4.5f, 2.0f, 3, 8, 2);
        this.rightleglower.setRotationPoint(-2.0f, 11.0f, 0.0f);
        this.rightleglower.setTextureSize(64, 32);
        this.setRotation(this.rightleglower, -0.3490659f, 0.0f, 0.0872665f);
        this.leftleglower = new ModelRenderer(this, 110, 0);
        this.leftleglower.mirror = true;
        this.leftleglower.addBox(-2.5f, 4.5f, 2.0f, 3, 8, 2);
        this.leftleglower.setRotationPoint(2.0f, 11.0f, 0.0f);
        this.leftleglower.setTextureSize(64, 32);
        this.setRotation(this.leftleglower, -0.3490659f, 0.0f, -0.0872665f);
        this.convertToChild(this.head, this.headhorns);
        this.convertToChild(this.head, this.headhornslong1);
        this.convertToChild(this.head, this.headhornslong2);
        this.convertToChild(this.rightleg, this.rightleglower);
        this.convertToChild(this.leftleg, this.leftleglower);
    }

    @Override
    public void render(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        super.render(entityIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entityIn);
        this.head.render(scale);
        this.headaccessory.render(scale);
        this.neck.render(scale);
        this.bodytop.render(scale);
        this.bodymiddle.render(scale);
        this.bodymiddlebutton.render(scale);
        this.bodybottom.render(scale);
        this.rightchest.render(scale);
        this.leftchest.render(scale);
        rightarm.render(scale);
        leftarm.render(scale);
        this.rightleg.render(scale);
        this.leftleg.render(scale);
        this.mantle.render(scale);
        this.spine.render(scale);
        if (entityIn.ticksExisted % 60 == 0 && limbSwingAmount <= 0.1f) {
            this.headeyes.render(scale);
        }
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        this.head.rotateAngleY = netHeadYaw / 57.295776f;
        this.head.rotateAngleX = headPitch / 57.295776f;
        this.headeyes.rotateAngleY = this.head.rotateAngleY;
        this.headeyes.rotateAngleX = this.head.rotateAngleX;
        this.headaccessory.rotateAngleY = this.head.rotateAngleY;
        this.headaccessory.rotateAngleX = this.head.rotateAngleX;
        this.rightarm.rotateAngleX = MathHelper.cos(limbSwing * 0.6662f + (float)Math.PI) * 0.8f * limbSwingAmount * 0.5f;
        this.leftarm.rotateAngleX = MathHelper.cos(limbSwing * 0.6662f) * 0.8f * limbSwingAmount * 0.5f;
        this.rightarm.rotateAngleZ = 0.0f;
        this.leftarm.rotateAngleZ = 0.0f;
        if (this.swingProgress > -9990.0f) {
            this.holdingMelee(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entityIn);
        }
        this.rightarm.rotateAngleZ += MathHelper.cos(ageInTicks * 0.09f) * 0.025f + 0.025f + 0.2617994f;
        this.rightarm.rotateAngleX += MathHelper.sin(ageInTicks * 0.067f) * 0.025f;
        this.leftarm.rotateAngleZ -= MathHelper.cos(ageInTicks * 0.09f) * 0.025f + 0.025f + 0.2617994f;
        this.leftarm.rotateAngleX -= MathHelper.sin(ageInTicks * 0.067f) * 0.025f;
        this.rightleg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662f) * 0.5f * limbSwingAmount;
        this.leftleg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662f + (float)Math.PI) * 0.5f * limbSwingAmount;
        this.rightleg.rotateAngleX -= 0.2617994f;
        this.leftleg.rotateAngleX -= 0.2617994f;
    }

    public void holdingMelee(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        float f6 = this.swingProgress;
        f6 = 1.0f - this.swingProgress;
        f6 *= f6;
        f6 *= f6;
        f6 = 1.0f - f6;
        float f7 = MathHelper.sin(f6 * (float)Math.PI);
        float f8 = MathHelper.sin(this.swingProgress * (float)Math.PI) * -(this.head.rotateAngleX - 0.7f) * 0.75f;
        this.rightarm.rotateAngleX = (float)((double)this.rightarm.rotateAngleX - ((double)f7 * 1.2 + (double)f8));
        this.rightarm.rotateAngleX += this.bodytop.rotateAngleY * 2.0f;
        this.rightarm.rotateAngleZ = MathHelper.sin(this.swingProgress * (float)Math.PI) * -0.4f;
    }
}

