package com.voidsrift.riftflux.aquaticabyss.client;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

@SideOnly(Side.CLIENT)
public class RenderSerpent extends RenderAquaticCreature {
    private static final ResourceLocation TEXTURE = new ResourceLocation("aquaticabyss", "textures/entity/serpent.png");

    public RenderSerpent() {
        super(new ModelSerpent());
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
