package com.voidsrift.riftflux.occultwhispers;

import java.util.Collection;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultHealingBolt extends EntityThrowable {
    public OccultHealingBolt(World world) { super(world); }
    OccultHealingBolt(World world, EntityPlayer owner) { super(world, owner); }

    @Override protected float getGravityVelocity() { return 0.016F; }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && (ticksExisted >= 60 || ChthonicKnife.loadedRayDistance(worldObj,
                Vec3.createVectorHelper(posX, posY, posZ), Vec3.createVectorHelper(motionX, motionY, motionZ), 1) < 1)) {
            setDead();
        } else {
            super.onUpdate();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote) return;
        EntityLivingBase caster = getThrower();
        if (caster instanceof EntityPlayer && hit.entityHit instanceof EntityLivingBase && hit.entityHit != caster) {
            EntityLivingBase target = (EntityLivingBase) hit.entityHit;
            if (target.isEntityAlive() && !OccultCross.unholy(target)) {
                Collection<PotionEffect> active = target.getActivePotionEffects();
                if (!active.isEmpty()) {
                    // Snapshot only affected IDs since removing an effect mutates the active collection.
                    int[] removed = new int[active.size()];
                    int count = 0;
                    for (PotionEffect effect : active) {
                        int id = effect.getPotionID();
                        if (cleanses(id)) removed[count++] = id;
                    }
                    for (int i = 0; i < count; i++) target.removePotionEffect(removed[i]);
                }
                if (target.getHealth() < target.getMaxHealth()) {
                    OccultWhispersPlayerData data = OccultWhispersPlayerData.get((EntityPlayer) caster);
                    if (OccultCross.canPray(data, 1) && data.faith <= Integer.MAX_VALUE - 2) data.faith += 2;
                    target.heal(3);
                }
                target.addPotionEffect(new PotionEffect(Potion.regeneration.id, 80, 0));
            }
        }
        ((WorldServer) worldObj).func_147487_a("happyVillager", posX, posY, posZ, 8, 0.2, 0.2, 0.2, 0.05);
        setDead();
    }

    private static boolean cleanses(int id) {
        // Potion.isBadEffect is stripped from the dedicated server in 1.7.10.
        return id == Potion.moveSlowdown.id || id == Potion.digSlowdown.id || id == Potion.harm.id
                || id == Potion.confusion.id || id == Potion.blindness.id || id == Potion.hunger.id
                || id == Potion.weakness.id || id == Potion.poison.id || id == Potion.wither.id
                || id == OccultWhispersConfig.eternalFirePotionId;
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound data) {
        super.readEntityFromNBT(data);
        ticksExisted = MathHelper.clamp_int(data.getInteger("Age"), 0, 60);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound data) {
        super.writeEntityToNBT(data);
        data.setInteger("Age", ticksExisted);
    }
}
