package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import com.voidsrift.riftflux.morecreeps.client.model.ModelEvilLight;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

/** 1.2.5 {@code CREEPSRenderEvilLight}: no shadow, additive glow layer ({@code evillightglow}). */
@SideOnly(Side.CLIENT)
public class RenderEvilLight extends RenderCreep {
    private static final ResourceLocation GLOW_TEXTURE = new ResourceLocation(MoreCreeps.MODID, "textures/entity/evillightglow.png");

    public RenderEvilLight() {
        super(new ModelEvilLight(), 0.0F);
        setRenderPassModel(mainModel);
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        return pass == 0 ? renderGlowPass(entity, GLOW_TEXTURE, true) : -1;
    }

    /** 1.2.5 never applied its scaling hook to the Evil Light (it was declared for the wrong entity type). */
    @Override
    protected boolean shouldDoScaling(EntityCreepBase creep) {
        return false;
    }
}
