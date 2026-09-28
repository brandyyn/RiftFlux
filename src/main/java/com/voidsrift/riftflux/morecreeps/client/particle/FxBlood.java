package com.voidsrift.riftflux.morecreeps.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.voidsrift.riftflux.morecreeps.item.CreepsParticleParts;
import net.minecraft.world.World;

/**
 * 1.2.5 {@code CREEPSFxBlood}: heavy droplets cut from a sprite, normally the red particle sprite
 * ({@link CreepsParticleParts#RED}; also white for snow and the barf sprite for vomit).
 */
@SideOnly(Side.CLIENT)
public class FxBlood extends CreepsFx {
    public FxBlood(World world, double x, double y, double z, int part, float scale) {
        super(world, x, y, z, part, Cut.QUARTER);
        setSize(0.7F, 0.7F);
        particleGravity = 2.0F;
        particleScale *= scale;
    }

    /** Red blood (used by {@code MessageSendBloodEffect}); lives a little longer and passes through blocks. */
    public FxBlood(World world, double x, double y, double z, float scale) {
        this(world, x, y, z, CreepsParticleParts.RED, scale);
        particleMaxAge = 90;
        noClip = true;
    }
}
