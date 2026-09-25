package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.battlegear.BattlegearInventoryBridge;
import mods.battlegear2.gui.WeaponSlot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds Creative's displayed copies of the canonical Battlegear slots. */
@Mixin(targets = "net.minecraft.client.gui.inventory.GuiContainerCreative$ContainerCreative")
public abstract class MixinContainerCreative_BattlegearSlots extends Container {
    @Inject(method = "<init>(Lnet/minecraft/entity/player/EntityPlayer;)V", at = @At("RETURN"))
    private void rf$addCreativeBattlegearSlots(EntityPlayer player, CallbackInfo ci) {
        if (!ModConfig.battlegearSlotsInInventoryEnabled || player == null || player.inventory == null) {
            return;
        }

        InventoryPlayer inventory = player.inventory;
        WeaponSlot[] slots = new WeaponSlot[6];
        for (int order = 0; order < slots.length; order++) {
            slots[order] = new WeaponSlot(
                    inventory,
                    BattlegearInventoryBridge.getInventoryIndexForOrder(order),
                    0,
                    0,
                    order < 3
            );
            addSlotToContainer(slots[order]);
        }
        for (int row = 0; row < 3; row++) {
            slots[row].setPartner(slots[row + 3]);
            slots[row + 3].setPartner(slots[row]);
        }
    }
}
