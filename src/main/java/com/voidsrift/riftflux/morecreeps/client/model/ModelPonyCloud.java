package com.voidsrift.riftflux.morecreeps.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ModelPonyCloud extends ModelBase {
    public ModelRenderer headCloud;
    public ModelRenderer puff1;
    public ModelRenderer puff2;
    public ModelRenderer puff3;
    public ModelRenderer puff4;
    public ModelRenderer puff5;
    public ModelRenderer puff6;

    public ModelPonyCloud() {
        headCloud = new ModelRenderer(this, 0, 0);
        headCloud.addBox(-5.0F, -2.0F, -4.0F, 10, 4, 4);
        headCloud.setRotationPoint(0.0F, 5.0F, 0.0F);

        puff1 = new ModelRenderer(this, 0, 15);
        puff1.addBox(0.0F, 0.0F, 0.0F, 13, 4, 12);
        puff1.setRotationPoint(-11.0F, 7.0F, -6.0F);

        puff2 = new ModelRenderer(this, 0, 10);
        puff2.addBox(0.0F, 0.0F, 0.0F, 13, 4, 12);
        puff2.setRotationPoint(0.0F, 8.0F, -2.0F);

        puff3 = new ModelRenderer(this, 0, 12);
        puff3.addBox(-5.0F, 0.0F, 0.0F, 8, 6, 6);
        puff3.setRotationPoint(-4.0F, 9.0F, 0.0F);

        puff4 = new ModelRenderer(this, 0, 12);
        puff4.addBox(0.0F, 0.0F, 0.0F, 8, 6, 6);
        puff4.setRotationPoint(0.0F, 3.0F, 0.0F);

        puff5 = new ModelRenderer(this, 0, 8);
        puff5.addBox(0.0F, 0.0F, 0.0F, 20, 3, 12);
        puff5.setRotationPoint(-3.0F, 10.0F, -4.0F);

        puff6 = new ModelRenderer(this, 0, 16);
        puff6.addBox(0.0F, 0.0F, 0.0F, 11, 4, 9);
        puff6.setRotationPoint(-15.0F, 8.0F, -4.0F);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        GL11.glTranslatef(0.0F, 0.001F, 0.0F);
        setRotationAngles(f, f1, f2, f3, f4, f, entity);
        headCloud.render(f5);
        puff1.render(f5);
        puff2.render(f5);
        puff3.render(f5);
        puff4.render(f5);
        puff5.render(f5);
        puff6.render(f5);
    }
}
