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

public class EntityFireblast extends Entity implements IEntityAdditionalSpawnData {

    public static int MAX_LIFESPAN = 70;
    public static int DETONATION_TIME = 60;
    public static int PULSE_INTERVAL = 7;
    public static double VERTICAL_LAUNCH = 0.5D;
    public static double HORIZONTAL_LAUNCH = 0.3D;
    public static double DETONATION_RADIUS = 8.0D;

    public int damage_per_hit = 15;
    public Entity thrower;
    public boolean noFF;
    public int lifetime;

    public EntityFireblast(World world) {
        super(world);
        this.setSize(0.25F, 0.25F);
        this.noClip = true;
    }

    public EntityFireblast(World world, double x, double y, double z, Entity responsible) {
        this(world, x, y, z, responsible, false);
    }

    public EntityFireblast(World world, double x, double y, double z, Entity responsible, boolean safeToUser) {
        super(world);
        this.noFF = safeToUser;
        this.setSize(0.0F, 0.0F);
        this.setPosition(x, y, z);
        this.yOffset = 0.0F;
        this.noClip = true;
        this.thrower = responsible;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (this.lifetime == 0 && this.worldObj.isRemote) {
            for (int i = 0; i < 15; i++) {
                LegendGear.proxy.addRuneParticle(this.worldObj, this.posX + this.rand.nextGaussian() * 0.3D, this.posY, this.posZ + this.rand.nextGaussian() * 0.3D, 0.0D, this.rand.nextDouble(), 0.0D, 1.5F);
            }
        }

        if (this.lifetime == 0 && !this.worldObj.isRemote) {
            this.worldObj.playSoundAtEntity(this, "fire.ignite", 1.0F, 0.8F);
        }

        if (this.lifetime < DETONATION_TIME) {
            double progress = (double) this.lifetime / (double) DETONATION_TIME;
            double decel = 1.0D - progress;
            decel = decel * decel * decel;
            decel = 1.0D - decel;
            double radius = DETONATION_RADIUS * decel;
            double theta = decel * Math.PI * 4.0D;
            for (int i = 0; i < 3; i++) {
                double ox = Math.cos(theta) * radius;
                double oz = Math.sin(theta) * radius;
                LegendGear.proxy.addFlareParticle(this.worldObj, this.posX + ox, this.posY, this.posZ + oz, 0.0D, 0.05D, 0.0D, 3.0F);
                theta += Math.PI * 2.0D / 3.0D;
            }
        }

        if (this.lifetime == DETONATION_TIME) {
            this.worldObj.playSoundAtEntity(this, "mob.ghast.fireball", 3.0F, 0.8F);
            this.worldObj.playSoundAtEntity(this, "mob.ghast.fireball", 3.0F, 1.0F);
            this.worldObj.playSoundAtEntity(this, "mob.ghast.fireball", 3.0F, 1.2F);
            this.burnThings(DETONATION_RADIUS);
        }

        if (this.lifetime > DETONATION_TIME) {
            for (int i = 0; i < 5; i++) {
                LegendGear.proxy.addFlareParticle(this.worldObj, this.posX + this.rand.nextGaussian() * DETONATION_RADIUS * 0.5D, this.posY, this.posZ + this.rand.nextGaussian() * DETONATION_RADIUS * 0.5D, 0.0D, 0.5D, 0.0D, 10.0F);
                this.worldObj.spawnParticle("lava", this.posX + this.rand.nextGaussian() * DETONATION_RADIUS * 0.5D, this.posY, this.posZ + this.rand.nextGaussian() * DETONATION_RADIUS * 0.5D, 0.0D, 0.5D, 0.0D);
            }
        }

        this.lifetime++;
        if (this.lifetime >= MAX_LIFESPAN) {
            this.setDead();
        }
    }

    private void burnThings(double radius) {
        List entities = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(radius, radius, radius));
        for (Object object : entities) {
            Entity entity = (Entity) object;
            if (entity instanceof EntityLivingBase) {
                EntityLivingBase living = (EntityLivingBase) entity;
                if (living.getDistanceToEntity(this) <= radius && !(living.equals(thrower) && this.noFF)) {
                    DamageSource damage = DamageSource.causeIndirectMagicDamage(this, thrower);
                    damage.damageType = DamageSource.inFire.damageType;
                    living.attackEntityFrom(damage, this.damage_per_hit);
                    living.setFire(10);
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
    }

    @Override
    public void readSpawnData(ByteBuf data) {
    }
}
