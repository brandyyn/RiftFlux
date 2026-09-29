package com.voidsrift.riftflux.aquaticabyss.client;

import com.voidsrift.riftflux.aquaticabyss.entity.EntitySerpent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/** Sea serpent model (1.1.1 {@code ModelSerpentA}); its segments follow the entity's bone chain. */
@SideOnly(Side.CLIENT)
public class ModelSerpent extends ModelAquatic {
    private static final int[] PART_HEIGHT = EntitySerpent.PART_HEIGHT;
    private static final int[] PART_LENGTH = EntitySerpent.PART_LENGTH;
    private static final float[] TOP_FIN_Y = {-6.0F, -4.0F, -1.0F, -1.0F, 1.5F, 2.5F};
    private static final float[] TOP_FIN_Z = {13.0F, 13.0F, 10.0F, 8.0F, 8.0F, 8.0F};

    private final ModelJoint head;
    private final ModelJoint mouth;
    private final ModelJoint[] body = new ModelJoint[4];
    private final ModelJoint[] tail = new ModelJoint[3];
    private final ModelRenderer fin1;
    private final ModelRenderer fin2;
    private final ModelRenderer fin3;
    private final ModelRenderer fin4;
    private final ModelRenderer[][] tailFin = new ModelRenderer[2][3];
    private final ModelRenderer[] topFin = new ModelRenderer[6];
    private final ModelJoint[] anatomy;

    public ModelSerpent() {
        textureWidth = 128;
        textureHeight = 128;
        head = new ModelJoint(this, 0, 0);
        head.addBox(-5.0F, -4.0F, -18.0F, 10, PART_HEIGHT[0], PART_LENGTH[0]);
        head.setRotationPoint(0.0F, 17.0F, 0.0F);
        mouth = new ModelJoint(this, 38, 0);
        mouth.addBox(-4.0F, -2.0F, -16.0F, 8, 2, 16);
        mouth.setRotationPoint(0.0F, 6.0F, 0.0F);
        head.addChild(mouth);
        body[0] = new ModelJoint(this, 0, 26);
        body[0].addBox(-8.0F, -7.0F, 0.0F, 16, PART_HEIGHT[1], PART_LENGTH[1]);
        head.addChild(body[0]);
        body[1] = new ModelJoint(this, 0, 64);
        body[1].addBox(-6.0F, -5.0F, 0.0F, 12, PART_HEIGHT[2], PART_LENGTH[2]);
        body[1].setRotationPoint(0.0F, 0.0F, 23.0F);
        body[0].addChild(body[1]);
        body[2] = new ModelJoint(this, 56, 18);
        body[2].addBox(-5.0F, -3.0F, 0.0F, 10, PART_HEIGHT[3], PART_LENGTH[3]);
        body[2].setRotationPoint(0.0F, 0.0F, 23.0F);
        body[1].addChild(body[2]);
        body[3] = new ModelJoint(this, 66, 50);
        body[3].addBox(-4.0F, -1.0F, 0.0F, 8, PART_HEIGHT[4], PART_LENGTH[4]);
        body[3].setRotationPoint(0.0F, 0.0F, 19.0F);
        body[2].addChild(body[3]);
        tail[0] = new ModelJoint(this, 30, 100);
        tail[0].addBox(-3.0F, 1.0F, 0.0F, 6, PART_HEIGHT[5], PART_LENGTH[5]);
        tail[0].setRotationPoint(0.0F, 0.0F, 13.0F);
        body[3].addChild(tail[0]);
        tail[1] = new ModelJoint(this, 58, 104);
        tail[1].addBox(-2.5F, 2.0F, 0.0F, 5, PART_HEIGHT[6], PART_LENGTH[6]);
        tail[1].setRotationPoint(0.0F, 0.0F, 15.0F);
        tail[0].addChild(tail[1]);
        tail[2] = new ModelJoint(this, 0, 100);
        tail[2].addBox(-2.0F, 3.0F, 0.0F, 4, PART_HEIGHT[7], PART_LENGTH[7]);
        tail[2].setRotationPoint(0.0F, 0.0F, 17.0F);
        tail[1].addChild(tail[2]);
        fin1 = new ModelRenderer(this, 96, 0);
        fin1.addBox(-1.0F, 0.0F, -6.0F, 2, 16, 12);
        fin1.setRotationPoint(-5.0F, 2.0F, 14.0F);
        body[0].addChild(fin1);
        fin2 = new ModelRenderer(this, 96, 0);
        fin2.mirror = true;
        fin2.addBox(-1.0F, 0.0F, -6.0F, 2, 16, 12);
        fin2.setRotationPoint(5.0F, 2.0F, 14.0F);
        body[0].addChild(fin2);
        fin3 = new ModelRenderer(this, 0, 26);
        fin3.addBox(-0.5F, 0.0F, -4.0F, 1, 10, 8);
        fin3.setRotationPoint(-2.0F, 4.0F, 8.0F);
        body[3].addChild(fin3);
        fin4 = new ModelRenderer(this, 0, 26);
        fin4.mirror = true;
        fin4.addBox(-0.5F, 0.0F, -4.0F, 1, 10, 8);
        fin4.setRotationPoint(2.0F, 4.0F, 8.0F);
        body[3].addChild(fin4);

        for (int i = 0; i < tailFin.length; ++i) {
            boolean left = i == 0;
            for (int j = 0; j < tailFin[i].length; ++j) {
                int k = j * 2;
                int length = 22 - k;
                tailFin[i][j] = new ModelRenderer(this, 48 + k, 72);
                tailFin[i][j].mirror = !left;
                tailFin[i][j].addBox(left ? -length : 0.0F, 4.0F, -2.0F, length, 2, 4);
                tailFin[i][j].setRotationPoint(0.0F, 0.0F, j * 7.0F + 3.0F);
                tail[2].addChild(tailFin[i][j]);
            }
        }

        for (int i = 0; i < topFin.length; ++i) {
            topFin[i] = new ModelRenderer(this, 72, 78);
            if (i < 3) {
                topFin[i].addBox(-0.5F, -8.0F, -4.0F, 1, 16, 8);
            } else {
                topFin[i].setTextureOffset(0, 0).addBox(-0.5F, -4.0F, -2.0F, 1, 8, 4);
            }
            topFin[i].setRotationPoint(0.0F, TOP_FIN_Y[i], TOP_FIN_Z[i]);
        }
        for (int i = 0; i < body.length; ++i) {
            body[i].addChild(topFin[i]);
        }
        for (int i = 0; i < tail.length - 1; ++i) {
            tail[i].addChild(topFin[body.length + i]);
        }

        anatomy = new ModelJoint[]{head, body[0], body[1], body[2], body[3], tail[0], tail[1], tail[2]};
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
                       float headPitch, float scale) {
        setAngles();
        animate((EntitySerpent)entity, ageInTicks);
        head.render(scale);
    }

    private void setAngles() {
        for (ModelJoint joint : anatomy) {
            setRotation(joint, 0.0F, 0.0F, 0.0F);
            setRotation(joint.getModel(), 0.0F, 0.0F, 0.0F);
        }

        setRotation(mouth, 0.02617994F, 0.0F, 0.0F);
        setRotation(fin1, (float)Math.PI / 5F, -0.15707964F, (float)Math.PI / 3F);
        setRotation(fin2, (float)Math.PI / 5F, 0.15707964F, -(float)Math.PI / 3F);
        setRotation(fin3, fin1.rotateAngleX, fin1.rotateAngleY, fin1.rotateAngleZ);
        setRotation(fin4, fin2.rotateAngleX, fin2.rotateAngleY, fin2.rotateAngleZ);
        for (int i = 0; i < tailFin[0].length; ++i) {
            setRotation(tailFin[0][i], 0.0F, (float)Math.PI / 4F, 0.0F);
            setRotation(tailFin[1][i], 0.0F, -(float)Math.PI / 4F, 0.0F);
        }
        for (ModelRenderer fin : topFin) {
            setRotation(fin, -1.2566371F, 0.0F, 0.0F);
        }
    }

    private void animate(EntitySerpent serpent, float ageInTicks) {
        serpent.resetBoneAngles();
        serpent.updatePitchRotations(partialTick);
        serpent.updateYawRotations(partialTick);
        float breatheAnim = MathHelper.sin(ageInTicks * 0.1F);
        float degToRad = (float)Math.PI / 180F;

        for (int i = 0; i < anatomy.length; ++i) {
            ModelRenderer model = anatomy[i].getModel();
            model.rotateAngleX += serpent.getBoneList()[i].getRotation().x * degToRad;
            model.rotateAngleY += serpent.getBoneList()[i].getRotation().y * degToRad;
        }

        mouth.rotateAngleX += Math.max(0.0F, breatheAnim) * 0.05F;
        fin1.rotateAngleZ += breatheAnim * 0.1F;
        fin2.rotateAngleZ -= breatheAnim * 0.1F;
        fin3.rotateAngleZ -= breatheAnim * 0.2F;
        fin4.rotateAngleZ += breatheAnim * 0.2F;
        for (int i = 0; i < 2; ++i) {
            tailFin[i][0].rotateAngleZ += tail[2].rotateAngleX * 0.4F;
            tailFin[i][1].rotateAngleZ -= tail[2].rotateAngleX * 0.4F;
            tailFin[i][2].rotateAngleZ += tail[2].rotateAngleX * 0.4F;
        }
    }
}
