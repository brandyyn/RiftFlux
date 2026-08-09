/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.renderer.entity.RenderBiped
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.opengl.GL11
 */
package addonDread.render;

import addonDread.minions.EntityMinionS;
import addonDread.models.ModelDeath;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(value=Side.CLIENT)
public class RenderMinionS
extends RenderBiped {
    private static final ResourceLocation skeletonTexture = new ResourceLocation("textures/entity/skeleton/skeleton.png");

    public RenderMinionS() {
        super((ModelBiped)new ModelDeath(), 0.5f);
    }

    protected void func_82422_c() {
        GL11.glTranslatef((float)0.09375f, (float)0.1875f, (float)0.0f);
    }

    protected ResourceLocation getEntityTexture(Entity par1Entity) {
        return this.getEntityTexture((EntityMinionS)par1Entity);
    }

    protected ResourceLocation getEntityTexture(EntityMinionS par1EntityCow) {
        return skeletonTexture;
    }

    protected void preRenderCallback(EntityLivingBase par1EntityLivingBase, float par2) {
        this.preRenderCallback((EntityMinionS)par1EntityLivingBase, par2);
    }

    protected void preRenderCallback(EntityMinionS par1EntitySkeleton, float par2) {
        GL11.glScalef((float)0.8f, (float)0.8f, (float)0.8f);
    }
}


