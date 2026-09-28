package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import com.voidsrift.riftflux.morecreeps.client.model.ModelSchlump;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

/** 1.2.5 {@code CREEPSRenderSchlump}: night glow layer ({@code schlumpnight}) and the held item in the right arm. */
@SideOnly(Side.CLIENT)
public class RenderSchlump extends RenderCreep {
    private static final ResourceLocation GLOW_TEXTURE = new ResourceLocation(MoreCreeps.MODID, "textures/entity/schlumpnight.png");

    public RenderSchlump() {
        super(new ModelSchlump(), 0.5F);
        setRenderPassModel(mainModel);
        setNameTagModelHeight(0.94F);
        setHeldItemArm(((ModelSchlump) mainModel).armR);
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        return pass == 0 ? renderGlowPass(entity, GLOW_TEXTURE, false) : -1;
    }
}
