package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.common.container.InventoryBaubles;
import com.voidsrift.riftflux.baubles.BaubleSlotRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Gives each canonical Baubles inventory enough storage for configured slots. */
@Mixin(value = InventoryBaubles.class, remap = false)
public abstract class MixinInventoryBaubles_DynamicCapacity {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void rf$resize(EntityPlayer player, CallbackInfo ci) {
        BaubleSlotRegistry.ensureInventoryCapacity((InventoryBaubles) (Object) this);
    }

    @Inject(method = "readNBT(Lnet/minecraft/nbt/NBTTagCompound;)V", at = @At("HEAD"))
    private void rf$resizeForSavedSlots(NBTTagCompound data, CallbackInfo ci) {
        if (data == null) {
            return;
        }
        NBTTagList saved = data.getTagList("Baubles.Inventory", 10);
        int required = BaubleSlotRegistry.capacity();
        for (int i = 0; i < saved.tagCount(); ++i) {
            int slot = saved.getCompoundTagAt(i).getByte("Slot") & 255;
            required = Math.max(required, slot + 1);
        }
        InventoryBaubles inventory = (InventoryBaubles) (Object) this;
        if (inventory.stackList != null && inventory.stackList.length < required) {
            inventory.stackList = java.util.Arrays.copyOf(inventory.stackList, required);
        }
    }
}
