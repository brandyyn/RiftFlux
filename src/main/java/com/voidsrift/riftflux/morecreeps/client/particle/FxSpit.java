package com.voidsrift.riftflux.morecreeps.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSFxSpit}: fast-falling camel spit. 1.2.5 also doubled the horizontal draw offset from the camera, which drew the drops in the wrong place; that bug is not reproduced. */
@SideOnly(Side.CLIENT)
public class FxSpit extends CreepsFx {
    public FxSpit(World world, double x, double y, double z, int part, float scale) {
        super(world, x, y, z, part, Cut.QUARTER_NEAR_CORNER);
        setSize(0.3F, 0.3F);
        particleGravity = 6.55F;
        particleScale *= 0.3F * scale;
    }
}
