package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.pets.PetRosterData;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterService;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayerMP;

public final class MsgPetPreviewRequest implements IMessage {
    private UUID petUuid;

    public MsgPetPreviewRequest() {
    }

    public MsgPetPreviewRequest(UUID petUuid) {
        this.petUuid = petUuid;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.petUuid = new UUID(buf.readLong(), buf.readLong());
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeLong(this.petUuid == null ? 0L : this.petUuid.getMostSignificantBits());
        buf.writeLong(this.petUuid == null ? 0L : this.petUuid.getLeastSignificantBits());
    }

    public static final class Handler implements IMessageHandler<MsgPetPreviewRequest, IMessage> {
        @Override
        public IMessage onMessage(MsgPetPreviewRequest message, MessageContext context) {
            if (message == null || context == null || context.getServerHandler() == null) {
                return null;
            }
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            final UUID petUuid = message.petUuid;
            if (player == null) {
                return null;
            }
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    sendPreview(player, petUuid);
                }
            });
            return null;
        }

        private void sendPreview(EntityPlayerMP player, UUID petUuid) {
            PetRosterData data = player == null ? null : PetRosterData.get(player.worldObj);
            PetRosterEntry entry = data == null ? null : data.get(petUuid);
            if (entry != null && PetRosterService.owns(player, entry) && RFNetwork.CH != null) {
                RFNetwork.CH.sendTo(new MsgPetPreviewSync(
                        entry.petUuid,
                        PetRosterService.createPreviewSnapshot(entry)
                ), player);
            }
        }
    }
}
