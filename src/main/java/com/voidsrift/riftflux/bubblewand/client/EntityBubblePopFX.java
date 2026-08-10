package com.voidsrift.riftflux.bubblewand.client;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

public final class EntityBubblePopFX extends EntityFX {
    public EntityBubblePopFX(World world, double x, double y, double z) {
        super(world, x, y, z, 0.0D, 0.0D, 0.0D);
        this.particleMaxAge = 4;
        this.particleScale = 0.825F;
        this.particleAlpha = 1.0F;
        this.noClip = true;
        this.setParticleIcon(BubbleParticleIcons.POP[0]);
        float[] color = new float[3];
        BubbleColors.sample(this.rand.nextFloat(), color);
        this.particleRed = color[0];
        this.particleGreen = color[1];
        this.particleBlue = color[2];
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        if (this.particleAge++ >= this.particleMaxAge) {
            this.setDead();
            return;
        }
        int frame = Math.min(BubbleParticleIcons.POP.length - 1,
                this.particleAge * BubbleParticleIcons.POP.length / this.particleMaxAge);
        this.setParticleIcon(BubbleParticleIcons.POP[frame]);
    }

    @Override
    public int getFXLayer() {
        return 1;
    }
}
