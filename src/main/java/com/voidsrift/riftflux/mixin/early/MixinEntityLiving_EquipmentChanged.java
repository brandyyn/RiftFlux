package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mixinhooks.IEquipmentChangeFlag;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Flags a mob's equipment for comparison on its next tick. A mob's equipment array is private and only written
 * by setCurrentItemOrArmor, readEntityFromNBT, and callers of getLastActiveItems (which hands out the array
 * itself), so flagging those three covers every way its slots can be replaced.
 */
@Mixin(EntityLiving.class)
public abstract class MixinEntityLiving_EquipmentChanged {
    @Inject(method = "setCurrentItemOrArmor", at = @At("HEAD"))
    private void riftflux$flagSetSlot(int slot, ItemStack stack, CallbackInfo ci) {
        ((IEquipmentChangeFlag) this).riftflux$markEquipmentChanged();
    }

    @Inject(method = "readEntityFromNBT", at = @At("RETURN"))
    private void riftflux$flagLoadedSlots(NBTTagCompound tag, CallbackInfo ci) {
        ((IEquipmentChangeFlag) this).riftflux$markEquipmentChanged();
    }

    /** The caller may write into the returned array, so assume it does. */
    @Inject(method = "getLastActiveItems", at = @At("HEAD"))
    private void riftflux$flagArrayAccess(CallbackInfoReturnable<ItemStack[]> cir) {
        ((IEquipmentChangeFlag) this).riftflux$markEquipmentChanged();
    }
}
