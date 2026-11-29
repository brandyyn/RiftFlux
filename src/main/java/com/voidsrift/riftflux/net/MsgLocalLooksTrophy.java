package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksContent;
import com.voidsrift.riftflux.legendgear.locallooks.client.TrophySkinScreen;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Server sends the mirror owner's kill-trophy collection. A header message
 * carries the entry count; each following message carries one skin.
 */
public final class MsgLocalLooksTrophy implements IMessage {
    private boolean header;
    private int count;
    private String victimName;
    private String url;
    private boolean slimArms;
    private byte[] skinBytes;

    public MsgLocalLooksTrophy() {
    }

    public MsgLocalLooksTrophy(int count) {
        this.header = true;
        this.count = count;
    }

    public MsgLocalLooksTrophy(String victimName, String url, boolean slimArms, byte[] skinBytes) {
        this.victimName = victimName == null ? "" : victimName;
        this.url = url == null ? "" : url;
        this.slimArms = slimArms;
        this.skinBytes = skinBytes;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.header = buf.readBoolean();
        if (this.header) {
            this.count = buf.readShort();
            return;
        }
        this.victimName = ByteBufUtils.readUTF8String(buf);
        this.url = ByteBufUtils.readUTF8String(buf);
        this.slimArms = buf.readBoolean();
        int length = buf.readInt();
        if (length > 0 && length <= LocalLooksContent.MAX_SKIN_BYTES && length <= buf.readableBytes()) {
            this.skinBytes = new byte[length];
            buf.readBytes(this.skinBytes);
        } else {
            this.skinBytes = null;
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.header);
        if (this.header) {
            buf.writeShort(this.count);
            return;
        }
        ByteBufUtils.writeUTF8String(buf, this.victimName);
        ByteBufUtils.writeUTF8String(buf, this.url);
        buf.writeBoolean(this.slimArms);
        if (this.skinBytes == null || this.skinBytes.length > LocalLooksContent.MAX_SKIN_BYTES) {
            buf.writeInt(0);
        } else {
            buf.writeInt(this.skinBytes.length);
            buf.writeBytes(this.skinBytes);
        }
    }

    public static final class Handler implements IMessageHandler<MsgLocalLooksTrophy, IMessage> {
        @Override
        public IMessage onMessage(final MsgLocalLooksTrophy message, MessageContext ctx) {
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (message.header) {
                        TrophySkinScreen.receiveCount(message.count);
                    } else {
                        TrophySkinScreen.receiveTrophy(
                                message.victimName, message.url, message.slimArms, message.skinBytes);
                    }
                }
            });
            return null;
        }
    }
}
