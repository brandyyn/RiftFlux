package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public final class OccultGhost extends OccultTameable {
    private long expiresAt;
    private long nextStrike;
    private boolean wandering;
    private float damage = 5;

    public OccultGhost(World world) {
        super(world);
        setSize(0.65F, 1.65F);
        isImmuneToFire = true;
        targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
        targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(4, new net.minecraft.entity.ai.EntityAINearestAttackableTarget(this, EntityPlayer.class,
                0, true, false, new IEntitySelector() {
                    @Override public boolean isEntityApplicable(Entity target) {
                        return !wandering && !isTamed();
                    }
                }));
    }

    static OccultGhost bound(World world, EntityPlayer owner, long life, float damage) {
        OccultGhost ghost = new OccultGhost(world);
        ghost.setTamed(true);
        ghost.func_152115_b(owner.getUniqueID().toString());
        ghost.expiresAt = life == 0 ? 0 : world.getTotalWorldTime() + life;
        ghost.damage = damage;
        return ghost;
    }

    void setLife(long ticks) {
        expiresAt = worldObj.getTotalWorldTime() + ticks;
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        wandering = rand.nextBoolean();
        return super.onSpawnWithEgg(data);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(20);
    }

    @Override protected boolean isAIEnabled() { return true; }
    @Override protected boolean canDespawn() { return !isTamed() && super.canDespawn(); }
    @Override public EnumCreatureAttribute getCreatureAttribute() { return EnumCreatureAttribute.UNDEAD; }
    @Override public EntityAgeable createChild(EntityAgeable other) { return null; }
    @Override protected void fall(float distance) {}
    @Override public boolean canBePushed() { return false; }

    @Override
    public boolean getCanSpawnHere() {
        return worldObj.difficultySetting != EnumDifficulty.PEACEFUL && worldObj.checkNoEntityCollision(boundingBox)
                && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty() && !worldObj.isAnyLiquid(boundingBox);
    }

    @Override
    public void onLivingUpdate() {
        if (!worldObj.isRemote) {
            long now = worldObj.getTotalWorldTime();
            if (expiresAt != 0 && now >= expiresAt || !isTamed() && worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
                setDead();
                return;
            }
            EntityLivingBase target = getAttackTarget();
            EntityLivingBase owner = getOwner();
            if (target != null && target != owner && target.isEntityAlive() && !isSitting()) {
                double distance = getDistanceSqToEntity(target);
                if (distance <= 5 && now >= nextStrike && getEntitySenses().canSee(target)) {
                    nextStrike = now + 20;
                    target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, owner == null ? this : owner), damage);
                } else if (distance > 5) {
                    steer(target);
                }
            } else if (owner != null && !isSitting() && getDistanceSqToEntity(owner) > 16) {
                steer(owner);
            }
        }
        if (!onGround && motionY < 0) motionY *= 0.65;
        super.onLivingUpdate();
    }

    private void steer(EntityLivingBase target) {
        double dx = target.posX - posX, dz = target.posZ - posZ;
        int x = MathHelper.floor_double(posX + Math.signum(dx));
        int y = MathHelper.floor_double(posY + height * 0.4);
        int z = MathHelper.floor_double(posZ + Math.signum(dz));
        if (!worldObj.blockExists(x, y, z)) return;
        motionX += MathHelper.clamp_double(dx * 0.03, -0.06, 0.06);
        motionZ += MathHelper.clamp_double(dz * 0.03, -0.06, 0.06);
        motionY += worldObj.isAirBlock(x, y, z)
                ? MathHelper.clamp_double((target.posY + 0.6 - posY) * 0.065, -0.1, 0.1) : 0.13;
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (player.getHeldItem() != null || !func_152114_e(player)) return false;
        if (!worldObj.isRemote) {
            setSitting(!isSitting());
            if (isSitting()) setAttackTarget(null);
            CultStatue.tell(player, isSitting() ? "urn.servant_stay" : "urn.servant_follow");
        }
        return true;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound data) {
        super.writeEntityToNBT(data);
        data.setLong("ExpiresAt", expiresAt);
        data.setFloat("Strike", damage);
        data.setBoolean("Wandering", wandering);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound data) {
        super.readEntityFromNBT(data);
        expiresAt = data.getLong("ExpiresAt");
        damage = MathHelper.clamp_float(data.getFloat("Strike"), 1, 25);
        wandering = data.getBoolean("Wandering");
    }
}
