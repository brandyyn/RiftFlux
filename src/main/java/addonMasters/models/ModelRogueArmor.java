/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.entity.Entity
 */
package addonMasters.models;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelRogueArmor
extends ModelBiped {
    ModelRenderer KneeL;
    ModelRenderer KneeR;
    ModelRenderer ToetipL;
    ModelRenderer ToetipR;
    ModelRenderer head;
    ModelRenderer body;
    ModelRenderer rightarm;
    ModelRenderer leftarm;
    ModelRenderer rightleg;
    ModelRenderer leftleg;
    ModelRenderer RogueHoodBack1;
    ModelRenderer RogueHoodBack2;
    ModelRenderer RogueHoodBack3;

    public ModelRogueArmor(float par1) {
        super(par1, 0.0f, 65, 64);
        this.textureWidth = 65;
        this.textureHeight = 64;
        this.KneeL = new ModelRenderer((ModelBase)this, 0, 32);
        this.KneeL.addBox(-1.5f, 3.0f, -2.5f, 3, 2, 1, 0.9f);
        this.KneeL.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.KneeL.setTextureSize(65, 64);
        this.KneeL.mirror = true;
        this.setRotation(this.KneeL, 0.0f, 0.0f, 0.0f);
        this.KneeR = new ModelRenderer((ModelBase)this, 0, 32);
        this.KneeR.addBox(-1.5f, 3.0f, -2.5f, 3, 2, 1, 0.9f);
        this.KneeR.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.KneeR.setTextureSize(65, 64);
        this.KneeR.mirror = true;
        this.setRotation(this.KneeR, 0.0f, 0.0f, 0.0f);
        this.ToetipL = new ModelRenderer((ModelBase)this, 0, 37);
        this.ToetipL.addBox(-2.0f, 10.0f, -3.5f, 4, 2, 1, 0.5f);
        this.ToetipL.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.ToetipL.setTextureSize(65, 64);
        this.ToetipL.mirror = true;
        this.setRotation(this.ToetipL, 0.0f, 0.0f, 0.0f);
        this.ToetipR = new ModelRenderer((ModelBase)this, 0, 37);
        this.ToetipR.addBox(-2.0f, 10.0f, -3.5f, 4, 2, 1, 0.5f);
        this.ToetipR.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.ToetipR.setTextureSize(65, 64);
        this.ToetipR.mirror = true;
        this.setRotation(this.ToetipR, 0.0f, 0.0f, 0.0f);
        // Same rear hood extension as the Necromancer hood. Rogue's visible
        // shell is bipedHead (its headwear atlas is transparent), so attach
        // the extension there and meet the shell at its outer z plane. The
        // Rogue head shell uses a 0.5-unit armor offset, so lower the copied
        // rear segments by 0.5 units to match the Necromancer's headwear
        // height relative to its shell.
        // Use the complete solid rear-face strip of the Rogue atlas.  A
        // 7x5x1 cuboid consumes sixteen atlas columns across its six faces;
        // the shorter strip at (24, 8) runs into transparent pixels on the
        // right edge and makes those faces disappear.
        this.RogueHoodBack1 = new ModelRenderer((ModelBase)this, 16, 8);
        // Keep a small depth gap at every seam.  Touching cuboids leave
        // coplanar cap faces, which flicker on the rear of the hood.
        this.RogueHoodBack1.addBox(-3.5f, -8.3f, 4.54f, 7, 5, 1);
        this.RogueHoodBack1.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RogueHoodBack1.setTextureSize(65, 64);
        this.RogueHoodBack1.mirror = false;
        this.setRotation(this.RogueHoodBack1, 0.0f, 0.0f, 0.0f);
        this.RogueHoodBack2 = new ModelRenderer((ModelBase)this, 16, 8);
        this.RogueHoodBack2.addBox(-3.0f, -8.1f, 5.57f, 6, 3, 1);
        this.RogueHoodBack2.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RogueHoodBack2.setTextureSize(65, 64);
        this.RogueHoodBack2.mirror = false;
        this.setRotation(this.RogueHoodBack2, 0.0f, 0.0f, 0.0f);
        this.RogueHoodBack3 = new ModelRenderer((ModelBase)this, 16, 8);
        this.RogueHoodBack3.addBox(-1.333333f, -8.0f, 6.60f, 3, 1, 1);
        this.RogueHoodBack3.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.RogueHoodBack3.setTextureSize(65, 64);
        this.RogueHoodBack3.mirror = false;
        this.setRotation(this.RogueHoodBack3, 0.0f, 0.0f, 0.0f);
        this.bipedRightLeg.addChild(this.KneeR);
        this.bipedRightLeg.addChild(this.ToetipR);
        this.bipedLeftLeg.addChild(this.ToetipL);
        this.bipedLeftLeg.addChild(this.KneeL);
        this.bipedHead.addChild(this.RogueHoodBack1);
        this.bipedHead.addChild(this.RogueHoodBack2);
        this.bipedHead.addChild(this.RogueHoodBack3);
    }

    @Deprecated
    public ModelRogueArmor(float par1, float par2, int par3, int par4) {
        this(par1);
    }

    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void showBoots(boolean show) {
        this.ToetipL.showModel = this.ToetipR.showModel = show;
    }

    public void showKnee(boolean show) {
        this.KneeR.showModel = this.KneeL.showModel = show;
    }
}
