package com.voidsrift.riftflux.mixin.early.battlecats;

import net.minecraft.entity.ai.EntityAIOcelotSit;
import net.minecraft.entity.passive.EntityOcelot;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tamed cats are roster pets, which sit, follow and wander by the roster mode. Vanilla's "walk to a chest, furnace or
 * bed and sit on it" task would pull them away from that mode, so it only runs for wild ocelots. Registered only with
 * Battle Cats and the pet roster.
 */
@Mixin(EntityAIOcelotSit.class)
public abstract class MixinEntityAIOcelotSit_RosterCats {
    @Shadow
    @Final
    private EntityOcelot field_151493_a;

    @Inject(method = "shouldExecute", at = @At("HEAD"), cancellable = true)
    private void riftflux$rosterCatsDoNotSitOnBlocks(CallbackInfoReturnable<Boolean> cir) {
        if (this.field_151493_a.isTamed()) {
            cir.setReturnValue(false);
        }
    }
}
