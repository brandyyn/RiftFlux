package com.voidsrift.riftflux.vortex.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.nmccoy.legendgear.LegendGear2;
import net.nmccoy.legendgear.entity.EntityFallingStar;

/** Combat-only falling star. Never creates or drops Stardust. */
public class EntityStarSparkle extends EntityFallingStar {
    private static final double FALLING_HEIGHT = 24.0D;
    private static final int IMPACT_ANIMATION_TICKS = 10;
    private int impactTicks;

    public EntityStarSparkle(World world) {
        super(world);
        this.special = true;
        this.contents.clear();
    }

    public EntityStarSparkle(World world, EntityLivingBase target) {
        this(world);
        this.setPosition(target.posX, target.posY + FALLING_HEIGHT, target.posZ);
        this.motionX = 0.0D;
        this.motionY = 0.0D;
        this.motionZ = 0.0D;
    }

    /** Combat stars cannot be collected by players. */
    @Override
    public void onCollideWithPlayer(EntityPlayer player) {
    }

    @Override
    public void onUpdate() {
        if (!this.impact) {
            this.motionY -= 0.05D;
            this.moveEntity(this.motionX, this.motionY, this.motionZ);
        }

        if (!this.worldObj.isRemote && this.ticksExisted == 2 && !this.impact) {
            this.worldObj.playSoundAtEntity(this, "legendgear:starfall", 100.0F, 1.0F);
        }

        if (this.isCollided && !this.impact) {
            this.impact = true;
            this.impactTicks = 0;
            this.dwindle_timer = DWINDLE_TIME;
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;
            this.setSize(0.5F, 0.5F);

            if (!this.worldObj.isRemote) {
                float radius = Math.max(0.0F, com.voidsrift.riftflux.ModConfig.starSparkleExplosionRadius);
                if (radius > 0.0F) {
                    this.worldObj.newExplosion(this, this.posX, this.posY, this.posZ, radius, false, false);
                }
                this.worldObj.playSoundAtEntity(this, "legendgear:starAppear", 1.0F, 1.0F);
            }
        }

        if (this.worldObj.isRemote) {
            LegendGear2.proxy.addSparkleParticle(
                    this.worldObj,
                    this.posX - this.motionX,
                    this.posY - this.motionY,
                    this.posZ - this.motionZ,
                    this.rand.nextGaussian() * 0.2D,
                    this.rand.nextGaussian() * 0.2D,
                    this.rand.nextGaussian() * 0.2D,
                    4.0F * (float) this.dwindle_timer / (float) DWINDLE_TIME
            );
        }

        if (this.impact) {
            ++this.impactTicks;
            if (this.dwindle_timer > 0) {
                --this.dwindle_timer;
            }
            if (!this.worldObj.isRemote && this.impactTicks >= IMPACT_ANIMATION_TICKS) {
                this.setDead();
            }
        }

        // Keep Entity's normal tick bookkeeping without invoking EntityFallingStar.onUpdate().
        this.onEntityUpdate();
    }
}
