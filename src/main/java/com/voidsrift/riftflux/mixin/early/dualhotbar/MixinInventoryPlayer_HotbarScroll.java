package com.voidsrift.riftflux.mixin.early.dualhotbar;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.voidsrift.riftflux.dualhotbar.DualHotbarState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(InventoryPlayer.class)
public abstract class MixinInventoryPlayer_HotbarScroll {
    @Shadow public EntityPlayer player;

    @ModifyExpressionValue(method = "changeCurrentItem", at = @At(value = "CONSTANT", args = "intValue=9"),
            require = 3, expect = 3, allow = 3)
    private int riftflux$scrollLimit(int original) {
        return Math.max(original, DualHotbarState.getHotbarSize(player));
    }
}
