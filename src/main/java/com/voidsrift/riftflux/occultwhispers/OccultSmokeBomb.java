package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultSmokeBomb extends EntityThrowable {
    public OccultSmokeBomb(World world) {
        super(world);
    }

    OccultSmokeBomb(World world, EntityLivingBase thrower) {
        super(world, thrower);
    }

    @Override
    protected float getGravityVelocity() {
        return 0.1F;
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote) {
            return;
        }
        EntityLivingBase thrower = getThrower();
        AxisAlignedBB area = boundingBox.expand(3, 3, 3);
        for (Object candidate : worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area)) {
            EntityLivingBase target = (EntityLivingBase) candidate;
            if (target == thrower) {
                target.addPotionEffect(new PotionEffect(Potion.invisibility.id, 160, 0));
                target.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 160, 1));
            } else if (rand.nextInt(3) == 0) {
                target.addPotionEffect(new PotionEffect(Potion.blindness.id, 80, 0));
            }
        }
        ((WorldServer) worldObj).func_147487_a("largesmoke", posX, posY, posZ, 24, 0.8, 0.4, 0.8, 0.03);
        worldObj.playSoundAtEntity(this, "random.fizz", 1.0F, 1.0F);
        setDead();
    }
}
