package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.EffectHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class EntityTombstone extends EntityCreepBaseOwnable {
    private NBTTagCompound additionalProps;

    private TombstoneType type;

    /** Server only: 1.2.5 kept these through death; the shared tombstone fields do not cover them. */
    private int buriedSpeedBoost;
    private float buriedModelSize = 1.0F;
    private float buriedHitboxScale = 1.0F;

    /** 1.2.5 brought a revived pet back with this much health. */
    private static final float REVIVED_HEALTH = 5.0F;

    public EntityTombstone(World world) {
        super(world);

        // 1.12.2 set these only in the tombstone-creating constructor, so a tombstone reloaded from disk
        // counted as a regular creature and had a non-zero walk speed.
        creatureType = EnumCreatureType.ambient;
        experienceValue = 0;
        baseSpeed = 0.0D;

        setSize(0.8F, 0.8F);
        additionalProps = new NBTTagCompound();

        updateAttributes();
    }

    public EntityTombstone(World world, EntityCreepBaseOwnable deadEntity) {
        this(world);

        setLocationAndAngles(deadEntity.posX, deadEntity.posY, deadEntity.posZ, deadEntity.rotationYaw, 0.0F);
        setBaseTexture(deadEntity.getBaseTexture());
        setLevel(deadEntity.getLevel());
        setExperience(deadEntity.getExperience());
        setTotalDamage(deadEntity.getTotalDamage());
        setArmor(deadEntity.getArmor());
        setInterest(deadEntity.getInterest());
        if (deadEntity.getOwnerId() != null) {
            setOwner(deadEntity.getOwnerId());
        }
        setWanderState(deadEntity.getWanderState());
        setHealthBoost(deadEntity.getHealthBoost());
        buriedSpeedBoost = deadEntity.getSpeedBoost();
        buriedModelSize = deadEntity.getModelSize();
        buriedHitboxScale = deadEntity.getHitboxScale();
        setSkillAttack(deadEntity.getSkillAttack());
        setSkillDefend(deadEntity.getSkillDefend());
        setSkillHealing(deadEntity.getSkillHealing());
        setSkillSpeed(deadEntity.getSkillSpeed());
        if (deadEntity.hasCustomNameTag()) {
            setCustomNameTag(deadEntity.getCustomNameTag());
        }
        setTombstoneType(TombstoneType.getTombstoneType(deadEntity.getClass()));

        deadEntity.onTombstoneCreate(additionalProps);

        updateAttributes();
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setString("TombstoneType", type == null ? "" : type.name());
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        type = TombstoneType.byName(tag.getString("TombstoneType"));
    }

    @Override
    public boolean getAlwaysRenderNameTag() {
        return false;
    }

    @Override
    public boolean getAlwaysRenderNameTagForRender() {
        return false;
    }

    /** Localized name of the buried creature type, for the tombstone inscription. */
    public String getDeadCreatureTypeName() {
        return StatCollector.translateToLocal(type == null ? "entity.generic.name" : type.getNameKey());
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();
    }

    @Override
    protected String getLivingSound() {
        if (rand.nextInt(10) == 0) {
            return CreepsSounds.tombstoneSound;
        }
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

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        return false;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    public boolean canDespawn() {
        return false;
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack itemStack = player.inventory.getCurrentItem();

        if (itemStack == null || itemStack.getItem() != CreepsItems.lifeGem) {
            if (!worldObj.isRemote) {
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.tombstone.lifegem"));
            }
            return true;
        } else if (!isPlayerOwner(player)) {
            if (!worldObj.isRemote) {
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.tombstone.notyour"));
            }
            return true;
        }

        itemStack.stackSize--;

        player.swingItem();

        EffectHelper.smoke(worldObj, this, rand, false);

        if (!worldObj.isRemote && type != null) {
            EntityCreepBaseOwnable entity = type.create(worldObj);

            // 1.2.5 raised the pet where it was buried, one level lower, with its progress towards the next level
            // reset and 5 health; 1.12.2 moved it to the player at full health and kept the progress.
            entity.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0.0F);
            entity.setBaseTexture(getBaseTexture());
            entity.setLevel(Math.max(1, getLevel() - 1));
            if (hasCustomNameTag()) {
                entity.setCustomNameTag(getCustomNameTag());
            }
            entity.setExperience(getExperience());
            entity.setTotalDamage(0);
            entity.setArmor(getArmor());
            entity.setInterest(getInterest());
            if (getOwnerId() != null) {
                entity.setOwner(getOwnerId());
            }
            entity.setWanderState(getWanderState());
            entity.setHealthBoost(getHealthBoost());
            entity.setSkillAttack(getSkillAttack());
            entity.setSkillDefend(getSkillDefend());
            entity.setSkillHealing(getSkillHealing());
            entity.setSkillSpeed(getSkillSpeed());
            entity.setModelSize(buriedModelSize);
            if (buriedHitboxScale != entity.getHitboxScale()) {
                entity.putSizeNBT(buriedHitboxScale);
            }
            if (buriedSpeedBoost > 0) {
                entity.setSpeedBoost(buriedSpeedBoost);
            }
            entity.onRevive(additionalProps);
            // 1.12.2 applied level, health boost and skills without recomputing attributes, so the revived
            // pet kept its level-1 health and size until its next level-up.
            entity.updateAttributes();
            entity.setInitialHealth();
            entity.setHealth(Math.min(REVIVED_HEALTH, entity.getMaxHealth()));
            worldObj.spawnEntityInWorld(entity);
            setDead();
        }

        return true;
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/tombstone.png");
    }

    @Override
    public void onLivingUpdate() {
        motionX = 0.0D;
        motionY = 0.0D;
        motionZ = 0.0D;

        super.onLivingUpdate();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        compound.setTag("MoreCreepsTombstone", additionalProps);
        compound.setInteger("MoreCreepsTombstoneSpeedBoost", buriedSpeedBoost);
        compound.setFloat("MoreCreepsTombstoneModelSize", buriedModelSize);
        compound.setFloat("MoreCreepsTombstoneHitboxScale", buriedHitboxScale);
        // 1.12.2 dereferenced a null type here for tombstones not created from a dead pet.
        if (type != null) {
            compound.setString("MoreCreepsTombstoneType", type.name());
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);

        additionalProps = compound.getCompoundTag("MoreCreepsTombstone");
        buriedSpeedBoost = compound.getInteger("MoreCreepsTombstoneSpeedBoost");
        if (compound.hasKey("MoreCreepsTombstoneModelSize")) {
            buriedModelSize = compound.getFloat("MoreCreepsTombstoneModelSize");
        }
        if (compound.hasKey("MoreCreepsTombstoneHitboxScale")) {
            buriedHitboxScale = compound.getFloat("MoreCreepsTombstoneHitboxScale");
        }
        setTombstoneType(TombstoneType.byName(compound.getString("MoreCreepsTombstoneType")));
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float amt) {
        return false;
    }

    private void setTombstoneType(TombstoneType tombstoneType) {
        if (tombstoneType == null || tombstoneType == type) {
            return;
        }
        type = tombstoneType;
        markSyncDirty();
    }

    private enum TombstoneType {
        GUINEA_PIG(EntityGuineaPig.class) {
            @Override
            EntityCreepBaseOwnable create(World world) {
                return new EntityGuineaPig(world);
            }
        },
        HOTDOG(EntityHotdog.class) {
            @Override
            EntityCreepBaseOwnable create(World world) {
                return new EntityHotdog(world);
            }
        },
        /** 1.2.5 buried adult Ponies too; the Pony decides through canBeRevived and carries its own state in the hooks. */
        PONY(EntityPony.class) {
            @Override
            EntityCreepBaseOwnable create(World world) {
                return new EntityPony(world);
            }
        };


        private final Class<? extends Entity> entityClass;
        /** "entity.<registered name>.name", resolved on first use once entities are registered. */
        private String nameKey;

        TombstoneType(Class<? extends Entity> entityClass) {
            this.entityClass = entityClass;
        }

        abstract EntityCreepBaseOwnable create(World world);

        String getNameKey() {
            if (nameKey == null) {
                Object name = EntityList.classToStringMapping.get(entityClass);
                nameKey = "entity." + (name == null ? "generic" : name) + ".name";
            }
            return nameKey;
        }

        static TombstoneType getTombstoneType(Class<? extends Entity> entityClass) {
            for (TombstoneType tombstoneType : values()) {
                if (tombstoneType.entityClass == entityClass) {
                    return tombstoneType;
                }
            }
            return null;
        }

        static TombstoneType byName(String name) {
            if (name == null || name.isEmpty()) {
                return null;
            }
            for (TombstoneType tombstoneType : values()) {
                if (tombstoneType.name().equals(name)) {
                    return tombstoneType;
                }
            }
            return null;
        }
    }
}
