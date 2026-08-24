package com.voidsrift.riftflux.mixin.early.baubles;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.baubles.BaublesInventoryBridge;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ensures server window containers contain canonical Baubles slots before a click is indexed. */
@Mixin(Container.class)
public abstract class MixinContainer_BaublesSlotBridge {
    @Inject(
            method = "slotClick(IIILnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;",
            at = @At("HEAD")
    )
    private void rf$installBaubleSlotsBeforeClick(int slotNumber, int clickedButton,
                                                    int mode, EntityPlayer player,
                                                    CallbackInfoReturnable<ItemStack> cir) {
        if (ModConfig.baublesSlotsInInventoryEnabled && player != null) {
            BaublesInventoryBridge.install((Container) (Object) this, player);
        }
    }
}
