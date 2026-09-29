package com.voidsrift.riftflux.morecreeps.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/**
 * 1.2.5 beach Towel laid out by a rescued Non-Swimmer: a static prop (no AI, no movement) that players can sit on
 * by right-clicking it with an empty hand, and leave by right-clicking again or sneaking. Its pattern (towel0-5) is
 * kept in the standard {@code BaseTexture} NBT.
 */
public class EntityTowel extends EntityCreepBase {
    private static final String TOWEL_SOUND = "morecreeps:towelfun";

    public EntityTowel(World world) {
        super(world);
        baseTexture = "textures/entity/towel0";
        baseHealth = 2.0F;
        baseSpeed = 0.0D;
        baseAttackDamage = 0.0D;
        experienceValue = 0;
        // 1.2.5 used the default 0.6 x 1.8 living hitbox, a tall invisible pillar over a flat towel.
        setSize(1.0F, 0.25F);
        updateAttributes();
    }

    public void setTowelTexture(int index) {
        baseTexture = "textures/entity/towel" + index;
        updateTexture();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();
    }

    /** 1.2.5 left onLivingUpdate empty: the towel never moves, falls or despawns. */
    @Override
    public void onLivingUpdate() {
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return false;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public boolean getCanSpawnHere() {
        return true;
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        if (riddenByEntity instanceof EntityPlayer) {
            if (riddenByEntity == player && !worldObj.isRemote) {
                player.mountEntity(null);
            }
            return true;
        }
        if (player.inventory.getCurrentItem() == null && riddenByEntity == null) {
            if (!worldObj.isRemote) {
                player.mountEntity(this);
                worldObj.playSoundAtEntity(this, TOWEL_SOUND, getSoundVolume(), (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
            }
            return true;
        }
        return false;
    }

    /** 1.2.5 default mounted offset for its 1.8-high living hitbox; the Non-Swimmer's sitting offset is built on it. */
    @Override
    public double getMountedYOffset() {
        return 1.35D * com.voidsrift.riftflux.entity.EntityScale.get(this);
    }

    /**
     * A sitting player's eye goes 1.1 above the towel, as in 1.2.5; expressed through the player's own
     * {@code getYOffset} so the server (feet position) and client (eye position) agree.
     */
    @Override
    public void updateRiderPosition() {
        Entity rider = riddenByEntity;
        if (rider instanceof EntityPlayer) {
            rider.setPosition(posX, posY - 0.02D + rider.getYOffset(), posZ);
            return;
        }
        super.updateRiderPosition();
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
