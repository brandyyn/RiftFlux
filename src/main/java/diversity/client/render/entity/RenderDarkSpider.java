/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.entity.RenderLiving
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.opengl.GL11
 */
package diversity.client.render.entity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import diversity.client.model.ModelDarkSpider;
import diversity.entity.EntityDarkSpider;
import diversity.utils.ResourceTools;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(value=Side.CLIENT)
public class RenderDarkSpider
extends RenderLiving {
    private static final ResourceLocation spiderEyesTextures = new ResourceLocation("diversity:textures/entities/monsters/spider_eyes.png");
    private static final ResourceLocation spiderBackTextures = new ResourceLocation("diversity:textures/entities/monsters/darkspider_back.png");
    private ModelBase eggSack;

    public RenderDarkSpider() {
        super((ModelBase)new ModelDarkSpider(0), 1.0f);
        this.setRenderPassModel((ModelBase)new ModelDarkSpider(0));
        this.eggSack = new ModelDarkSpider(1);
    }

    protected float getDeathMaxRotation(EntityDarkSpider p_77037_1_) {
        return 180.0f;
    }

    protected int shouldRenderPass(EntityDarkSpider p_77032_1_, int p_77032_2_, float p_77032_3_) {
        if (p_77032_2_ == 0) {
            this.setRenderPassModel(this.eggSack);
            this.bindTexture(spiderBackTextures);
            GL11.glEnable((int)2977);
            GL11.glEnable((int)3042);
            GL11.glBlendFunc((int)770, (int)771);
            return 1;
        }
        if (p_77032_2_ == 1) {
            GL11.glDisable((int)3042);
            GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        }
        this.bindTexture(spiderEyesTextures);
        GL11.glEnable((int)3042);
        GL11.glDisable((int)3008);
        GL11.glBlendFunc((int)1, (int)1);
        if (p_77032_1_.isInvisible()) {
            GL11.glDepthMask((boolean)false);
        } else {
            GL11.glDepthMask((boolean)true);
        }
        int c0 = 61680;
        int j = c0 % 65536;
        int k = c0 / 65536;
        OpenGlHelper.setLightmapTextureCoords((int)OpenGlHelper.lightmapTexUnit, (float)((float)j / 1.0f), (float)((float)k / 1.0f));
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        GL11.glDisable((int)3042);
        return -1;
    }

    protected ResourceLocation getEntityTexture(EntityDarkSpider p_110775_1_) {
        return ResourceTools.getResource(EntityDarkSpider.class);
    }

    protected float getDeathMaxRotation(EntityLivingBase p_77037_1_) {
        return this.getDeathMaxRotation((EntityDarkSpider)p_77037_1_);
    }

    protected float handleRotationFloat(EntityLivingBase entityliving, float f) {
        EntityDarkSpider entityDarkSpider = (EntityDarkSpider)entityliving;
        float f1 = entityDarkSpider.squishe + (entityDarkSpider.squishb - entityDarkSpider.squishe) * f;
        float f2 = entityDarkSpider.squishd + (entityDarkSpider.squishc - entityDarkSpider.squishd) * f;
        return (MathHelper.sin((float)f1) + 0.1f) * f2;
    }

    protected void preRenderCallback(EntityLivingBase par1EntityLiving, float par2) {
        GL11.glScalef((float)2.0f, (float)2.0f, (float)2.0f);
    }

    protected int shouldRenderPass(EntityLivingBase p_77032_1_, int p_77032_2_, float p_77032_3_) {
        return this.shouldRenderPass((EntityDarkSpider)p_77032_1_, p_77032_2_, p_77032_3_);
    }

    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return this.getEntityTexture((EntityDarkSpider)p_110775_1_);
    }
}

