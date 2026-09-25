package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.battlegear.BattlegearInventoryBridge;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Adds the same canonical Battlegear slots to server windows before indexing clicks. */
@Mixin(value = Container.class, priority = 900)
public abstract class MixinContainer_BattlegearSlotBridge {
    @Inject(
            method = "slotClick(IIILnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;",
            at = @At("HEAD")
    )
    private void rf$installBattlegearSlotsBeforeClick(
            int slotNumber,
            int clickedButton,
            int mode,
            EntityPlayer player,
            CallbackInfoReturnable<ItemStack> cir
    ) {
        if (ModConfig.battlegearSlotsInInventoryEnabled && player != null) {
            BattlegearInventoryBridge.install((Container) (Object) this, player);
        }
    }
}
