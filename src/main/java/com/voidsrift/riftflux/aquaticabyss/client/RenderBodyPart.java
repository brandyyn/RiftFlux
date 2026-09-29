package com.voidsrift.riftflux.aquaticabyss.client;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/** Body parts are invisible hitboxes; the creature's own model draws the body. */
@SideOnly(Side.CLIENT)
public class RenderBodyPart extends Render {
    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTick) {
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return null;
    }
}
