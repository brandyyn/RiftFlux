package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksContent;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/** Client submits a skin choice; the server validates the mirror and owns the saved state. */
public final class MsgSetLocalLooks implements IMessage {
    private String url;
    private boolean customSkin;
    private boolean slimArms;
    private boolean offhand;
    private byte[] skinBytes;

    public MsgSetLocalLooks() {
    }

    public MsgSetLocalLooks(boolean customSkin, boolean slimArms, boolean offhand, String url, byte[] skinBytes) {
        this.customSkin = customSkin;
        this.slimArms = slimArms;
        this.offhand = offhand;
        this.url = url == null ? "" : url;
        this.skinBytes = skinBytes;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.customSkin = buf.readBoolean();
        this.slimArms = buf.readBoolean();
        this.offhand = buf.readBoolean();
        this.url = ByteBufUtils.readUTF8String(buf);
        int length = buf.readInt();
        if (length > 0 && length <= LocalLooksContent.MAX_SKIN_BYTES && length <= buf.readableBytes()) {
            this.skinBytes = new byte[length];
            buf.readBytes(this.skinBytes);
        } else {
            this.skinBytes = null;
            if (length > 0) {
                buf.skipBytes(Math.min(length, buf.readableBytes()));
            }
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.customSkin);
        buf.writeBoolean(this.slimArms);
        buf.writeBoolean(this.offhand);
        ByteBufUtils.writeUTF8String(buf, this.url == null ? "" : this.url);
        if (this.skinBytes == null || this.skinBytes.length == 0 || this.skinBytes.length > LocalLooksContent.MAX_SKIN_BYTES) {
            buf.writeInt(0);
        } else {
            buf.writeInt(this.skinBytes.length);
            buf.writeBytes(this.skinBytes);
        }
    }

    public static final class Handler implements IMessageHandler<MsgSetLocalLooks, IMessage> {
        @Override
        public IMessage onMessage(final MsgSetLocalLooks message, MessageContext ctx) {
            if (message == null || ctx == null || ctx.getServerHandler() == null) {
                return null;
            }
            final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null) {
                return null;
            }
            final byte[] skinBytes = message.skinBytes == null ? null : message.skinBytes.clone();
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    LocalLooksContent.applyServerRequest(
                            player,
                            message.offhand,
                            message.customSkin,
                            message.slimArms,
                            message.url,
                            skinBytes
                    );
                }
            });
            return null;
        }
    }
}
