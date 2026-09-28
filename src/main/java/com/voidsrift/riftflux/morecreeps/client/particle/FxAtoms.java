package com.voidsrift.riftflux.morecreeps.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSFxAtoms}: slow-falling specks around an atom. */
@SideOnly(Side.CLIENT)
public class FxAtoms extends CreepsFx {
    public FxAtoms(World world, double x, double y, double z, int part, float scale) {
        super(world, x, y, z, part, Cut.QUARTER);
        setSize(0.4F, 0.4F);
        particleGravity = 0.33F;
        particleScale *= scale;
    }
}
