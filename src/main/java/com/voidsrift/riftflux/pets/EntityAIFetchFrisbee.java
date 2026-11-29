package com.voidsrift.riftflux.pets;

import com.voidsrift.riftflux.morecreeps.entity.EntityFrisbee;
import com.voidsrift.riftflux.morecreeps.entity.EntityHotdog;
import com.voidsrift.riftflux.morecreeps.entity.EntityManDog;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import java.util.List;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/**
 * Frisbee fetching for tamed Hotdogs and wolves: runs to a frisbee its owner threw, carries it back and drops it at
 * the owner's feet. Installed with the pet's other roster tasks; it claims the movement and look slots while it runs,
 * so follow, wander and tempt tasks yield instead of fighting over the path. It only runs after {@link #onThrown}
 * hands it a frisbee, so an idle task costs one field read per AI update. Man Dogs keep their 1.2.5 chase, which the
 * throw starts directly.
 */
public class EntityAIFetchFrisbee extends EntityAIBase {
    private static final double SEARCH_RANGE = 25.0D;
    private static final double REACH_SQ = 1.5D * 1.5D;
    private static final double RETURN_SQ = 2.0D * 2.0D;
    private static final double SPEED = 1.2D;
    /** A fetch that has not finished in this many ticks (unreachable frisbee or owner) is given up. */
    private static final int MAX_FETCH_TICKS = 600;
    /** Re-path interval while chasing a moving frisbee or owner; staggered by entity id. */
    private static final int REPATH_TICKS = 10;

    private final EntityLiving dog;
    private EntityFrisbee frisbee;
    private EntityPlayer owner;
    private long deadline;
    private boolean holding;

    public EntityAIFetchFrisbee(EntityLiving dog) {
        this.dog = dog;
        setMutexBits(3);
    }

    /** Adds the task the first time a pet that can fetch is tracked. */
    public static void install(EntityLiving pet) {
        if (!(pet instanceof EntityWolf || pet instanceof EntityHotdog) || find(pet) != null) {
            return;
        }
        pet.tasks.addTask(3, new EntityAIFetchFrisbee(pet));
        // Saved mid-fetch: the fetch itself is not saved, so put the carried frisbee down.
        ItemStack held = pet.getHeldItem();
        if (held != null && held.getItem() == CreepsItems.frisbee) {
            dropCarried(pet);
        }
    }

    /**
     * The carried frisbee is the pet's held item, which vanilla syncs to clients for the mouth render. A dying pet
     * always drops it.
     */
    private static void carry(EntityLiving pet) {
        pet.setCurrentItemOrArmor(0, new ItemStack(CreepsItems.frisbee));
        pet.setEquipmentDropChance(0, 2.0F);
    }

    private static void dropCarried(EntityLiving pet) {
        pet.setCurrentItemOrArmor(0, null);
        pet.entityDropItem(new ItemStack(CreepsItems.frisbee), 0.5F);
    }

    private static EntityAIFetchFrisbee find(EntityLiving pet) {
        for (Object entry : pet.tasks.taskEntries) {
            EntityAIBase action = ((EntityAITasks.EntityAITaskEntry) entry).action;
            if (action instanceof EntityAIFetchFrisbee) {
                return (EntityAIFetchFrisbee) action;
            }
        }
        return null;
    }

    /** Server side, on a throw: sends nearby tamed Man Dogs and the thrower's fetching pets after {@code thrown}. */
    public static void onThrown(EntityFrisbee thrown, EntityPlayer thrower) {
        List<?> nearby = thrown.worldObj.getEntitiesWithinAABB(EntityLiving.class,
                thrower.boundingBox.expand(SEARCH_RANGE, SEARCH_RANGE, SEARCH_RANGE));
        long deadline = thrown.worldObj.getTotalWorldTime() + MAX_FETCH_TICKS;
        for (int i = 0; i < nearby.size(); i++) {
            EntityLiving pet = (EntityLiving) nearby.get(i);
            if (pet instanceof EntityManDog) {
                ((EntityManDog) pet).startChase(thrown);
            } else if ((pet instanceof EntityWolf || pet instanceof EntityHotdog) && isFetchingPetOf(pet, thrower)) {
                EntityAIFetchFrisbee task = find(pet);
                if (task != null && task.frisbee == null) {
                    task.frisbee = thrown;
                    task.owner = thrower;
                    task.deadline = deadline;
                    task.holding = false;
                }
            }
        }
    }

    private static boolean isFetchingPetOf(EntityLiving pet, EntityPlayer thrower) {
        if (PetRosterService.hasMode(pet, PetBehaviorMode.SITTING)) {
            return false;
        }
        if (pet instanceof EntityHotdog) {
            EntityHotdog hotdog = (EntityHotdog) pet;
            // Wander state 0 is "stay right here".
            return hotdog.isTamed() && hotdog.getWanderState() != 0 && hotdog.getOwnerPlayer() == thrower;
        }
        EntityWolf wolf = (EntityWolf) pet;
        return wolf.isTamed() && !wolf.isSitting() && wolf.func_152114_e(thrower);
    }

    @Override
    public boolean shouldExecute() {
        return frisbee != null;
    }

    @Override
    public boolean continueExecuting() {
        if (frisbee == null || owner.isDead || owner.worldObj != dog.worldObj
                || dog.worldObj.getTotalWorldTime() > deadline
                || dog instanceof EntityWolf && ((EntityWolf) dog).isSitting()) {
            return false;
        }
        // Picked up by someone else (another dog or a player) before this one reached it.
        return holding || !frisbee.isDead;
    }

    @Override
    public void resetTask() {
        if (holding) {
            // Given up while carrying it (owner gone, timed out, told to sit): leave it where the pet stands.
            dropCarried(dog);
        }
        frisbee = null;
        owner = null;
        holding = false;
        dog.getNavigator().clearPathEntity();
    }

    @Override
    public void updateTask() {
        if (!holding) {
            dog.getLookHelper().setLookPositionWithEntity(frisbee, 30.0F, 30.0F);
            if (dog.getDistanceSqToEntity(frisbee) <= REACH_SQ) {
                frisbee.setDead();
                holding = true;
                carry(dog);
                dog.playSound("random.pop", 0.3F, 1.5F);
            } else if (shouldRepath()) {
                dog.getNavigator().tryMoveToXYZ(frisbee.posX, frisbee.posY, frisbee.posZ, SPEED);
            }
            return;
        }
        dog.getLookHelper().setLookPositionWithEntity(owner, 30.0F, 30.0F);
        if (dog.getDistanceSqToEntity(owner) <= RETURN_SQ) {
            dropCarried(dog);
            holding = false;
            dog.playSound("random.pop", 0.3F, 1.5F);
            // Delivered: continueExecuting ends the task on the next check.
            frisbee = null;
        } else if (shouldRepath()) {
            dog.getNavigator().tryMoveToEntityLiving(owner, SPEED);
        }
    }

    /** Paths are recomputed when the current one ran out, otherwise every REPATH_TICKS (staggered per dog). */
    private boolean shouldRepath() {
        return dog.getNavigator().noPath() || (dog.worldObj.getTotalWorldTime() + dog.getEntityId()) % REPATH_TICKS == 0;
    }
}
