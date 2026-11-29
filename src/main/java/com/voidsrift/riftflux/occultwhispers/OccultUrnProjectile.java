package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultUrnProjectile extends EntityThrowable {
    private int effect;
    private int power;
    private int duration;
    private boolean lingering;

    public OccultUrnProjectile(World world) {
        super(world);
    }

    OccultUrnProjectile(World world, EntityPlayer owner, NBTTagCompound data) {
        super(world, owner);
        readRecipe(data);
    }

    @Override protected float getGravityVelocity() { return 0.1F; }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && (ticksExisted >= 80 || ChthonicKnife.loadedRayDistance(worldObj,
                Vec3.createVectorHelper(posX, posY, posZ), Vec3.createVectorHelper(motionX, motionY, motionZ), 1) < 1)) {
            setDead();
        } else {
            super.onUpdate();
        }
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote) return;
        EntityLivingBase caster = getThrower();
        if (caster instanceof EntityPlayer && OccultUrns.supports(effect)) {
            EntityPlayer owner = (EntityPlayer) caster;
            WorldServer world = (WorldServer) worldObj;
            Vec3 point = hit.hitVec;
            double x = point == null ? posX : point.xCoord;
            double y = point == null ? posY : point.yCoord;
            double z = point == null ? posZ : point.zCoord;
            world.playSoundEffect(x, y, z, "game.potion.smash", 0.8F, 1);
            if (OccultUrns.isTerrainEffect(effect)) {
                OccultUrns.terrain(world, owner, x, y, z, effect, power, duration);
                world.func_147487_a(OccultUrns.PARTICLES[effect], x, y, z, 20, 1, 0.4, 1, 0.04);
            } else if (effect == 3 && !lingering) {
                VeleTome.swarm(world, owner, x - 0.4, y + 0.4, z, null);
                VeleTome.swarm(world, owner, x + 0.4, y + 0.4, z, null);
            } else if (effect != 13 && lingering) {
                OccultUrnField cloud = new OccultUrnField(world, owner, effect, power, duration);
                cloud.setPosition(x, y, z);
                world.spawnEntityInWorld(cloud);
            } else {
                OccultUrns.pulse(world, this, owner, x, y, z, effect, power, duration, 3, false);
            }
        }
        setDead();
    }

    private void readRecipe(NBTTagCompound data) {
        effect = OccultUrns.effect(data);
        power = MathHelper.clamp_int(data.getInteger("Power"), 0, 3);
        duration = MathHelper.clamp_int(data.getInteger("Duration"), 0, 3);
        lingering = data.getBoolean("Linger");
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound data) {
        super.readEntityFromNBT(data);
        readRecipe(data);
        ticksExisted = MathHelper.clamp_int(data.getInteger("Age"), 0, 80);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound data) {
        super.writeEntityToNBT(data);
        data.setInteger("Effect", effect);
        data.setInteger("Power", power);
        data.setInteger("Duration", duration);
        data.setBoolean("Linger", lingering);
        data.setInteger("Age", ticksExisted);
    }
}
