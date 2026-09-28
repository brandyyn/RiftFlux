package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

/**
 * 1.2.5 {@code CREEPSRenderBlackSoul}: biped with a shadow of 1.0, its held item (coal) in the right arm, and glowing eyes that brighten as the
 * surroundings get darker (the 1.12.2 eye texture, which matches the biped layout of the 1.12.2 body texture).
 */
@SideOnly(Side.CLIENT)
public class RenderBlackSoul extends RenderCreep {
    private static final ResourceLocation EYES_TEXTURE = new ResourceLocation(MoreCreeps.MODID, "textures/entity/blacksoulglow2.png");

    public RenderBlackSoul() {
        super(new ModelBiped(), 1.0F);
        setRenderPassModel(mainModel);
        setNameTagModelHeight(2.0F);
        setHeldItemArm(((ModelBiped) mainModel).bipedRightArm);
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        return pass == 0 ? renderGlowPass(entity, EYES_TEXTURE, false) : -1;
    }
}
