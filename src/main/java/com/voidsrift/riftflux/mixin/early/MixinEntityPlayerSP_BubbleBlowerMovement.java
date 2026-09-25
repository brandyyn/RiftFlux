package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.bubblewand.BubbleWandContent;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityPlayerSP.class)
public abstract class MixinEntityPlayerSP_BubbleBlowerMovement {

    @Redirect(
            method = "onLivingUpdate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/EntityPlayerSP;isUsingItem()Z",
                    ordinal = 0
            )
    )
    private boolean riftflux$applyConfiguredBubbleBlowerMovement(EntityPlayerSP player) {
        if (!player.isUsingItem()) {
            return false;
        }
        ItemStack using = player.getItemInUse();
        return using == null
                || using.getItem() != BubbleWandContent.bubbleBlower
                || ModConfig.bubbleWandSlowMovementWhileUsing;
    }
}
