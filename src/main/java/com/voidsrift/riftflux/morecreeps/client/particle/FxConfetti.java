package com.voidsrift.riftflux.morecreeps.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSFxConfetti}: falling bits of a random item sprite. 1.2.5 used a fixed size of 2; callers pass 1. */
@SideOnly(Side.CLIENT)
public class FxConfetti extends CreepsFx {
    public FxConfetti(World world, double x, double y, double z, int part, float scale) {
        super(world, x, y, z, part, Cut.QUARTER_NEAR_CORNER);
        setSize(0.5F, 0.5F);
        particleGravity = 1.0F;
        particleScale = 2.0F * scale;
    }
}
