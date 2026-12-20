package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.player.InventoryPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Vanilla addItemStackToInventory reads isCreativeMode in exactly two places, both to consume an item that found no
 * slot (stackSize = 0, return true). Reporting false there gives survival behaviour: the stack is left as it was and
 * the call returns false, so a ground item stays on the ground and a mod giving an item drops it. Registered only when
 * CreativeKeepsUnstoredItems is enabled.
 */
@Mixin(InventoryPlayer.class)
public abstract class MixinInventoryPlayer_CreativeKeepsItems {
    @ModifyExpressionValue(method = "addItemStackToInventory",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/PlayerCapabilities;isCreativeMode:Z"),
            require = 2, allow = 2)
    private boolean riftflux$neverConsumeUnstored(boolean creative) {
        return false;
    }
}
