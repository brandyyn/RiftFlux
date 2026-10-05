package com.voidsrift.riftflux.mixin.early.betterstorage;

import net.mcft.copy.betterstorage.item.ItemBackpack;
import net.mcft.copy.betterstorage.misc.BackpackWearer;
import net.mcft.copy.betterstorage.misc.EquipmentSlot;
import net.mcft.copy.betterstorage.misc.handlers.BackpackHandler;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Runs BetterStorage's backpack update only for mobs that have something backpack-related (see {@link BackpackWearer}),
 * instead of a LivingUpdateEvent handler for every living entity every tick.
 */
@Mixin(EntityLiving.class)
public abstract class MixinEntityLiving_BackpackWearer implements BackpackWearer {
    @Unique
    private boolean riftflux$backpackTracked;

    @Override
    public boolean riftflux$isBackpackTracked() {
        return this.riftflux$backpackTracked;
    }

    @Override
    public void riftflux$setBackpackTracked(boolean tracked) {
        this.riftflux$backpackTracked = tracked;
    }

    /** Where the LivingUpdateEvent fired: the start of the mob's update. */
    @Inject(method = "onUpdate()V", at = @At("HEAD"))
    private void riftflux$tickBackpack(CallbackInfo ci) {
        if (this.riftflux$backpackTracked) {
            this.riftflux$backpackTracked = BackpackHandler.tickBackpack((EntityLiving) (Object) this);
        }
    }

    /** A backpack put on the chest: picked up loot, spawn equipment, or the client receiving equipment. */
    @Inject(method = "setCurrentItemOrArmor(ILnet/minecraft/item/ItemStack;)V", at = @At("TAIL"))
    private void riftflux$trackEquippedBackpack(int slot, ItemStack stack, CallbackInfo ci) {
        if (slot == EquipmentSlot.CHEST && stack != null && stack.getItem() instanceof ItemBackpack) {
            this.riftflux$backpackTracked = true;
        }
    }

    /** A mob loaded from save wearing a backpack (its equipment is read here, not through the setter). */
    @Inject(method = "readEntityFromNBT(Lnet/minecraft/nbt/NBTTagCompound;)V", at = @At("RETURN"))
    private void riftflux$trackLoadedBackpack(NBTTagCompound tag, CallbackInfo ci) {
        ItemStack chest = ((EntityLiving) (Object) this).getEquipmentInSlot(EquipmentSlot.CHEST);
        if (chest != null && chest.getItem() instanceof ItemBackpack) {
            this.riftflux$backpackTracked = true;
        }
    }
}
