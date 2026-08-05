package net.nmccoy.legendgear.legacy.entities;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

public class EntityWindMedallion extends EntityThrowable {
    public int iconIndex = 7;

    public EntityWindMedallion(World world, EntityLivingBase thrower) {
        super(world, thrower);
    }

    public EntityWindMedallion(World world) {
        super(world);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.worldObj.isRemote) {
            LegendGear.proxy.addRuneParticle(
                    this.worldObj,
                    this.posX + this.rand.nextGaussian() * 0.1D,
                    this.posY + this.rand.nextGaussian() * 0.1D,
                    this.posZ + this.rand.nextGaussian() * 0.1D,
                    this.rand.nextGaussian() * 0.03D,
                    this.rand.nextGaussian() * 0.03D,
                    this.rand.nextGaussian() * 0.03D,
                    1.0F
            );
        }
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (!this.worldObj.isRemote) {
            double effectX = hit != null && hit.hitVec != null ? hit.hitVec.xCoord : this.posX;
            double effectY = hit != null && hit.hitVec != null ? hit.hitVec.yCoord : this.posY;
            double effectZ = hit != null && hit.hitVec != null ? hit.hitVec.zCoord : this.posZ;
            EntityArrowStorm storm = new EntityArrowStorm(this.worldObj, effectX, effectY, effectZ, this.getThrower());
            if (hit.entityHit instanceof EntityLivingBase) {
                storm.target = (EntityLivingBase) hit.entityHit;
            }
            this.worldObj.spawnEntityInWorld(storm);
            this.worldObj.playSoundAtEntity(this, "random.glass", 2.0F, 0.7F);
        }
        this.setDead();
    }
}


