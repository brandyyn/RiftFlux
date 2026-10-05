package com.voidsrift.riftflux.pets;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Roster Sitting mode for pets without a vanilla sit task (horses, Appa, modded mobs). Like vanilla EntityAISit it
 * claims the movement and look slots while the pet's mode is Sitting, so wander, follow, tempt and panic tasks cannot
 * run; nothing has to stop the pet every tick. Tameables use their own sit task and pigs use EntityAIPigSit.
 */
public class EntityAIRosterSit extends EntityAIBase {
    private final EntityLiving pet;

    public EntityAIRosterSit(EntityLiving pet) {
        this.pet = pet;
        setMutexBits(7);
    }

    /** Adds the task the first time a pet is tracked. Pets that already have a sit task are left alone. */
    public static void install(EntityLiving pet) {
        if (pet instanceof EntityTameable || pet instanceof EntityPig) {
            return;
        }
        EntityAITasks tasks = pet.tasks;
        for (Object entry : tasks.taskEntries) {
            if (((EntityAITasks.EntityAITaskEntry) entry).action instanceof EntityAIRosterSit) {
                return;
            }
        }
        tasks.addTask(1, new EntityAIRosterSit(pet));
    }

    @Override
    public boolean shouldExecute() {
        // A rider steers the pet whatever its mode. Like vanilla EntityAISit, never sit in water: this task blocks
        // the swimming task, so the pet would sink.
        return !(pet.riddenByEntity instanceof EntityPlayer)
                && !pet.isInWater() && !(pet.isBurning() && pet.handleLavaMovement())
                && PetRosterService.hasMode(pet, PetBehaviorMode.SITTING);
    }

    @Override
    public void startExecuting() {
        pet.getNavigator().clearPathEntity();
    }
}
