package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelPonyGirl;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

/** 1.2.5 {@code CREEPSRenderPonyGirl}: slightly taller than wide, holding her phone like a vanilla held item. */
@SideOnly(Side.CLIENT)
public class RenderPonyGirl extends RenderCreep {
    private final ModelPonyGirl ponyGirlModel;

    public RenderPonyGirl() {
        this(new ModelPonyGirl());
    }

    private RenderPonyGirl(ModelPonyGirl model) {
        super(model, 0.3F);
        ponyGirlModel = model;
    }

    @Override
    protected void doScaling(EntityCreepBase creep) {
        float size = creep.getModelSize();
        GL11.glScalef(size, size + 0.05F, size);
    }

    @Override
    protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
        super.renderEquippedItems(entity, partialTicks);
        CreepsHeldItemRenderer.renderHeldItem(renderManager, entity, ponyGirlModel.bipedRightArm);
    }
}
