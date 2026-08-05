/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.model.ModelSpider
 *  net.minecraft.entity.Entity
 *  org.lwjgl.opengl.GL11
 */
package diversity.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import diversity.entity.EntityDarkSpider;
import net.minecraft.client.model.ModelSpider;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

@SideOnly(value=Side.CLIENT)
public class ModelDarkSpider
extends ModelSpider {
    public float scale;
    private int index;

    public ModelDarkSpider(int i) {
        this.index = i;
        this.scale = 0.0f;
    }

    public void render(Entity p_78088_1_, float p_78088_2_, float p_78088_3_, float p_78088_4_, float p_78088_5_, float p_78088_6_, float p_78088_7_) {
        this.setRotationAngles(p_78088_2_, p_78088_3_, p_78088_4_, p_78088_5_, p_78088_6_, p_78088_7_, p_78088_1_);
        EntityDarkSpider spider = (EntityDarkSpider)p_78088_1_;
        if (this.index == 0) {
            this.spiderHead.render(p_78088_7_);
            this.spiderNeck.render(p_78088_7_);
            this.spiderLeg1.render(p_78088_7_);
            this.spiderLeg2.render(p_78088_7_);
            this.spiderLeg3.render(p_78088_7_);
            this.spiderLeg4.render(p_78088_7_);
            this.spiderLeg5.render(p_78088_7_);
            this.spiderLeg6.render(p_78088_7_);
            this.spiderLeg7.render(p_78088_7_);
            this.spiderLeg8.render(p_78088_7_);
        }
        if (this.index == 1 && spider.getPhase() < 2) {
            GL11.glPushMatrix();
            GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
            GL11.glScalef((float)0.1f, (float)0.1f, (float)0.1f);
            GL11.glTranslatef((float)0.0f, (float)2.0f, (float)3.0f);
            GL11.glRotatef((float)80.0f, (float)0.0f, (float)1.0f, (float)0.0f);
            this.renderMiniSpider(p_78088_7_);
            GL11.glRotatef((float)100.0f, (float)0.0f, (float)1.0f, (float)0.0f);
            GL11.glTranslatef((float)-3.0f, (float)3.0f, (float)-1.0f);
            GL11.glRotatef((float)90.0f, (float)0.0f, (float)0.0f, (float)-1.0f);
            this.renderMiniSpider(p_78088_7_);
            GL11.glRotatef((float)90.0f, (float)0.0f, (float)0.0f, (float)1.0f);
            GL11.glTranslatef((float)6.0f, (float)-0.2f, (float)1.5f);
            GL11.glRotatef((float)180.0f, (float)0.0f, (float)1.0f, (float)0.0f);
            GL11.glRotatef((float)90.0f, (float)0.0f, (float)0.0f, (float)-1.0f);
            this.renderMiniSpider(p_78088_7_);
            GL11.glRotatef((float)180.0f, (float)0.0f, (float)-1.0f, (float)0.0f);
            GL11.glTranslatef((float)0.0f, (float)3.0f, (float)-3.5f);
            GL11.glRotatef((float)90.0f, (float)1.0f, (float)0.0f, (float)0.0f);
            this.renderMiniSpider(p_78088_7_);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glScalef((float)(this.scale / 2.0f * 1.5f), (float)(this.scale / 2.0f * 1.5f), (float)(this.scale / 2.0f * 1.5f));
            GL11.glTranslatef((float)0.0f, (float)-0.35f, (float)-0.1f);
            this.spiderBody.render(p_78088_7_);
            GL11.glPopMatrix();
        } else {
            this.spiderBody.render(p_78088_7_);
        }
    }

    public void renderMiniSpider(float p_78088_7_) {
        this.spiderHead.render(p_78088_7_);
        this.spiderNeck.render(p_78088_7_);
        this.spiderLeg1.render(p_78088_7_);
        this.spiderLeg2.render(p_78088_7_);
        this.spiderLeg3.render(p_78088_7_);
        this.spiderLeg4.render(p_78088_7_);
        this.spiderLeg5.render(p_78088_7_);
        this.spiderLeg6.render(p_78088_7_);
        this.spiderLeg7.render(p_78088_7_);
        this.spiderLeg8.render(p_78088_7_);
        this.spiderBody.render(p_78088_7_);
    }

    public void setRotationAngles(float p_78087_1_, float p_78087_2_, float p_78087_3_, float p_78087_4_, float p_78087_5_, float p_78087_6_, Entity p_78087_7_) {
        super.setRotationAngles(p_78087_1_, p_78087_2_, p_78087_3_, p_78087_4_, p_78087_5_, p_78087_6_, p_78087_7_);
        if (this.index == 1) {
            this.spiderHead.rotateAngleY = 0.0f;
            this.spiderHead.rotateAngleX = 0.0f;
            this.scale = p_78087_3_ + 2.0f;
        }
    }
}

