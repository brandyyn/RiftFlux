package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import com.voidsrift.riftflux.morecreeps.client.model.ModelCastleCritter;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

/** 1.2.5 {@code CREEPSRenderCastleCritter}: glowing eyes in the dark ({@code castlecritterglow}). */
@SideOnly(Side.CLIENT)
public class RenderCastleCritter extends RenderCreep {
    private static final ResourceLocation GLOW_TEXTURE = new ResourceLocation(MoreCreeps.MODID, "textures/entity/castlecritterglow.png");

    public RenderCastleCritter() {
        super(new ModelCastleCritter(), 0.5F);
        setRenderPassModel(mainModel);
        setNameTagModelHeight(0.5F);
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        return pass == 0 ? renderGlowPass(entity, GLOW_TEXTURE, false) : -1;
    }
}
