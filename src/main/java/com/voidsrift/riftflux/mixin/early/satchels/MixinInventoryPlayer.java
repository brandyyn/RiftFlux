package com.voidsrift.riftflux.mixin.early.satchels;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import makamys.satchels.EntityPropertiesSatchels;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

@Mixin(InventoryPlayer.class)
public class MixinInventoryPlayer {
    
    boolean myAddItemStackToInventoryResult;
    @Unique private boolean rf$damagingArmorRucksack;

    @Inject(method = "damageArmor", at = @At("HEAD"))
    private void rf$captureArmorRucksackDamage(float damage, CallbackInfo ci) {
        ItemStack chest = ((InventoryPlayer) (Object) this).armorInventory[2];
        rf$damagingArmorRucksack = chest != null
                && chest.getItem() instanceof com.voidsrift.riftflux.vortex.item.ItemRucksack;
    }

    @Inject(method = "damageArmor", at = @At("RETURN"))
    private void rf$refreshBrokenArmorRucksack(float damage, CallbackInfo ci) {
        if (!rf$damagingArmorRucksack) return;
        rf$damagingArmorRucksack = false;
        InventoryPlayer inventory = (InventoryPlayer) (Object) this;
        if (inventory.armorInventory[2] == null) makamys.satchels.Satchels.onEquipmentChanged(inventory.player);
    }

    @Inject(method = "setInventorySlotContents", at = @At("RETURN"))
    private void rf$refreshArmorRucksack(int slot, ItemStack stack, CallbackInfo ci) {
        InventoryPlayer inventory = (InventoryPlayer) (Object) this;
        if (slot == inventory.mainInventory.length + 2) {
            makamys.satchels.Satchels.onEquipmentChanged(inventory.player);
        }
    }

    @Inject(method = "decrStackSize", at = @At("RETURN"))
    private void rf$refreshRemovedArmorRucksack(int slot, int count, CallbackInfoReturnable<ItemStack> cir) {
        InventoryPlayer inventory = (InventoryPlayer) (Object) this;
        if (slot == inventory.mainInventory.length + 2) {
            makamys.satchels.Satchels.onEquipmentChanged(inventory.player);
        }
    }
    
    @Inject(method = "addItemStackToInventory", at = @At("HEAD"))
    private void preAddItemStackToInventory(final ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        EntityPlayer player = ((InventoryPlayer)(Object)this).player;
        EntityPropertiesSatchels props = EntityPropertiesSatchels.fromPlayer(player);
        myAddItemStackToInventoryResult = props.preAddItemStackToInventory(stack);
    }
    
    @Inject(method = "addItemStackToInventory", at = @At("RETURN"), cancellable = true)
    private void postAddItemStackToInventory(final ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        EntityPlayer player = ((InventoryPlayer)(Object)this).player;
        EntityPropertiesSatchels props = EntityPropertiesSatchels.fromPlayer(player);
        myAddItemStackToInventoryResult |= props.postAddItemStackToInventory(stack);
        cir.setReturnValue(cir.getReturnValue() | myAddItemStackToInventoryResult);
    }
    
}
