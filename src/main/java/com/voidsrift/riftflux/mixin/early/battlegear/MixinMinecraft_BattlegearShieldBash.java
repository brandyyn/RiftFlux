package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.battlegear.BattlegearShieldBash;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Converts a left click during shield block into Battlegear's shield bash. */
// Run before Battlegear's normal sword/shield left-click handling so the
// bash can consume the click while the shield is already raised.
@Mixin(value = Minecraft.class, priority = 2000)
public abstract class MixinMinecraft_BattlegearShieldBash {
    // While using a sword, runTick drains attack presses without invoking clickMouse.
    // Observe the click after input polling but before that item-use branch.
    @Inject(method = "runTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;isUsingItem()Z", ordinal = 0), require = 1)
    private void riftflux$bashBeforeUseConsumesAttack(CallbackInfo ci) {
        BattlegearShieldBash.tryShieldBash();
    }

    /**
     * Intercept the held-left-click dispatcher before vanilla checks its
     * attack cooldown. This is important while a sword is in use: vanilla's
     * sword-block state can otherwise consume the click before the later
     * attack method is reached.
     */
    @Inject(method = "func_147115_a", at = @At("HEAD"), cancellable = true)
    private void riftflux$bashBeforeHeldAttack(boolean attackPressed, CallbackInfo ci) {
        if (attackPressed && BattlegearShieldBash.tryShieldBash()) {
            ci.cancel();
        }
    }

    @Inject(method = "func_147116_af", at = @At("HEAD"), cancellable = true)
    private void riftflux$bashInsteadOfAttack(CallbackInfo ci) {
        if (BattlegearShieldBash.tryShieldBash()) {
            ci.cancel();
        }
    }
}
