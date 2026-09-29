package com.voidsrift.riftflux.aquaticabyss.client;

import com.voidsrift.riftflux.aquaticabyss.entity.EntityBillfish;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/** Sailfish/Swordfish model (1.1.1 {@code ModelBillfish}); bill and fins switch per species. */
@SideOnly(Side.CLIENT)
public class ModelBillfish extends ModelAquatic {
    private final ModelRenderer head;
    private final ModelRenderer mouth;
    private final ModelRenderer sword;
    private final ModelRenderer nose;
    private final ModelRenderer body1;
    private final ModelRenderer body2;
    private final ModelRenderer body3;
    private final ModelRenderer topTail;
    private final ModelRenderer bottomTail;
    private final ModelRenderer fin1;
    private final ModelRenderer fin2;
    private final ModelRenderer fin3;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer sailFin1;
    private final ModelRenderer sailFin2;
    private final ModelRenderer[] anatomy;
    private final ModelRenderer[] allParts;

    public ModelBillfish() {
        textureWidth = 128;
        textureHeight = 64;
        head = new ModelJoint(this, 0, 23);
        head.addBox(-1.5F, 0.0F, -7.0F, 3, 5, 7);
        head.setRotationPoint(0.0F, 15.0F, 0.0F);
        mouth = new ModelRenderer(this, 18, 23);
        mouth.addBox(-1.0F, 0.0F, -6.0F, 2, 1, 6);
        mouth.setRotationPoint(0.0F, 4.75F, -0.5F);
        head.addChild(mouth);
        sword = new ModelRenderer(this, 35, 24);
        sword.addBox(-0.5F, -14.0F, -0.5F, 1, 14, 1, 0.1F);
        sword.setRotationPoint(0.0F, 4.0F, -7.0F);
        head.addChild(sword);
        nose = new ModelRenderer(this, 40, 24);
        nose.addBox(-0.5F, -8.0F, -0.5F, 1, 8, 1, 0.1F);
        nose.setRotationPoint(0.0F, 4.0F, -7.0F);
        head.addChild(nose);
        body1 = new ModelRenderer(this, 0, 0);
        body1.addBox(-2.5F, 0.0F, 0.0F, 5, 9, 14);
        body1.setRotationPoint(0.0F, -1.5F, -1.0F);
        head.addChild(body1);
        body2 = new ModelRenderer(this, 38, 0);
        body2.addBox(-2.0F, 0.0F, 0.0F, 4, 7, 14);
        body2.setRotationPoint(0.0F, 1.0F, 12.0F);
        body1.addChild(body2);
        body3 = new ModelRenderer(this, 74, 0);
        body3.addBox(-1.0F, 0.0F, 0.0F, 2, 4, 12);
        body3.setRotationPoint(0.0F, 1.0F, 12.0F);
        body2.addChild(body3);
        topTail = new ModelRenderer(this, 91, 0);
        topTail.addBox(-0.5F, -1.5F, 0.0F, 1, 3, 8);
        topTail.setRotationPoint(0.0F, 2.0F, 9.5F);
        body3.addChild(topTail);
        bottomTail = new ModelRenderer(this, 110, 0);
        bottomTail.addBox(-0.5F, -1.5F, 0.0F, 1, 3, 8);
        bottomTail.setRotationPoint(0.0F, 2.0F, 9.0F);
        body3.addChild(bottomTail);
        fin1 = new ModelRenderer(this, 0, 35);
        fin1.addBox(-0.5F, 0.0F, -1.5F, 1, 6, 3);
        fin1.setRotationPoint(-2.0F, 8.0F, 3.0F);
        body1.addChild(fin1);
        fin2 = new ModelRenderer(this, 0, 35);
        fin2.mirror = true;
        fin2.addBox(-0.5F, 0.0F, -1.5F, 1, 6, 3);
        fin2.setRotationPoint(2.0F, 8.0F, 3.0F);
        body1.addChild(fin2);
        fin3 = new ModelRenderer(this, 9, 35);
        fin3.addBox(-0.5F, 0.0F, -1.5F, 1, 4, 3);
        fin3.setRotationPoint(0.0F, 6.0F, 7.0F);
        body2.addChild(fin3);
        dorsalFin = new ModelRenderer(this, 18, 34);
        dorsalFin.addBox(-0.5F, -7.0F, -2.0F, 1, 7, 4);
        dorsalFin.setRotationPoint(0.0F, 1.0F, 4.0F);
        body1.addChild(dorsalFin);
        sailFin1 = new ModelRenderer(this, 45, 8);
        sailFin1.addBox(0.0F, -12.0F, 0.0F, 0, 12, 14);
        body1.addChild(sailFin1);
        sailFin2 = new ModelRenderer(this, 74, 9);
        sailFin2.addBox(0.0F, -13.0F, 0.0F, 0, 13, 12);
        sailFin2.setRotationPoint(0.0F, 0.0F, 1.0F);
        body2.addChild(sailFin2);
        anatomy = new ModelRenderer[]{head, body1, body2, body3};
        allParts = new ModelRenderer[]{head, mouth, sword, nose, body1, body2, body3, topTail, bottomTail,
                fin1, fin2, fin3, dorsalFin, sailFin1, sailFin2};
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
                       float headPitch, float scale) {
        EntityBillfish billfish = (EntityBillfish)entity;
        sword.showModel = billfish.sword;
        nose.showModel = !billfish.sword;
        dorsalFin.showModel = !billfish.sail;
        sailFin1.showModel = sailFin2.showModel = billfish.sail;
        setAngles();
        animate(billfish, ageInTicks);
        head.render(scale);
    }

    private void setAngles() {
        for (ModelRenderer part : allParts) {
            setRotation(part, 0.0F, 0.0F, 0.0F);
        }
        mouth.rotateAngleX += 0.07853982F;
        sword.rotateAngleX += (float)Math.PI / 2F;
        nose.rotateAngleX += (float)Math.PI / 2F;
        topTail.rotateAngleX += 0.9666439F;
        bottomTail.rotateAngleX += -0.8975979F;
        fin1.rotateAngleX += 0.2617994F;
        fin1.rotateAngleZ += (float)Math.PI / 6F;
        fin2.rotateAngleX += 0.2617994F;
        fin2.rotateAngleZ += -(float)Math.PI / 6F;
        fin3.rotateAngleX += (float)Math.PI / 8F;
        dorsalFin.rotateAngleX += -(float)Math.PI / 8F;
    }

    private void animate(EntityBillfish billfish, float ageInTicks) {
        billfish.resetBoneAngles();
        billfish.updatePitchRotations(partialTick);
        billfish.updateYawRotations(partialTick);
        float breatheAnim = MathHelper.sin(ageInTicks * 0.12F);
        float degToRad = (float)Math.PI / 180F;

        for (int i = 0; i < anatomy.length; ++i) {
            anatomy[i].rotateAngleX += billfish.getBoneList()[i].getRotation().x * degToRad;
            anatomy[i].rotateAngleY += billfish.getBoneList()[i].getRotation().y * degToRad;
        }

        mouth.rotateAngleX += breatheAnim * 0.03F;
        fin1.rotateAngleZ += breatheAnim * 0.05F;
        fin2.rotateAngleZ += -breatheAnim * 0.05F;
    }
}
