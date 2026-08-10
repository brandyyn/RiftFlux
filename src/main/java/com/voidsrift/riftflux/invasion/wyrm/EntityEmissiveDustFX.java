package com.voidsrift.riftflux.invasion.wyrm;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityBreakingFX;
import net.minecraft.init.Items;
import net.minecraft.world.World;

@SideOnly(value=Side.CLIENT)
public class EntityEmissiveDustFX
extends EntityBreakingFX {
    public EntityEmissiveDustFX(World world, double x, double y, double z, float r, float g, float b) {
        super(world, x, y, z, Items.slime_ball);
    }

    @Override
    public int getBrightnessForRender(float partialTicks) {
        return 0xF000F0;
    }

    @Override
    public float getBrightness(float partialTicks) {
        return 1.0f;
    }
}

