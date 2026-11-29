package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultElementalField extends Entity {
    static final int SHOCK_WAVE = 1;
    static final int SHOCK_ORB = 2;
    static final int FIRE_RING = 3;
    static final int FIRE_CYCLONE = 4;
    static final int SMALL_SPIKES = 5;
    static final int LARGE_SPIKES = 6;
    static final int EARTH_WAVE = 7;
    static final int EARTHQUAKE = 8;
    static final int SOOT = 9;
    static final int SAND_CYCLONE = 10;
    static final int WIND_FRONT = 11;
    static final int TORNADO = 12;
    static final int DENSE_SMOKE = 13;
    static final int SACRED_BARRIER = 14;
    private UUID ownerId;
    private long createdAt;
    private long expiresAt;
    private long nextPulse;
    private int kind;
    private int faith;
    private float headingX;
    private float headingZ;
    private IntOpenHashSet waveHits;

    public OccultElementalField(World world) {
        super(world);
        setSize(0.5F, 0.5F);
    }

    OccultElementalField(World world, EntityPlayer owner, int kind, int faith) {
        this(world);
        ownerId = owner.getUniqueID();
        this.kind = kind;
        this.faith = faith;
        createdAt = world.getTotalWorldTime();
        int duration;
        switch (kind) {
            case SHOCK_WAVE: duration = 60; break;
            case SHOCK_ORB: duration = Math.min(800, faith); break;
            case FIRE_RING: duration = 25; break;
            case FIRE_CYCLONE: duration = (int) Math.min(600, 4L * faith / 5); break;
            case SMALL_SPIKES:
            case LARGE_SPIKES: duration = 25; break;
            case EARTH_WAVE: duration = 40; break;
            case EARTHQUAKE: duration = 100; break;
            case WIND_FRONT: duration = 55; break;
            case TORNADO: duration = 150; break;
            case DENSE_SMOKE: duration = 200; break;
            case SACRED_BARRIER: duration = 1200; break;
            default: duration = Math.min(500, faith); break;
        }
        expiresAt = createdAt + duration;
        if (oneHit(kind)) waveHits = new IntOpenHashSet();
    }

    void setDirection(float x, float z) {
        double length = Math.sqrt(x * x + z * z);
        if (length > 0.01) {
            headingX = (float) (x / length);
            headingZ = (float) (z / length);
        }
    }

    private static boolean oneHit(int kind) {
        return kind == SHOCK_WAVE || kind == FIRE_RING || kind == SMALL_SPIKES || kind == LARGE_SPIKES
                || kind == EARTH_WAVE || kind == WIND_FRONT;
    }

    @Override protected void entityInit() {}

    @Override
    @SuppressWarnings("unchecked")
    public void onUpdate() {
        if (worldObj.isRemote) return;
        long now = worldObj.getTotalWorldTime();
        if (now >= expiresAt || ownerId == null || kind < SHOCK_WAVE || kind > SACRED_BARRIER) {
            if (kind == SHOCK_ORB && ownerId != null && now >= expiresAt) {
                EntityPlayerMP owner = OccultWhispersPlayerData.onlinePlayer(ownerId);
                if (owner != null && owner.worldObj == worldObj) {
                    explode((WorldServer) worldObj, owner, posX, posY, posZ, faith);
                }
            }
            setDead();
            return;
        }
        if (now < nextPulse) return;
        boolean flame = kind == FIRE_RING || kind == FIRE_CYCLONE;
        boolean earth = kind >= SMALL_SPIKES && kind <= SAND_CYCLONE;
        boolean wave = waveHits != null;
        // Restrict continuous effects to one query per second; moving rings need finer position updates.
        nextPulse = now + (wave ? 5 : 20);
        EntityPlayerMP owner = OccultWhispersPlayerData.onlinePlayer(ownerId);
        if (owner == null || owner.worldObj != worldObj || !owner.isEntityAlive()) return;
        double x = posX, z = posZ;
        long age = now - createdAt;
        double radius;
        switch (kind) {
            case SHOCK_ORB: radius = 5; break;
            case FIRE_CYCLONE:
            case SAND_CYCLONE:
            case TORNADO: radius = 6; break;
            case SMALL_SPIKES: radius = 3.7; break;
            case LARGE_SPIKES: radius = 5.4; break;
            case EARTH_WAVE:
            case WIND_FRONT:
                radius = 2.8;
                double speed = kind == WIND_FRONT ? 0.58 : 0.34;
                x += headingX * age * speed;
                z += headingZ * age * speed;
                if (!worldObj.blockExists(MathHelper.floor_double(x), MathHelper.floor_double(posY), MathHelper.floor_double(z))) {
                    setDead();
                    return;
                }
                break;
            case SOOT:
            case DENSE_SMOKE:
            case SACRED_BARRIER: radius = 5; break;
            case EARTHQUAKE: radius = 8; break;
            default: radius = 1.8 + age * 0.19; break;
        }
        double inner = wave && kind != EARTH_WAVE && kind != WIND_FRONT ? Math.max(0, radius - 2.2) : 0;
        double radiusSq = radius * radius;
        double innerSq = inner * inner;
        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(x - radius, posY - 1.3, z - radius,
                x + radius, posY + (kind == TORNADO ? 12 : kind == SHOCK_ORB ? 5 : 3), z + radius);
        List<EntityLivingBase> targets = worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area);
        DamageSource spell = null;
        for (EntityLivingBase target : targets) {
            double dx = target.posX - x, dz = target.posZ - z;
            double distance = dx * dx + dz * dz;
            if (distance > radiusSq || distance < innerSq || !eligible(owner, target)
                    || flame && (target.isImmuneToFire() || target.isPotionActive(Potion.fireResistance))
                    || wave && waveHits.contains(target.getEntityId())) continue;
            if (kind == DENSE_SMOKE) {
                target.addPotionEffect(new PotionEffect(Potion.blindness.id, 65, 0));
                target.addPotionEffect(new PotionEffect(Potion.weakness.id, 65, 1));
                continue;
            }
            if (kind == SACRED_BARRIER) {
                boolean corrupt = target instanceof EntityPlayer
                        && OccultWhispersPlayerData.get((EntityPlayer) target).soulTaint() >= 50;
                if (corrupt || OccultCross.unholy(target)) {
                    if (spell == null) spell = DamageSource.causeIndirectMagicDamage(this, owner);
                    if (target.attackEntityFrom(spell, 3)) target.addVelocity(dx * 0.12, 0.12, dz * 0.12);
                }
                continue;
            }
            if (spell == null) spell = DamageSource.causeIndirectMagicDamage(this, owner);
            boolean hurt = target.attackEntityFrom(spell, Math.min(15, 2 + faith * (flame ? 0.012F : 0.015F)));
            if (!hurt) continue;
            if (wave) waveHits.add(target.getEntityId());
            if (flame) target.setFire(4);
            else if (kind == SOOT) target.addPotionEffect(new PotionEffect(Potion.blindness.id, 65, 0));
            else target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 45, 1));
            if (kind == FIRE_CYCLONE || kind == SAND_CYCLONE || kind == TORNADO) {
                target.addVelocity(-dz * 0.07, kind == TORNADO ? 0.46 : 0.23, dx * 0.07);
            } else if (kind == WIND_FRONT) {
                target.addVelocity(headingX * 0.75, 0.22, headingZ * 0.75);
            }
            else if (earth && kind != SOOT) target.addVelocity(0, kind == EARTHQUAKE ? 0.3 : 0.46, 0);
        }
        ((WorldServer) worldObj).func_147487_a(flame ? "flame" : kind == SOOT || kind == DENSE_SMOKE ? "largesmoke"
                        : kind == SACRED_BARRIER ? "happyVillager" : earth ? "blockcrack_1_0"
                        : kind == WIND_FRONT || kind == TORNADO ? "cloud" : "magicCrit", x, posY + 0.7, z,
                wave ? 20 : 28, radius * 0.5, 0.25, radius * 0.5, 0.06);
    }

    static boolean eligible(EntityPlayer owner, EntityLivingBase target) {
        return target != owner && target.isEntityAlive()
                && (!(target instanceof EntityPlayer) || owner.canAttackPlayer((EntityPlayer) target))
                && (!(target instanceof EntityTameable) || !((EntityTameable) target).func_152114_e(owner));
    }

    static boolean explode(WorldServer world, EntityPlayer owner, double x, double y, double z, int faith) {
        float size = Math.min(3.0F, faith * 0.003F);
        int extent = MathHelper.ceiling_float_int(size * 3);
        int bx = MathHelper.floor_double(x), bz = MathHelper.floor_double(z);
        if (!world.checkChunksExist(bx - extent, 0, bz - extent, bx + extent, 0, bz + extent)) return false;
        world.newExplosion(owner, x, y, z, size, false, true);
        return true;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound data) {
        kind = data.getInteger("Kind");
        faith = Math.max(0, data.getInteger("Faith"));
        createdAt = data.getLong("CreatedAt");
        expiresAt = data.getLong("ExpiresAt");
        headingX = data.getFloat("HeadingX");
        headingZ = data.getFloat("HeadingZ");
        if (data.hasKey("OwnerMost", 4) && data.hasKey("OwnerLeast", 4)) {
            ownerId = new UUID(data.getLong("OwnerMost"), data.getLong("OwnerLeast"));
        }
        if (oneHit(kind)) {
            waveHits = new IntOpenHashSet();
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound data) {
        data.setInteger("Kind", kind);
        data.setInteger("Faith", faith);
        data.setLong("CreatedAt", createdAt);
        data.setLong("ExpiresAt", expiresAt);
        data.setFloat("HeadingX", headingX);
        data.setFloat("HeadingZ", headingZ);
        if (ownerId != null) {
            data.setLong("OwnerMost", ownerId.getMostSignificantBits());
            data.setLong("OwnerLeast", ownerId.getLeastSignificantBits());
        }
    }
}
