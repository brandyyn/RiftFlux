/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EntityCreature
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.ai.EntityAITarget
 */
package diversity.entity.ai;

import diversity.entity.EntityGlobalVillager;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;

public class EntityAIChiefHurtByTarget
extends EntityAITarget {
    EntityGlobalVillager theDefendingVillager;
    EntityLivingBase theChiefAttacker;
    private int field_142051_e;

    public EntityAIChiefHurtByTarget(EntityGlobalVillager p_i1667_1_) {
        super((EntityCreature)p_i1667_1_, false);
        this.theDefendingVillager = p_i1667_1_;
        this.setMutexBits(1);
    }

    public boolean shouldExecute() {
        if (!this.theDefendingVillager.isChild()) {
            return false;
        }
        EntityLivingBase entitylivingbase = this.theDefendingVillager.getChief();
        if (entitylivingbase == null) {
            return false;
        }
        this.theChiefAttacker = entitylivingbase.getAITarget();
        int i = entitylivingbase.func_142015_aE();
        return i != this.field_142051_e && this.isSuitableTarget(this.theChiefAttacker, false) && this.theDefendingVillager.func_142018_a(this.theChiefAttacker, entitylivingbase);
    }

    public void startExecuting() {
        this.taskOwner.setAttackTarget(this.theChiefAttacker);
        EntityLivingBase entitylivingbase = this.theDefendingVillager.getChief();
        if (entitylivingbase != null) {
            this.field_142051_e = entitylivingbase.func_142015_aE();
        }
        super.startExecuting();
    }
}

