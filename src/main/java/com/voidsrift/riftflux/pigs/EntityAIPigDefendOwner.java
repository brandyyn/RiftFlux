package com.voidsrift.riftflux.pigs;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.passive.EntityPig;

/**
 * A pet pig's version of a tamed wolf's {@code EntityAIOwnerHurtByTarget} (defend) and {@code EntityAIOwnerHurtTarget}
 * (assist), which only accept {@code EntityTameable}. It reacts only when its owner is hurt or hurts something, within
 * the pig's own follow range, like a wolf.
 */
public class EntityAIPigDefendOwner extends EntityAITarget {
    private final EntityPig pig;
    /** True: attack whatever hurt the owner. False: attack whatever the owner hurt. */
    private final boolean defend;
    private EntityLivingBase target;
    private int lastEventTime;

    public EntityAIPigDefendOwner(EntityPig pig, boolean defend) {
        super(pig, false);
        this.pig = pig;
        this.defend = defend;
        setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase owner = PigFighting.getOwner(pig);
        if (owner == null) {
            return false;
        }
        target = defend ? owner.getAITarget() : owner.getLastAttacker();
        int eventTime = defend ? owner.func_142015_aE() : owner.getLastAttackerTime();
        return eventTime != lastEventTime
                && isSuitableTarget(target, false)
                && PigFighting.shouldAttack(target, owner)
                && PigFighting.mayFight(pig, target);
    }

    @Override
    public void startExecuting() {
        taskOwner.setAttackTarget(target);
        EntityLivingBase owner = PigFighting.getOwner(pig);
        if (owner != null) {
            lastEventTime = defend ? owner.func_142015_aE() : owner.getLastAttackerTime();
        }
        super.startExecuting();
    }
}
