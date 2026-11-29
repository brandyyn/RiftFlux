package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import java.util.UUID;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public final class OccultGnatSwarm extends EntityMob {
    private UUID ownerId;
    private long expiresAt;
    private long nextStrike;

    public OccultGnatSwarm(World world) {
        super(world);
        setSize(0.55F, 0.55F);
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityLivingBase.class, 10, true, false,
                new IEntitySelector() {
                    @Override public boolean isEntityApplicable(Entity candidate) {
                        if (!(candidate instanceof EntityLivingBase) || candidate instanceof OccultGnatSwarm) return false;
                        if (ownerId == null) return candidate instanceof EntityPlayer;
                        EntityPlayerMP caster = OccultWhispersPlayerData.onlinePlayer(ownerId);
                        return caster != null && caster.worldObj == worldObj
                                && OccultElementalField.eligible(caster, (EntityLivingBase) candidate);
                    }
                }));
    }

    OccultGnatSwarm(World world, EntityPlayer caster, long life) {
        this(world, life);
        ownerId = caster.getUniqueID();
    }

    OccultGnatSwarm(World world, long life) {
        this(world);
        expiresAt = world.getTotalWorldTime() + life;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(14);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(16);
    }

    @Override protected boolean isAIEnabled() { return true; }
    @Override protected void fall(float distance) {}
    @Override protected String getLivingSound() { return null; }

    @Override
    public void onLivingUpdate() {
        if (!worldObj.isRemote) {
            long now = worldObj.getTotalWorldTime();
            if (expiresAt != 0 && now >= expiresAt) {
                setDead();
                return;
            }
            EntityLivingBase target = getAttackTarget();
            if (target != null && target.isEntityAlive() && !(target instanceof OccultGnatSwarm)) {
                EntityPlayerMP caster = ownerId == null ? null : OccultWhispersPlayerData.onlinePlayer(ownerId);
                if (ownerId != null && (caster == null || caster.worldObj != worldObj
                        || !OccultElementalField.eligible(caster, target))) {
                    setAttackTarget(null);
                } else {
                    double dx = target.posX - posX, dz = target.posZ - posZ;
                    if (getDistanceSqToEntity(target) <= 2.5 && now >= nextStrike && getEntitySenses().canSee(target)) {
                        nextStrike = now + 18;
                        if (target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, caster == null ? this : caster), 5)) {
                            target.addPotionEffect(new PotionEffect(Potion.poison.id, 40, 0));
                        }
                    } else if (worldObj.blockExists(MathHelper.floor_double(posX + Math.signum(dx)),
                            MathHelper.floor_double(posY + 0.6), MathHelper.floor_double(posZ + Math.signum(dz)))) {
                        motionX += MathHelper.clamp_double(dx * 0.025, -0.055, 0.055);
                        motionY += MathHelper.clamp_double((target.posY + target.height * 0.8 - posY) * 0.08, -0.12, 0.12);
                        motionZ += MathHelper.clamp_double(dz * 0.025, -0.055, 0.055);
                    }
                }
            }
        } else if ((ticksExisted + getEntityId()) % 3 == 0) {
            worldObj.spawnParticle("smoke", posX + (rand.nextFloat() - 0.5) * 0.65, posY + 0.3,
                    posZ + (rand.nextFloat() - 0.5) * 0.65, 0, 0.01, 0);
        }
        if (!onGround && motionY < 0) motionY *= 0.7;
        super.onLivingUpdate();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound data) {
        super.writeEntityToNBT(data);
        data.setLong("ExpiresAt", expiresAt);
        if (ownerId != null) {
            data.setLong("OwnerMost", ownerId.getMostSignificantBits());
            data.setLong("OwnerLeast", ownerId.getLeastSignificantBits());
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound data) {
        super.readEntityFromNBT(data);
        expiresAt = data.getLong("ExpiresAt");
        if (data.hasKey("OwnerMost", 4) && data.hasKey("OwnerLeast", 4)) {
            ownerId = new UUID(data.getLong("OwnerMost"), data.getLong("OwnerLeast"));
        }
    }
}
