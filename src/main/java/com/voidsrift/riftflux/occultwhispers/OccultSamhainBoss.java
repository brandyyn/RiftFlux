package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public abstract class OccultSamhainBoss extends EntityMob implements IBossDisplayData, IRangedAttackMob {
    private long seasonNight = Long.MIN_VALUE;
    private long poseUntil;
    private final boolean aillen;
    private int attack;

    OccultSamhainBoss(World world, boolean aillen) {
        super(world);
        this.aillen = aillen;
        setSize(aillen ? 1.0F : 0.75F, aillen ? 2.75F : 1.85F);
        isImmuneToFire = aillen;
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, new EntityAIArrowAttack(this, 1, aillen ? 32 : 24, aillen ? 18 : 14));
        tasks.addTask(2, new EntityAIWatchClosest(this, EntityPlayer.class, 16));
        tasks.addTask(3, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 10, true));
    }

    void seasonal(long night) { seasonNight = night; }

    @Override protected boolean isAIEnabled() { return true; }
    @Override protected boolean canDespawn() { return false; }
    @Override protected String getHurtSound() { return "mob.wither.hurt"; }
    @Override protected String getDeathSound() { return "mob.wither.death"; }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(300);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(40);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
    }

    @Override
    public void onLivingUpdate() {
        // Only seasonal bosses need to leave at sunrise; no scan of the world's entities is necessary.
        if (!worldObj.isRemote && seasonNight != Long.MIN_VALUE && (ticksExisted + getEntityId()) % 20 == 0
                && (seasonNight != Math.floorDiv(worldObj.getWorldTime(), 24000L) || !OccultSamhain.running(worldObj))) {
            dismissMount();
            setDead();
            return;
        }
        super.onLivingUpdate();
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float range) {
        if (worldObj.isRemote || target instanceof OccultSamhainBoss || !target.isEntityAlive()) return;
        double distance = getDistanceSqToEntity(target);
        if (distance < 12) {
            if (target.attackEntityFrom(DamageSource.causeMobDamage(this), aillen ? 15 : 12)) {
                target.knockBack(this, 1, posX - target.posX, posZ - target.posZ);
            }
            return;
        }
        attack = (attack + 1) & 3;
        if (aillen && attack != 0) {
            OccultSamhainRelics.lull((WorldServer) worldObj, this, null, 15, 1);
        } else if (aillen) {
            beginPose();
            OccultDemonFireball flame = new OccultDemonFireball(worldObj, this, 9);
            flame.setThrowableHeading(target.posX - flame.posX, target.posY + 0.7 - flame.posY,
                    target.posZ - flame.posZ, 1.45F, 2);
            worldObj.spawnEntityInWorld(flame);
            worldObj.playSoundAtEntity(this, "mob.ghast.fireball", 0.75F, 0.7F);
        } else {
            beginPose();
            if (target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 6)) {
                target.addPotionEffect(new PotionEffect(Potion.wither.id, 80, 0));
                target.addPotionEffect(new PotionEffect(Potion.blindness.id, 45, 0));
            }
        }
    }

    private void beginPose() {
        worldObj.setEntityState(this, (byte) 65);
    }

    @Override
    public void handleHealthUpdate(byte status) {
        if (status == 65) poseUntil = worldObj.getTotalWorldTime() + 18;
        else super.handleHealthUpdate(status);
    }

    final boolean specialPose() { return worldObj.getTotalWorldTime() < poseUntil; }

    private void dismissMount() {
        if (ridingEntity instanceof Mount) ridingEntity.setDead();
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!worldObj.isRemote) {
            if (seasonNight != Long.MIN_VALUE) OccultSamhain.killed(this, seasonNight);
            dismissMount();
        }
    }

    @Override
    protected void dropFewItems(boolean playerKill, int looting) {
        dropItem(aillen ? OccultSamhainRelics.harp : OccultSamhainRelics.whip, 1);
        if (!aillen && rand.nextInt(3) == 0) dropItem(OccultSamhainRelics.head, 1);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        seasonNight = nbt.hasKey("SeasonNight", 4) ? nbt.getLong("SeasonNight") : Long.MIN_VALUE;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        if (seasonNight != Long.MIN_VALUE) nbt.setLong("SeasonNight", seasonNight);
    }

    public static final class Aillen extends OccultSamhainBoss {
        public Aillen(World world) { super(world, true); }
        public boolean breathesFire() { return specialPose(); }
    }

    public static final class Dullahan extends OccultSamhainBoss {
        public Dullahan(World world) { super(world, false); }
        public boolean holdsHeadUp() { return specialPose(); }

        void spawnMount() {
            if (ridingEntity != null) return;
            Mount mount = new Mount(worldObj);
            mount.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0);
            if (!worldObj.getCollidingBoundingBoxes(mount, mount.boundingBox).isEmpty()
                    || !worldObj.spawnEntityInWorld(mount)) return;
            mountEntity(mount);
            setCurrentItemOrArmor(0, new ItemStack(OccultSamhainRelics.whip));
            setEquipmentDropChance(0, 0);
        }
    }

    public static final class Mount extends EntityHorse {
        public Mount(World world) {
            super(world);
            setHorseType(0);
            setHorseVariant(4);
            setHorseTamed(true);
            getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(300);
            getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.2);
            setHealth(getMaxHealth());
        }

        @Override public boolean interact(EntityPlayer player) { return false; }
        @Override protected void dropFewItems(boolean killedByPlayer, int looting) {}

        @Override
        public void onLivingUpdate() {
            super.onLivingUpdate();
            if (!worldObj.isRemote && ticksExisted > 60 && !(riddenByEntity instanceof Dullahan)) setDead();
        }
    }
}
