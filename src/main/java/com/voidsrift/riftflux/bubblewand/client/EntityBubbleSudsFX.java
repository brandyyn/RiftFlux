package com.voidsrift.riftflux.bubblewand.client;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

public final class EntityBubbleSudsFX extends EntityFX {
    private final float additionalSize;
    private final float colorRange;
    private final float startingColorIndex;
    private final float[] sampledColor = new float[3];
    private boolean popSoundPlayed;

    public EntityBubbleSudsFX(
            World world,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ
    ) {
        super(world, x, y, z, velocityX, velocityY, velocityZ);
        this.motionX = velocityX;
        this.motionY = velocityY;
        this.motionZ = velocityZ;
        this.particleGravity = -0.05F;
        this.particleScale = 0.825F;
        this.particleAlpha = 1.0F;
        this.particleMaxAge = (int) randomRatio(32.0D, 0.85D);
        this.additionalSize = (float) (randomRatio(0.08D, 0.9D) - 0.08D);
        this.colorRange = 0.325F + this.rand.nextFloat() * 0.5F;
        this.startingColorIndex = this.rand.nextFloat();
        this.noClip = false;
        this.setSize(0.01F, 0.01F);
        this.setParticleIcon(BubbleParticleIcons.SUDS[0]);
        updateColor();
    }

    private double randomRatio(double minimum, double variation) {
        return minimum / (this.rand.nextDouble() * variation + 1.0D - variation);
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

        this.motionY -= 0.04D * this.particleGravity;
        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        if ((this.isCollided || this.onGround) && this.particleAge < this.particleMaxAge - 6) {
            this.particleAge = this.particleMaxAge - 6;
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;
        }
        this.motionX *= 0.96D;
        this.motionY *= 0.96D;
        this.motionZ *= 0.96D;

        int remaining = this.particleMaxAge - this.particleAge;
        if (remaining < 6) {
            int frame = Math.max(1, Math.min(3, 3 - Math.max(remaining, 0) / 2));
            this.setParticleIcon(BubbleParticleIcons.SUDS[frame]);
            if (!this.popSoundPlayed) {
                this.popSoundPlayed = true;
                this.worldObj.playSound(
                        this.posX,
                        this.posY,
                        this.posZ,
                        "riftflux:bubble_pop",
                        0.15F,
                        2.0F - this.particleScale * 0.2F,
                        false
                );
            }
        }
        updateColor();
    }

    private void updateColor() {
        float phase = (float) this.particleAge / (float) this.particleMaxAge;
        BubbleColors.sample(phase * this.colorRange + this.startingColorIndex + 1.0F, this.sampledColor);
        this.particleRed = this.sampledColor[0];
        this.particleGreen = this.sampledColor[1];
        this.particleBlue = this.sampledColor[2];
    }

    @Override
    public void renderParticle(
            net.minecraft.client.renderer.Tessellator tessellator,
            float partialTicks,
            float rotationX,
            float rotationXZ,
            float rotationZ,
            float rotationYZ,
            float rotationXY
    ) {
        float time = this.particleAge + partialTicks;
        float increase = (float) (this.additionalSize * (1.0D + 1.0D / (-time * 0.15D - 1.0D)));
        float originalScale = this.particleScale;
        this.particleScale = originalScale + increase;
        super.renderParticle(tessellator, partialTicks, rotationX, rotationXZ, rotationZ, rotationYZ, rotationXY);
        this.particleScale = originalScale;
    }

    @Override
    public int getFXLayer() {
        return 1;
    }
}
