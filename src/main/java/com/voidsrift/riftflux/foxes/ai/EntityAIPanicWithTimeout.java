package com.voidsrift.riftflux.foxes.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIPanic;

/** Panic that ends after a fixed number of ticks, so a mob cannot stay stuck fleeing. */
public class EntityAIPanicWithTimeout extends EntityAIPanic {
    private static final int MAX_DURATION = 7 * 20;

    protected final EntityCreature theCreature;
    private int deadline;

    public EntityAIPanicWithTimeout(EntityCreature creature, double speed) {
        super(creature, speed);
        this.theCreature = creature;
    }

    @Override
    public void startExecuting() {
        this.deadline = this.theCreature.ticksExisted + MAX_DURATION;
        super.startExecuting();
    }

    @Override
    public boolean continueExecuting() {
        return super.continueExecuting() && !this.isTimedOut();
    }

    private boolean isTimedOut() {
        return this.theCreature.ticksExisted >= this.deadline;
    }

    @Override
    public void resetTask() {
        if (this.isTimedOut()) {
            this.theCreature.getNavigator().clearPathEntity();
        }
        super.resetTask();
    }
}
