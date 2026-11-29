package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultSatanBoss extends EntityMob implements IBossDisplayData, OccultDemon, IEntityAdditionalSpawnData {
    private static final byte ASCEND_STATUS = 61;
    private boolean ascended;
    private long nextFire;
    private long nextCurse;
    private long nextSummon;

    public OccultSatanBoss(World world) {
        super(world);
        setSize(0.8F, 1.8F);
        isImmuneToFire = true;
        experienceValue = 80;
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIAttackOnCollide(this, 1, false));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 10));
        tasks.addTask(7, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(600);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.4);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(15);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
    }

    @Override protected boolean isAIEnabled() { return true; }
    @Override protected boolean canDespawn() { return false; }
    @Override protected void fall(float distance) {}
    @Override public int getTotalArmorValue() { return 3; }
    @Override protected String getLivingSound() { return "mob.wither.idle"; }
    @Override protected String getHurtSound() { return "mob.wither.hurt"; }
    @Override protected String getDeathSound() { return "mob.wither.death"; }

    public boolean hasAscended() { return ascended; }

    @Override
    public String getCommandSenderName() {
        return StatCollector.translateToLocal(ascended ? "entity.riftflux.occultwhispers.satan_ascended.name"
                : "entity.riftflux.occultwhispers.satan_boss.name");
    }

    @Override
    protected void damageEntity(DamageSource source, float damage) {
        super.damageEntity(source, damage);
        if (!worldObj.isRemote && !ascended && getHealth() <= 200) {
            applyAscended();
            setHealth(getMaxHealth());
            nextFire = nextCurse = nextSummon = 0;
            worldObj.setEntityState(this, ASCEND_STATUS);
            worldObj.playSoundAtEntity(this, "mob.enderdragon.growl", 1, 0.65F);
            ((WorldServer) worldObj).func_147487_a("flame", posX, posY + 1, posZ, 70, 1.8, 0.8, 1.8, 0.09);
        }
    }

    private void applyAscended() {
        ascended = true;
        setSize(0.8F, 2.8F);
        if (!worldObj.isRemote) {
            getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(1700);
            getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3);
            getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(24);
        }
    }

    @Override
    public boolean isPotionApplicable(PotionEffect effect) {
        int id = effect.getPotionID();
        if (id == Potion.wither.id) return false;
        if (id == Potion.weakness.id || id == Potion.moveSlowdown.id || id == Potion.poison.id) {
            if (!worldObj.isRemote && isEntityAlive()) heal(20);
            return false;
        }
        return super.isPotionApplicable(effect);
    }

    @Override
    protected void updateAITick() {
        super.updateAITick();
        EntityLivingBase target = getAttackTarget();
        if (target == null || target instanceof OccultDemon || !target.isEntityAlive()) return;
        double distance = getDistanceSqToEntity(target);
        long now = worldObj.getTotalWorldTime();
        if (distance > 25 && distance <= 625 && now >= nextFire && getEntitySenses().canSee(target)) {
            nextFire = now + (ascended ? 45 : 60);
            OccultDemonFireball bolt = new OccultDemonFireball(worldObj, this, ascended ? 9 : 6);
            bolt.setLocationAndAngles(posX, posY + getEyeHeight(), posZ, rotationYaw, 0);
            bolt.setThrowableHeading(target.posX - posX, target.posY + target.getEyeHeight() - bolt.posY,
                    target.posZ - posZ, 1.25F, 2.0F);
            if (worldObj.spawnEntityInWorld(bolt)) worldObj.playSoundAtEntity(this, "mob.ghast.fireball", 0.65F, 0.9F);
        } else if (distance <= 25 && now >= nextFire && getEntitySenses().canSee(target)) {
            nextFire = now + 75;
            if (target.attackEntityFrom(DamageSource.causeMobDamage(this), ascended ? 10 : 6)) target.setFire(5);
        }
        if (ascended && distance <= 400 && now >= nextCurse) {
            nextCurse = now + 600;
            target.addPotionEffect(new PotionEffect(Potion.wither.id, 200, 0));
            ((WorldServer) worldObj).func_147487_a("witchMagic", target.posX, target.posY + 0.5, target.posZ,
                    24, 0.4, 0.6, 0.4, 0.05);
        }
        if (ascended && now >= nextSummon) {
            nextSummon = now + 400;
            spawnGuard(target, now);
        }
    }

    private void spawnGuard(EntityLivingBase target, long now) {
        int originX = MathHelper.floor_double(posX);
        int originY = MathHelper.floor_double(boundingBox.minY);
        int originZ = MathHelper.floor_double(posZ);
        for (int attempt = 0; attempt < 4; attempt++) {
            int x = originX + rand.nextInt(9) - 4;
            int z = originZ + rand.nextInt(9) - 4;
            if (!worldObj.blockExists(x, originY, z) || !World.doesBlockHaveSolidTopSurface(worldObj, x, originY - 1, z)
                    || !worldObj.isAirBlock(x, originY, z) || !worldObj.isAirBlock(x, originY + 1, z)) continue;
            OccultDamnedSoul guard = new OccultDamnedSoul(worldObj);
            guard.setLocationAndAngles(x + 0.5, originY, z + 0.5, rotationYaw, 0);
            guard.setExpiration(now + 600);
            guard.setAttackTarget(target);
            worldObj.spawnEntityInWorld(guard);
            break;
        }
    }

    @Override @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte status) {
        if (status == ASCEND_STATUS) applyAscended();
        else super.handleHealthUpdate(status);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound data) {
        if (data.getBoolean("Ascended")) applyAscended();
        super.readEntityFromNBT(data);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound data) {
        super.writeEntityToNBT(data);
        data.setBoolean("Ascended", ascended);
    }

    @Override public void writeSpawnData(ByteBuf buffer) { buffer.writeBoolean(ascended); }
    @Override public void readSpawnData(ByteBuf buffer) { if (buffer.readBoolean()) applyAscended(); }
}
