package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * Severed Army Guy arm or leg (1.2.5 {@code CREEPSEntityArmyGuyArm}, a 5-health living prop). It lies around for 250
 * ticks, bleeds when it disappears and drops Limbs when destroyed.
 */
public class EntityArmyGuyArm extends EntityCreepBase {
    private int lifetime = 250;

    public EntityArmyGuyArm(World world) {
        super(world);
        baseTexture = "textures/entity/armyguy";
        baseHealth = 5.0F;
        baseSpeed = 0.0D;
        baseAttackDamage = 0.0D;
        experienceValue = 0;
        setSize(0.6F, 0.3F);
        updateAttributes();
    }

    /** Leg pieces use the leg texture; arms keep the Army Guy skin. */
    public void setLeg(boolean leg) {
        baseTexture = leg ? "textures/entity/armyguyleg" : "textures/entity/armyguy";
        updateTexture();
    }

    public void setLimbSize(float size) {
        setModelSize(size);
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();
    }

    /** A loose limb never counts towards any spawn cap. */
    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return false;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public void onUpdate() {
        setAttackTarget(null);
        super.onUpdate();
        if (!worldObj.isRemote && lifetime-- < 0) {
            setDead();
        }
    }

    @Override
    public void setDead() {
        if (!worldObj.isRemote && !isDead && MoreCreepsConfig.blood) {
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.BLOOD, posX, posY, posZ, 0.0D, 0.1D, 0.0D, 0, 0.75F, 30, 0.0F, 0.08F);
        }
        super.setDead();
    }

    @Override
    protected void dropItemsOnDeath() {
        dropItem(CreepsItems.limbs, 1);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("Lifetime", lifetime);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        if (compound.hasKey("Lifetime")) {
            lifetime = compound.getInteger("Lifetime");
        }
    }

    @Override
    protected String getLivingSound() {
        return null;
    }

    @Override
    protected String getHurtSound() {
        return null;
    }

    @Override
    protected String getDeathSound() {
        return null;
    }
}
