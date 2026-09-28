package com.voidsrift.riftflux.morecreeps.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

/**
 * Common base of the 1.2.5 {@code CREEPSFx*} particles: an items-atlas sprite chosen by {@code part}
 * ({@link CreepsParticleSprites}), drawn either whole or, like most 1.2.5 effects, as a quarter-size square cut
 * from a random spot of the sprite, which turns item icons into small coloured specks.
 */
@SideOnly(Side.CLIENT)
public abstract class CreepsFx extends EntityFX {
    /** How the sprite is sampled. */
    protected enum Cut {
        /** The whole sprite (vanilla EntityFX rendering). */
        WHOLE,
        /** A quarter-size square offset by up to 3/4 of the sprite (1.2.5 {@code jitter / 4}). */
        QUARTER,
        /** A quarter-size square offset by up to 3/14 of the sprite (1.2.5 {@code jitter / 14}). */
        QUARTER_NEAR_CORNER
    }

    private final Cut cut;

    protected CreepsFx(World world, double x, double y, double z, int part, Cut cut) {
        super(world, x, y, z, 0.0D, 0.0D, 0.0D);
        this.cut = cut;
        setParticleIcon(CreepsParticleSprites.get(part));
        particleRed = 1.0F;
        particleGreen = 1.0F;
        particleBlue = 1.0F;
    }

    @Override
    public int getFXLayer() {
        return 2;
    }

    @Override
    public void renderParticle(Tessellator tessellator, float partialTicks, float rotationX, float rotationXZ,
                               float rotationZ, float rotationYZ, float rotationXY) {
        if (cut == Cut.WHOLE || particleIcon == null) {
            super.renderParticle(tessellator, partialTicks, rotationX, rotationXZ, rotationZ, rotationYZ, rotationXY);
            return;
        }

        float divisor = cut == Cut.QUARTER ? 4.0F : 14.0F;
        // 1.2.5 used a square of 0.0156 atlas units, a quarter of a 16-pixel sprite.
        float u0 = particleIcon.getInterpolatedU(particleTextureJitterX / divisor * 16.0F);
        float u1 = particleIcon.getInterpolatedU(particleTextureJitterX / divisor * 16.0F + 3.996F);
        float v0 = particleIcon.getInterpolatedV(particleTextureJitterY / divisor * 16.0F);
        float v1 = particleIcon.getInterpolatedV(particleTextureJitterY / divisor * 16.0F + 3.996F);
        float size = 0.1F * particleScale;
        float x = (float) (prevPosX + (posX - prevPosX) * partialTicks - interpPosX);
        float y = (float) (prevPosY + (posY - prevPosY) * partialTicks - interpPosY);
        float z = (float) (prevPosZ + (posZ - prevPosZ) * partialTicks - interpPosZ);

        tessellator.setColorRGBA_F(particleRed, particleGreen, particleBlue, particleAlpha);
        tessellator.addVertexWithUV(x - rotationX * size - rotationYZ * size, y - rotationXZ * size, z - rotationZ * size - rotationXY * size, u0, v1);
        tessellator.addVertexWithUV(x - rotationX * size + rotationYZ * size, y + rotationXZ * size, z - rotationZ * size + rotationXY * size, u0, v0);
        tessellator.addVertexWithUV(x + rotationX * size + rotationYZ * size, y + rotationXZ * size, z + rotationZ * size + rotationXY * size, u1, v0);
        tessellator.addVertexWithUV(x + rotationX * size - rotationYZ * size, y - rotationXZ * size, z + rotationZ * size - rotationXY * size, u1, v1);
    }
}
