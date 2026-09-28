package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.item.CreepsParticleParts;
import com.voidsrift.riftflux.morecreeps.item.ItemsConfig;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * Gun bullet, 1.2.5 {@code CREEPSEntityBullet}: flies like a {@link EntityRay} but accelerates much harder (1.1 per
 * tick), deals shooter-based damage (players 4, Army Guys 2, loyal Army Guys 6, others 2), makes living targets
 * bleed (not robots, Growbot Gregg or slot machines), melts ice and shatters glass. It makes no ray gun noise and
 * never sets fire.
 */
public class EntityBullet extends EntityRay {
    public EntityBullet(World worldIn) {
        super(worldIn);
    }

    public EntityBullet(World worldIn, double x, double y, double z) {
        super(worldIn, x, y, z);
    }

    public EntityBullet(World worldIn, EntityLivingBase shooter) {
        super(worldIn, shooter);
    }

    /** 1.2.5 aimed constructor: along {@code (dx, dy, dz)} with 0.4 spread (Sneaky Sal aimed 0.344 lower). */
    public EntityBullet(World worldIn, EntityLivingBase shooter, double dx, double dy, double dz) {
        super(worldIn, shooter, dx, shooter instanceof EntitySneakySal ? dy - 0.344000234D : dy, dz);
    }

    @Override
    protected double accelerationFactor() {
        return 1.1D;
    }

    @Override
    protected double spawnYOffset() {
        return -0.35D;
    }

    @Override
    protected double baseDamage(Entity shooter) {
        if (shooter instanceof EntityPlayer) {
            return ItemsConfig.PLAYER_BULLET_DAMAGE;
        }
        if (shooter instanceof EntityArmyGuy) {
            return ((EntityArmyGuy) shooter).isLoyal() ? ItemsConfig.LOYAL_ARMY_GUY_BULLET_DAMAGE : ItemsConfig.ARMY_GUY_BULLET_DAMAGE;
        }
        return ItemsConfig.NPC_BULLET_DAMAGE;
    }

    private static boolean bleeds(Entity entity) {
        if (!(entity instanceof EntityLivingBase) || entity instanceof EntityGrowbotGregg) {
            return false;
        }
        return !(entity instanceof EntityCreepBase) || ((EntityCreepBase) entity).canBleed();
    }

    @Override
    protected void onHit(MovingObjectPosition hit) {
        Entity entity = hit.entityHit;
        if (entity != null && entity.attackEntityFrom(DamageSource.causeThrownDamage(this, shootingEntity), (float) damage)
                && MoreCreepsConfig.blood && bleeds(entity)) {
            // 1.2.5 blood(): 30 red droplets at the bullet.
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.BLOOD, posX, posY, posZ, 0.0D, 0.0D, 0.0D,
                    CreepsParticleParts.RED, 0.35F, 30, 0.0F, 0.1F);
        }

        affectBlock(hit);
        setDead();
    }

    /** 1.2.5 bullets only melted ice and shattered glass (without a drop), regardless of the ray gun options. */
    @Override
    protected void affectBlock(MovingObjectPosition hit) {
        setHitBlock(hit);
        Block block = inTile;
        if (!mayGrief()) {
            return;
        }
        if (block == Blocks.ice) {
            worldObj.setBlock(xTile, yTile, zTile, Blocks.flowing_water);
        } else if (block == Blocks.glass || block == Blocks.glass_pane) {
            worldObj.func_147480_a(xTile, yTile, zTile, false);
        }
    }
}
