package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public final class OccultKraken extends EntitySquid {
    public OccultKraken(World world) {
        super(world);
        setSize(4, 2);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(160);
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        entityDropItem(new ItemStack(Items.fish), 0);
        if (recentlyHit) entityDropItem(new ItemStack(OccultUrns.krakenInk, 1 + rand.nextInt(1 + looting)), 0);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote || !isInWater() || (ticksExisted + getEntityId()) % 15 != 0) return;
        // Only active krakens query nearby swimming prey; no separate scans for players and mobs.
        List<EntityLivingBase> prey = worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(10, 5, 10));
        for (EntityLivingBase target : prey) {
            if (!prey(target) || target.getDistanceSqToEntity(this) > 100) continue;
            double dx = posX - target.posX, dz = posZ - target.posZ;
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance > 0.1) target.addVelocity(dx * 0.27 / distance, Math.signum(posY - target.posY) * 0.12,
                    dz * 0.27 / distance);
        }
    }

    public void collideWithEntity(Entity entity) {
        if (worldObj.isRemote || !(entity instanceof EntityLivingBase) || entity instanceof EntityWaterMob || !entity.isInWater()) return;
        EntityLivingBase target = (EntityLivingBase) entity;
        if (devoted(target)) {
            if (!target.isPotionActive(Potion.moveSpeed)) target.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 25, 2));
        } else if (target.isEntityAlive()) {
            target.attackEntityFrom(DamageSource.drown, 6);
        }
    }

    private boolean prey(EntityLivingBase target) {
        return target != this && !(target instanceof EntityWaterMob) && target.isInWater() && target.isEntityAlive() && !devoted(target);
    }

    private static boolean devoted(EntityLivingBase target) {
        return target instanceof EntityPlayer && "poseidon".equals(OccultWhispersPlayerData.get((EntityPlayer) target).cult);
    }
}
