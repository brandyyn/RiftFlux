package com.voidsrift.riftflux.mixin.early.dualhotbar;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.voidsrift.riftflux.dualhotbar.DualHotbarState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(InventoryPlayer.class)
public abstract class MixinInventoryPlayer_Hotbar {
    @Shadow public EntityPlayer player;

    @ModifyExpressionValue(method = "getCurrentItem", at = @At(value = "CONSTANT", args = "intValue=9"), require = 1)
    private int riftflux$heldItemLimit(int original) {
        return Math.max(original, DualHotbarState.getHotbarSize(player));
    }

    @ModifyReturnValue(method = "getHotbarSize", at = @At("RETURN"), require = 1)
    private static int riftflux$hotbarSize(int original) {
        return Math.max(original, DualHotbarState.getHotbarSize());
    }
}
