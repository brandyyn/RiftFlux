package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.fishing.ItemJellybeanLace;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Blocks transformed/direct calls to ItemFishingRod's native cast for Jellybean Lace. */
@Mixin(value = ItemFishingRod.class, priority = 1600)
public abstract class MixinItemFishingRod_RiftFluxCast {
    @Inject(
            method = "onItemRightClick",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private void riftflux$blockNativeJellybeanCast(
            ItemStack stack,
            World world,
            EntityPlayer player,
            CallbackInfoReturnable<ItemStack> cir
    ) {
        if (stack != null && stack.getItem() instanceof ItemJellybeanLace) {
            // The normal client interaction/event path starts charge.  This
            // mixin's job is only to make a transformed/direct parent call
            // unable to create a native bobber.
            cir.setReturnValue(stack);
        }
    }
}
