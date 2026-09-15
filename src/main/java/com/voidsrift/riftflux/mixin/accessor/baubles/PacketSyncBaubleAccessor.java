package com.voidsrift.riftflux.mixin.accessor.baubles;

import baubles.common.network.PacketSyncBauble;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = PacketSyncBauble.class, remap = false)
public interface PacketSyncBaubleAccessor {
    @Accessor("slot")
    int rf$getSlot();

    @Accessor("playerId")
    int rf$getPlayerId();

    @Accessor("bauble")
    ItemStack rf$getBauble();
}
