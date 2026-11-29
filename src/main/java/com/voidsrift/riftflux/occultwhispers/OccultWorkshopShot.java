package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultWorkshopShot extends EntityThrowable implements IEntityAdditionalSpawnData {
    static final int BOLT = 0, HOOK = 1, BOLAS = 2, GRENADE = 3;
    private static final String[] PARTICLES = {"explode", "flame", "snowballpoof", "witchMagic"};
    private int kind;
    private int element;
    private boolean explosive;

    public OccultWorkshopShot(World world) { super(world); }

    OccultWorkshopShot(World world, EntityLivingBase shooter, int kind, int element, boolean explosive, float speed) {
        super(world, shooter);
        this.kind = kind;
        this.element = element;
        this.explosive = explosive;
        Vec3 aim = shooter.getLookVec();
        setThrowableHeading(aim.xCoord, aim.yCoord, aim.zCoord, speed, kind == HOOK ? 0 : 0.4F);
    }

    public int kind() { return kind; }

    @Override
    protected float getGravityVelocity() {
        return kind == HOOK ? 0.012F : kind == BOLT ? 0.035F : 0.065F;
    }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && (ticksExisted >= (kind == HOOK ? 24 : 90)
                || ChthonicKnife.loadedRayDistance(worldObj, Vec3.createVectorHelper(posX, posY, posZ),
                        Vec3.createVectorHelper(motionX, motionY, motionZ), 1) < 1)) {
            setDead();
            return;
        }
        super.onUpdate();
        if (worldObj.isRemote && (ticksExisted & 1) == 0 && (kind == HOOK || kind == BOLT && element != 0)) {
            worldObj.spawnParticle(kind == HOOK ? "crit" : PARTICLES[element], posX, posY, posZ, 0, 0, 0);
        }
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (worldObj.isRemote) return;
        EntityLivingBase source = getThrower();
        if (source == null || !source.isEntityAlive() || source.worldObj != worldObj) {
            setDead();
            return;
        }
        Vec3 impact = hit.hitVec == null ? Vec3.createVectorHelper(posX, posY, posZ) : hit.hitVec;
        EntityLivingBase victim = hit.entityHit instanceof EntityLivingBase ? (EntityLivingBase) hit.entityHit : null;
        if (kind == HOOK && source instanceof EntityPlayer) {
            EntityPlayer owner = (EntityPlayer) source;
            if (victim != null) {
                if (allowed(source, victim)
                        && victim.attackEntityFrom(DamageSource.causeThrownDamage(this, source), 1)) {
                    pull(victim, owner.posX, owner.posY, owner.posZ);
                }
            } else if (hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK && owner.ridingEntity == null) {
                pull(owner, impact.xCoord, impact.yCoord, impact.zCoord);
            }
        } else if (kind == GRENADE) {
            discharge((WorldServer) worldObj, this, source, impact.xCoord, impact.yCoord, impact.zCoord, element, 4, 9);
        } else {
            if (victim != null && allowed(source, victim)
                    && victim.attackEntityFrom(DamageSource.causeThrownDamage(this, source), kind == BOLT ? 10 : 2)) {
                if (kind == BOLAS) {
                    victim.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 100, 5));
                    victim.motionX *= 0.1;
                    victim.motionZ *= 0.1;
                } else {
                    applyElement(victim, element);
                }
            }
            if (explosive) discharge((WorldServer) worldObj, this, source, impact.xCoord, impact.yCoord, impact.zCoord, element, 2.5, 6);
        }
        setDead();
    }

    private static void pull(EntityLivingBase target, double x, double y, double z) {
        double dx = x - target.posX, dy = y - target.posY, dz = z - target.posZ;
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance < 1 || distance > 40) return;
        double scale = Math.min(1.65, distance * 0.2) / distance;
        target.addVelocity(dx * scale, MathHelper.clamp_double(dy * scale + 0.18, -0.4, 1), dz * scale);
    }

    static boolean allowed(EntityLivingBase owner, EntityLivingBase target) {
        if (owner instanceof OccultAutomaton) return ((OccultAutomaton) owner).mayAttack(target);
        if (owner instanceof EntityPlayer) return OccultElementalField.eligible((EntityPlayer) owner, target);
        return owner == null ? !(target instanceof EntityPlayer) && target.isEntityAlive()
                : target != owner && target.isEntityAlive();
    }

    static void applyElement(EntityLivingBase target, int element) {
        if (element == 1) target.setFire(7);
        if (element == 2) target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 160, 2));
        if (element == 3) target.addPotionEffect(new PotionEffect(Potion.poison.id, 140, 1));
    }

    @SuppressWarnings("unchecked")
    static void discharge(WorldServer world, EntityLivingBase owner, double x, double y, double z,
            int element, double radius, float damage) {
        discharge(world, owner, owner, x, y, z, element, radius, damage);
    }

    @SuppressWarnings("unchecked")
    private static void discharge(WorldServer world, net.minecraft.entity.Entity source, EntityLivingBase owner,
            double x, double y, double z, int element, double radius, float damage) {
        List<EntityLivingBase> affected = world.getEntitiesWithinAABB(EntityLivingBase.class,
                AxisAlignedBB.getBoundingBox(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius));
        DamageSource attack = source == null ? DamageSource.generic : DamageSource.causeThrownDamage(source, owner);
        for (EntityLivingBase target : affected) {
            if (target.getDistanceSq(x, y, z) > radius * radius || !allowed(owner, target)) continue;
            if (target.attackEntityFrom(attack, damage)) applyElement(target, element);
        }
        world.playSoundEffect(x, y, z, "random.explode", 0.75F, element == 0 ? 0.8F : 1.25F);
        world.func_147487_a(PARTICLES[element], x, y + 0.35, z, 36, radius * 0.3, 0.35, radius * 0.3, 0.07);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound saved) {
        super.readEntityFromNBT(saved);
        kind = saved.getByte("Kind") & 3;
        element = saved.getByte("Element") & 3;
        explosive = saved.getBoolean("Explosive");
        ticksExisted = MathHelper.clamp_int(saved.getInteger("Age"), 0, 90);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound saved) {
        super.writeEntityToNBT(saved);
        saved.setByte("Kind", (byte) kind);
        saved.setByte("Element", (byte) element);
        saved.setBoolean("Explosive", explosive);
        saved.setInteger("Age", ticksExisted);
    }

    @Override public void writeSpawnData(ByteBuf data) { data.writeByte(kind | (element << 2)); }
    @Override public void readSpawnData(ByteBuf data) {
        int bits = data.readUnsignedByte();
        kind = bits & 3;
        element = bits >> 2 & 3;
    }
}
