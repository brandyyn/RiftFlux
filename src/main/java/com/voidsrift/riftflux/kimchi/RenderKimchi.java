package com.voidsrift.riftflux.kimchi;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

@SideOnly(Side.CLIENT)
final class RenderKimchi extends Render {
    static final ResourceLocation TEXTURE = new ResourceLocation("riftflux:textures/entity/kimchi.png");

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityKimchi kimchi = (EntityKimchi) entity;
        float phase = (entity.ticksExisted + partialTicks) * 0.16F + entity.getEntityId();
        float hover = MathHelper.sin(phase) * (kimchi.isSitting() ? 0.025F : 0.065F);
        ModelKimchi.render(x, y + 0.53D + hover, z, yaw, phase, 1.0F,
                entity.ticksExisted, entity.getEntityId());
        if (kimchi.hasCustomNameTag()) {
            func_147906_a(kimchi, kimchi.getCustomNameTag(), x, y, z, 64);
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
