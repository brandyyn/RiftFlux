/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.entity.Entity
 */
package addonDread.models;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelNecroArmor
extends ModelBiped {
    ModelRenderer head;
    ModelRenderer body;
    ModelRenderer rightarm;
    ModelRenderer leftarm;
    ModelRenderer rightleg;
    ModelRenderer leftleg;
    ModelRenderer Shape1;
    ModelRenderer Shape2;
    ModelRenderer Shape3;
    ModelRenderer ToeTipR;
    ModelRenderer Shape5;
    ModelRenderer ToeTipL;
    ModelRenderer TieTop;
    ModelRenderer TieBottom;
    ModelRenderer NecroHoodBack1;
    ModelRenderer NecroHoodBack2;
    ModelRenderer NecroHoodBack3;

    public ModelNecroArmor(float par1) {
        super(par1, 0.0f, 65, 64);
        this.textureWidth = 65;
        this.textureHeight = 64;
        this.Shape1 = new ModelRenderer((ModelBase)this, 0, 32);
        this.Shape1.addBox(0.0f, -2.0f, -2.5f, 5, 1, 5, par1 / 1.9f);
        this.Shape1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape1.setTextureSize(65, 64);
        this.Shape1.mirror = true;
        this.setRotation(this.Shape1, 0.0f, 0.0f, 0.5235988f);
        this.Shape2 = new ModelRenderer((ModelBase)this, 0, 32);
        this.Shape2.addBox(0.0f, 0.0f, -2.5f, 5, 1, 5, par1 / 1.9f);
        this.Shape2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape2.setTextureSize(65, 64);
        this.Shape2.mirror = true;
        this.setRotation(this.Shape2, 0.0f, 0.0f, 0.7872665f);
        this.Shape3 = new ModelRenderer((ModelBase)this, 0, 41);
        this.Shape3.addBox(-2.5f, 5.0f, -2.5f, 5, 2, 5, par1 / 1.5f);
        this.Shape3.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape3.setTextureSize(65, 64);
        this.Shape3.mirror = true;
        this.setRotation(this.Shape3, 0.0f, 0.0f, 0.0f);
        this.Shape5 = new ModelRenderer((ModelBase)this, 0, 41);
        this.Shape5.addBox(-2.5f, 5.0f, -2.5f, 5, 2, 5, par1 / 1.5f);
        this.Shape5.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Shape5.setTextureSize(65, 64);
        this.Shape5.mirror = true;
        this.setRotation(this.Shape5, 0.0f, 0.0f, 0.0f);
        this.ToeTipR = new ModelRenderer((ModelBase)this, 0, 38);
        this.ToeTipR.addBox(-2.0f, 11.0f, -4.0f, 4, 2, 1);
        this.ToeTipR.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.ToeTipR.setTextureSize(65, 64);
        this.ToeTipR.mirror = true;
        this.setRotation(this.ToeTipR, 0.0f, 0.0f, 0.0f);
        this.ToeTipL = new ModelRenderer((ModelBase)this, 0, 38);
        this.ToeTipL.addBox(-2.0f, 11.0f, -4.0f, 4, 2, 1);
        this.ToeTipL.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.ToeTipL.setTextureSize(65, 64);
        this.ToeTipL.mirror = true;
        this.setRotation(this.ToeTipL, 0.0f, 0.0f, 0.0f);
        this.TieTop = new ModelRenderer((ModelBase)this, 22, 32);
        this.TieTop.addBox(1.0f, 1.0f, -3.5f, 1, 1, 1);
        this.TieTop.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.TieTop.setTextureSize(65, 64);
        this.TieTop.mirror = true;
        this.setRotation(this.TieTop, 0.0f, 0.0f, 0.7853982f);
        this.TieBottom = new ModelRenderer((ModelBase)this, 22, 34);
        this.TieBottom.addBox(-0.5f, 2.5f, -3.4f, 1, 5, 1);
        this.TieBottom.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.TieBottom.setTextureSize(65, 64);
        this.TieBottom.mirror = true;
        this.setRotation(this.TieBottom, 0.0f, 0.0f, 0.0f);
        // Exact rear extension geometry from ModelHoodHelmet.Shape1-3. The
        // copied shapes reuse the rear-face region of the Necromancer hood
        // atlas so every face stays on the Necromancer texture.
        this.NecroHoodBack1 = new ModelRenderer((ModelBase)this, 48, 8);
        // Keep the extension just outside the headwear shell.  Starting at
        // exactly z=5.0 puts its inner face on the shell's rear face and
        // causes depth-buffer flicker along the side seam.
        this.NecroHoodBack1.addBox(-3.5f, -8.8f, 5.01f, 7, 5, 1);
        this.NecroHoodBack1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.NecroHoodBack1.setTextureSize(65, 64);
        // Match bipedHeadwear's atlas orientation; mirroring here puts the
        // shell's transparent side strip on the visible right edge.
        this.NecroHoodBack1.mirror = false;
        this.setRotation(this.NecroHoodBack1, 0.0f, 0.0f, 0.0f);
        this.NecroHoodBack2 = new ModelRenderer((ModelBase)this, 48, 8);
        this.NecroHoodBack2.addBox(-3.0f, -8.6f, 6.01f, 6, 3, 1);
        this.NecroHoodBack2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.NecroHoodBack2.setTextureSize(65, 64);
        this.NecroHoodBack2.mirror = false;
        this.setRotation(this.NecroHoodBack2, 0.0f, 0.0f, 0.0f);
        this.NecroHoodBack3 = new ModelRenderer((ModelBase)this, 48, 8);
        this.NecroHoodBack3.addBox(-1.333333f, -8.5f, 7.01f, 3, 1, 1);
        this.NecroHoodBack3.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.NecroHoodBack3.setTextureSize(65, 64);
        this.NecroHoodBack3.mirror = false;
        this.setRotation(this.NecroHoodBack3, 0.0f, 0.0f, 0.0f);
        this.bipedBody.addChild(this.TieBottom);
        this.bipedBody.addChild(this.TieTop);
        this.bipedRightLeg.addChild(this.ToeTipR);
        this.bipedRightLeg.addChild(this.Shape3);
        this.bipedLeftLeg.addChild(this.Shape5);
        this.bipedLeftLeg.addChild(this.ToeTipL);
        this.bipedLeftArm.addChild(this.Shape1);
        this.bipedLeftArm.addChild(this.Shape2);
        this.bipedHeadwear.addChild(this.NecroHoodBack1);
        this.bipedHeadwear.addChild(this.NecroHoodBack2);
        this.bipedHeadwear.addChild(this.NecroHoodBack3);
    }

    @Deprecated
    public ModelNecroArmor(float par1, float par2, int par3, int par4) {
        this(par1);
    }

    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        super.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void showBoots(boolean show) {
        this.ToeTipR.showModel = this.Shape3.showModel = show;
        this.ToeTipL.showModel = this.Shape3.showModel;
        this.Shape5.showModel = this.Shape3.showModel;
    }

    public void showGrasps(boolean show) {
        this.Shape1.showModel = this.Shape2.showModel = show;
    }

    public void showTie(boolean show) {
        this.TieTop.showModel = this.TieBottom.showModel = show;
    }
}
