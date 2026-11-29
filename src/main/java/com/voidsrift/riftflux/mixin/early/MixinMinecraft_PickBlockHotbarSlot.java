package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.voidsrift.riftflux.baubles.AppendedInventorySlots;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Creative pick-block sends the held slot as {@code inventoryContainer.size() - 9 + currentItem}.
 * Appended Baubles/Battlegear slots made that index wrong, leaving a ghost item (issue #119).
 */
@Mixin(Minecraft.class)
public abstract class MixinMinecraft_PickBlockHotbarSlot {
    @Shadow public EntityClientPlayerMP thePlayer;

    @ModifyExpressionValue(method = "func_147112_ai", at = @At(value = "INVOKE",
            target = "Ljava/util/List;size()I"), require = 1)
    private int riftflux$hotbarEnd(int original) {
        return original - AppendedInventorySlots.count(this.thePlayer.inventoryContainer);
    }
}
