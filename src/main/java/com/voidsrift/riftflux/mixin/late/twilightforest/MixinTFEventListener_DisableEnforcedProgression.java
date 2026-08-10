package com.voidsrift.riftflux.mixin.late.twilightforest;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.GameRules;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.world.WorldEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "twilightforest.TFEventListener", remap = false)
public abstract class MixinTFEventListener_DisableEnforcedProgression {
    @Unique
    private static final String ENFORCED_PROGRESSION_RULE = "tfEnforcedProgression";

    @Inject(method = "worldLoaded", at = @At("HEAD"))
    private void riftflux$keepEnforcedProgressionDisabled(WorldEvent.Load event, CallbackInfo ci) {
        event.world.getGameRules().setOrCreateGameRule(ENFORCED_PROGRESSION_RULE, "false");
    }

    @Inject(method = "commandSent", at = @At("HEAD"))
    private void riftflux$rejectEnforcedProgressionEnable(CommandEvent event, CallbackInfo ci) {
        if (event.parameters.length > 1 && ENFORCED_PROGRESSION_RULE.equals(event.parameters[0])) {
            event.parameters[1] = "false";
        }
    }

    @Inject(method = "isAreaProtected", at = @At("HEAD"), cancellable = true)
    private void riftflux$skipAreaProtection(net.minecraft.world.World world, EntityPlayer player,
                                             int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "livingAttack", at = @At("HEAD"), cancellable = true)
    private void riftflux$skipProtectedMobAttack(LivingAttackEvent event, CallbackInfo ci) {
        ci.cancel();
    }

    @Redirect(
            method = {"playerLogsIn", "playerPortals"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/GameRules;getGameRuleBooleanValue(Ljava/lang/String;)Z"
            )
    )
    private boolean riftflux$sendDisabledProgressionStatus(GameRules gameRules, String ruleName) {
        return false;
    }
}
