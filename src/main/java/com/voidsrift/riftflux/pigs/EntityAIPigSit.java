package com.voidsrift.riftflux.pigs;

import com.voidsrift.riftflux.pets.PetBehaviorMode;
import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityPig;

/**
 * Holds a pet pig in place while its roster mode is Sitting, blocking its wander, tempt and panic tasks, and shows
 * the sitting pose ({@link PigSitting}).
 */
public class EntityAIPigSit extends EntityAIBase {
    private final EntityPig pig;

    public EntityAIPigSit(EntityPig pig) {
        this.pig = pig;
        setMutexBits(7);
    }

    @Override
    public boolean shouldExecute() {
        // A rider always gets the pig up, whatever its roster mode.
        // Like vanilla EntityAISit, never sit in water: this task blocks the swimming task, so the pig would sink.
        return !(pig.riddenByEntity instanceof net.minecraft.entity.player.EntityPlayer)
                && !pig.isInWater() && !pig.handleLavaMovement()
                && PetRosterService.hasMode(pig, PetBehaviorMode.SITTING);
    }

    @Override
    public void startExecuting() {
        pig.getNavigator().clearPathEntity();
        PigSitting.setSitting(pig, true);
    }

    /** Re-applied every tick: saddling rewrites the byte that carries the sitting bit. */
    @Override
    public void updateTask() {
        PigSitting.setSitting(pig, true);
    }

    @Override
    public void resetTask() {
        PigSitting.setSitting(pig, false);
    }
}
