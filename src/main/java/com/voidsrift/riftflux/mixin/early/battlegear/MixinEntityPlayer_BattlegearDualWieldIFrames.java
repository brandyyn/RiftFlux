package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.battlegear.BattlegearDualWieldAttack;
import com.voidsrift.riftflux.battlegear.BattlegearDualWieldState;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Caps target hurt immunity before Battlegear's main-hand attack. */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_BattlegearDualWieldIFrames implements BattlegearDualWieldState {
    @Unique
    private int riftflux$lastAttackTargetId = -1;
    @Unique
    private int riftflux$lastAttackTick = Integer.MIN_VALUE;
    @Unique
    private boolean riftflux$lastAttackWasOffhand;
    @Unique
    private int riftflux$lastOffhandRequestTick;
    @Unique
    private boolean riftflux$hasOffhandRequest;

    @Override
    public boolean riftflux$acceptOffhandAttack() {
        int tick = ((EntityPlayer) (Object) this).ticksExisted;
        if (riftflux$hasOffhandRequest && tick == riftflux$lastOffhandRequestTick) return false;
        riftflux$hasOffhandRequest = true;
        riftflux$lastOffhandRequestTick = tick;
        return true;
    }

    @WrapOperation(
            method = "attackTargetEntityWithCurrentItem",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z")
    )
    private boolean riftflux$adjustDualWieldAttackIFrames(Entity target, DamageSource source, float amount,
            Operation<Boolean> original) {
        return BattlegearDualWieldAttack.apply((EntityPlayer) (Object) this, target, false, source, amount, original);
    }

    @Override
    public boolean riftflux$beforeDualWieldAttack(Entity target, boolean offhand) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (!BattlegearDualWieldAttack.isDualWieldEnabled(player)
                || !(target instanceof EntityLivingBase)
                || target.getEntityId() != riftflux$lastAttackTargetId
                || offhand == riftflux$lastAttackWasOffhand) {
            return false;
        }
        int ticksSinceLastAttack = player.ticksExisted - riftflux$lastAttackTick;
        return ticksSinceLastAttack >= 0
                && ticksSinceLastAttack <= ((EntityLivingBase) target).maxHurtResistantTime;
    }

    @Override
    public void riftflux$afterDualWieldAttack(Entity target, boolean offhand, boolean result) {
        if (result && BattlegearDualWieldAttack.isDualWieldEnabled((EntityPlayer) (Object) this)) {
            EntityPlayer player = (EntityPlayer) (Object) this;
            riftflux$lastAttackTargetId = target.getEntityId();
            riftflux$lastAttackTick = player.ticksExisted;
            riftflux$lastAttackWasOffhand = offhand;
        }
    }
}
