/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelCow
 *  net.minecraft.client.renderer.entity.RenderLiving
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.opengl.GL11
 */
package addonMasters.entity.renderers;

import addonMasters.entity.BeastMasterPet;
import addonMasters.entity.pet.ChickenPet;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelCow;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderPet
extends RenderLiving {
    public RenderPet() {
        super((ModelBase)new ModelCow(), 0.5f);
    }

    public void doRender(Entity pet, double par2, double par4, double par6, float par8, float par9) {
        this.renderCow((BeastMasterPet)pet, par2, par4, par6, par8, par9);
    }

    public void doRender(EntityLiving pet, double par2, double par4, double par6, float par8, float par9) {
        this.renderCow((BeastMasterPet)pet, par2, par4, par6, par8, par9);
    }

    protected ResourceLocation getEntityTexture(Entity entity) {
        return ((BeastMasterPet)entity).getTexture();
    }

    protected void preRenderCallback(EntityLivingBase pet, float par2) {
        this.scalePet((BeastMasterPet)pet, par2);
    }

    public void renderCow(BeastMasterPet pet, double par2, double par4, double par6, float par8, float par9) {
        this.mainModel = pet.getModel();
        super.doRender((EntityLiving)pet, par2, par4, par6, par8, par9);
        if (pet.riddenByEntity == null) {
            super.func_147906_a((Entity)pet, pet.getEntityName() + " Lvl." + pet.getLevel(), par2, par4 + (double)pet.height - (double)0.2f, par6, 32);
        } else {
            super.func_147906_a((Entity)pet, pet.getEntityName() + " Lvl." + pet.getLevel(), par2, par4 + (double)pet.height - (double)0.2f + (double)pet.riddenByEntity.yOffset + (double)pet.riddenByEntity.ySize, par6, 32);
        }
    }

    protected void scalePet(BeastMasterPet pet, float par2) {
        float var3 = pet.getPetSize();
        GL11.glScalef((float)var3, (float)var3, (float)var3);
    }

    protected float handleRotationFloat(EntityLivingBase par1EntityLivingBase, float par2) {
        if (!(par1EntityLivingBase instanceof ChickenPet)) {
            return 0.0f;
        }
        return this.handleRotationFloat((ChickenPet)par1EntityLivingBase, par2);
    }

    protected float handleRotationFloat(ChickenPet pet, float par2) {
        float f1 = pet.field_70888_h + (pet.field_70886_e - pet.field_70888_h) * par2;
        float f2 = pet.field_70884_g + (pet.destPos - pet.field_70884_g) * par2;
        return (MathHelper.sin((float)f1) + 1.0f) * f2;
    }
}

