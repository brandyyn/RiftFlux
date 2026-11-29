package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelSkadiStatue
extends ModelBase {
    ModelRenderer Shape1;
    ModelRenderer Shape2;
    ModelRenderer RightForleg;
    ModelRenderer RightThigh;
    ModelRenderer LowerTorso;
    ModelRenderer LeftThigh;
    ModelRenderer LeftForeleg;
    ModelRenderer UpperTorso;
    ModelRenderer LeftBicep;
    ModelRenderer LeftForearm;
    ModelRenderer RightBicep;
    ModelRenderer RightForearm;
    ModelRenderer Head;
    ModelRenderer HairBack;
    ModelRenderer HairSides;
    ModelRenderer HairSides1;
    ModelRenderer Bow0;
    ModelRenderer Bow1;
    ModelRenderer Bow2;
    ModelRenderer Quiver;
    ModelRenderer QuiverArrows;

    public ModelSkadiStatue() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.Shape1 = new ModelRenderer(this, 0, 0);
        this.Shape1.addBox(0.0f, 0.0f, 0.0f, 16, 2, 16);
        this.Shape1.setRotationPoint(-8.0f, 22.0f, -8.0f);
        this.Shape1.setTextureSize(64, 32);
        this.Shape1.mirror = true;
        this.setRotation(this.Shape1, 0.0f, 0.0f, 0.0f);
        this.Shape2 = new ModelRenderer(this, 0, 0);
        this.Shape2.addBox(0.0f, 0.0f, 0.0f, 14, 2, 14);
        this.Shape2.setRotationPoint(-7.0f, 20.0f, -7.0f);
        this.Shape2.setTextureSize(64, 32);
        this.Shape2.mirror = true;
        this.setRotation(this.Shape2, 0.0f, 0.0f, 0.0f);
        this.RightForleg = new ModelRenderer(this, 0, 0);
        this.RightForleg.addBox(-1.5f, 0.0f, -1.5f, 3, 6, 3);
        this.RightForleg.setRotationPoint(0.0f, 14.2f, 3.0f);
        this.RightForleg.setTextureSize(64, 32);
        this.RightForleg.mirror = true;
        this.setRotation(this.RightForleg, 0.0523599f, 0.0f, -0.122173f);
        this.RightThigh = new ModelRenderer(this, 0, 0);
        this.RightThigh.addBox(-1.5f, 0.0f, -1.5f, 3, 6, 3);
        this.RightThigh.setRotationPoint(0.5f, 8.5f, 2.7f);
        this.RightThigh.setTextureSize(64, 32);
        this.RightThigh.mirror = true;
        this.setRotation(this.RightThigh, 0.0523599f, 0.0f, 0.0698132f);
        this.LowerTorso = new ModelRenderer(this, 0, 0);
        this.LowerTorso.addBox(-2.5f, 0.0f, -3.0f, 4, 6, 6);
        this.LowerTorso.setRotationPoint(0.5f, 3.0f, 1.0f);
        this.LowerTorso.setTextureSize(64, 32);
        this.LowerTorso.mirror = true;
        this.setRotation(this.LowerTorso, 0.0f, 0.0f, -0.0872665f);
        this.LeftThigh = new ModelRenderer(this, 0, 0);
        this.LeftThigh.addBox(-1.5f, 0.0f, -1.5f, 3, 6, 3);
        this.LeftThigh.setRotationPoint(0.5f, 8.5f, -0.8f);
        this.LeftThigh.setTextureSize(64, 32);
        this.LeftThigh.mirror = true;
        this.setRotation(this.LeftThigh, -0.0349066f, -0.0523599f, 0.1396263f);
        this.LeftForeleg = new ModelRenderer(this, 0, 0);
        this.LeftForeleg.addBox(-1.5f, 0.0f, -1.5f, 3, 6, 3);
        this.LeftForeleg.setRotationPoint(-0.4f, 14.0f, -1.0f);
        this.LeftForeleg.setTextureSize(64, 32);
        this.LeftForeleg.mirror = true;
        this.setRotation(this.LeftForeleg, -0.0349066f, -0.0523599f, -0.0349066f);
        this.UpperTorso = new ModelRenderer(this, 0, 0);
        this.UpperTorso.addBox(-2.5f, -6.0f, -4.0f, 4, 6, 8);
        this.UpperTorso.setRotationPoint(0.5f, 3.5f, 1.0f);
        this.UpperTorso.setTextureSize(64, 32);
        this.UpperTorso.mirror = true;
        this.setRotation(this.UpperTorso, 0.0f, 0.0f, 0.0349066f);
        this.LeftBicep = new ModelRenderer(this, 0, 0);
        this.LeftBicep.addBox(-1.5f, 0.0f, -1.5f, 3, 6, 3);
        this.LeftBicep.setRotationPoint(0.0f, -2.0f, -4.0f);
        this.LeftBicep.setTextureSize(64, 32);
        this.LeftBicep.mirror = true;
        this.setRotation(this.LeftBicep, -0.0698132f, 0.0f, -0.1047198f);
        this.LeftForearm = new ModelRenderer(this, 0, 0);
        this.LeftForearm.addBox(-1.5f, 0.0f, -1.5f, 3, 6, 3);
        this.LeftForearm.setRotationPoint(0.5f, 3.5f, -4.4f);
        this.LeftForearm.setTextureSize(64, 32);
        this.LeftForearm.mirror = true;
        this.setRotation(this.LeftForearm, -0.0698132f, 0.0f, 0.0698132f);
        this.RightBicep = new ModelRenderer(this, 0, 0);
        this.RightBicep.addBox(-1.5f, 0.0f, -1.5f, 3, 6, 3);
        this.RightBicep.setRotationPoint(0.0f, -2.0f, 6.0f);
        this.RightBicep.setTextureSize(64, 32);
        this.RightBicep.mirror = true;
        this.setRotation(this.RightBicep, 0.1396263f, 0.0f, -0.418879f);
        this.RightForearm = new ModelRenderer(this, 0, 0);
        this.RightForearm.addBox(-1.5f, 0.0f, -1.5f, 3, 6, 3);
        this.RightForearm.setRotationPoint(2.0f, 3.0f, 6.7f);
        this.RightForearm.setTextureSize(64, 32);
        this.RightForearm.mirror = true;
        this.setRotation(this.RightForearm, 0.0872665f, -0.0523599f, 0.2792527f);
        this.Head = new ModelRenderer(this, 0, 0);
        this.Head.addBox(-2.5f, -5.0f, -2.5f, 5, 5, 5);
        this.Head.setRotationPoint(0.0f, -2.5f, 1.0f);
        this.Head.setTextureSize(64, 32);
        this.Head.mirror = true;
        this.setRotation(this.Head, 0.0f, 0.0f, 0.0f);
        this.HairBack = new ModelRenderer(this, 0, 0);
        this.HairBack.addBox(-0.5f, 0.0f, -3.0f, 1, 9, 6);
        this.HairBack.setRotationPoint(2.5f, -7.8f, 1.0f);
        this.HairBack.setTextureSize(64, 32);
        this.HairBack.mirror = true;
        this.setRotation(this.HairBack, 0.0f, 0.0f, 0.0f);
        this.HairSides = new ModelRenderer(this, 0, 0);
        this.HairSides.addBox(0.0f, 0.0f, -3.0f, 4, 2, 6);
        this.HairSides.setRotationPoint(-2.0f, -7.8f, 1.0f);
        this.HairSides.setTextureSize(64, 32);
        this.HairSides.mirror = true;
        this.setRotation(this.HairSides, 0.0f, 0.0f, 0.0f);
        this.HairSides1 = new ModelRenderer(this, 0, 0);
        this.HairSides1.addBox(0.0f, 0.0f, -3.0f, 3, 1, 6);
        this.HairSides1.setRotationPoint(-1.0f, -6.0f, 1.0f);
        this.HairSides1.setTextureSize(64, 32);
        this.HairSides1.mirror = true;
        this.setRotation(this.HairSides1, 0.0f, 0.0f, 0.0f);
        this.Bow0 = new ModelRenderer(this, 0, 0);
        this.Bow0.addBox(-5.0f, 0.0f, -0.5f, 10, 1, 1);
        this.Bow0.setRotationPoint(0.0f, 8.5f, 7.2f);
        this.Bow0.setTextureSize(64, 32);
        this.Bow0.mirror = true;
        this.setRotation(this.Bow0, 0.0872665f, -0.0523599f, 0.2792527f);
        this.Bow1 = new ModelRenderer(this, 0, 0);
        this.Bow1.addBox(-11.0f, 1.6f, -0.6f, 7, 1, 1);
        this.Bow1.setRotationPoint(0.0f, 8.5f, 7.2f);
        this.Bow1.setTextureSize(64, 32);
        this.Bow1.mirror = true;
        this.setRotation(this.Bow1, 0.0872665f, -0.0523599f, 0.6283185f);
        this.Bow2 = new ModelRenderer(this, 0, 0);
        this.Bow2.addBox(4.0f, 2.1f, -0.7f, 7, 1, 1);
        this.Bow2.setRotationPoint(0.0f, 8.5f, 7.2f);
        this.Bow2.setTextureSize(64, 32);
        this.Bow2.mirror = true;
        this.setRotation(this.Bow2, 0.0872665f, -0.0523599f, -0.1570796f);
        this.Quiver = new ModelRenderer(this, 0, 0);
        this.Quiver.addBox(1.5f, -6.0f, -3.0f, 2, 13, 3);
        this.Quiver.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.Quiver.setTextureSize(64, 32);
        this.Quiver.mirror = true;
        this.setRotation(this.Quiver, 0.4886922f, 0.0f, 0.0f);
        this.QuiverArrows = new ModelRenderer(this, 0, 18);
        this.QuiverArrows.addBox(2.5f, -8.5f, -2.5f, 0, 4, 2);
        this.QuiverArrows.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.QuiverArrows.setTextureSize(64, 32);
        this.QuiverArrows.mirror = true;
        this.setRotation(this.QuiverArrows, 0.4886922f, 0.0f, 0.0f);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        this.setRotationAngles(f, f1, f2, f3, f4, f5);
        this.Shape1.render(f5);
        this.Shape2.render(f5);
        this.RightForleg.render(f5);
        this.RightThigh.render(f5);
        this.LowerTorso.render(f5);
        this.LeftThigh.render(f5);
        this.LeftForeleg.render(f5);
        this.UpperTorso.render(f5);
        this.LeftBicep.render(f5);
        this.LeftForearm.render(f5);
        this.RightBicep.render(f5);
        this.RightForearm.render(f5);
        this.Head.render(f5);
        this.HairBack.render(f5);
        this.HairSides.render(f5);
        this.HairSides1.render(f5);
        this.Bow0.render(f5);
        this.Bow1.render(f5);
        this.Bow2.render(f5);
        this.Quiver.render(f5);
        this.QuiverArrows.render(f5);
    }

    public void renderModel(float f5) {
        this.Shape1.render(f5);
        this.Shape2.render(f5);
        this.RightForleg.render(f5);
        this.RightThigh.render(f5);
        this.LowerTorso.render(f5);
        this.LeftThigh.render(f5);
        this.LeftForeleg.render(f5);
        this.UpperTorso.render(f5);
        this.LeftBicep.render(f5);
        this.LeftForearm.render(f5);
        this.RightBicep.render(f5);
        this.RightForearm.render(f5);
        this.Head.render(f5);
        this.HairBack.render(f5);
        this.HairSides.render(f5);
        this.HairSides1.render(f5);
        this.Bow0.render(f5);
        this.Bow1.render(f5);
        this.Bow2.render(f5);
        this.Quiver.render(f5);
        this.QuiverArrows.render(f5);
    }

    private void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
        super.setRotationAngles(f, f1, f2, f3, f4, f5, null);
    }
}

