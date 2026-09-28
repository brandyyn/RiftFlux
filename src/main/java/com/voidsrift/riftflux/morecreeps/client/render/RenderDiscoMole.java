package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelDiscoMole;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Disco Mole renderer (scaled by its 0.6 model size). The {@code discomolelights} texture that shipped with 1.2.5 is
 * drawn as a fullbright additive pass over the model, like spider eyes, so the disco lights glow in the dark.
 */
@SideOnly(Side.CLIENT)
public class RenderDiscoMole extends RenderCreep {
    private static final ResourceLocation LIGHTS_TEXTURE = new ResourceLocation("morecreeps", "textures/entity/discomolelights.png");

    public RenderDiscoMole() {
        super(new ModelDiscoMole(), 0.3F);
        setRenderPassModel(new ModelDiscoMole());
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        if (pass != 0 || entity.isInvisible()) {
            return -1;
        }

        bindTexture(LIGHTS_TEXTURE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
        GL11.glDepthMask(true);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 61680.0F, 0.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        return 1;
    }

    @Override
    protected int inheritRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        return -1;
    }

    @Override
    protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
        super.renderEquippedItems(entity, partialTicks);
        restoreAfterLights(entity);
    }

    /** Undoes the lights pass state; vanilla spider eyes rely on the next frame doing this, which leaks into later renders. */
    private static void restoreAfterLights(EntityLivingBase entity) {
        int brightness = entity.getBrightnessForRender(0.0F);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, brightness % 65536, brightness / 65536);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
    }
}
