package com.voidsrift.riftflux.morecreeps.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

/**
 * 1.2.5 {@code CREEPSFxBubblegum}: a gum bubble (whole sprite, randomly sized by the caller) that floats up for
 * 50-300 ticks with a random push, and pops as soon as it touches a block. 1.2.5 created a real explosion in the
 * (single-player) world at that point; a client particle cannot change the world, so here the pop is the
 * explosion's sound and puff only. Any gameplay explosion belongs to the server-side gum code.
 */
@SideOnly(Side.CLIENT)
public class FxBubblegum extends CreepsFx {
    public FxBubblegum(World world, double x, double y, double z, int part, float scale) {
        super(world, x, y, z, part, Cut.WHOLE);
        setSize(0.5F, 0.5F);
        particleGravity = -0.15F;
        particleScale *= scale;
        particleMaxAge = rand.nextInt(250) + 50;
        // 1.2.5 also added motionX += rand.nextFloat() here, so every bubble drifted east whatever way the
        // player faced; the caller's heading alone sets the direction now.
    }

    @Override
    public void onUpdate() {
        if (isCollidedHorizontally || isCollidedVertically) {
            worldObj.playSound(posX, posY, posZ, "random.explode", 1.0F,
                    (1.0F + (rand.nextFloat() - rand.nextFloat()) * 0.2F) * 0.7F, false);
            worldObj.spawnParticle("largeexplode", posX, posY, posZ, 1.0D, 0.0D, 0.0D);
            setDead();
            return;
        }
        super.onUpdate();
    }
}
