package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public final class OccultSnare extends EntityLiving implements IEntityAdditionalSpawnData {
    private static final byte SNARED_STATUS = 123;
    private static final int LIFETIME = 1200;
    private long expiresAt;
    private boolean snared;
    private UUID ownerId;
    private float poisonDamage = 3.0F;

    public OccultSnare(World world) {
        super(world);
        setSize(2.0F, 1.0F);
        expiresAt = world.getTotalWorldTime() + LIFETIME;
    }

    void bind(EntityPlayer player, int faith) {
        ownerId = player.getUniqueID();
        poisonDamage = Math.min(12, 2 + faith * 0.012F);
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean isEntityInvulnerable() {
        return true;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        // The spell stays at its cast position.
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!worldObj.isRemote && (isBurning() ? --expiresAt : expiresAt) <= worldObj.getTotalWorldTime()) {
            setDead();
        }
    }

    @Override
    public void collideWithEntity(Entity entity) {
        if (worldObj.isRemote || !(entity instanceof EntityLivingBase) || entity instanceof OccultSnare
                || !entity.isEntityAlive()) {
            return;
        }
        EntityLivingBase target = (EntityLivingBase) entity;
        EntityPlayerMP owner = ownerId == null ? null : OccultWhispersPlayerData.onlinePlayer(ownerId);
        if (ownerId != null && (owner == null || owner.worldObj != worldObj || !OccultElementalField.eligible(owner, target))) return;
        DamageSource source = owner == null ? DamageSource.magic : DamageSource.causeIndirectMagicDamage(this, owner);
        if (target.attackEntityFrom(source, poisonDamage)) {
            target.addPotionEffect(new PotionEffect(Potion.poison.id, 60, 1));
        }
        target.motionX = 0;
        target.motionY = 0;
        target.motionZ = 0;
        target.velocityChanged = true;
        --expiresAt;
        if (!snared) {
            snared = true;
            worldObj.setEntityState(this, SNARED_STATUS);
            worldObj.playSoundAtEntity(this, "dig.grass", 1.0F, 1.0F);
        }
    }

    public boolean getSnaredStatus() {
        return snared;
    }

    @Override
    public void handleHealthUpdate(byte status) {
        if (status == SNARED_STATUS) {
            snared = true;
        } else {
            super.handleHealthUpdate(status);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setLong("ExpiresAt", expiresAt);
        tag.setBoolean("Snared", snared);
        tag.setFloat("PoisonDamage", poisonDamage);
        if (ownerId != null) {
            tag.setLong("OwnerMost", ownerId.getMostSignificantBits());
            tag.setLong("OwnerLeast", ownerId.getLeastSignificantBits());
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey("OwnerMost", 4) && tag.hasKey("OwnerLeast", 4)) {
            ownerId = new UUID(tag.getLong("OwnerMost"), tag.getLong("OwnerLeast"));
            poisonDamage = net.minecraft.util.MathHelper.clamp_float(tag.getFloat("PoisonDamage"), 1, 12);
        }
        if (tag.hasKey("ExpiresAt", 4)) {
            expiresAt = tag.getLong("ExpiresAt");
        }
        snared = tag.getBoolean("Snared");
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeBoolean(snared);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        snared = buffer.readBoolean();
    }
}
