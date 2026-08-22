package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.api.expanded.BaubleExpandedSlots;
import baubles.common.container.InventoryBaubles;
import baubles.common.lib.PlayerHandler;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.baubles.BaubleSlotRegistry;
import com.voidsrift.riftflux.baubles.BaublesInventoryLayout;
import com.voidsrift.riftflux.baubles.RiftFluxBaubleSlot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds client-side Creative copies whose clicks are routed to the real player container. */
@Mixin(targets = "net.minecraft.client.gui.inventory.GuiContainerCreative$ContainerCreative")
public abstract class MixinContainerCreative_BaublesSlots extends Container {
    @Inject(method = "<init>(Lnet/minecraft/entity/player/EntityPlayer;)V", at = @At("RETURN"))
    private void rf$addCreativeBaubleSlots(EntityPlayer player, CallbackInfo ci) {
        if (!ModConfig.baublesSlotsInInventoryEnabled || player == null) {
            return;
        }
        InventoryBaubles baubles = PlayerHandler.getPlayerBaubles(player);
        int slotCount = BaublesInventoryLayout.getSlotCount();
        if (baubles == null || slotCount <= 0) {
            return;
        }
        BaubleSlotRegistry.ensureInventoryCapacity(baubles);
        for (int order = 0; order < slotCount; order++) {
            int index = BaublesInventoryLayout.getSlotIndexAtOrder(order);
            addSlotToContainer(new RiftFluxBaubleSlot(
                    baubles,
                    BaubleExpandedSlots.getSlotType(index),
                    index,
                    0,
                    0
            ));
        }
    }
}
