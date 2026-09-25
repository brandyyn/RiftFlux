package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.compat.hats.HatsPetService;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayerMP;

/** Client request emitted by the Hats pet selector. */
public final class MsgPetHatSelection implements IMessage {
    private UUID petUuid;
    private String hatName;
    private int colourR;
    private int colourG;
    private int colourB;
    private int alpha;

    public MsgPetHatSelection() {
    }

    public MsgPetHatSelection(UUID petUuid, String hatName, int colourR, int colourG, int colourB, int alpha) {
        this.petUuid = petUuid;
        this.hatName = hatName;
        this.colourR = colourR;
        this.colourG = colourG;
        this.colourB = colourB;
        this.alpha = alpha;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.petUuid = new UUID(buf.readLong(), buf.readLong());
        this.hatName = ByteBufUtils.readUTF8String(buf);
        this.colourR = buf.readInt();
        this.colourG = buf.readInt();
        this.colourB = buf.readInt();
        this.alpha = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeLong(this.petUuid == null ? 0L : this.petUuid.getMostSignificantBits());
        buf.writeLong(this.petUuid == null ? 0L : this.petUuid.getLeastSignificantBits());
        ByteBufUtils.writeUTF8String(buf, this.hatName == null ? "" : this.hatName);
        buf.writeInt(this.colourR);
        buf.writeInt(this.colourG);
        buf.writeInt(this.colourB);
        buf.writeInt(this.alpha);
    }

    public static final class Handler implements IMessageHandler<MsgPetHatSelection, IMessage> {
        @Override
        public IMessage onMessage(final MsgPetHatSelection message, MessageContext context) {
            if (message == null || context == null || context.getServerHandler() == null) {
                return null;
            }
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            if (player == null) {
                return null;
            }
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (!com.voidsrift.riftflux.util.ModPresence.isLoaded("Hats")) {
                        return;
                    }
                    HatsPetService.apply(
                            player,
                            message.petUuid,
                            message.hatName,
                            message.colourR,
                            message.colourG,
                            message.colourB,
                            message.alpha
                    );
                }
            });
            return null;
        }
    }
}
