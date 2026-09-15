package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.common.network.PacketSyncBauble;
import com.voidsrift.riftflux.baubles.BaublesPacketSyncClient;
import com.voidsrift.riftflux.mixin.accessor.baubles.PacketSyncBaubleAccessor;
import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Queues current Baubles packet layouts and rebinds Rift Flux's visible slots. */
@Mixin(value = PacketSyncBauble.class, remap = false)
public abstract class MixinPacketSyncBauble_BaublesInventoryRebind {
    @Inject(
            method = "onMessage(Lbaubles/common/network/PacketSyncBauble;Lcpw/mods/fml/common/network/simpleimpl/MessageContext;)Lcpw/mods/fml/common/network/simpleimpl/IMessage;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void rf$queueVanillaSync(final PacketSyncBauble message, MessageContext context,
                                     CallbackInfoReturnable<cpw.mods.fml.common.network.simpleimpl.IMessage> cir) {
        if (message == null || context == null || context.side == null || !context.side.isClient()) {
            return;
        }
        final PacketSyncBaubleAccessor accessor = (PacketSyncBaubleAccessor) (Object) message;
        final int slot = accessor.rf$getSlot();
        final int playerId = accessor.rf$getPlayerId();
        final ItemStack bauble = accessor.rf$getBauble() == null ? null : accessor.rf$getBauble().copy();
        ClientPacketScheduler.enqueue(new Runnable() {
            @Override
            public void run() {
                BaublesPacketSyncClient.apply(slot, playerId, bauble, false);
            }
        });
        cir.setReturnValue(null);
    }
}
