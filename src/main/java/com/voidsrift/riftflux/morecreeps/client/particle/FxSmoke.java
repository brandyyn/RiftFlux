package com.voidsrift.riftflux.morecreeps.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSFxSmoke}: weightless coloured puffs; {@code part} picks the colour sprite. */
@SideOnly(Side.CLIENT)
public class FxSmoke extends CreepsFx {
    public FxSmoke(World world, double x, double y, double z, int part, float scale) {
        super(world, x, y, z, part, Cut.QUARTER);
        setSize(0.7F, 0.7F);
        particleGravity = 0.0F;
        particleScale *= scale;
    }
}
