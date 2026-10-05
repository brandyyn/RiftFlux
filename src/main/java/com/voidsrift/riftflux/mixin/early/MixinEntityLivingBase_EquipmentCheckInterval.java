package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.mixinhooks.IEquipmentChangeFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla has no "equipment changed" event, so it compares all five equipment slots of every living entity with
 * last tick's copies every server tick (a full NBT comparison for enchanted or modded items) to sync gear to
 * nearby players and apply item stat bonuses.
 *
 * <p>A mob's equipment array is private, and every path that can replace a slot now flags the mob (see
 * MixinEntityLiving_EquipmentChanged), so its slots are only compared on the tick after a possible change.
 * MobEquipmentSafetyCheckInterval adds an optional staggered safety check for mods that edit a held stack in
 * place. Players change gear through many inventory paths, so they keep the every-tick check.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_EquipmentCheckInterval implements IEquipmentChangeFlag {
    /** Starts true so a mob spawned with equipment syncs it on its first tick. */
    @Unique
    private boolean riftflux$equipmentChanged = true;

    @Override
    public void riftflux$markEquipmentChanged() {
        this.riftflux$equipmentChanged = true;
    }

    @Redirect(method = "onUpdate", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;areItemStacksEqual(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)Z"))
    private boolean riftflux$checkChangedEquipment(ItemStack current, ItemStack previous) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        int interval = ModConfig.mobEquipmentCheckInterval;
        if (self instanceof EntityPlayer || this.riftflux$equipmentChanged
                || interval > 0 && (self.ticksExisted + self.getEntityId()) % interval == 0) {
            return ItemStack.areItemStacksEqual(current, previous);
        }
        return true;
    }

    /** Cleared right after the slot comparison; a pickup later this tick (in onLivingUpdate) flags the next tick. */
    @Inject(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;onLivingUpdate()V"))
    private void riftflux$clearEquipmentChanged(CallbackInfo ci) {
        this.riftflux$equipmentChanged = false;
    }
}
