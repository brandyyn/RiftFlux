package com.voidsrift.riftflux.morecreeps.entity.ai;

import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBaseOwnable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.player.EntityPlayer;

/** Targets whatever the owner last attacked. */
public class EntityCreepAIOwnerHurtTarget extends EntityAITarget {
    private final EntityCreepBaseOwnable tamable;
    private EntityLivingBase attacker;
    private int timestamp;

    public EntityCreepAIOwnerHurtTarget(EntityCreepBaseOwnable tamable) {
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

        attacker = owner.getLastAttacker();
        return owner.getLastAttackerTime() != timestamp
                && isSuitableTarget(attacker, false)
                && tamable.shouldAttackEntity(attacker);
    }

    @Override
    public void startExecuting() {
        taskOwner.setAttackTarget(attacker);
        EntityPlayer owner = tamable.getOwnerPlayer();
        if (owner != null) {
            timestamp = owner.getLastAttackerTime();
        }
        super.startExecuting();
    }

    @Override
    public boolean continueExecuting() {
        return tamable.getOwnerPlayer() != null && super.continueExecuting();
    }
}
