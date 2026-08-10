package com.voidsrift.riftflux.invasion.wyrm;

import com.voidsrift.riftflux.invasion.wyrm.EntityWormSegment;
import invmod.common.mod_Invasion;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityWyrmSpit
extends EntityThrowable {
    private static final float HIT_DAMAGE = 35.0f;
    private static final int POISON_TICKS = 60;
    private static final int POISON_AMP = 0;
    private static final double PROJ_SPEED = 0.5;

    public EntityWyrmSpit(World world) {
        super(world);
    }

    public EntityWyrmSpit(World world, EntityLivingBase thrower) {
        super(world, thrower);
    }

    public void aimAt(EntityPlayer player) {
        double len;
        double sx = this.posX;
        double sy = this.posY + (double)this.getEyeHeight();
        double sz = this.posZ;
        double tx = player.posX;
        double ty = player.posY + (double)player.getEyeHeight();
        double tz = player.posZ;
        double dx0 = tx - sx;
        double dy0 = ty - sy;
        double dz0 = tz - sz;
        double dist = Math.sqrt(dx0 * dx0 + dy0 * dy0 + dz0 * dz0);
        double tof = dist / 0.5;
        double predX = tx + player.motionX * tof;
        double predY = ty + player.motionY * tof;
        double predZ = tz + player.motionZ * tof;
        double dx = predX - sx;
        double dy = predY - sy;
        double dz = predZ - sz;
        double g = this.getGravityVelocity();
        if ((len = Math.sqrt(dx * dx + (dy += g * tof * tof * 0.5) * dy + dz * dz)) < 1.0E-6) {
            return;
        }
        this.motionX = dx / len * 0.5;
        this.motionY = dy / len * 0.5;
        this.motionZ = dz / len * 0.5;
    }

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        if (mop.entityHit instanceof EntityWormSegment) {
            return;
        }
        if (mop.entityHit instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer)mop.entityHit;
            player.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 35.0f);
            player.addPotionEffect(new PotionEffect(Potion.poison.id, 60, 0));
        }
        if (this.worldObj.isRemote) {
            for (int i = 0; i < 12; ++i) {
                mod_Invasion.proxy.spawnVoidWyrmDust(this.worldObj, this.posX + (this.rand.nextDouble() - 0.5) * (double)this.width, this.posY + this.rand.nextDouble() * (double)this.height, this.posZ + (this.rand.nextDouble() - 0.5) * (double)this.width, 0.0f, 1.0f, 0.0f);
            }
        }
        if (!this.worldObj.isRemote) {
            this.setDead();
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.worldObj.isRemote) {
            for (int i = 0; i < 2; ++i) {
                mod_Invasion.proxy.spawnVoidWyrmDust(this.worldObj, this.posX + (this.rand.nextDouble() - 0.5) * (double)this.width, this.posY + this.rand.nextDouble() * (double)this.height, this.posZ + (this.rand.nextDouble() - 0.5) * (double)this.width, 0.0f, 1.0f, 0.0f);
            }
        }
    }

    @Override
    protected float getGravityVelocity() {
        return 0.015f;
    }
}
