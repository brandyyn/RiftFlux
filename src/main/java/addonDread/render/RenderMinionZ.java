/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.model.ModelZombie
 *  net.minecraft.client.model.ModelZombieVillager
 *  net.minecraft.client.renderer.entity.RenderBiped
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.opengl.GL11
 */
package addonDread.render;

import addonDread.minions.EntityMinionZ;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.model.ModelZombieVillager;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(value=Side.CLIENT)
public class RenderMinionZ
extends RenderBiped {
    private ModelBiped field_82434_o;
    private ModelZombieVillager zombieVillagerModel;
    protected ModelBiped field_82437_k;
    protected ModelBiped field_82435_l;
    protected ModelBiped field_82436_m;
    protected ModelBiped field_82433_n;
    private static final ResourceLocation loc = new ResourceLocation("textures/entity/zombie/zombie.png");

    public RenderMinionZ() {
        super((ModelBiped)new ModelZombie(), 0.5f, 1.0f);
        this.field_82434_o = this.modelBipedMain;
        this.zombieVillagerModel = new ModelZombieVillager();
    }

    public void doRender(Entity par1Entity, double par2, double par4, double par6, float par8, float par9) {
        this.renderMinionZombie((EntityMinionZ)par1Entity, par2, par4, par6, par8, par9);
    }

    public void doRenderLiving(EntityLiving par1EntityLiving, double par2, double par4, double par6, float par8, float par9) {
        this.renderMinionZombie((EntityMinionZ)par1EntityLiving, par2, par4, par6, par8, par9);
    }

    protected void func_82421_b() {
        this.field_82423_g = new ModelZombie(1.0f, true);
        this.field_82425_h = new ModelZombie(0.5f, true);
        this.field_82437_k = this.field_82423_g;
        this.field_82435_l = this.field_82425_h;
        this.field_82436_m = new ModelZombieVillager(1.0f, 0.0f, true);
        this.field_82433_n = new ModelZombieVillager(0.5f, 0.0f, true);
    }

    public void renderMinionZombie(EntityMinionZ par1EntityMinionZ, double par2, double par4, double par6, float par8, float par9) {
        this.func_82427_a(par1EntityMinionZ);
        super.doRender((EntityLiving)par1EntityMinionZ, par2, par4, par6, par8, par9);
    }

    private void func_82427_a(EntityMinionZ par1EntityMinionZ) {
        this.mainModel = this.field_82434_o;
        this.field_82423_g = this.field_82437_k;
        this.field_82425_h = this.field_82435_l;
        this.modelBipedMain = (ModelBiped)this.mainModel;
    }

    protected void func_82428_a(EntityMinionZ par1EntityMinionZ, float par2) {
        this.func_82427_a(par1EntityMinionZ);
        super.renderEquippedItems((EntityLiving)par1EntityMinionZ, par2);
    }

    protected int func_82429_a(EntityMinionZ par1EntityMinionZ, int par2, float par3) {
        this.func_82427_a(par1EntityMinionZ);
        return super.shouldRenderPass((EntityLiving)par1EntityMinionZ, par2, par3);
    }

    protected void func_82438_a(float par2) {
        GL11.glScalef((float)0.8f, (float)0.8f, (float)0.8f);
    }

    protected ResourceLocation getEntityTexture(Entity par1Entity) {
        return loc;
    }

    protected void preRenderCallback(EntityLivingBase par1EntityLivingBase, float par2) {
        this.func_82438_a(par2);
    }

    protected void renderEquippedItems(EntityLiving par1EntityLiving, float par2) {
        this.func_82428_a((EntityMinionZ)par1EntityLiving, par2);
    }

    protected int shouldRenderPass(EntityLiving par1EntityLiving, int par2, float par3) {
        return this.func_82429_a((EntityMinionZ)par1EntityLiving, par2, par3);
    }
}


