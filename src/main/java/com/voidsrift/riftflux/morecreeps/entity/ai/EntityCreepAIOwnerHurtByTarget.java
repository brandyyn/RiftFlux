package com.voidsrift.riftflux.morecreeps.entity.ai;

import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBaseOwnable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.player.EntityPlayer;

/** Targets whatever last hurt the owner. */
public class EntityCreepAIOwnerHurtByTarget extends EntityAITarget {
    private final EntityCreepBaseOwnable tamable;
    private EntityLivingBase attacker;
    private int timestamp;

    public EntityCreepAIOwnerHurtByTarget(EntityCreepBaseOwnable tamable) {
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

        attacker = owner.getAITarget();
        return owner.func_142015_aE() != timestamp
                && isSuitableTarget(attacker, false)
                && tamable.shouldAttackEntity(attacker);
    }

    @Override
    public boolean continueExecuting() {
        return tamable.getOwnerPlayer() != null && super.continueExecuting();
    }

    @Override
    public void startExecuting() {
        taskOwner.setAttackTarget(attacker);
        EntityPlayer owner = tamable.getOwnerPlayer();
        if (owner != null) {
            timestamp = owner.func_142015_aE();
        }
        super.startExecuting();
    }
}
