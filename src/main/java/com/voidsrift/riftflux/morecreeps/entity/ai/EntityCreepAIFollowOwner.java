package com.voidsrift.riftflux.morecreeps.entity.ai;

import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBaseOwnable;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.PathNavigate;

/** Follows the owning player while farther than {@code minDist}. */
public class EntityCreepAIFollowOwner extends EntityAIBase {
    private final EntityCreepBaseOwnable tamable;
    private final double followSpeed;
    private final float minDist;
    private final float maxDist;
    private int timeToRecalcPath;
    private boolean oldAvoidsWater;

    public EntityCreepAIFollowOwner(EntityCreepBaseOwnable tamable, double followSpeed, float minDist, float maxDist) {
        this.tamable = tamable;
        this.followSpeed = followSpeed;
        this.minDist = minDist;
        this.maxDist = maxDist;
        setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        EntityPlayer owner = tamable.getOwnerPlayer();
        return owner != null && tamable.getDistanceSqToEntity(owner) >= (double) (minDist * minDist);
    }

    @Override
    public boolean continueExecuting() {
        EntityPlayer owner = tamable.getOwnerPlayer();
        return !tamable.getNavigator().noPath() && owner != null
                && tamable.getDistanceSqToEntity(owner) > (double) (maxDist * maxDist);
    }

    @Override
    public void startExecuting() {
        timeToRecalcPath = 0;
        oldAvoidsWater = tamable.getNavigator().getAvoidsWater();
        tamable.getNavigator().setAvoidsWater(false);
    }

    @Override
    public void resetTask() {
        tamable.getNavigator().clearPathEntity();
        tamable.getNavigator().setAvoidsWater(oldAvoidsWater);
    }

    @Override
    public void updateTask() {
        EntityPlayer owner = tamable.getOwnerPlayer();
        if (owner == null) {
            return;
        }

        tamable.getLookHelper().setLookPositionWithEntity(owner, 10.0F, (float) tamable.getVerticalFaceSpeed());

        if (--timeToRecalcPath <= 0) {
            timeToRecalcPath = 10;
            PathNavigate navigator = tamable.getNavigator();
            navigator.tryMoveToEntityLiving(owner, followSpeed);
        }
    }
}
