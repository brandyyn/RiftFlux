package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsParticleParts;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * Hotdog Heaven's dog house. A housed Hotdog rides the house: it stays a single live entity in the world (the pet
 * roster keeps tracking it) and 1.7.10 saves it with the house in its own entity NBT, so housing never duplicates or
 * loses the pet.
 */
public class EntityDogHouse extends EntityCreepBase {
    public EntityDogHouse(World world) {
        super(world);

        creatureType = EnumCreatureType.ambient;

        setModelSize(2.5F);

        setSize(width * 2.5F, height * 2.5F);

        baseSpeed = 0.0D;

        baseHealth = 20.0F;

        updateAttributes();
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/doghouse.png");
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();
    }

    @Override
    public void onLivingUpdate() {
        motionX = 0.0D;
        motionY = 0.0D;
        motionZ = 0.0D;

        super.onLivingUpdate();

        if (worldObj.isRemote && riddenByEntity instanceof EntityHotdog && rand.nextInt(10) == 0) {
            spawnChimneySmoke();
        }

        if (inWater) {
            setDead();
        }
    }

    /**
     * 1.2.5 chimney smoke of an occupied house: a white bubble puff above the roof, 0.75 blocks behind the centre
     * along the house's facing. The 1.2.5 offsets are in the unscaled model and follow the body yaw.
     */
    private void spawnChimneySmoke() {
        float yaw = renderYawOffset;
        double xHeading = -MathHelper.sin((yaw * (float) Math.PI) / 180.0F);
        double zHeading = MathHelper.cos((yaw * (float) Math.PI) / 180.0F);
        CreepsEffects.spawn(worldObj, CreepsEffects.Effect.BUBBLES,
                posX + xHeading * 0.1D, boundingBox.minY + 2.0D, posZ - 0.75D + zHeading * 0.5D,
                0.0D, 0.0D, 0.0D, CreepsParticleParts.WHITE, 1.2F);
    }

    @Override
    public void onUpdate() {
        ignoreFrustumCheck = true;

        super.onUpdate();
    }

    @Override
    protected boolean canDespawn() {
        return getHealth() < 1;
    }

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        return getHealth() <= 0;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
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

    @Override
    public void setDead() {
        smoke();

        super.setDead();
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float amt) {
        if (amt < 1.0F) {
            amt = 1.0F;
        }

        boolean flag = super.attackEntityFrom(damageSource, amt);

        if (flag) {
            hurtTime = maxHurtTime = 10;

            smoke();
        }

        return flag;
    }

    public void smoke() {
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 2; j++) {
                double d = rand.nextGaussian() * 0.02D;
                double d1 = rand.nextGaussian() * 0.02D;
                double d2 = rand.nextGaussian() * 0.02D;
                worldObj.spawnParticle("explode", ((posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width) + (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width - (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F) + (double) i) - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) i - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", ((posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width) + (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F) + (double) i) - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width - (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) i - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", ((posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width) + (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F) + (double) i) - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width - (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) i - (double) width, d, d1, d2);
            }
        }
    }

    /**
     * Server side: moves {@code player}'s nearest free tamed Hotdog within 16 blocks into the house and heals it fully,
     * as 1.2.5 did (1.12.2 skipped the heal and also grabbed dogs off the owner's head).
     */
    private boolean houseDog(EntityPlayer player) {
        @SuppressWarnings("unchecked")
        List<EntityHotdog> hotdogs = worldObj.getEntitiesWithinAABB(EntityHotdog.class, boundingBox.expand(16.0D, 16.0D, 16.0D));
        EntityHotdog closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (EntityHotdog hotdog : hotdogs) {
            if (!hotdog.isEntityAlive() || !hotdog.isTamed() || !hotdog.isPlayerOwner(player)
                    || hotdog.ridingEntity != null || hotdog.riddenByEntity != null) {
                continue;
            }
            double distance = getDistanceSqToEntity(hotdog);
            if (distance < closestDistance) {
                closest = hotdog;
                closestDistance = distance;
            }
        }

        if (closest == null || !closest.startRiding(this, true)) {
            return false;
        }
        closest.setHealth(closest.getMaxHealth());
        return true;
    }

    /**
     * Empty-handed click: an occupied house lets its dog out (1.12.2 put the dog on the player's head instead); an empty
     * house takes in the player's nearest tamed Hotdog. The Hotdog's own mount and unmount sounds are the 1.2.5
     * "pickup" and "put down" lines.
     */
    @Override
    protected boolean interact(EntityPlayer player) {
        if (player.inventory.getCurrentItem() != null) {
            return super.interact(player);
        }

        Entity occupant = getFirstPassenger();
        if (occupant instanceof EntityHotdog) {
            EntityHotdog hotdog = (EntityHotdog) occupant;
            if (!hotdog.isPlayerOwner(player)) {
                return true;
            }
            if (!worldObj.isRemote) {
                hotdog.dismountRidingEntity();
                hotdog.fallDistance = -10.0F;
            }
            return true;
        }

        if (!worldObj.isRemote) {
            houseDog(player);
        }
        return true;
    }

    /** Housed Hotdogs sit exactly at the house origin. */
    @Override
    public void updateRiderPosition() {
        if (riddenByEntity instanceof EntityHotdog) {
            riddenByEntity.setPosition(posX, posY, posZ);
            return;
        }

        super.updateRiderPosition();
    }
}
