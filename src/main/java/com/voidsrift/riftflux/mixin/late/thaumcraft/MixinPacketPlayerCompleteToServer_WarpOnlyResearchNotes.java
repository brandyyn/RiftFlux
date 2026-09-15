package com.voidsrift.riftflux.mixin.late.thaumcraft;

import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.common.lib.network.playerdata.PacketPlayerCompleteToServer;
import thaumcraft.common.lib.research.ResearchManager;

import java.util.UUID;

@Mixin(value = PacketPlayerCompleteToServer.class, remap = false)
public abstract class MixinPacketPlayerCompleteToServer_WarpOnlyResearchNotes {
    @Inject(
            method = "onMessage(Lthaumcraft/common/lib/network/playerdata/PacketPlayerCompleteToServer;Lcpw/mods/fml/common/network/simpleimpl/MessageContext;)Lcpw/mods/fml/common/network/simpleimpl/IMessage;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void riftflux$applyWarpOnlyResearchNotes(PacketPlayerCompleteToServer message, MessageContext context, CallbackInfoReturnable<IMessage> cir) {
        AccessorPacketPlayerCompleteToServer access = (AccessorPacketPlayerCompleteToServer)message;
        byte type = access.riftflux$getType();
        String key = cleanResearchKey(access.riftflux$getKey());
        if (key == null || type != 0 || ThaumcraftApi.getWarp(key) <= 0) {
            return;
        }

        final String username = access.riftflux$getUsername();
        final int dimension = access.riftflux$getDim();
        EntityPlayerMP sender = context == null || context.getServerHandler() == null
                ? null
                : context.getServerHandler().playerEntity;
        if (username == null || sender == null || !sender.getCommandSenderName().equals(username)) {
            cir.setReturnValue(null);
            return;
        }

        final String researchKey = key;
        final UUID senderId = sender.getUniqueID();
        ServerPacketScheduler.enqueue(new Runnable() {
            @Override
            public void run() {
                WorldServer queuedWorld = DimensionManager.getWorld(dimension);
                if (queuedWorld == null) {
                    return;
                }

                EntityPlayer queuedPlayer = queuedWorld.getPlayerEntityByName(username);
                if (!(queuedPlayer instanceof EntityPlayerMP)
                        || senderId == null
                        || !senderId.equals(queuedPlayer.getUniqueID())) {
                    return;
                }

                if (queuedPlayer.capabilities.isCreativeMode
                        || ResearchManager.isResearchComplete(username, researchKey)) {
                    return;
                }

                if (!ResearchManager.doesPlayerHaveRequisites(username, researchKey)) {
                    queuedPlayer.addChatMessage(new ChatComponentTranslation("tc.researcherror"));
                    return;
                }

                EntityPlayerMP playerMP = (EntityPlayerMP) queuedPlayer;
                ResearchManager.createResearchNoteForPlayer(queuedWorld, playerMP, researchKey);
                queuedWorld.playSoundAtEntity(queuedPlayer, "thaumcraft:learn", 0.75F, 1.0F);
            }
        });
        cir.setReturnValue(null);
    }

    private static String cleanResearchKey(String key) {
        if (key == null) {
            return null;
        }
        return key.startsWith("@") ? key.substring(1) : key;
    }
}
