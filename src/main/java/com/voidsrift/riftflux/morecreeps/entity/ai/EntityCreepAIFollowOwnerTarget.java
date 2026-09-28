package com.voidsrift.riftflux.morecreeps.entity.ai;

import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBaseOwnable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.player.EntityPlayer;

import java.util.List;

/** Targets any living entity that is currently targeting the owner. */
public class EntityCreepAIFollowOwnerTarget extends EntityAITarget {
    /**
     * 1.12.2 scanned every living entity in the world each tick. Only creatures near the owner can threaten
     * them, so the scan is limited to this radius around the owner.
     */
    private static final double SEARCH_RADIUS = 32.0D;

    private final EntityCreepBaseOwnable tamable;
    private EntityLivingBase target;

    public EntityCreepAIFollowOwnerTarget(EntityCreepBaseOwnable tamable) {
        super(tamable, false);
        this.tamable = tamable;
        setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        EntityPlayer owner = tamable.getOwnerPlayer();
        if (owner == null) {
            return false;
        }

        @SuppressWarnings("unchecked")
        List<EntityLiving> nearby = tamable.worldObj.getEntitiesWithinAABB(
                EntityLiving.class, owner.boundingBox.expand(SEARCH_RADIUS, SEARCH_RADIUS, SEARCH_RADIUS));
        for (EntityLiving entity : nearby) {
            if (!entity.isDead && entity.getAttackTarget() == owner) {
                target = entity;
                return true;
            }
        }
        return false;
    }

    @Override
    public void startExecuting() {
        tamable.setAttackTarget(target);
        super.startExecuting();
    }

    @Override
    public boolean continueExecuting() {
        return tamable.getOwnerPlayer() != null && super.continueExecuting();
    }
}
