package com.voidsrift.riftflux.mixin.early.satchels;

import java.lang.ref.WeakReference;
import baubles.common.container.InventoryBaubles;
import com.voidsrift.riftflux.vortex.item.ItemRucksack;
import makamys.satchels.Satchels;
import makamys.satchels.item.ItemPouch;
import makamys.satchels.item.ItemSatchel;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Refreshes carriers after Baubles has committed its mutation, including removals. */
@Mixin(value = InventoryBaubles.class, priority = 900, remap = false)
public abstract class MixinInventoryBaubles_CarrierChanges {
    @Shadow public ItemStack[] stackList;
    @Shadow public WeakReference<EntityPlayer> player;
    @Unique private boolean rf$carrierSlotMutation;

    @Inject(method = {"setInventorySlotContents", "func_70299_a"}, at = @At("HEAD"))
    private void rf$captureCarrierSetter(int slot, ItemStack stack, CallbackInfo ci) {
        rf$carrierSlotMutation = rf$isCarrier(stackList[slot]) || rf$isCarrier(stack);
    }

    @Inject(method = {"setInventorySlotContents", "func_70299_a"}, at = @At("RETURN"))
    private void rf$refreshAfterSetter(int slot, ItemStack stack, CallbackInfo ci) {
        rf$notifyCarrierMutation();
    }

    @Inject(method = {"decrStackSize", "func_70298_a"}, at = @At("HEAD"))
    private void rf$captureCarrierRemoval(int slot, int count, CallbackInfoReturnable<ItemStack> cir) {
        rf$carrierSlotMutation = rf$isCarrier(stackList[slot]);
    }

    @Inject(method = {"decrStackSize", "func_70298_a"}, at = @At("RETURN"))
    private void rf$refreshAfterRemoval(int slot, int count, CallbackInfoReturnable<ItemStack> cir) {
        rf$notifyCarrierMutation();
    }

    @Inject(method = "readNBT(Lnet/minecraft/nbt/NBTTagCompound;)V", at = @At("RETURN"))
    private void rf$refreshAfterLoad(NBTTagCompound data, CallbackInfo ci) {
        Satchels.onEquipmentChanged(player.get());
    }

    @Inject(method = {"dropItems(Ljava/util/ArrayList;)V",
            "dropItemsAt(Ljava/util/ArrayList;Lnet/minecraft/entity/Entity;)V"}, at = @At("RETURN"))
    private void rf$refreshAfterDrops(CallbackInfo ci) {
        Satchels.onEquipmentChanged(player.get());
    }

    @Unique private void rf$notifyCarrierMutation() {
        if (!rf$carrierSlotMutation) return;
        rf$carrierSlotMutation = false;
        Satchels.onEquipmentChanged(player.get());
    }

    @Unique private static boolean rf$isCarrier(ItemStack stack) {
        return stack != null && (stack.getItem() instanceof ItemSatchel
                || stack.getItem() instanceof ItemPouch || stack.getItem() instanceof ItemRucksack);
    }
}
