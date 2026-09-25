package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.battlegear.BattlegearSlotSync;
import mods.battlegear2.api.core.IInventoryPlayerBattle;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Avoids waiting for Battlegear's one-second periodic packet after battle-mode selection. */
@Mixin(NetHandlerPlayServer.class)
public abstract class MixinNetHandlerPlayServer_BattlegearSlotSync {
    @Shadow
    public EntityPlayerMP playerEntity;

    @Inject(
            method = "processHeldItemChange(Lnet/minecraft/network/play/client/C09PacketHeldItemChange;)V",
            at = @At("RETURN")
    )
    private void riftflux$syncOwnerAfterBattleSelection(C09PacketHeldItemChange packet, CallbackInfo ci) {
        if (packet == null
                || this.playerEntity == null
                || packet.func_149614_c() < IInventoryPlayerBattle.OFFSET
                || packet.func_149614_c() >= IInventoryPlayerBattle.OFFSET + 6) {
            return;
        }

        BattlegearSlotSync.syncToOwner(this.playerEntity);
    }
}
