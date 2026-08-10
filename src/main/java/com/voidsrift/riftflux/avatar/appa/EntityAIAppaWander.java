package com.voidsrift.riftflux.avatar.appa;

import com.voidsrift.riftflux.pets.PetBehaviorMode;
import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.ai.EntityAIWander;

final class EntityAIAppaWander extends EntityAIWander {
    private final EntityBison appa;

    EntityAIAppaWander(EntityBison appa, double speed) {
        super(appa, speed);
        this.appa = appa;
    }

    @Override
    public boolean shouldExecute() {
        return this.appa.riddenByEntity == null
                && PetRosterService.hasMode(this.appa, PetBehaviorMode.WANDERING)
                && super.shouldExecute();
    }

    @Override
    public boolean continueExecuting() {
        return this.appa.riddenByEntity == null
                && PetRosterService.hasMode(this.appa, PetBehaviorMode.WANDERING)
                && super.continueExecuting();
    }
}
