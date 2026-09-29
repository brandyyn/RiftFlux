package com.voidsrift.riftflux.aquaticabyss.client;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/** Seahorse model (1.1.1 {@code ModelSeahorse}). The inflated copy draws the eye layer. */
@SideOnly(Side.CLIENT)
public class ModelSeahorse extends ModelAquatic {
    private static final float PI = (float)Math.PI;

    private final ModelRenderer base;
    private final ModelRenderer body;
    private final ModelRenderer neck1;
    private final ModelRenderer neck2;
    private final ModelJoint head;
    private final ModelRenderer snout;
    private final ModelRenderer crown;
    private final ModelRenderer butt;
    private final ModelRenderer fin;
    private final ModelRenderer[] tail = new ModelRenderer[6];
    private final ModelRenderer[] posedParts;

    public ModelSeahorse() {
        this(0.0F);
    }

    public ModelSeahorse(float headInflate) {
        textureWidth = 64;
        textureHeight = 64;
        base = new ModelRenderer(this);
        base.setRotationPoint(0.0F, 4.0F, 0.0F);
        body = new ModelRenderer(this, 0, 0);
        body.addBox(-2.5F, -4.0F, -4.0F, 5, 8, 8);
        base.addChild(body);
        neck1 = new ModelRenderer(this, 0, 16);
        neck1.addBox(-2.0F, -6.0F, -6.0F, 4, 6, 6);
        neck1.setRotationPoint(0.0F, -4.0F, 3.5F);
        body.addChild(neck1);
        neck2 = new ModelRenderer(this, 0, 28);
        neck2.addBox(-1.5F, -8.0F, -4.0F, 3, 8, 4);
        neck2.setRotationPoint(0.0F, -5.0F, 0.0F);
        neck1.addChild(neck2);
        head = new ModelJoint(this, 0, 40);
        head.addBox(-2.0F, -2.5F, -7.0F, 4, 5, 7, headInflate);
        head.setRotationPoint(0.0F, -9.0F, 0.5F);
        neck2.addChild(head);
        snout = new ModelRenderer(this, 0, 52);
        snout.addBox(-1.0F, -1.0F, -6.0F, 2, 2, 6);
        snout.setRotationPoint(0.0F, 1.0F, -7.0F);
        head.addChild(snout);
        crown = new ModelRenderer(this, 14, 16);
        crown.addBox(-1.0F, -2.0F, -1.5F, 2, 2, 3);
        crown.setRotationPoint(0.0F, -1.5F, -3.0F);
        head.addChild(crown);
        butt = new ModelRenderer(this, 26, 0);
        butt.addBox(-2.0F, 0.0F, -3.0F, 4, 6, 6);
        butt.setRotationPoint(0.0F, 1.0F, 0.0F);
        body.addChild(butt);
        fin = new ModelRenderer(this, 24, 12);
        fin.addBox(-0.5F, -3.0F, 0.0F, 1, 6, 4, -0.1F);
        fin.setRotationPoint(0.0F, 2.5F, 2.5F);
        butt.addChild(fin);
        tail[0] = new ModelRenderer(this, 46, 0);
        tail[0].addBox(-1.5F, 0.0F, -2.0F, 3, 10, 4);
        tail[0].setRotationPoint(0.0F, 5.0F, 0.5F);
        butt.addChild(tail[0]);
        tail[1] = new ModelRenderer(this, 34, 12);
        tail[1].addBox(-1.0F, 0.0F, -3.0F, 2, 8, 3);
        tail[1].setRotationPoint(0.0F, 10.0F, 1.5F);
        tail[0].addChild(tail[1]);
        tail[2] = new ModelRenderer(this, 44, 14);
        tail[2].addBox(-1.0F, 0.0F, -2.0F, 2, 8, 2, -0.1F);
        tail[2].setRotationPoint(0.0F, 8.0F, 0.0F);
        tail[1].addChild(tail[2]);
        tail[3] = new ModelRenderer(this, 52, 14);
        tail[3].addBox(-1.0F, 0.0F, -2.0F, 2, 5, 2, -0.2F);
        tail[3].setRotationPoint(0.0F, 8.0F, 0.0F);
        tail[2].addChild(tail[3]);
        tail[4] = new ModelRenderer(this, 0, 0);
        tail[4].addBox(-0.5F, 0.0F, -1.0F, 1, 3, 1);
        tail[4].setRotationPoint(0.0F, 4.8F, -0.5F);
        tail[3].addChild(tail[4]);
        tail[5] = new ModelRenderer(this, 0, 4);
        tail[5].addBox(-0.5F, 0.0F, -1.0F, 1, 3, 1, -0.05F);
        tail[5].setRotationPoint(0.0F, 3.0F, 0.0F);
        tail[4].addChild(tail[5]);
        posedParts = new ModelRenderer[]{body, neck1, neck2, head, head.getModel(), snout, crown, butt, fin,
                tail[0], tail[1], tail[2], tail[3], tail[4], tail[5]};
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
                       float headPitch, float scale) {
        setAngles();
        animate(limbSwing, limbSwingAmount, ageInTicks);
        base.render(scale);
    }

    private void setAngles() {
        for (ModelRenderer part : posedParts) {
            setRotation(part, 0.0F, 0.0F, 0.0F);
        }
        body.rotateAngleX += -PI / 8.0F;
        neck1.rotateAngleX += PI / 16.0F;
        neck2.rotateAngleX += PI / 4.0F;
        head.rotateAngleX += PI / 24.0F;
        crown.rotateAngleX += -PI / 10.0F;
        butt.rotateAngleX += PI / 5.0F;
        fin.rotateAngleX += -PI / 9.0F;
        tail[0].rotateAngleX += PI / 20.0F;
        tail[1].rotateAngleX += -PI / 3.5F;
        tail[2].rotateAngleX += -PI / 2.5F;
        tail[3].rotateAngleX += -PI / 2.3F;
        tail[4].rotateAngleX += -PI / 2.5F;
        tail[5].rotateAngleX += -PI / 2.3F;
    }

    private void animate(float limbSwing, float limbSwingAmount, float ageInTicks) {
        float breatheAnim = MathHelper.sin(ageInTicks * 0.08F);
        float moveAnim = MathHelper.sin(limbSwing * 0.4F) * limbSwingAmount;
        neck1.rotateAngleX += breatheAnim * 0.04F;
        head.rotateAngleX += breatheAnim * 0.02F;
        for (ModelRenderer model : tail) {
            model.rotateAngleX += -breatheAnim * 0.06F;
        }

        body.rotateAngleX += limbSwingAmount * 0.2F;
        neck1.rotateAngleX += moveAnim * 0.03F;
        neck2.rotateAngleX += moveAnim * 0.03F;
        head.rotateAngleX += -limbSwingAmount * 0.25F;
        head.rotateAngleX += -moveAnim * 0.06F;
        for (ModelRenderer model : tail) {
            model.rotateAngleX += limbSwingAmount * 0.1F + moveAnim * 0.1F;
        }
    }
}
