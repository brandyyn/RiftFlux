package com.voidsrift.riftflux.morecreeps.entity.ai;

import com.voidsrift.riftflux.morecreeps.entity.EntityThief;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;

/** Walks the thief towards its target player until it has stolen something. */
public class EntityAIThief extends EntityAIBase {
    private final EntityThief thief;

    public EntityAIThief(EntityThief thiefIn) {
        thief = thiefIn;

        setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        return thief.getAttackTarget() != null && !thief.getStolen();
    }

    @Override
    public boolean continueExecuting() {
        return thief.getAttackTarget() != null && !thief.getStolen();
    }

    @Override
    public void updateTask() {
        EntityLivingBase entity = thief.getAttackTarget();

        if (entity != null) {
            thief.getLookHelper().setLookPositionWithEntity(entity, 10.0F, 10.0F);
            thief.getNavigator().tryMoveToEntityLiving(entity, 1.0D);
        }
    }
}
