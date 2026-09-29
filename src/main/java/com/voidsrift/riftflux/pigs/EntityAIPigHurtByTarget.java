package com.voidsrift.riftflux.pigs;

import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.passive.EntityPig;

/** A pet pig strikes back at what hurt it, like a tamed wolf, when it may fight. */
public class EntityAIPigHurtByTarget extends EntityAIHurtByTarget {
    private final EntityPig pig;

    public EntityAIPigHurtByTarget(EntityPig pig) {
        super(pig, false);
        this.pig = pig;
    }

    @Override
    public boolean shouldExecute() {
        return PigFighting.mayFight(pig, pig.getAITarget()) && super.shouldExecute();
    }
}
