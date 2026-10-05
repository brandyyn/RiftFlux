package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.PickupStarClientTracker;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Client: every slot change the server sends (single slot and whole window updates both go through putStackInSlot)
 * reaches the pickup star state as one event, instead of comparing every slot against a snapshot each tick. The
 * player's own clicks do not come through here (MixinPlayerControllerMP_PickupStar).
 */
@Mixin(Container.class)
public abstract class MixinContainer_PickupStar {
    @Shadow
    public abstract Slot getSlot(int index);

    @Unique
    private Item riftflux$beforeItem;
    @Unique
    private int riftflux$beforeMeta;
    @Unique
    private int riftflux$beforeSize;

    @Inject(method = "putStackInSlot(ILnet/minecraft/item/ItemStack;)V", at = @At("HEAD"))
    private void riftflux$captureSlot(int index, ItemStack stack, CallbackInfo ci) {
        if (FMLCommonHandler.instance().getEffectiveSide() != Side.CLIENT) {
            return;
        }
        ItemStack before = this.getSlot(index).getStack();
        this.riftflux$beforeItem = before == null ? null : before.getItem();
        this.riftflux$beforeMeta = before == null ? 0 : before.getItemDamage();
        this.riftflux$beforeSize = before == null ? 0 : before.stackSize;
    }

    @Inject(method = "putStackInSlot(ILnet/minecraft/item/ItemStack;)V", at = @At("RETURN"))
    private void riftflux$slotChanged(int index, ItemStack stack, CallbackInfo ci) {
        if (FMLCommonHandler.instance().getEffectiveSide() != Side.CLIENT) {
            return;
        }
        PickupStarClientTracker.onSlotChanged(
                this.getSlot(index), this.riftflux$beforeItem, this.riftflux$beforeMeta, this.riftflux$beforeSize);
    }
}
