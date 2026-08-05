package net.nmccoy.legendgear.legacy.entities;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

import java.util.List;

public class EntityQuake extends Entity implements IEntityAdditionalSpawnData {

    public static int MAX_LIFESPAN = 60;
    public static int PULSE_INTERVAL = 7;
    public static double FIRST_PULSE_RADIUS = 1.0D;
    public static double RADIUS_PER_TICK = 0.2D;
    public static double VERTICAL_LAUNCH = 0.5D;
    public static double HORIZONTAL_LAUNCH = 0.3D;

    public int damage_per_hit = 7;
    public Entity thrower;
    public boolean noFF;
    public int lifetime;
    public boolean oneshot;
    public double oneshot_radius = 5.0D;

    public EntityQuake(World world) {
        super(world);
        this.setSize(0.25F, 0.25F);
        this.noClip = true;
    }

    public EntityQuake(World world, double x, double y, double z, Entity responsible) {
        this(world, x, y, z, responsible, false);
    }

    public EntityQuake(World world, double x, double y, double z, Entity responsible, boolean safeToUser) {
        super(world);
        this.noFF = safeToUser;
        this.setSize(0.0F, 0.0F);
        this.setPosition(x, y, z);
        this.yOffset = 0.0F;
        this.noClip = true;
        this.thrower = responsible;
    }

    public EntityQuake(World world, double x, double y, double z, Entity responsible, boolean safeToUser, double radius) {
        this(world, x, y, z, responsible, safeToUser);
        this.oneshot = true;
        this.oneshot_radius = radius;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (this.lifetime == 0 && this.worldObj.isRemote && !this.oneshot) {
            for (int i = 0; i < 15; i++) {
                LegendGear.proxy.addRuneParticle(this.worldObj, this.posX + this.rand.nextGaussian() * 0.3D, this.posY, this.posZ + this.rand.nextGaussian() * 0.3D, 0.0D, this.rand.nextDouble(), 0.0D, 1.5F);
            }
        }

        if (this.oneshot) {
            this.doPulse(this.oneshot_radius);
            this.setDead();
        } else {
            if (this.lifetime % PULSE_INTERVAL == 0) {
                this.doPulse(FIRST_PULSE_RADIUS + RADIUS_PER_TICK * this.lifetime);
            }
            this.lifetime++;
            if (this.lifetime > MAX_LIFESPAN) {
                this.setDead();
            }
        }
    }

    public void doPulse(double radius) {
        if (this.worldObj.isRemote) {
            for (int i = 0; i < 12; i++) {
                double th = i * Math.PI * 2.0D / 12.0D;
                double vx = Math.cos(th);
                double vz = Math.sin(th);
                this.worldObj.spawnParticle("largeexplode", this.posX + vx * radius, this.posY, this.posZ + vz * radius, vx * 0.05D, 0.2D, vz * 0.05D);
            }
        } else {
            List entities = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(radius, radius, radius));
            for (Object object : entities) {
                Entity entity = (Entity) object;
                if (entity instanceof EntityLivingBase) {
                    EntityLivingBase living = (EntityLivingBase) entity;
                    if (living.onGround && living.getDistanceToEntity(this) <= radius && !(living.equals(thrower) && this.noFF)) {
                        DamageSource damage = DamageSource.causeIndirectMagicDamage(this, thrower);
                        living.attackEntityFrom(damage, this.damage_per_hit);
                        living.addVelocity(this.rand.nextGaussian() * HORIZONTAL_LAUNCH, VERTICAL_LAUNCH, this.rand.nextGaussian() * HORIZONTAL_LAUNCH);
                    }
                }
            }
        }
    }

    @Override
    protected void entityInit() {
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
    }

    @Override
    public void writeSpawnData(ByteBuf data) {
        data.writeBoolean(this.oneshot);
        data.writeDouble(this.oneshot_radius);
    }

    @Override
    public void readSpawnData(ByteBuf data) {
        this.oneshot = data.readBoolean();
        this.oneshot_radius = data.readDouble();
    }
}
