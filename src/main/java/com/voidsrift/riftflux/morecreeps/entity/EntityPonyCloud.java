package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * 1.2.5 Pony Cloud: sinks with a bought baby pony on top, faces the nearest player on the way down, drops the pony
 * off when it touches ground or water and then puffs away.
 *
 * <p>Delivery is server-driven and made reliable: the cloud never despawns (1.12.2 let it despawn high above the
 * player, dropping the pony to its death), it is invulnerable, and it re-seats a carried pony that got separated
 * before landing. Once delivered, both sides shrink the cloud locally, so the fade does not sync every tick.</p>
 */
public class EntityPonyCloud extends EntityCreepBase {
    private static final int EXPLODE_CHANCE = 1500;
    private static final byte STATUS_SMOKE = 40;

    private boolean delivered;

    /** Model size lost since delivery; advanced locally on both sides. */
    private float deliveredShrink;

    /** The pony being delivered (server), re-mounted if it gets separated before landing. */
    private EntityPony cargo;

    public EntityPonyCloud(World world) {
        super(world);

        creatureType = EnumCreatureType.ambient;
        experienceValue = 2;

        setSize(width * 0.8F, height * 1.3F);

        setModelSize(2.0F);

        baseHealth = (float) rand.nextInt(15) + 100.0F;

        baseAttackDamage = 0.0D;

        baseSpeed = 0.0D;

        updateAttributes();
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setBoolean("Delivered", delivered);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        delivered = tag.getBoolean("Delivered");
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();
    }

    public boolean getDelivered() {
        return delivered;
    }

    private void setDelivered(boolean value) {
        if (delivered != value) {
            delivered = value;
            markSyncDirty();
        }
    }

    /** Seats {@code pony} on the cloud; both are already in the world. */
    void carry(EntityPony pony) {
        cargo = pony;
        pony.startRiding(this, true);
    }

    @Override
    public float getModelSize() {
        return super.getModelSize() - deliveredShrink;
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/ponycloud.png");
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.ponyCloudLivingSound;
    }

    /** 1.2.5 lowered the voice as the cloud shrank: (1 - size) * 2 around the usual spread. */
    @Override
    protected float getSoundPitch() {
        return (rand.nextFloat() - rand.nextFloat()) * 0.2F + (1.0F - getModelSize()) * 2.0F;
    }

    @Override
    public int getTalkInterval() {
        return 100;
    }

    @Override
    protected String getHurtSound() {
        return null;
    }

    @Override
    protected String getDeathSound() {
        return null;
    }

    /** 1.2.5: the pony sits 1.5 above the cloud's base. */
    @Override
    public double getMountedYOffset() {
        return 1.5D * com.voidsrift.riftflux.entity.EntityScale.get(this);
    }

    @Override
    public boolean isEntityInvulnerable() {
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean getCanSpawnHere() {
        return false;
    }

    @Override
    protected void fall(float distance) {
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        return false;
    }

    @Override
    public void knockBack(Entity entity, float strength, double x, double z) {
    }

    @Override
    public void onLivingUpdate() {
        motionX = 0.0D;
        motionZ = 0.0D;

        if (worldObj.isRemote) {
            spawnTrailSmoke();
        } else {
            updateDelivery();
        }

        if (delivered) {
            deliveredShrink += 0.025F;
            if (!worldObj.isRemote && getModelSize() < 0.25F) {
                worldObj.setEntityState(this, STATUS_SMOKE);
                setDead();
            }
        } else {
            motionY = -0.15D;
        }

        super.onLivingUpdate();
    }

    private void updateDelivery() {
        if (rand.nextInt(EXPLODE_CHANCE) == 0) {
            playSound(CreepsSounds.ponyCloudKillSound, 1.0F, getSoundPitch());
            worldObj.newExplosion(null, posX, posY, posZ, PonyConfig.CLOUD_EXPLOSION_POWER, false,
                    PonyConfig.CLOUD_EXPLOSION_POWER > 0.0F && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing"));
        }

        if (delivered) {
            return;
        }

        Entity rider = getFirstPassenger();
        if (rider == null && cargo != null && cargo.isEntityAlive() && cargo.ridingEntity == null
                && cargo.getDistanceSqToEntity(this) < 16.0D) {
            cargo.startRiding(this, true);
            rider = cargo;
        }
        if (rider == null) {
            // Nothing to deliver (the pony died, or the cloud was loaded without its pony).
            setDead();
            return;
        }

        if (onGround || isInWater()) {
            if (rider instanceof EntityCreepBase) {
                ((EntityCreepBase) rider).dismountRidingEntity();
            } else {
                rider.mountEntity(null);
            }
            rider.fallDistance = -25.0F;
            cargo = null;
            playSound(CreepsSounds.ponyPopOffSound, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
            playSound("random.pop", 0.9F, ((rand.nextFloat() - rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            worldObj.setEntityState(this, STATUS_SMOKE);
            setDelivered(true);
            return;
        }

        EntityPlayer player = worldObj.getClosestPlayerToEntity(this, 10.0D);
        if (player != null) {
            faceEntity(player, 30.0F, 30.0F);
        }
    }

    /** 1.2.5 white CREEPSFxSmoke trail, five puffs a tick. Client world. */
    private void spawnTrailSmoke() {
        double xHeading = -MathHelper.sin(rotationYaw * (float) Math.PI / 180.0F);
        double zHeading = MathHelper.cos(rotationYaw * (float) Math.PI / 180.0F);
        for (int i = 0; i < 5; i++) {
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE,
                    posX + rand.nextGaussian() * 0.25D - rand.nextGaussian() * 0.25D + xHeading,
                    posY + 1.5D + rand.nextGaussian() * 0.5D - rand.nextGaussian() * 0.5D,
                    posZ + rand.nextGaussian() * 0.25D - rand.nextGaussian() * 0.25D + zHeading,
                    0.0D, 0.0D, 0.0D, EntityPony.PART_WHITE, 0.55F);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte id) {
        if (id == STATUS_SMOKE) {
            spawnSmoke();
        } else {
            super.handleHealthUpdate(id);
        }
    }

    /** 1.2.5 cloud {@code smoke()}: a big burst of puffs. */
    private void spawnSmoke() {
        for (int i = 0; i < 7; i++) {
            for (int k = 0; k < 4; k++) {
                for (int j = 0; j < 5; j++) {
                    worldObj.spawnParticle("explode",
                            posX + rand.nextFloat() * width * 2.0F - width,
                            posY + rand.nextFloat() * height,
                            posZ + rand.nextFloat() * width * 2.0F - width,
                            rand.nextGaussian() * 0.12D, rand.nextGaussian() * 0.12D, rand.nextGaussian() * 0.12D);
                }
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        NBTTagCompound props = compound.getCompoundTag("MoreCreepsPonyCloud");
        props.setBoolean("Delivered", delivered);
        props.setFloat("DeliveredShrink", deliveredShrink);
        compound.setTag("MoreCreepsPonyCloud", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        NBTTagCompound props = compound.getCompoundTag("MoreCreepsPonyCloud");
        setDelivered(props.getBoolean("Delivered"));
        deliveredShrink = props.getFloat("DeliveredShrink");
    }
}
