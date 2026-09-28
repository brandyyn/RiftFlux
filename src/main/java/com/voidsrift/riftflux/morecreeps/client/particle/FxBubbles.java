package com.voidsrift.riftflux.morecreeps.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSFxBubbles}: whole sprites (bubbles, skulls) that float upwards. */
@SideOnly(Side.CLIENT)
public class FxBubbles extends CreepsFx {
    public FxBubbles(World world, double x, double y, double z, int part, float scale) {
        super(world, x, y, z, part, Cut.WHOLE);
        setSize(0.5F, 0.5F);
        particleGravity = -0.15F;
        particleScale *= scale;
    }
}
