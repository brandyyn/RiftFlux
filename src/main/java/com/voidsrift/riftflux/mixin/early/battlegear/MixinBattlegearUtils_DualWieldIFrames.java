package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.battlegear.BattlegearDualWieldAttack;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Caps target hurt immunity before Battlegear's off-hand attack. */
@Pseudo
@Mixin(targets = "mods.battlegear2.api.core.BattlegearUtils", remap = false)
public abstract class MixinBattlegearUtils_DualWieldIFrames {
    @WrapOperation(
            method = "attackTargetEntityWithCurrentOffItem",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z", remap = true),
            remap = false, require = 1
    )
    private static boolean riftflux$adjustDualWieldAttackIFrames(Entity target, DamageSource source, float amount,
            Operation<Boolean> original, EntityPlayer player, Entity attackedEntity) {
        return BattlegearDualWieldAttack.apply(player, target, true, source, amount, original);
    }
}
