package com.voidsrift.riftflux.mixin.early.twilightforest;

import com.voidsrift.riftflux.ModConfig;
import gravestone.core.compatibility.GSCompatibilityTwilightForest;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import twilightforest.item.TFItems;

/** Prevents Twilight Forest's later death hook from consuming a second charm. */
@Pseudo
@Mixin(targets = "twilightforest.TFEventListener", remap = false)
public abstract class MixinTFEventListener_GravestoneCharm {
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
    private boolean riftflux$skipInventoryCharmAfterGravestoneCapture(InventoryPlayer inventory, Item item) {
        if ((ModConfig.twilightForestCharmsRequireBauble && isTwilightForestCharm(item))
                || (isKeepingCharm(item)
                && GSCompatibilityTwilightForest.isCharmHandlingActive(inventory.player))) {
            return false;
        }
        return inventory.consumeInventoryItem(item);
    }

    private static boolean isKeepingCharm(Item item) {
        return item == TFItems.charmOfKeeping1
                || item == TFItems.charmOfKeeping2
                || item == TFItems.charmOfKeeping3;
    }

    private static boolean isTwilightForestCharm(Item item) {
        return item == TFItems.charmOfLife1
                || item == TFItems.charmOfLife2
                || isKeepingCharm(item);
    }
}
