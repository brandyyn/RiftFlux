package com.voidsrift.riftflux.morecreeps.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.voidsrift.riftflux.morecreeps.item.CreepsParticleParts;
import net.minecraft.world.World;

/**
 * 1.2.5 {@code CREEPSFxFoam}: extinguisher foam specks cut from the white sprite. The second constructor keeps the
 * 1.12.2 extinguisher puff (bounces a few times, then drifts while swelling) with the 1.2.5 sprite.
 */
@SideOnly(Side.CLIENT)
public class FxFoam extends CreepsFx {
    private final boolean swelling;
    private int bounceCount;

    public FxFoam(World world, double x, double y, double z, int part, float scale) {
        super(world, x, y, z, part, Cut.QUARTER_NEAR_CORNER);
        setSize(0.3F, 0.3F);
        particleGravity = 1.55F;
        particleScale *= 1.2F * scale;
        swelling = false;
    }

    public FxFoam(World world, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
                  double d, double d1, double d2) {
        super(world, x, y, z, CreepsParticleParts.WHITE, Cut.QUARTER_NEAR_CORNER);
        motionX = xSpeed * (rand.nextFloat() * 2.0F - 1.0F) * 0.4F + d * 0.34D;
        motionY = ySpeed * (rand.nextFloat() * 2.0F - 1.0F) * 0.4F + d1 * 0.34D;
        motionZ = zSpeed * (rand.nextFloat() * 2.0F - 1.0F) * 0.4F + d2 * 0.34D;
        setSize(0.5F, 0.5F);
        particleGravity = 1.8F;
        particleTextureJitterX *= 1.5F;
        particleTextureJitterY *= 1.5F;
        particleMaxAge *= 3;
        swelling = true;
    }

    @Override
    public void onUpdate() {
        if (!swelling) {
            super.onUpdate();
            return;
        }

        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;

        if (particleAge++ >= particleMaxAge) {
            setDead();
        }

        if (onGround && bounceCount < 3) {
            motionY += 0.1D;
            bounceCount++;
        }

        if (bounceCount > 2) {
            motionY = 0.004D;
        } else {
            motionY -= 0.04D;
        }

        moveEntity(motionX, motionY, motionZ);
        particleScale += 0.25F;

        if (posY == prevPosY) {
            motionX /= 2.0D;
            motionZ /= 2.0D;
        }
    }
}
