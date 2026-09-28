package com.voidsrift.riftflux.morecreeps.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/** 1.2.5 thrown Bomb: a snowball-like throwable that explodes where it lands. */
public class EntityBomb extends EntityThrowable {
    /** Client-only: the smoke puff is shown once even if the client sees several impacts before the server removes the bomb. */
    private boolean smoked;

    public EntityBomb(World world) {
        super(world);
    }

    public EntityBomb(World world, EntityLivingBase thrower) {
        super(world, thrower);
    }

    public EntityBomb(World world, double x, double y, double z) {
        super(world, x, y, z);
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote) {
            if (smoked) {
                return;
            }
            smoked = true;
            for (int i = 0; i < 10; i++) {
                worldObj.spawnParticle("largesmoke", posX, posY, posZ, 0.0D, 0.0D, 0.0D);
            }
            return;
        }

        if (hit.entityHit != null) {
            hit.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, getThrower()), 0.0F);
        }

        float power = NewMobsConfig.BOMB_EXPLOSION_POWER;
        if (power > 0.0F) {
            boolean griefing = NewMobsConfig.BOMB_GRIEFING && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing");
            worldObj.createExplosion(this, posX, posY, posZ, power, griefing);
        }
        setDead();
    }
}
