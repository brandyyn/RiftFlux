/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.entity.Entity
 */
package addonBasic.models.item;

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
        this.bipedRightLeg.addChild(this.KneeR);
        this.bipedRightLeg.addChild(this.ToetipR);
        this.bipedLeftLeg.addChild(this.ToetipL);
        this.bipedLeftLeg.addChild(this.KneeL);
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

