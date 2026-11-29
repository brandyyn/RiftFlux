package com.voidsrift.riftflux.kimchi;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.pets.PetBehaviorMode;
import com.voidsrift.riftflux.pets.PetKnockdown;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterService;
import com.voidsrift.riftflux.spawner.ItemMonsterCage;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public final class EntityKimchi extends EntityTameable {
    private double wanderX;
    private double wanderY;
    private double wanderZ;
    private int nextWanderTick;

    public EntityKimchi(World world) {
        super(world);
        setSize(0.8F, 0.85F);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10.0D);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (ItemMonsterCage.capture(this, player, player.getHeldItem())) {
            return true;
        }
        if (!ModConfig.enablePetRosterSystem && isTamed() && func_152114_e(player) && player.getHeldItem() == null) {
            if (!worldObj.isRemote) {
                setSitting(!isSitting());
            }
            return true;
        }
        return super.interact(player);
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (worldObj.isRemote) {
            return;
        }
        PetRosterEntry entry = PetRosterService.getRuntimeEntry(this);
        PetBehaviorMode mode = entry == null ? (isSitting() ? PetBehaviorMode.SITTING : PetBehaviorMode.FOLLOWING)
                : entry.mode;
        if (!PetKnockdown.isKnockedDown(this)) {
            if (mode == PetBehaviorMode.FOLLOWING) {
                nextWanderTick = 0;
                EntityPlayer owner = entry == null ? (EntityPlayer) getOwner()
                        : PetRosterService.getCachedOwner(this, entry);
                if (owner != null && !owner.isDead) {
                    double range = entry == null ? 2.5D : PetRosterService.getFollowStartDistance(entry);
                    steerToward(owner.posX, owner.boundingBox.minY + 0.6D, owner.posZ, range, 0.28D);
                }
            } else if (mode == PetBehaviorMode.WANDERING && entry != null && dimension == entry.roamDimension) {
                wander(entry);
            } else {
                nextWanderTick = 0;
            }
        }
        double previousX = posX;
        double previousZ = posZ;
        moveEntity(motionX, motionY, motionZ);
        double dx = posX - previousX;
        double dz = posZ - previousZ;
        if (dx * dx + dz * dz > 0.000625D) {
            rotationYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        }
        motionX *= 0.76D;
        motionY *= 0.76D;
        motionZ *= 0.76D;
        fallDistance = 0.0F;
    }

    private void wander(PetRosterEntry entry) {
        double x = entry.roamX + 0.5D;
        double z = entry.roamZ + 0.5D;
        double dx = posX - x;
        double dz = posZ - z;
        double radius = Math.max(1, entry.wanderRadius);
        if (dx * dx + dz * dz > radius * radius) {
            steerToward(x, entry.roamY + 0.7D, z, 0.5D, 0.17D);
            return;
        }
        // Pick a new point every few seconds. The target persists while the pet is in flight.
        if (ticksExisted >= nextWanderTick) {
            double angle = rand.nextDouble() * Math.PI * 2.0D;
            double distance = Math.sqrt(rand.nextDouble()) * radius;
            wanderX = x + Math.cos(angle) * distance;
            wanderY = entry.roamY + 0.4D + rand.nextDouble() * 1.3D;
            wanderZ = z + Math.sin(angle) * distance;
            nextWanderTick = ticksExisted + 45 + rand.nextInt(60);
        }
        steerToward(wanderX, wanderY, wanderZ, 0.45D, 0.17D);
    }

    private void steerToward(double x, double y, double z, double stopDistance, double speed) {
        double dx = x - posX;
        double dz = z - posZ;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (horizontal > stopDistance) {
            double acceleration = Math.min(speed, (horizontal - stopDistance) * 0.2D) * 0.24D;
            motionX += dx / horizontal * acceleration;
            motionZ += dz / horizontal * acceleration;
        }
        // Rise over low obstructions while retaining normal block collision.
        double dy = isCollidedHorizontally && horizontal > stopDistance ? Math.max(0.8D, y - posY) : y - posY;
        motionY += MathHelper.clamp_double(dy * 0.1D, -speed, speed) * 0.24D;
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return false;
    }

    @Override
    public EntityAgeable createChild(EntityAgeable mate) {
        return null;
    }

    @Override
    public boolean shouldRenderInPass(int pass) {
        return pass == 1;
    }
}
