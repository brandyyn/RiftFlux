package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.common.Baubles;
import baubles.common.network.PacketSyncBauble;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.baubles.BaublesInventoryBridge;
import com.voidsrift.riftflux.mixin.accessor.baubles.PacketSyncBaubleAccessor;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Rebinds client slots after Baubles' initial sync replaces its client inventory. */
@Mixin(value = PacketSyncBauble.class, remap = false)
public abstract class MixinPacketSyncBauble_BaublesInventoryRebind {
    @Inject(
            method = "onMessage(Lbaubles/common/network/PacketSyncBauble;Lcpw/mods/fml/common/network/simpleimpl/MessageContext;)Lcpw/mods/fml/common/network/simpleimpl/IMessage;",
            at = @At("RETURN")
    )
    private void rf$rebindAfterSync(PacketSyncBauble message, MessageContext context,
                                     CallbackInfoReturnable<IMessage> cir) {
        if (!ModConfig.baublesSlotsInInventoryEnabled || Baubles.proxy == null) {
            return;
        }
        World world = Baubles.proxy.getClientWorld();
        if (world == null || message == null) {
            return;
        }
        Entity entity = world.getEntityByID(((PacketSyncBaubleAccessor) (Object) message).rf$getPlayerId());
        if (entity instanceof EntityPlayer) {
            BaublesInventoryBridge.rebindPlayer((EntityPlayer) entity);
        }
    }
}
