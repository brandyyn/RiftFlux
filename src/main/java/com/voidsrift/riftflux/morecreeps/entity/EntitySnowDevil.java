package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.entity.ai.EntityCreepAIFollowOwner;
import com.voidsrift.riftflux.morecreeps.entity.ai.EntityCreepAIOwnerHurtByTarget;
import com.voidsrift.riftflux.morecreeps.entity.ai.EntityCreepAIOwnerHurtTarget;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageOpenGuiTamableEntityName;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.EffectHelper;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

public class EntitySnowDevil extends EntityCreepBaseOwnable implements IMob, IEntityCanChangeSize {
    private static final String[] textures = {
            "textures/entity/snowdevil1",
            "textures/entity/snowdevil2"
    };

    public EntitySnowDevil(World world) {
        super(world);

        creatureType = EnumCreatureType.monster;

        setSize(width * 1.6F, height * 1.0F);

        baseHealth = (float) rand.nextInt(50) + 15.0F;

        baseAttackDamage = 3.0D;

        // 1.2.5 moveSpeed 0.6.
        baseSpeed = CreepsPetHelper.legacyMoveSpeed(0.6D);

        updateAttributes();
    }

    @Override
    protected String[] getAvailableTextures() {
        return textures;
    }

    @Override
    protected String[] getTamedNames() {
        return MoreCreepsConfig.snowDevilNames;
    }

    @Override
    public boolean isTamable() {
        return true;
    }

    /**
     * Wild devils hunt players. Tamed devils follow their owner and fight whatever hurts the owner or is attacking a
     * player (1.2.5 picked any creature within 20 blocks that was targeting a player); 1.12.2 kept the hostile set
     * for tamed devils, so they hunted other players and never defended their owner.
     */
    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));
        if (isTamed()) {
            tasks.addTask(4, new EntityCreepAIFollowOwner(this, 1.0D, 6.0F, 2.0F));
        } else {
            tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        }
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));

        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        if (isTamed()) {
            targetTasks.addTask(2, new EntityCreepAIOwnerHurtByTarget(this));
            targetTasks.addTask(3, new EntityCreepAIOwnerHurtTarget(this));
        } else {
            targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        }
    }

    /** Tamed state changes the AI set; the base only rebuilds it when the wander state changes. */
    @Override
    public void tame(EntityPlayer player) {
        super.tame(player);
        resetTarget();
        initEntityAI();
        if (!worldObj.isRemote) {
            MoreCreepsAchievements.grant(player, MoreCreepsAchievements.snowDevil);
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (worldObj.isRemote || !isTamed() || (ticksExisted + getEntityId()) % 20 != 0) {
            return;
        }

        if (getAttackTarget() instanceof EntityPlayer) {
            resetTarget();
        }

        if (PetsConfig.SNOW_DEVIL_BITE_CHANCE > 0 && rand.nextInt(PetsConfig.SNOW_DEVIL_BITE_CHANCE) == 0) {
            bitePlayer();
        } else if (getAttackTarget() == null && rand.nextInt(6) == 0) {
            defendPlayers();
        }
    }

    /**
     * 1.2.5 "dangerous pet": a tamed Snow Devil still goes for the nearest player now and then, its owner included,
     * bites once and calms down again.
     */
    private void bitePlayer() {
        EntityPlayer player = worldObj.getClosestVulnerablePlayerToEntity(this, 3.0D);
        if (player != null && canEntityBeSeen(player)) {
            faceEntity(player, 30.0F, 30.0F);
            swingItem();
            attackEntityAsMob(player);
        }
    }

    /** 1.2.5 defence: attack a creature within 20 blocks that is fighting a player. */
    private void defendPlayers() {
        @SuppressWarnings("unchecked")
        List<EntityCreature> creatures = worldObj.getEntitiesWithinAABB(EntityCreature.class, boundingBox.expand(20.0D, 20.0D, 20.0D));
        for (EntityCreature creature : creatures) {
            if (creature == this || !creature.isEntityAlive()
                    || (creature instanceof EntityCreepBaseOwnable && ((EntityCreepBaseOwnable) creature).isTamed())) {
                continue;
            }
            EntityLivingBase target = creature.getAttackTarget();
            if (target instanceof EntityPlayer || creature.getEntityToAttack() instanceof EntityPlayer) {
                setAttackTarget(creature);
                return;
            }
        }
    }

    /** 1.2.5: open-sky spawns on or in snow with light above 6. */
    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        return (worldObj.getBlock(x, y - 1, z) == Blocks.snow_layer || worldObj.getBlock(x, y, z) == Blocks.snow_layer)
                && CreepsPetHelper.canSpawnOnSurface(this, 6);
    }

    /** 1.2.5 pitched the call by size. */
    @Override
    public void playLivingSound() {
        String sound = getLivingSound();
        if (sound != null) {
            playSound(sound, getSoundVolume(), getSoundPitch() + (1.0F - getModelSize()) * 2.0F);
        }
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 2;
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.snowDevilSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.snowDevilHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.snowDevilDeathSound;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(10) == 0) {
            dropItem(Item.getItemFromBlock(Blocks.ice), rand.nextInt(3) + 1);

            dropItem(Item.getItemFromBlock(Blocks.snow), rand.nextInt(10) + 1);
        } else {
            dropItem(Item.getItemFromBlock(Blocks.snow), rand.nextInt(5) + 2);
        }
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        if (isTamed()) {
            if (player.isSneaking() && isPlayerOwner(player)) {
                if (!worldObj.isRemote && player instanceof EntityPlayerMP) {
                    CreepsNetwork.CHANNEL.sendTo(new MessageOpenGuiTamableEntityName(getEntityId()), (EntityPlayerMP) player);
                }

                return true;
            }
        } else {
            ItemStack itemStack = player.inventory.getCurrentItem();

            if (itemStack != null && itemStack.getItem() == Items.snowball) {
                if (worldObj.isRemote) {
                    EffectHelper.smoke(worldObj, this, rand, false);
                    return true;
                }

                tame(player);

                if (--itemStack.stackSize <= 0) {
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                }

                return true;

            }
        }

        return super.interact(player);
    }

    @Override
    protected String getTamedSound() {
        return CreepsSounds.snowDevilTamedSound;
    }

    @Override
    public float maxShrink() {
        return 0.4F;
    }

    @Override
    public float getRayAmount() {
        return 0.2F;
    }

    @Override
    public float maxGrowth() {
        return 4.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
    }

    @Override
    public void onShrink(EntityShrink source) {
    }
}
