package com.voidsrift.riftflux.mixin.late.divinerpg;

import com.voidsrift.riftflux.client.ArcanaHudSyncState;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import net.divinerpg.network.MessageArcanaBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.divinerpg.network.MessageArcanaBar$Handler", remap = false)
public abstract class MixinMessageArcanaBar_InitialSync {
    @Inject(method = "onMessage(Lnet/divinerpg/network/MessageArcanaBar;Lcpw/mods/fml/common/network/simpleimpl/MessageContext;)Lcpw/mods/fml/common/network/simpleimpl/IMessage;",
            at = @At("RETURN"), remap = false)
    private void riftflux$markArcanaSynced(MessageArcanaBar message, MessageContext context,
            CallbackInfoReturnable<IMessage> cir) {
        ArcanaHudSyncState.markSynced();
    }
}
