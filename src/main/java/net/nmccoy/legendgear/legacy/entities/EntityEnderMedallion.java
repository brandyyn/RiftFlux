package net.nmccoy.legendgear.legacy.entities;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

public class EntityEnderMedallion extends EntityThrowable {
    public int iconIndex = 6;

    public EntityEnderMedallion(World par1World, EntityLivingBase par2EntityLiving) {
        super(par1World, par2EntityLiving);
    }

    public EntityEnderMedallion(World par1World) {
        super(par1World);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.worldObj.isRemote) {
            LegendGear.proxy.addRuneParticle(this.worldObj, this.posX + this.rand.nextGaussian() * 0.1, this.posY + this.rand.nextGaussian() * 0.1, this.posZ + this.rand.nextGaussian() * 0.1, this.rand.nextGaussian() * 0.03, this.rand.nextGaussian() * 0.03, this.rand.nextGaussian() * 0.03, 1.0f);
        }
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (!this.worldObj.isRemote) {
            this.worldObj.spawnEntityInWorld(new EntityEnderBomb(
                    this.worldObj,
                    this.posX,
                    this.posY,
                    this.posZ,
                    this.getThrower(),
                    !LegendGear.medallionEffectsAffectPlayer
            ));
            this.worldObj.playSoundAtEntity(this, "random.glass", 2.0f, 0.7f);
        }
        this.setDead();
    }
}
