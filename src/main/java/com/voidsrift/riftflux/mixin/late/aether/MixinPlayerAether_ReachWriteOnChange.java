package com.voidsrift.riftflux.mixin.late.aether;

import net.aetherteam.aether.player.PlayerAether;
import net.minecraft.server.management.ItemInWorldManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Aether 2's player update writes the block reach distance every tick. Other mods hook that setter: ASJCore rejects
 * the write and creates an exception with a stack trace each time, so the current reach never becomes Aether's value
 * and a "write only if different from the current reach" check would still write every tick. Instead the write is
 * repeated only when the distance Aether wants changes. The setter is a Forge addition and is not remapped.
 */
@Mixin(value = PlayerAether.class, remap = false)
public abstract class MixinPlayerAether_ReachWriteOnChange {
    @Unique
    private double riftflux$lastRequestedReach = Double.NaN;

    @Redirect(method = "onUpdate", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/management/ItemInWorldManager;setBlockReachDistance(D)V", remap = false),
            remap = false, require = 1)
    private void riftflux$setReachOnChange(ItemInWorldManager manager, double distance) {
        if (distance != this.riftflux$lastRequestedReach) {
            this.riftflux$lastRequestedReach = distance;
            manager.setBlockReachDistance(distance);
        }
    }
}
