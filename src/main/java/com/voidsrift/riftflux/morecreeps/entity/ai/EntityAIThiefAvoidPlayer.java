package com.voidsrift.riftflux.morecreeps.entity.ai;

import com.voidsrift.riftflux.morecreeps.entity.EntityThief;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.player.EntityPlayer;

/** Flees from players while the thief carries stolen goods. */
public class EntityAIThiefAvoidPlayer extends EntityAIAvoidEntity {
    // EntityAIAvoidEntity keeps its creature private in 1.7.10.
    private final EntityThief thief;

    public EntityAIThiefAvoidPlayer(EntityThief entityIn, float avoidDistanceIn, double farSpeedIn, double nearSpeedIn) {
        super(entityIn, EntityPlayer.class, avoidDistanceIn, farSpeedIn, nearSpeedIn);
        thief = entityIn;
    }

    @Override
    public boolean shouldExecute() {
        return thief.getStolen() && super.shouldExecute();
    }

    @Override
    public boolean continueExecuting() {
        return thief.getStolen() && super.continueExecuting();
    }
}
