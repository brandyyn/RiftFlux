package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultWaterField extends Entity implements IEntityAdditionalSpawnData {
    static final int SPOUT = 0;
    static final int JAWS = 1;
    static final int WAVE = 2;
    private static final int BITE_STATUS = 66;
    private int mode;
    private int faith;
    private long deadline;
    private long nextPulse;
    private long showJawsUntil;
    private UUID ownerId;
    private IntOpenHashSet waveHits;

    public OccultWaterField(World world) {
        super(world);
        setSize(0.25F, 0.25F);
    }

    OccultWaterField(World world, EntityPlayerMP owner, int faith, int mode) {
        this(world);
        this.mode = mode;
        this.faith = faith;
        ownerId = owner.getUniqueID();
        deadline = world.getTotalWorldTime() + (mode == WAVE ? Math.min(45, faith / 10) : Math.min(800, faith));
        if (mode == WAVE) {
            waveHits = new IntOpenHashSet();
        }
    }

    @Override
    protected void entityInit() {}

    @Override
    public void onUpdate() {
        if (worldObj.isRemote) {
            return;
        }
        long now = worldObj.getTotalWorldTime();
        if (ownerId == null || now >= deadline) {
            setDead();
            return;
        }
        if (now < nextPulse) {
            return;
        }
        EntityPlayerMP owner = OccultWhispersPlayerData.onlinePlayer(ownerId);
        if (owner == null || !owner.isEntityAlive()) {
            setDead();
            return;
        }
        WorldServer world = (WorldServer) worldObj;
        if (mode == WAVE) {
            advanceWave(world, owner);
        } else {
            int interval = mode == SPOUT ? 5 : 10;
            nextPulse = now + (nextPulse == 0 ? 1 + getEntityId() % interval : interval);
            if (mode == SPOUT) {
                double range = Math.min(16.0, faith * 0.05);
                pull(world, owner, posX, posY, posZ, range, (float) Math.min(16.0, faith * 0.003),
                        0.1, 0.05, this);
                world.func_147487_a("splash", posX, posY + range * 0.25, posZ, 16, 0.35, range * 0.2, 0.35, 0.08);
            } else {
                bite(world, owner);
            }
        }
    }

    @SuppressWarnings("unchecked")
    static void pull(WorldServer world, EntityPlayer owner, double x, double y, double z, double radius,
            float damage, double horizontal, double vertical, Entity source) {
        List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class,
                AxisAlignedBB.getBoundingBox(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius));
        double maxDistance = radius * radius;
        DamageSource water = null;
        for (EntityLivingBase entity : targets) {
            if (!canAffect(owner, entity) || entity.getDistanceSq(x, y, z) >= maxDistance) {
                continue;
            }
            entity.addVelocity(Math.signum(x - entity.posX) * horizontal, Math.signum(y - entity.posY) * vertical,
                    Math.signum(z - entity.posZ) * horizontal);
            if (entity.isInWater()) {
                if (water == null) {
                    water = DamageSource.causeIndirectMagicDamage(source, owner);
                }
                entity.attackEntityFrom(water, damage);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void bite(WorldServer world, EntityPlayer owner) {
        List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class,
                AxisAlignedBB.getBoundingBox(posX - 1.5, posY, posZ - 1.5, posX + 1.5, posY + 3, posZ + 1.5));
        DamageSource water = null;
        boolean hit = false;
        for (EntityLivingBase target : targets) {
            if (!canAffect(owner, target)) {
                continue;
            }
            if (water == null) {
                water = DamageSource.causeIndirectMagicDamage(this, owner);
            }
            float power = (float) Math.min(20.0, faith * (target.isWet() ? 0.006 : 0.005));
            if (target.attackEntityFrom(water, power)) {
                target.motionX = 0;
                target.motionY = 0;
                target.motionZ = 0;
                target.velocityChanged = true;
                target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 200, Math.min(3, (int) power)));
                hit = true;
            }
        }
        if (hit) {
            showJawsUntil = world.getTotalWorldTime() + 60;
            world.setEntityState(this, (byte) BITE_STATUS);
            world.func_147487_a("bubble", posX, posY + 1, posZ, 20, 0.9, 0.6, 0.9, 0.1);
        }
    }

    @SuppressWarnings("unchecked")
    private void advanceWave(WorldServer world, EntityPlayer owner) {
        double endX = posX + motionX, endY = posY + motionY, endZ = posZ + motionZ;
        double width = Math.min(3.2, 0.7 + ticksExisted * 0.12);
        AxisAlignedBB path = AxisAlignedBB.getBoundingBox(Math.min(posX, endX) - width,
                Math.min(posY, endY) - 1, Math.min(posZ, endZ) - width, Math.max(posX, endX) + width,
                Math.max(posY, endY) + 1, Math.max(posZ, endZ) + width);
        if (!world.checkChunksExist(MathHelper.floor_double(path.minX), MathHelper.floor_double(path.minY),
                MathHelper.floor_double(path.minZ), MathHelper.floor_double(path.maxX),
                MathHelper.floor_double(path.maxY), MathHelper.floor_double(path.maxZ))
                || !clearRay(world, endX, endY, endZ)) {
            setDead();
            return;
        }
        double horizontal = motionX * motionX + motionZ * motionZ;
        List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class, path);
        DamageSource water = null;
        for (EntityLivingBase target : targets) {
            if (waveHits.contains(target.getEntityId()) || !canAffect(owner, target)) {
                continue;
            }
            double dx = target.posX - posX, dz = target.posZ - posZ;
            double scale = horizontal <= 0.0001 ? 0
                    : Math.max(0, Math.min(1, (dx * motionX + dz * motionZ) / horizontal));
            double gapX = dx - scale * motionX, gapZ = dz - scale * motionZ;
            if (gapX * gapX + gapZ * gapZ >= width * width
                    || !clearRay(world, target.posX, target.boundingBox.minY + target.height * 0.5, target.posZ)) {
                continue;
            }
            if (water == null) {
                water = DamageSource.causeIndirectMagicDamage(this, owner);
            }
            if (target.attackEntityFrom(water, (float) Math.min(24.0, faith * 0.009))) {
                waveHits.add(target.getEntityId());
                target.addVelocity(motionX * 0.6, Math.max(0.15, motionY * 0.4), motionZ * 0.6);
            }
        }
        setPosition(endX, endY, endZ);
        if ((ticksExisted & 1) == 0) {
            world.func_147487_a("splash", endX, endY, endZ, 12, width * 0.6, 0.25, width * 0.6, 0.1);
        }
    }

    private boolean clearRay(World world, double x, double y, double z) {
        return world.func_147447_a(Vec3.createVectorHelper(posX, posY, posZ), Vec3.createVectorHelper(x, y, z),
                false, true, false) == null;
    }

    private static boolean canAffect(EntityPlayer owner, EntityLivingBase target) {
        if (owner == target || !target.isEntityAlive() || target.canBreatheUnderwater()) {
            return false;
        }
        if (target instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) target;
            return MinecraftServer.getServer().isPVPEnabled() && owner.canAttackPlayer(player)
                    && !"poseidon".equals(OccultWhispersPlayerData.get(player).cult);
        }
        return true;
    }

    public int jawsTicksLeft() {
        return mode == JAWS ? (int) Math.max(0, showJawsUntil - worldObj.getTotalWorldTime()) : 0;
    }

    @Override
    public void handleHealthUpdate(byte status) {
        if (status == BITE_STATUS) {
            showJawsUntil = worldObj.getTotalWorldTime() + 60;
        } else {
            super.handleHealthUpdate(status);
        }
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeByte(mode);
        buffer.writeByte(jawsTicksLeft());
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        mode = MathHelper.clamp_int(buffer.readUnsignedByte(), SPOUT, WAVE);
        showJawsUntil = worldObj.getTotalWorldTime() + Math.min(60, buffer.readUnsignedByte());
    }

    @Override
    public boolean writeToNBTOptional(NBTTagCompound tag) {
        return mode != WAVE && super.writeToNBTOptional(tag);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        mode = MathHelper.clamp_int(tag.getInteger("Mode"), SPOUT, JAWS);
        faith = Math.max(0, tag.getInteger("Faith"));
        deadline = tag.getLong("Deadline");
        if (tag.hasKey("OwnerMost", 4) && tag.hasKey("OwnerLeast", 4)) {
            ownerId = new UUID(tag.getLong("OwnerMost"), tag.getLong("OwnerLeast"));
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setInteger("Mode", mode);
        tag.setInteger("Faith", faith);
        tag.setLong("Deadline", deadline);
        if (ownerId != null) {
            tag.setLong("OwnerMost", ownerId.getMostSignificantBits());
            tag.setLong("OwnerLeast", ownerId.getLeastSignificantBits());
        }
    }
}
