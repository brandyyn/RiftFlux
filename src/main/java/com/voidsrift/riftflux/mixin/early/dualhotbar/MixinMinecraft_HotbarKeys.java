package com.voidsrift.riftflux.mixin.early.dualhotbar;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.voidsrift.riftflux.dualhotbar.DualHotbarInput;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.InventoryPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft_HotbarKeys {
    @Definition(id = "currentItem", field = "Lnet/minecraft/entity/player/InventoryPlayer;currentItem:I")
    @Expression("?.currentItem = @(?)")
    @ModifyExpressionValue(method = "runTick", at = @At("MIXINEXTRAS:EXPRESSION"),
            require = 1, expect = 1, allow = 1)
    private int riftflux$selectHotbarRow(int slot) {
        if (com.voidsrift.riftflux.dualhotbar.DualHotbarState.getClientHotbarSize() <= 9) {
            return slot;
        }
        Minecraft minecraft = (Minecraft) (Object) this;
        InventoryPlayer inventory = minecraft.thePlayer.inventory;
        boolean modifierDown = DualHotbarInput.selectKey != null && DualHotbarInput.selectKey.getIsKeyPressed();
        return DualHotbarInput.select(inventory.currentItem, slot, modifierDown, System.nanoTime());
    }
}
