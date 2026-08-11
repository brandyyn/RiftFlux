package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.bookpile.BookPilePlacement;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class MixinItem_BookPilePlacement {

    @Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
    private void riftflux$placeBookPile(
            ItemStack stack,
            EntityPlayer player,
            World world,
            int x,
            int y,
            int z,
            int side,
            float hitX,
            float hitY,
            float hitZ,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (BookPilePlacement.tryPlaceOrStack(stack, player, world, x, y, z, side)) {
            cir.setReturnValue(true);
        }
    }
}
