package com.voidsrift.riftflux.mixin.early.twilightforest;

import baubles.api.BaublesApi;
import baubles.api.expanded.BaubleExpandedSlots;
import com.voidsrift.riftflux.baubles.BaubleSlotCompatibility;
import com.voidsrift.riftflux.ModConfig;
import gravestone.core.compatibility.GSCompatibilityTwilightForest;
import makamys.satchels.compat.BaublesCompat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import twilightforest.item.TFItems;

@Pseudo
@Mixin(targets = "twilightforest.TFEventListener", remap = false)
public abstract class MixinTFEventListener_CharmsRequireBauble {
    @Redirect(
            method = {
                    "entityHurts(Lnet/minecraftforge/event/entity/living/LivingHurtEvent;)V",
                    "livingDies(Lnet/minecraftforge/event/entity/living/LivingDeathEvent;)V"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/InventoryPlayer;consumeInventoryItem(Lnet/minecraft/item/Item;)Z"
            ),
            require = 0
    )
    private boolean riftflux$disableInventoryCharmUse(InventoryPlayer inventory, Item item) {
        if (isTwilightForestCharm(item)
                && (ModConfig.twilightForestCharmsRequireBauble
                || GSCompatibilityTwilightForest.isCharmHandlingActive(inventory.player))) {
            return false;
        }
        return inventory.consumeInventoryItem(item);
    }

    @Redirect(
            method = {
                    "entityHurts(Lnet/minecraftforge/event/entity/living/LivingHurtEvent;)V",
                    "livingDies(Lnet/minecraftforge/event/entity/living/LivingDeathEvent;)V"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Ltwilightforest/integration/TFBaublesIntegration;consumeBaublesItem(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/item/Item;)Ljava/lang/Boolean;"
            ),
            require = 0
    )
    private Boolean riftflux$consumeCharmSlotOnly(EntityPlayer player, Item item) {
        if (GSCompatibilityTwilightForest.isCharmHandlingActive(player)) {
            return Boolean.FALSE;
        }
        if (!ModConfig.twilightForestCharmsRequireBauble || !isTwilightForestCharm(item)) {
            return twilightforest.integration.TFBaublesIntegration.consumeBaublesItem(player, item);
        }

        IInventory baubles = BaublesApi.getBaubles(player);
        String[] charmSlotTypes = BaublesCompat.getTypes(
                Item.itemRegistry.getNameForObject(item), "gem_charm");
        if (baubles == null || charmSlotTypes.length == 0) {
            return Boolean.FALSE;
        }
        for (String charmSlotType : charmSlotTypes) {
            int[] charmSlots = BaubleExpandedSlots.getIndexesOfAssignedSlotsOfType(charmSlotType);
            if (charmSlots == null) {
                continue;
            }
            for (int slot : charmSlots) {
                ItemStack stack = baubles.getStackInSlot(slot);
                if (stack != null
                        && stack.getItem() == item
                        && BaubleSlotCompatibility.isItemValidForSlot(stack, player, charmSlotType)) {
                    stack.stackSize--;
                    if (stack.stackSize <= 0) {
                        baubles.setInventorySlotContents(slot, null);
                    }
                    baubles.markDirty();
                    return Boolean.TRUE;
                }
            }
        }
        return Boolean.FALSE;
    }

    private static boolean isTwilightForestCharm(Item item) {
        return item == TFItems.charmOfLife1
                || item == TFItems.charmOfLife2
                || item == TFItems.charmOfKeeping1
                || item == TFItems.charmOfKeeping2
                || item == TFItems.charmOfKeeping3;
    }
}
