package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.common.BaublesConfig;
import baubles.common.container.ContainerPlayerExpanded;
import baubles.common.container.InventoryBaubles;
import baubles.common.container.SlotBauble;
import com.voidsrift.riftflux.baubles.BaubleSlotRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds configured Baubles slots beyond Baubles Expanded's legacy first 20. */
@Mixin(value = ContainerPlayerExpanded.class, remap = false)
public abstract class MixinContainerPlayerExpanded_DynamicSlots extends Container {
    @Shadow private int baubleSlotCount;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void rf$addExtraBaubleSlots(InventoryPlayer inventory, boolean localWorld,
                                         EntityPlayer player, CallbackInfo ci) {
        InventoryBaubles baubles = ((ContainerPlayerExpanded) (Object) this).baubles;
        int capacity = BaubleSlotRegistry.capacity();
        for (int index = 20; index < capacity; ++index) {
            String type = BaubleSlotRegistry.getSlotType(index);
            if (!BaublesConfig.showUnusedSlots && "unknown".equals(type)) {
                continue;
            }
            addSlotToContainer(new SlotBauble(baubles, type, index, -18, 12 + index * 18));
            ++baubleSlotCount;
        }
    }
}
