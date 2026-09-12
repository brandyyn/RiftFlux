package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;

/** Server-authoritative transient fishing notice rendered by the client HUD. */
public final class MsgFishingNotice implements IMessage {
    private static final int MAX_TRANSLATION_KEY_LENGTH = 128;
    private String translationKey = "";

    public MsgFishingNotice() {
    }

    public MsgFishingNotice(String translationKey) {
        this.translationKey = limitKey(translationKey);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.translationKey = limitKey(ByteBufUtils.readUTF8String(buf));
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String(buf, this.translationKey == null ? "" : this.translationKey);
    }

    private static String limitKey(String key) {
        if (key == null || key.length() == 0) {
            return "";
        }
        return key.length() > MAX_TRANSLATION_KEY_LENGTH
                ? key.substring(0, MAX_TRANSLATION_KEY_LENGTH)
                : key;
    }

    public static final class Handler implements IMessageHandler<MsgFishingNotice, IMessage> {
        @Override
        public IMessage onMessage(final MsgFishingNotice message, MessageContext context) {
            if (message == null || riftflux.proxy == null) {
                return null;
            }
            Minecraft.getMinecraft().func_152344_a(new Runnable() {
                @Override
                public void run() {
                    if (riftflux.proxy != null) {
                        riftflux.proxy.showFishingNotice(message.translationKey);
                    }
                }
            });
            return null;
        }
    }
}
