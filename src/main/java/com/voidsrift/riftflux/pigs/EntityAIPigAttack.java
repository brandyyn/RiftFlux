package com.voidsrift.riftflux.pigs;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.passive.EntityPig;

/** Melee for pet pigs that may fight; targets come from the defend/assist/hurt-by target tasks, like a wolf. */
public class EntityAIPigAttack extends EntityAIAttackOnCollide {
    private final EntityPig pig;

    public EntityAIPigAttack(EntityPig pig) {
        super(pig, 1.3D, true);
        this.pig = pig;
    }

    @Override
    public boolean shouldExecute() {
        return mayFight() && super.shouldExecute();
    }

    @Override
    public boolean continueExecuting() {
        if (!mayFight()) {
            pig.setAttackTarget(null);
            return false;
        }
        return super.continueExecuting();
    }

    private boolean mayFight() {
        EntityLivingBase target = pig.getAttackTarget();
        return target != null && PigFighting.mayFight(pig, target);
    }
}
