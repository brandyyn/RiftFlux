package com.voidsrift.riftflux.morecreeps.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSFxDirt}: heavy clods (usually the leather-tunic sprite, index 16). 1.2.5 ignored the scale; callers pass 1. */
@SideOnly(Side.CLIENT)
public class FxDirt extends CreepsFx {
    public FxDirt(World world, double x, double y, double z, int part, float scale) {
        super(world, x, y, z, part, Cut.QUARTER);
        setSize(0.92F, 0.92F);
        particleGravity = 3.0F;
        particleScale *= scale;
    }
}
