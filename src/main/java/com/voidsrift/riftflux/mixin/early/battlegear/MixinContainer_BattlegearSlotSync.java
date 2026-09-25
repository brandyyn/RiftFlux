package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.battlegear.BattlegearInventoryBridge;
import com.voidsrift.riftflux.battlegear.BattlegearSlotSync;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sends the updated extended inventory back to the owning client immediately after a weapon-slot click. */
@Mixin(value = Container.class, priority = 900)
public abstract class MixinContainer_BattlegearSlotSync {
    @Inject(
            method = "slotClick(IIILnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;",
            at = @At("RETURN")
    )
    private void riftflux$syncOwnerAfterWeaponSlotClick(
            int slotNumber,
            int clickedButton,
            int mode,
            EntityPlayer player,
            CallbackInfoReturnable<ItemStack> cir
    ) {
        if (!(player instanceof EntityPlayerMP)
                || player.worldObj == null
                || player.worldObj.isRemote
                || slotNumber < 0) {
            return;
        }

        Container container = (Container) (Object) this;
        if (slotNumber >= container.inventorySlots.size()) {
            return;
        }

        Object value = container.inventorySlots.get(slotNumber);
        if (!(value instanceof Slot)
                || !BattlegearInventoryBridge.isBattlegearIndex(((Slot) value).getSlotIndex())) {
            return;
        }

        BattlegearSlotSync.syncToOwner(player);
    }
}
