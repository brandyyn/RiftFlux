package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.common.container.InventoryBaubles;
import com.voidsrift.riftflux.baubles.BaubleDuplicateRule;
import com.voidsrift.riftflux.baubles.BaubleSlotCompatibility;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.ForgeHooks;
import baubles.api.IBauble;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = InventoryBaubles.class, remap = false)
public abstract class MixinInventoryBaubles_UniversalSlotOnly {

    /**
     * Baubles 2.2.x casts the old stack before checking its interface. A
     * previous custom-slot implementation could persist a normal item there,
     * so clean that boundary before the stock method is allowed to run.
     */
    @Inject(
            // Baubles' dev jar exposes the MCP name, but the shipped 1.7.10
            // jar exposes the SRG name.  This hook must exist in both forms;
            // remap is disabled because this is an optional external target.
            method = {
                    "setInventorySlotContents(ILnet/minecraft/item/ItemStack;)V",
                    "func_70299_a(ILnet/minecraft/item/ItemStack;)V"
            },
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void rf$rejectInvalidStack(int slot, ItemStack incoming, CallbackInfo ci) {
        InventoryBaubles inventory = (InventoryBaubles) (Object) this;
        if (inventory.stackList == null || slot < 0 || slot >= inventory.stackList.length) {
            ci.cancel();
            return;
        }

        ItemStack existing = inventory.stackList[slot];
        if (existing != null && !(existing.getItem() instanceof IBauble)) {
            inventory.stackList[slot] = null;
            rf$returnInvalidStack(inventory, existing);
        }

        // A set-slot packet can arrive while a client container is being
        // rebound. Never let a normal inventory item enter the canonical
        // Baubles array; the server's authoritative inventory will resend it
        // to its real slot.
        if (incoming != null && !(incoming.getItem() instanceof IBauble)) {
            ci.cancel();
        }
    }

    @Inject(method = "readNBT(Lnet/minecraft/nbt/NBTTagCompound;)V", at = @At("RETURN"))
    private void rf$sanitizeLoadedStacks(NBTTagCompound data, CallbackInfo ci) {
        InventoryBaubles inventory = (InventoryBaubles) (Object) this;
        if (inventory.stackList == null) {
            return;
        }
        for (int slot = 0; slot < inventory.stackList.length; slot++) {
            ItemStack stack = inventory.stackList[slot];
            if (stack != null && !(stack.getItem() instanceof IBauble)) {
                inventory.stackList[slot] = null;
                rf$returnInvalidStack(inventory, stack);
            }
        }
    }

    private static void rf$returnInvalidStack(InventoryBaubles inventory, ItemStack stack) {
        if (stack == null || stack.getItem() == null || inventory.player == null) {
            return;
        }
        EntityPlayer player = inventory.player.get();
        if (player == null || player.inventory == null) {
            return;
        }
        if (player.inventory.addItemStackToInventory(stack)) {
            return;
        }
        if (!player.worldObj.isRemote) {
            ForgeHooks.onPlayerTossEvent(player, stack, true);
        }
    }

    @Inject(
            method = "isItemValidForSlot(ILnet/minecraft/item/ItemStack;)Z",
            at = @org.spongepowered.asm.mixin.injection.At("HEAD"),
            cancellable = true
    )
    private void rf$allowConfiguredCompatibleType(int slot, ItemStack stack,
            CallbackInfoReturnable<Boolean> cir) {
        InventoryBaubles inventory = (InventoryBaubles) (Object) this;
        if (BaubleDuplicateRule.isBlocked(inventory, slot, stack)) {
            cir.setReturnValue(false);
            return;
        }
        EntityLivingBase player = inventory.player == null ? null : inventory.player.get();
        String slotType = baubles.api.expanded.BaubleExpandedSlots.getSlotType(slot);
        if (BaubleSlotCompatibility.isItemValidForSlot(stack, player, slotType)) {
            cir.setReturnValue(true);
            return;
        }
        // The legacy Baubles check below only knows the old amulet/ring
        // enum.  RPGInventory items expose those enums for old API callers,
        // but their actual storage is the dedicated gem_* family.  Stop the
        // legacy path from accepting them in a non-gem slot.
        if (stack != null && stack.getItem() instanceof rpgInventory.item.armor.ItemRpgInvArmor) {
            cir.setReturnValue(false);
        }
    }

    @ModifyConstant(
            method = "isItemValidForSlot",
            constant = @Constant(stringValue = "universal")
    )
    private String rf$makeUniversalTypeExact(String constant) {
        return "riftflux:no_universal_wildcard";
    }
}
