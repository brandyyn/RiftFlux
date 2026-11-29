package com.voidsrift.riftflux.occultwhispers.client;

import com.voidsrift.riftflux.occultwhispers.OccultFrog;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public final class RenderOccultFrog extends RenderLiving {
    private static final ResourceLocation TEXTURE = new ResourceLocation("riftflux", "textures/entity/occultwhispers/frog.png");

    private RenderOccultFrog() {
        super(new ModelFrog(), 0.15F);
    }

    public static void register() {
        RenderingRegistry.registerEntityRenderingHandler(OccultFrog.class, new RenderOccultFrog());
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        GL11.glScalef(0.5F, 0.5F, 0.5F);
    }
}
