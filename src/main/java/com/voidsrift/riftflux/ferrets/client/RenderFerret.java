package com.voidsrift.riftflux.ferrets.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderFerret extends RenderLiving {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("ferretmod", "textures/ferret_model.png");

    public RenderFerret() {
        super(new ModelFerret(), 0.35F);
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTickTime) {
        GL11.glScalef(0.7F, 0.7F, 0.7F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
