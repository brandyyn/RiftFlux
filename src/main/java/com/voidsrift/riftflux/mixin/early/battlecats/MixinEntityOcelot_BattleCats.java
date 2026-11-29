package com.voidsrift.riftflux.mixin.early.battlecats;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.battlecats.BattleCatAI;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Battle Cats: tamed ocelots defend their owner, attack the owner's targets and retaliate, like tamed wolves. */
@Mixin(EntityOcelot.class)
public abstract class MixinEntityOcelot_BattleCats extends EntityTameable {
    private MixinEntityOcelot_BattleCats(World world) {
        super(world);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void riftflux$addBattleTasks(World world, CallbackInfo ci) {
        EntityOcelot cat = (EntityOcelot) (Object) this;
        if (ModConfig.battleCatsPounce) {
            this.tasks.addTask(3, new BattleCatAI.Pounce(cat));
        }
        this.tasks.addTask(4, new BattleCatAI.Attack(cat));
        this.targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
        this.targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        this.targetTasks.addTask(3, new BattleCatAI.Retaliate(cat));
    }

    @ModifyConstant(method = "attackEntityAsMob", constant = @Constant(floatValue = 3.0F))
    private float riftflux$battleCatDamage(float vanilla) {
        return this.isTamed() ? ModConfig.battleCatsTamedAttackDamage : vanilla;
    }
}
